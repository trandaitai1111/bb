package ac.grim.grimac.api.storage.model;

import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import java.util.List;
import java.util.UUID;

@ApiStatus.Experimental
public record SessionRecord(UUID sessionId, UUID playerUuid, String serverName, long startedEpochMs, long lastActivityEpochMs, @Nullable Long closedAtEpochMs, String grimVersion, String clientBrand, int clientVersion, String serverVersionString, List<SessionBlobRecord> sessionBlobs) {
   public SessionRecord(UUID sessionId, UUID playerUuid, String serverName, long startedEpochMs, long lastActivityEpochMs, @Nullable Long closedAtEpochMs, String grimVersion, String clientBrand, int clientVersion, String serverVersionString, List<SessionBlobRecord> sessionBlobs) {
      if (sessionId == null) {
         throw new IllegalArgumentException("sessionId");
      } else if (playerUuid == null) {
         throw new IllegalArgumentException("playerUuid");
      } else {
         sessionBlobs = sessionBlobs == null ? List.of() : List.copyOf(sessionBlobs);
         this.sessionId = sessionId;
         this.playerUuid = playerUuid;
         this.serverName = serverName;
         this.startedEpochMs = startedEpochMs;
         this.lastActivityEpochMs = lastActivityEpochMs;
         this.closedAtEpochMs = closedAtEpochMs;
         this.grimVersion = grimVersion;
         this.clientBrand = clientBrand;
         this.clientVersion = clientVersion;
         this.serverVersionString = serverVersionString;
         this.sessionBlobs = sessionBlobs;
      }
   }
}
