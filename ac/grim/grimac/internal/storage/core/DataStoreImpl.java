package ac.grim.grimac.internal.storage.core;

import ac.grim.grimac.api.storage.DataStore;
import ac.grim.grimac.api.storage.DataStoreMetrics;
import ac.grim.grimac.api.storage.DeletionReport;
import ac.grim.grimac.api.storage.backend.Backend;
import ac.grim.grimac.api.storage.backend.BackendException;
import ac.grim.grimac.api.storage.category.Categories;
import ac.grim.grimac.api.storage.category.Category;
import ac.grim.grimac.api.storage.config.WritePathConfig;
import ac.grim.grimac.api.storage.model.SessionRecord;
import ac.grim.grimac.api.storage.query.Cursor;
import ac.grim.grimac.api.storage.query.DeleteCriteria;
import ac.grim.grimac.api.storage.query.Deletes;
import ac.grim.grimac.api.storage.query.Page;
import ac.grim.grimac.api.storage.query.Queries;
import ac.grim.grimac.api.storage.query.Query;
import ac.grim.grimac.internal.storage.util.UuidV7;
import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;

@ApiStatus.Internal
public final class DataStoreImpl implements DataStore {
   private final CategoryRouter router;
   private final RingRegistry rings;
   private final ExecutorService reader;
   private final AggregateDataStoreMetrics metrics;
   private final long shutdownDrainTimeoutMs;
   private final Logger logger;
   private volatile boolean closed;

   public DataStoreImpl(CategoryRouter router, WritePathConfig writePath, Logger logger) {
      this.router = router;
      this.logger = logger;
      this.rings = new RingRegistry(writePath, logger);
      this.metrics = new AggregateDataStoreMetrics(this.rings);
      this.shutdownDrainTimeoutMs = writePath.shutdownDrainTimeoutMs();
      AtomicInteger readerSeq = new AtomicInteger();
      this.reader = Executors.newFixedThreadPool(2, (r) -> {
         Thread t = new Thread(r, "grim-datastore-reader-" + readerSeq.incrementAndGet());
         t.setDaemon(true);
         return t;
      });
   }

   public void start() {
      try {
         for(Category<?> cat : this.router.routedCategories()) {
            this.registerRingFor(cat);
         }

      } catch (BackendException e) {
         throw new RuntimeException("failed to start DataStore ring", e);
      }
   }

   private <E> void registerRingFor(Category<E> cat) throws BackendException {
      Backend b = this.router.backendFor(cat);
      this.rings.register(cat, b);
   }

   public <E> void submit(Category<E> cat, Consumer<E> configurer) {
      if (!this.closed) {
         if (cat == Categories.VIOLATION) {
            this.submitViolation(configurer);
         } else {
            this.rings.submit(cat, configurer);
         }
      }
   }

   private <E> void submitViolation(Consumer<E> configurer) {
      this.rings.submit(Categories.VIOLATION, (event) -> {
         configurer.accept(event);
         if (event.id() == null) {
            event.id(UuidV7.next());
         }

      });
   }

   public <R> CompletionStage<Page<R>> query(Category<?> cat, Query<R> query) {
      Backend b = this.router.backendFor(cat);
      return CompletableFuture.supplyAsync(() -> {
         long start = System.nanoTime();

         Page var6;
         try {
            var6 = b.read(cat, query);
         } catch (BackendException e) {
            throw new RuntimeException("backend read failed", e);
         } finally {
            this.metrics.observeReadLatencyMs((System.nanoTime() - start) / 1000000L);
         }

         return var6;
      }, this.reader);
   }

   public <E> CompletionStage<Void> delete(Category<E> cat, DeleteCriteria criteria) {
      Backend b = this.router.backendFor(cat);
      return CompletableFuture.runAsync(() -> {
         try {
            b.delete(cat, criteria);
         } catch (BackendException e) {
            throw new RuntimeException("backend delete failed", e);
         }
      }, this.reader);
   }

