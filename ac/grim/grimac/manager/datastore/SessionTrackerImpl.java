package ac.grim.grimac.manager.datastore;

import ac.grim.grimac.api.storage.DataStore;
import ac.grim.grimac.api.storage.category.Categories;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class SessionTrackerImpl implements SessionTracker {
   private final DataStore store;
   private final String serverName;
   private final long heartbeatIntervalMs;
   private final Map<UUID, State> states = new ConcurrentHashMap();

   public SessionTrackerImpl(@NotNull DataStore store, @NotNull String serverName, long heartbeatIntervalMs) {
      this.store = store;
      this.serverName = serverName;
      this.heartbeatIntervalMs = heartbeatIntervalMs;
   }

   public @NotNull UUID observeActivity(@NotNull UUID playerUuid, long now, SessionTracker.@NotNull ClientMeta meta) {
      UUID candidateSessionId = null;

      while(true) {
         State current = (State)this.states.get(playerUuid);
         if (current == null) {
            if (candidateSessionId == null) {
               candidateSessionId = UUID.randomUUID();
            }

            State fresh = new State(candidateSessionId, now, now, now, meta);
            if (this.states.putIfAbsent(playerUuid, fresh) == null) {
               this.emit(fresh, playerUuid, now, (Long)null);
               return fresh.sessionId;
            }
         } else {
            State next = new State(current.sessionId, current.startedEpochMs, now, now, meta);
            if (this.states.replace(playerUuid, current, next)) {
               this.emit(next, playerUuid, now, (Long)null);
               return next.sessionId;
            }
         }
      }
   }

   public void pollHeartbeat(@NotNull UUID playerUuid, long now) {
      if (this.heartbeatIntervalMs > 0L) {
         State current = (State)this.states.get(playerUuid);
         if (current != null) {
            if (now - current.lastEmittedEpochMs >= this.heartbeatIntervalMs) {
               State next = new State(current.sessionId, current.startedEpochMs, now, now, current.cachedMeta);
               if (this.states.replace(playerUuid, current, next)) {
                  this.emit(next, playerUuid, now, (Long)null);
               }

            }
         }
      }
   }

   public void close(@NotNull UUID playerUuid, long now, SessionTracker.@NotNull ClientMeta meta) {
      State prev = (State)this.states.remove(playerUuid);
      if (prev != null) {
         this.emit(new State(prev.sessionId, prev.startedEpochMs, now, now, meta), playerUuid, now, now);
      }
   }

   public @Nullable UUID currentSessionId(@NotNull UUID playerUuid) {
      State s = (State)this.states.get(playerUuid);
      return s == null ? null : s.sessionId;
   }

   private void emit(State s, UUID playerUuid, long now, @Nullable Long closedAt) {
      UUID sessionId = s.sessionId;
      long started = s.startedEpochMs;
      SessionTracker.ClientMeta meta = s.cachedMeta;
      this.store.submit(Categories.SESSION, (e) -> e.sessionId(sessionId).playerUuid(playerUuid).serverName(this.serverName).startedEpochMs(started).lastActivityEpochMs(now).closedAtEpochMs(closedAt).grimVersion(meta.grimVersion()).clientBrand(meta.clientBrand()).clientVersion(meta.clientVersion()).serverVersionString(meta.serverVersion()));
   }

   private static record State(UUID sessionId, long startedEpochMs, long lastActivityEpochMs, long lastEmittedEpochMs, SessionTracker.ClientMeta cachedMeta) {
   }
}
