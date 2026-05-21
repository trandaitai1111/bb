package ac.grim.grimac.api.storage.model;

import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import java.util.UUID;

@ApiStatus.Experimental
public record ViolationRecord(UUID id, UUID sessionId, UUID playerUuid, int checkId, double vl, long occurredEpochMs, @Nullable String verbose, VerboseFormat verboseFormat) {
   public ViolationRecord {
      if (id == null) {
         throw new IllegalArgumentException("id");
      } else if (sessionId == null) {
         throw new IllegalArgumentException("sessionId");
      } else if (playerUuid == null) {
         throw new IllegalArgumentException("playerUuid");
      } else if (verboseFormat == null) {
         throw new IllegalArgumentException("verboseFormat");
      }
   }
}