   public CompletionStage<DeletionReport> forgetPlayer(UUID uuid) {
      return CompletableFuture.supplyAsync(() -> {
         Backend sessionBackend = this.router.backendFor(Categories.SESSION);
         Backend violationBackend = this.router.backendFor(Categories.VIOLATION);
         Backend identityBackend = this.router.backendFor(Categories.PLAYER_IDENTITY);
         Backend settingBackend = this.router.backendFor(Categories.SETTING);

         int sessions;
         int violations;
         int identities;
         try {
            sessions = (int)this.countSessions(sessionBackend, uuid);
            violations = (int)this.countViolationsByPlayer(violationBackend, sessionBackend, uuid);
            identities = (int)this.countIdentities(identityBackend, uuid);
            violationBackend.delete(Categories.VIOLATION, Deletes.byPlayer(uuid));
            sessionBackend.delete(Categories.SESSION, Deletes.byPlayer(uuid));
            identityBackend.delete(Categories.PLAYER_IDENTITY, Deletes.byPlayer(uuid));
            settingBackend.delete(Categories.SETTING, Deletes.byPlayer(uuid));
         } catch (BackendException e) {
            throw new RuntimeException("forgetPlayer failed", e);
         }

         return new DeletionReport(sessions, violations, 0, identities, 0);
      }, this.reader);
   }

   private long countSessions(Backend b, UUID uuid) throws BackendException {
      Page<?> p = b.read(Categories.SESSION, Queries.listSessionsByPlayer(uuid, 100000, (Cursor)null));
      return (long)p.items().size();
   }

   private long countViolationsByPlayer(Backend violationBackend, Backend sessionBackend, UUID uuid) throws BackendException {
      Page<?> sessions = sessionBackend.read(Categories.SESSION, Queries.listSessionsByPlayer(uuid, 100000, (Cursor)null));
      long total = 0L;

      for(Object o : sessions.items()) {
         UUID sid = ((SessionRecord)o).sessionId();
         total += violationBackend.countViolationsInSession(sid);
      }

      return total;
   }

   private long countIdentities(Backend b, UUID uuid) throws BackendException {
      Page<?> p = b.read(Categories.PLAYER_IDENTITY, Queries.getPlayerIdentity(uuid));
      return (long)p.items().size();
   }

   public CompletionStage<Long> countViolationsInSession(UUID sessionId) {
      Backend b = this.router.backendFor(Categories.VIOLATION);
      return CompletableFuture.supplyAsync(() -> {
         try {
            return b.countViolationsInSession(sessionId);
         } catch (BackendException e) {
            throw new RuntimeException("countViolationsInSession failed", e);
         }
      }, this.reader);
   }

   public CompletionStage<Long> countUniqueChecksInSession(UUID sessionId) {
      Backend b = this.router.backendFor(Categories.VIOLATION);
      return CompletableFuture.supplyAsync(() -> {
         try {
            return b.countUniqueChecksInSession(sessionId);
         } catch (BackendException e) {
            throw new RuntimeException("countUniqueChecksInSession failed", e);
         }
      }, this.reader);
   }

   public CompletionStage<Long> countSessionsByPlayer(UUID player) {
      Backend b = this.router.backendFor(Categories.SESSION);
      return CompletableFuture.supplyAsync(() -> {
         try {
            return b.countSessionsByPlayer(player);
         } catch (BackendException e) {
            throw new RuntimeException("countSessionsByPlayer failed", e);
         }
      }, this.reader);
   }

   public DataStoreMetrics metrics() {
      return this.metrics;
   }

   public synchronized void flushAndClose(long drainTimeoutMs) {
      if (!this.closed) {
         this.closed = true;
         long effective = drainTimeoutMs > 0L ? drainTimeoutMs : this.shutdownDrainTimeoutMs;
         long leftover = this.rings.shutdown(effective);

         for(Backend b : this.router.allBackends()) {
            try {
               b.flush();
            } catch (BackendException e) {
               this.logger.log(Level.WARNING, "[grim-datastore] flush failed for backend " + b.id(), e);
            }

            try {
               b.close();
            } catch (BackendException e) {
               this.logger.log(Level.WARNING, "[grim-datastore] close failed for backend " + b.id(), e);
            }
         }

         this.reader.shutdown();

         try {
            if (!this.reader.awaitTermination(2L, TimeUnit.SECONDS)) {
               this.reader.shutdownNow();
            }
         } catch (InterruptedException var10) {
            Thread.currentThread().interrupt();
            this.reader.shutdownNow();
         }

         if (leftover > 0L) {
            this.logger.log(Level.WARNING, "[grim-datastore] shutdown dropped " + leftover + " unwritten records total");
         }

      }
   }

   public CategoryRouter router() {
      return this.router;
   }

   public ExecutorService readerExecutor() {
      return this.reader;
   }
}
