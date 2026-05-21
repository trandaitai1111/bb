package ac.grim.grimac.api.storage.event;

import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import java.util.UUID;

@ApiStatus.Experimental
public final class PlayerIdentityEvent {
   private UUID uuid;
   private @Nullable String currentName;
   private long firstSeenEpochMs;
   private long lastSeenEpochMs;

   public @NotNull UUID uuid() {
      return this.uuid;
   }

   public @NotNull PlayerIdentityEvent uuid(@NotNull UUID v) {
      this.uuid = v;
      return this;
   }

   public @Nullable String currentName() {
      return this.currentName;
   }

   public @NotNull PlayerIdentityEvent currentName(@Nullable String v) {
      this.currentName = v;
      return this;
   }

   public long firstSeenEpochMs() {
      return this.firstSeenEpochMs;
   }

   public @NotNull PlayerIdentityEvent firstSeenEpochMs(long v) {
      this.firstSeenEpochMs = v;
      return this;
   }

   public long lastSeenEpochMs() {
      return this.lastSeenEpochMs;
   }

   public @NotNull PlayerIdentityEvent lastSeenEpochMs(long v) {
      this.lastSeenEpochMs = v;
      return this;
   }

   public void reset() {
      this.uuid = null;
      this.currentName = null;
      this.firstSeenEpochMs = 0L;
      this.lastSeenEpochMs = 0L;
   }
}
