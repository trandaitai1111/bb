package ac.grim.grimac.shaded.kyori.adventure.nbt;

import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;

@ApiStatus.NonExtendable
public interface DoubleBinaryTag extends NumberBinaryTag {
   static @NotNull DoubleBinaryTag doubleBinaryTag(final double value) {
      return new DoubleBinaryTagImpl(value);
   }

   /** @deprecated */
   @Deprecated
   @ApiStatus.ScheduledForRemoval(
      inVersion = "5.0.0"
   )
   static @NotNull DoubleBinaryTag of(final double value) {
      return new DoubleBinaryTagImpl(value);
   }

   default @NotNull BinaryTagType<DoubleBinaryTag> type() {
      return BinaryTagTypes.DOUBLE;
   }

   double value();
}
