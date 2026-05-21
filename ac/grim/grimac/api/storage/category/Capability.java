package ac.grim.grimac.api.storage.category;

import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;

@ApiStatus.Experimental
public enum Capability {
   INDEXED_KV,
   TIMESERIES_APPEND,
   BLOB,
   TTL,
   TRANSACTIONS,
   ATOMIC_COUNTER,
   HISTORY,
   SETTINGS,
   REPLAY,
   PLAYER_IDENTITY,
   EXTENSION_STORAGE;

   // $FF: synthetic method
   private static Capability[] $values() {
      return new Capability[]{INDEXED_KV, TIMESERIES_APPEND, BLOB, TTL, TRANSACTIONS, ATOMIC_COUNTER, HISTORY, SETTINGS, REPLAY, PLAYER_IDENTITY, EXTENSION_STORAGE};
   }
}
