package ac.grim.grimac.manager.datastore;

import ac.grim.grimac.api.storage.DataStore;
import ac.grim.grimac.api.storage.category.Categories;
import ac.grim.grimac.api.storage.model.SettingRecord;
import ac.grim.grimac.api.storage.model.SettingScope;
import ac.grim.grimac.api.storage.query.Page;
import ac.grim.grimac.api.storage.query.Queries;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiConsumer;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class PlayerToggleStoreImpl implements PlayerToggleStore {
   private static final long DEFAULT_FLUSH_DELAY_MS = 500L;
   private final DataStore store;
   private final Logger logger;
   private final ScheduledExecutorService scheduler;
   private final long flushDelayMs;
   private final boolean ownsScheduler;
   private final Map<UUID, ToggleSlot> slots;

   public PlayerToggleStoreImpl(@NotNull DataStore store, @NotNull Logger logger) {
      this(store, logger, defaultScheduler(), 500L, true);
   }

   PlayerToggleStoreImpl(@NotNull DataStore store, @NotNull Logger logger, @NotNull ScheduledExecutorService scheduler, long flushDelayMs, boolean ownsScheduler) {
      this.slots = new ConcurrentHashMap();
      this.store = store;
      this.logger = logger;
      this.scheduler = scheduler;
      this.flushDelayMs = flushDelayMs;
      this.ownsScheduler = ownsScheduler;
   }

   private static ScheduledExecutorService defaultScheduler() {
      return Executors.newSingleThreadScheduledExecutor((r) -> {
         Thread t = new Thread(r, "grim-toggle-flush");
         t.setDaemon(true);
         return t;
      });
   }

   public void prefetch(@NotNull UUID uuid) {
      ToggleSlot slot = (ToggleSlot)this.slots.computeIfAbsent(uuid, (k) -> new ToggleSlot());
      this.prefetchKey(uuid, slot.alerts, "alerts");
      this.prefetchKey(uuid, slot.verbose, "verbose");
      this.prefetchKey(uuid, slot.brands, "brands");
   }

   private void prefetchKey(UUID uuid, AtomicReference<TogglePair> ref, String key) {
      this.store.query(Categories.SETTING, new Queries.GetSetting(SettingScope.PLAYER, uuid.toString(), key)).whenComplete((page, err) -> {
         if (err != null) {
            this.logger.log(Level.FINE, "[grim-toggle] prefetch " + key + " failed for " + String.valueOf(uuid), err);
         } else {
            Boolean value = decodeBool(page);
            if (value != null) {
               trySetWithPrecedence(ref, PlayerToggleStoreImpl.Source.PERSISTED, value);
            }

         }
      });
   }

   public @Nullable Boolean current(@NotNull UUID uuid, @NotNull String key) {
      ToggleSlot slot = (ToggleSlot)this.slots.get(uuid);
      if (slot == null) {
         return null;
      } else {
         AtomicReference<TogglePair> ref = refFor(slot, key);
         return ref == null ? null : ((TogglePair)ref.get()).value();
      }
   }

   public void applyPermissionDefault(@NotNull UUID uuid, @NotNull String key, boolean value) {
      ToggleSlot slot = (ToggleSlot)this.slots.computeIfAbsent(uuid, (k) -> new ToggleSlot());
      AtomicReference<TogglePair> ref = refFor(slot, key);
      if (ref != null) {
         if (trySetWithPrecedence(ref, PlayerToggleStoreImpl.Source.PERMISSION_DEFAULT, value)) {
            this.persist(uuid, key, value);
         }

      }
   }

   public void applyUserToggle(@NotNull UUID uuid, @NotNull String key, boolean value) {
      ToggleSlot slot = (ToggleSlot)this.slots.computeIfAbsent(uuid, (k) -> new ToggleSlot());
      AtomicReference<TogglePair> ref = refFor(slot, key);
      AtomicBoolean dirty = dirtyFor(slot, key);
      if (ref != null && dirty != null) {
         ref.set(new TogglePair(PlayerToggleStoreImpl.Source.USER_TOGGLED, value));
         dirty.set(true);
         this.scheduleFlush(slot, uuid);
      }
   }

   public void evict(@NotNull UUID uuid) {
      ToggleSlot slot = (ToggleSlot)this.slots.remove(uuid);
      if (slot != null) {
         ScheduledFuture<?> f = (ScheduledFuture)slot.pendingFlush.getAndSet((Object)null);
         if (f != null) {
            f.cancel(false);
         }

         this.flushDirty(slot, uuid);
      }
   }

   private static boolean trySetWithPrecedence(AtomicReference<TogglePair> ref, Source newSource, Boolean newValue) {
      TogglePair next = new TogglePair(newSource, newValue);

      TogglePair cur;
      do {
         cur = (TogglePair)ref.get();
         if (cur.source().precedence >= newSource.precedence) {
            return false;
         }
      } while(!ref.compareAndSet(cur, next));

      return true;
   }

   private void scheduleFlush(ToggleSlot slot, UUID uuid) {
      if (slot.pendingFlush.get() == null) {
         ScheduledFuture<?> f = this.scheduler.schedule(() -> {
            slot.pendingFlush.set((Object)null);
            this.flushDirty(slot, uuid);
         }, this.flushDelayMs, TimeUnit.MILLISECONDS);
         if (!slot.pendingFlush.compareAndSet((Object)null, f)) {
            f.cancel(false);
         }

      }
   }

   private void flushDirty(ToggleSlot slot, UUID uuid) {
      this.flushOne(uuid, "alerts", slot.alertsDirty, slot.alerts);
      this.flushOne(uuid, "verbose", slot.verboseDirty, slot.verbose);
      this.flushOne(uuid, "brands", slot.brandsDirty, slot.brands);
   }

   private void flushOne(UUID uuid, String key, AtomicBoolean dirty, AtomicReference<TogglePair> ref) {
      if (dirty.compareAndSet(true, false)) {
         Boolean v = ((TogglePair)ref.get()).value();
         if (v != null) {
            this.persist(uuid, key, v);
         }

      }
   }

   private static AtomicReference<TogglePair> refFor(ToggleSlot s, String key) {
      switch (key) {
         case "alerts" -> {
            return s.alerts;
         }
         case "verbose" -> {
            return s.verbose;
         }
         case "brands" -> {
            return s.brands;
         }
         default -> {
            return null;
         }
      }
   }

   private static AtomicBoolean dirtyFor(ToggleSlot s, String key) {
      switch (key) {
         case "alerts" -> {
            return s.alertsDirty;
         }
         case "verbose" -> {
            return s.verboseDirty;
         }
         case "brands" -> {
            return s.brandsDirty;
         }
         default -> {
            return null;
         }
      }
   }

   private void persist(UUID uuid, String key, boolean value) {
      long now = System.currentTimeMillis();
      this.store.submit(Categories.SETTING, (e) -> e.scope(SettingScope.PLAYER).scopeKey(uuid.toString()).key(key).value(encodeBool(value)).updatedEpochMs(now));
   }

   private static byte[] encodeBool(boolean v) {
      return new byte[]{(byte)(v ? 1 : 0)};
   }

   private static @Nullable Boolean decodeBool(@NotNull Page<SettingRecord> page) {
      if (page.items().isEmpty()) {
         return null;
      } else {
         byte[] v = ((SettingRecord)page.items().get(0)).value();
         if (v != null && v.length != 0) {
            if (v.length == 1) {
               return v[0] != 0;
            } else {
               String s = (new String(v, StandardCharsets.UTF_8)).trim().toLowerCase(Locale.ROOT);
               return s.equals("1") || s.equals("true");
            }
         } else {
            return null;
         }
      }
   }

   void inspect(@NotNull UUID uuid, @NotNull BiConsumer<String, TogglePair> visitor) {
      ToggleSlot slot = (ToggleSlot)this.slots.get(uuid);
      if (slot != null) {
         visitor.accept("alerts", (TogglePair)slot.alerts.get());
         visitor.accept("verbose", (TogglePair)slot.verbose.get());
         visitor.accept("brands", (TogglePair)slot.brands.get());
      }
   }

   public void shutdown() {
      if (this.ownsScheduler) {
         this.scheduler.shutdownNow();
      }

   }

   public static enum Source {
      UNKNOWN(0),
      PERMISSION_DEFAULT(10),
      PERSISTED(20),
      USER_TOGGLED(30);

      public final int precedence;

      private Source(int precedence) {
         this.precedence = precedence;
      }

      // $FF: synthetic method
      private static Source[] $values() {
         return new Source[]{UNKNOWN, PERMISSION_DEFAULT, PERSISTED, USER_TOGGLED};
      }
   }

   public static record TogglePair(@NotNull Source source, @Nullable Boolean value) {
      static final TogglePair INITIAL;

      static {
         INITIAL = new TogglePair(PlayerToggleStoreImpl.Source.UNKNOWN, (Boolean)null);
      }
   }

   public static final class ToggleSlot {
      final AtomicReference<TogglePair> alerts;
      final AtomicReference<TogglePair> verbose;
      final AtomicReference<TogglePair> brands;
      final AtomicBoolean alertsDirty;
      final AtomicBoolean verboseDirty;
      final AtomicBoolean brandsDirty;
      final AtomicReference<ScheduledFuture<?>> pendingFlush;

      public ToggleSlot() {
         this.alerts = new AtomicReference(PlayerToggleStoreImpl.TogglePair.INITIAL);
         this.verbose = new AtomicReference(PlayerToggleStoreImpl.TogglePair.INITIAL);
         this.brands = new AtomicReference(PlayerToggleStoreImpl.TogglePair.INITIAL);
         this.alertsDirty = new AtomicBoolean();
         this.verboseDirty = new AtomicBoolean();
         this.brandsDirty = new AtomicBoolean();
         this.pendingFlush = new AtomicReference();
      }
   }
}
