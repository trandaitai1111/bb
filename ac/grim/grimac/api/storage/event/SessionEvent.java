package ac.grim.grimac.api.storage.event;

import ac.grim.grimac.api.storage.model.SessionBlobRecord;
import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@ApiStatus.Experimental
public final class SessionEvent {
   private UUID sessionId;
   private UUID playerUuid;
   private @Nullable String serverName;
   private long startedEpochMs;
   private long lastActivityEpochMs;
   private @Nullable Long closedAtEpochMs;
   private @Nullable String grimVersion;
   private @Nullable String clientBrand;
   private int clientVersion = -1;
   private @Nullable String serverVersionString;
   private final List<SessionBlobRecord> sessionBlobs = new ArrayList();

   public @NotNull UUID sessionId() {
      return this.sessionId;
   }

   public @NotNull SessionEvent sessionId(@NotNull UUID v) {
      this.sessionId = v;
      return this;
   }

   public @NotNull UUID playerUuid() {
      return this.playerUuid;
   }

   public @NotNull SessionEvent playerUuid(@NotNull UUID v) {
      this.playerUuid = v;
      return this;
   }

   public @Nullable String serverName() {
      return this.serverName;
   }

   public @NotNull SessionEvent serverName(@Nullable String v) {
      this.serverName = v;
      return this;
   }

   public long startedEpochMs() {
      return this.startedEpochMs;
   }

   public @NotNull SessionEvent startedEpochMs(long v) {
      this.startedEpochMs = v;
      return this;
   }

   public long lastActivityEpochMs() {
      return this.lastActivityEpochMs;
   }

   public @NotNull SessionEvent lastActivityEpochMs(long v) {
      this.lastActivityEpochMs = v;
      return this;
   }

   public @Nullable Long closedAtEpochMs() {
      return this.closedAtEpochMs;
   }

   public @NotNull SessionEvent closedAtEpochMs(@Nullable Long v) {
      this.closedAtEpochMs = v;
      return this;
   }

   public @Nullable String grimVersion() {
      return this.grimVersion;
   }

   public @NotNull SessionEvent grimVersion(@Nullable String v) {
      this.grimVersion = v;
      return this;
   }

   public @Nullable String clientBrand() {
      return this.clientBrand;
   }

   public @NotNull SessionEvent clientBrand(@Nullable String v) {
      this.clientBrand = v;
      return this;
   }

   public int clientVersion() {
      return this.clientVersion;
   }

   public @NotNull SessionEvent clientVersion(int v) {
      this.clientVersion = v;
      return this;
   }

   public @Nullable String serverVersionString() {
      return this.serverVersionString;
   }

   public @NotNull SessionEvent serverVersionString(@Nullable String v) {
      this.serverVersionString = v;
      return this;
   }

   public @NotNull List<SessionBlobRecord> sessionBlobs() {
      return this.sessionBlobs;
   }

   public @NotNull SessionEvent addSessionBlob(@NotNull SessionBlobRecord blob) {
      this.sessionBlobs.add(blob);
      return this;
   }

   public @NotNull SessionEvent replaceSessionBlobs(@Nullable List<SessionBlobRecord> blobs) {
      this.sessionBlobs.clear();
      if (blobs != null) {
         this.sessionBlobs.addAll(blobs);
      }

      return this;
   }

   public void reset() {
      this.sessionId = null;
      this.playerUuid = null;
      this.serverName = null;
      this.startedEpochMs = 0L;
      this.lastActivityEpochMs = 0L;
      this.closedAtEpochMs = null;
      this.grimVersion = null;
      this.clientBrand = null;
      this.clientVersion = -1;
      this.serverVersionString = null;
      this.sessionBlobs.clear();
   }
}
