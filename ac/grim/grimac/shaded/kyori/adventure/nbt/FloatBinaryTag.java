package ac.grim.grimac.shaded.kyori.adventure.nbt;

import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;

@ApiStatus.NonExtendable
public interface FloatBinaryTag extends NumberBinaryTag {
   static @NotNull FloatBinaryTag floatBinaryTag(final float value) {
      return new FloatBinaryTagImpl(value);
   }

   /** @deprecated */
   @Deprecated
   @ApiStatus.ScheduledForRemoval(
      inVersion = "5.0.0"
   )
   static @NotNull FloatBinaryTag of(final float value) {
      return new FloatBinaryTagImpl(value);
   }

   default @NotNull BinaryTagType<FloatBinaryTag> type() {
      return BinaryTagTypes.FLOAT;
   }

   float value();
}
