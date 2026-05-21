package ac.grim.grimac.api.storage.event;

import ac.grim.grimac.api.storage.model.SettingScope;
import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;

@ApiStatus.Experimental
public final class SettingEvent {
   private SettingScope scope;
   private String scopeKey;
   private String key;
   private byte[] value;
   private long updatedEpochMs;

   public @NotNull SettingScope scope() {
      return this.scope;
   }

   public @NotNull SettingEvent scope(@NotNull SettingScope v) {
      this.scope = v;
      return this;
   }

   public @NotNull String scopeKey() {
      return this.scopeKey;
   }

   public @NotNull SettingEvent scopeKey(@NotNull String v) {
      this.scopeKey = v;
      return this;
   }

   public @NotNull String key() {
      return this.key;
   }

   public @NotNull SettingEvent key(@NotNull String v) {
      this.key = v;
      return this;
   }

   public byte @NotNull [] value() {
      return this.value;
   }

   public @NotNull SettingEvent value(byte @NotNull [] v) {
      this.value = v;
      return this;
   }

   public long updatedEpochMs() {
      return this.updatedEpochMs;
   }

   public @NotNull SettingEvent updatedEpochMs(long v) {
      this.updatedEpochMs = v;
      return this;
   }

   public void reset() {
      this.scope = null;
      this.scopeKey = null;
      this.key = null;
      this.value = null;
      this.updatedEpochMs = 0L;
   }
}
