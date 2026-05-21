package ac.grim.grimac.manager.datastore;

import ac.grim.grimac.GrimAPI;
import ac.grim.grimac.api.plugin.GrimPlugin;
import ac.grim.grimac.api.storage.DataStore;
import ac.grim.grimac.api.storage.backend.Backend;
import ac.grim.grimac.api.storage.backend.BackendConfig;
import ac.grim.grimac.api.storage.backend.BackendContext;
import ac.grim.grimac.api.storage.backend.BackendException;
import ac.grim.grimac.api.storage.backend.BackendProvider;
import ac.grim.grimac.api.storage.backend.BackendRegistry;
import ac.grim.grimac.api.storage.category.Categories;
import ac.grim.grimac.api.storage.category.Category;
import ac.grim.grimac.api.storage.config.DataStoreConfig;
import ac.grim.grimac.api.storage.history.HistoryService;
import ac.grim.grimac.api.storage.identity.NameResolver;
import ac.grim.grimac.api.storage.identity.NameResolverLink;
import ac.grim.grimac.api.storage.submit.ViolationSink;
import ac.grim.grimac.internal.storage.backend.sqlite.SqliteBackend;
import ac.grim.grimac.internal.storage.checks.CheckRegistry;
import ac.grim.grimac.internal.storage.checks.InMemoryCheckCatalogPersistence;
import ac.grim.grimac.internal.storage.core.CapabilityValidator;
import ac.grim.grimac.internal.storage.core.CategoryRouter;
import ac.grim.grimac.internal.storage.core.DataStoreImpl;
import ac.grim.grimac.internal.storage.history.HistoryServiceImpl;
import ac.grim.grimac.internal.storage.identity.LocalCacheLink;
import ac.grim.grimac.internal.storage.identity.NameResolverChain;
import ac.grim.grimac.internal.storage.identity.OfflineModeUuidLink;
import ac.grim.grimac.internal.storage.identity.PlayerIdentityService;
import ac.grim.grimac.internal.storage.migrate.LegacyMigrator;
import ac.grim.grimac.internal.storage.migrate.V0Reader;
import ac.grim.grimac.internal.storage.retention.RetentionSweeper;
import ac.grim.grimac.internal.storage.submit.ViolationSinkImpl;
import ac.grim.grimac.manager.init.start.StartableInitable;
import ac.grim.grimac.manager.init.stop.StoppableInitable;
import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class DataStoreLifecycle implements StartableInitable, StoppableInitable {
   private final GrimPlugin plugin;
   private final Logger logger;
   private final BackendRegistry backendRegistry;
   private DataStoreConfig config;
   private DataStoreImpl dataStore;
   private CheckRegistry checkRegistry;
   private HistoryServiceImpl historyService;
   private PlayerIdentityService playerIdentityService;
   private NameResolver nameResolver;
   private ViolationSinkImpl violationSink;
   private RetentionSweeper retentionSweeper;
   private SessionTracker sessionTracker;
   private LiveWriteHooks liveWriteHooks;
   private PlayerToggleStore playerToggleStore;
   private boolean enabled = true;
   private boolean loaded;

   public DataStoreLifecycle(@NotNull GrimPlugin plugin, @NotNull BackendRegistry backendRegistry) {
      this.plugin = (GrimPlugin)Objects.requireNonNull(plugin, "plugin");
      this.backendRegistry = (BackendRegistry)Objects.requireNonNull(backendRegistry, "backendRegistry");
      this.logger = Logger.getLogger("grim-datastore");
   }

   public void start() {
      Path dataFolder = this.plugin.getDataFolder().toPath();
      DataStoreConfigBuilder builder = new DataStoreConfigBuilder(this.backendRegistry, dataFolder, GrimAPI.INSTANCE.getConfigManager().getConfig());
      if (!builder.enabled()) {
         this.logger.info("[grim-datastore] disabled in database.yml — skipping storage init");
         this.enabled = false;
      } else {
         try {
            this.config = builder.build();
         } catch (RuntimeException e) {
            this.logger.log(Level.SEVERE, "[grim-datastore] database.yml rejected — storage disabled", e);
            this.enabled = false;
            return;
         }

         try {
            this.buildAndStart(dataFolder);
            this.loaded = true;
         } catch (Exception e) {
            this.logger.log(Level.SEVERE, "[grim-datastore] failed to initialise storage — falling back to disabled", e);
            this.enabled = false;

            try {
               this.teardown();
            } catch (Exception var5) {
            }
         }

      }
   }

   private void buildAndStart(Path dataFolder) throws Exception {
      Map<String, Backend> backendsById = new LinkedHashMap();

      for(Map.Entry<String, BackendConfig> entry : this.config.backends().entrySet()) {
         Backend b = this.buildBackend((String)entry.getKey(), (BackendConfig)entry.getValue());
         b.init(new SimpleContext((BackendConfig)entry.getValue(), this.logger, dataFolder));
         backendsById.put((String)entry.getKey(), b);
      }

      Map<Category<?>, Backend> routing = new LinkedHashMap();

      for(Map.Entry<Category<?>, String> r : this.config.routing().entrySet()) {
         Backend b = (Backend)backendsById.get(r.getValue());
         if (b != null) {
            routing.put((Category)r.getKey(), b);
         }
      }

      CapabilityValidator.validate(routing);
      Backend violationBackend = (Backend)routing.get(Categories.VIOLATION);
      if (violationBackend != null) {
         this.checkRegistry = new CheckRegistry(violationBackend.checkCatalog());
      } else {
         this.checkRegistry = new CheckRegistry(new InMemoryCheckCatalogPersistence());
      }

      this.checkRegistry.reload();
      SqliteBackend var10000;
      if (violationBackend instanceof SqliteBackend s) {
         var10000 = s;
      } else {
         var10000 = null;
      }

      SqliteBackend sqliteMigrationTarget = var10000;
      this.maybeMigrateLegacy(dataFolder, sqliteMigrationTarget);
      CategoryRouter router = new CategoryRouter(routing);
      this.dataStore = new DataStoreImpl(router, this.config.writePath(), this.logger);
      this.dataStore.start();
      this.historyService = new HistoryServiceImpl(this.dataStore, this.checkRegistry, this.config.history().entriesPerPage(), this.config.history().groupIntervalMs());
      this.playerIdentityService = new PlayerIdentityService(this.dataStore);
      this.nameResolver = this.buildNameResolver(this.dataStore, this.config.nameResolutionChain());
      this.violationSink = new ViolationSinkImpl(this.dataStore);
      this.retentionSweeper = new RetentionSweeper(this.dataStore, this.config.retention(), this.logger);
      this.sessionTracker = new SessionTrackerImpl(this.dataStore, this.config.serverName(), this.config.session().heartbeatIntervalMs());
      this.liveWriteHooks = new LiveWriteHooksImpl(this.dataStore, this.playerIdentityService, this.checkRegistry, this.sessionTracker);
      this.playerToggleStore = new PlayerToggleStoreImpl(this.dataStore, this.logger);

      for(Backend b : router.allBackends()) {
         try {
            long affected = b.markCrashedSessions();
            if (affected > 0L) {
               this.logger.info("[grim-datastore] marked " + affected + " open session(s) on backend '" + b.id() + "' as crashed (server didn't shut down cleanly last run)");
            }
         } catch (Exception e) {
            this.logger.log(Level.WARNING, "[grim-datastore] markCrashedSessions failed on backend '" + b.id() + "' — sessions may show as ongoing forever", e);
         }
      }

   }

   private Backend buildBackend(String id, BackendConfig cfg) {
      BackendProvider provider = this.backendRegistry.lookup(id);
      if (provider == null) {
         throw new IllegalArgumentException("no backend provider registered for id '" + id + "' (registered: " + String.valueOf(this.backendRegistry.registeredIds()) + ")");
      } else {
         return provider.create(cfg);
      }
   }

   private NameResolver buildNameResolver(DataStore store, List<String> chain) {
      List<NameResolverLink> links = new ArrayList();

      for(String id : chain) {
         switch (id) {
            case "local-cache":
               links.add(new LocalCacheLink(store));
               break;
            case "offline-mode-uuid":
               links.add(new OfflineModeUuidLink());
               break;
            default:
               this.logger.warning("[grim-datastore] unknown name-resolver link: " + id);
         }
      }

      return new NameResolverChain(links);
   }

   private void maybeMigrateLegacy(Path dataFolder, SqliteBackend sqliteBackend) {
      if (sqliteBackend != null) {
         if (this.config.migration().skip()) {
            this.logger.info("[grim-datastore] migration.skip=true; leaving legacy v0 un-migrated");
         } else {
            V0Sources.V0Source source = V0Sources.detect(dataFolder, GrimAPI.INSTANCE.getConfigManager().getConfig());
            if (source == null) {
               this.logger.info("[grim-datastore] no legacy v0 store detected; nothing to migrate");
            } else {
               this.logger.info("[grim-datastore] legacy v0 source: " + source.summary());
               V0Reader reader = new V0Reader(source.jdbcUrl(), source.username(), source.password());
               LegacyMigrator migrator = new LegacyMigrator(reader, sqliteBackend, this.checkRegistry, ClientVersionResolver::legacyStringToPvn, this.config.session().gapMs(), this.logger);
               long startMs = System.currentTimeMillis();

               try {
                  LegacyMigrator.Result result = migrator.run((count) -> {
                     if (count % 5000L == 0L) {
                        this.logger.info("[grim-datastore] migrated " + count + " violations so far");
                     }

                  });
                  long elapsed = System.currentTimeMillis() - startMs;
                  Logger var10000 = this.logger;
                  int var10001 = result.sessionsWritten();
                  var10000.info("[grim-datastore] legacy migration: " + var10001 + " sessions, " + result.violationsWritten() + " violations, " + elapsed + "ms" + (result.resumed() ? " (resumed)" : ""));
               } catch (BackendException e) {
                  this.logger.log(Level.SEVERE, "[grim-datastore] legacy migration failed", e);
               }

            }
         }
      }
   }

   public void stop() {
      this.teardown();
   }

   public synchronized void reload() {
      this.logger.info("[grim-datastore] /grim reload: tearing down datastore...");
      this.teardown();
      this.start();
   }

   private void teardown() {
      if (this.playerToggleStore != null) {
         this.playerToggleStore.shutdown();
      }

      if (this.violationSink != null) {
         this.violationSink.shutDown();
      }

      if (this.dataStore != null) {
         long drainMs = this.config != null ? this.config.writePath().shutdownDrainTimeoutMs() : 5000L;
         this.dataStore.flushAndClose(drainMs);
      }

      this.dataStore = null;
      this.historyService = null;
      this.playerIdentityService = null;
      this.nameResolver = null;
      this.violationSink = null;
      this.retentionSweeper = null;
      this.sessionTracker = null;
      this.liveWriteHooks = null;
      this.playerToggleStore = null;
      this.checkRegistry = null;
      this.config = null;
      this.loaded = false;
   }

   public boolean isEnabled() {
      return this.enabled;
   }

   public boolean isLoaded() {
      return this.loaded;
   }

   public @Nullable DataStore dataStore() {
      return this.dataStore;
   }

   public @Nullable HistoryService historyService() {
      return this.historyService;
   }

   public @Nullable NameResolver nameResolver() {
      return this.nameResolver;
   }

   public @Nullable ViolationSink violationSink() {
      return this.violationSink;
   }

   public @Nullable DataStoreConfig config() {
      return this.config;
   }

   public @NotNull LiveWriteHooks liveWriteHooks() {
      return this.loaded ? this.liveWriteHooks : LiveWriteHooks.NOOP;
   }

   public @NotNull SessionTracker sessionTracker() {
      return this.loaded ? this.sessionTracker : SessionTracker.NOOP;
   }

   public @NotNull PlayerToggleStore playerToggleStore() {
      return this.loaded ? this.playerToggleStore : PlayerToggleStore.NOOP;
   }

   @ApiStatus.Internal
   public @Nullable SqliteBackend sqliteBackendForCommands() {
      if (this.dataStore == null) {
         return null;
      } else {
         for(Backend b : this.dataStore.router().allBackends()) {
            if (b instanceof SqliteBackend) {
               SqliteBackend s = (SqliteBackend)b;
               return s;
            }
         }

         return null;
      }
   }

   @ApiStatus.Internal
   public @Nullable CheckRegistry checkRegistryForCommands() {
      return this.checkRegistry;
   }

   @ApiStatus.Internal
   public @NotNull Map<String, Backend> allBackendsForCommands() {
      if (this.dataStore == null) {
         return Map.of();
      } else {
         Map<String, Backend> out = new LinkedHashMap();

         for(Backend b : this.dataStore.router().allBackends()) {
            out.put(b.id(), b);
         }

         return out;
      }
   }

   private static record SimpleContext(BackendConfig config, Logger logger, Path dataDirectory) implements BackendContext {
   }
}
