package ac.grim.grimac.api.storage.category;

import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;

@ApiStatus.Experimental
public enum AccessPattern {
   INDEXED_KV,
   TIMESERIES,
   BLOB_REF,
   KV;

   // $FF: synthetic method
   private static AccessPattern[] $values() {
      return new AccessPattern[]{INDEXED_KV, TIMESERIES, BLOB_REF, KV};
   }
}
