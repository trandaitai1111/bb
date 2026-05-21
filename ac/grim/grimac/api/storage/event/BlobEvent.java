package ac.grim.grimac.api.storage.event;

import ac.grim.grimac.api.storage.model.BlobRef;
import ac.grim.grimac.api.storage.model.SessionBlobRecord;
import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import java.util.UUID;

@ApiStatus.Experimental
public final class BlobEvent {
   private BlobRef blobRef;
   private UUID sessionId;
   private UUID playerUuid;
   private @Nullable String kind;
   private @Nullable String codec;
   private long startOffsetMs;
   private long durationMs;
   private @Nullable String label;
   private @Nullable String metadata;
   private boolean truncated;

   public @NotNull BlobRef blobRef() {
      return this.blobRef;
   }

   public @NotNull BlobEvent blobRef(@NotNull BlobRef v) {
      this.blobRef = v;
      return this;
   }

   public @NotNull UUID sessionId() {
      return this.sessionId;
   }

   public @NotNull BlobEvent sessionId(@NotNull UUID v) {
      this.sessionId = v;
      return this;
   }

   public @NotNull UUID playerUuid() {
      return this.playerUuid;
   }

   public @NotNull BlobEvent playerUuid(@NotNull UUID v) {
      this.playerUuid = v;
      return this;
   }

   public @Nullable String kind() {
      return this.kind;
   }

   public @NotNull BlobEvent kind(@Nullable String v) {
      this.kind = v;
      return this;
   }

   public @Nullable String codec() {
      return this.codec;
   }

   public @NotNull BlobEvent codec(@Nullable String v) {
      this.codec = v;
      return this;
   }

   public long startOffsetMs() {
      return this.startOffsetMs;
   }

   public @NotNull BlobEvent startOffsetMs(long v) {
      this.startOffsetMs = v;
      return this;
   }

   public long durationMs() {
      return this.durationMs;
   }

   public @NotNull BlobEvent durationMs(long v) {
      this.durationMs = v;
      return this;
   }

   public @Nullable String label() {
      return this.label;
   }

   public @NotNull BlobEvent label(@Nullable String v) {
      this.label = v;
      return this;
   }

   public @Nullable String metadata() {
      return this.metadata;
   }

   public @NotNull BlobEvent metadata(@Nullable String v) {
      this.metadata = v;
      return this;
   }

   public boolean truncated() {
      return this.truncated;
   }

   public @NotNull BlobEvent truncated(boolean v) {
      this.truncated = v;
      return this;
   }

   public @NotNull SessionBlobRecord toRecord() {
      return new SessionBlobRecord(this.sessionId, this.playerUuid, this.blobRef, this.kind, this.codec, this.startOffsetMs, this.durationMs, this.label, this.metadata, this.truncated);
   }

   public void reset() {
      this.blobRef = null;
      this.sessionId = null;
      this.playerUuid = null;
      this.kind = null;
      this.codec = null;
      this.startOffsetMs = 0L;
      this.durationMs = 0L;
      this.label = null;
      this.metadata = null;
      this.truncated = false;
   }
}
