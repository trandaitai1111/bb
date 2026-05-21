package ac.grim.grimac.api.storage.event;

import ac.grim.grimac.api.storage.model.VerboseFormat;
import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import java.util.UUID;

@ApiStatus.Experimental
public final class ViolationEvent {
   private @Nullable UUID id;
   private UUID sessionId;
   private UUID playerUuid;
   private int checkId;
   private double vl;
   private long occurredEpochMs;
   private @Nullable String verbose;
   private VerboseFormat verboseFormat;

   public ViolationEvent() {
      this.verboseFormat = VerboseFormat.TEXT;
   }

   public @Nullable UUID id() {
      return this.id;
   }

   public @NotNull ViolationEvent id(@Nullable UUID v) {
      this.id = v;
      return this;
   }

   public @NotNull UUID sessionId() {
      return this.sessionId;
   }

   public @NotNull ViolationEvent sessionId(@NotNull UUID v) {
      this.sessionId = v;
      return this;
   }

   public @NotNull UUID playerUuid() {
      return this.playerUuid;
   }

   public @NotNull ViolationEvent playerUuid(@NotNull UUID v) {
      this.playerUuid = v;
      return this;
   }

   public int checkId() {
      return this.checkId;
   }

   public @NotNull ViolationEvent checkId(int v) {
      this.checkId = v;
      return this;
   }

   public double vl() {
      return this.vl;
   }

   public @NotNull ViolationEvent vl(double v) {
      this.vl = v;
      return this;
   }

   public long occurredEpochMs() {
      return this.occurredEpochMs;
   }

   public @NotNull ViolationEvent occurredEpochMs(long v) {
      this.occurredEpochMs = v;
      return this;
   }

   public @Nullable String verbose() {
      return this.verbose;
   }

   public @NotNull ViolationEvent verbose(@Nullable String v) {
      this.verbose = v;
      return this;
   }

   public @NotNull VerboseFormat verboseFormat() {
      return this.verboseFormat;
   }

   public @NotNull ViolationEvent verboseFormat(@NotNull VerboseFormat v) {
      this.verboseFormat = v;
      return this;
   }

   public void reset() {
      this.id = null;
      this.sessionId = null;
      this.playerUuid = null;
      this.checkId = 0;
      this.vl = (double)0.0F;
      this.occurredEpochMs = 0L;
      this.verbose = null;
      this.verboseFormat = VerboseFormat.TEXT;
   }
}
