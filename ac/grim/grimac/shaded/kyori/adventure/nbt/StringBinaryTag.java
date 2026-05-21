package ac.grim.grimac.shaded.kyori.adventure.nbt;

import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;

@ApiStatus.NonExtendable
public interface StringBinaryTag extends BinaryTag {
   static @NotNull StringBinaryTag stringBinaryTag(final @NotNull String value) {
      return new StringBinaryTagImpl(value);
   }

   /** @deprecated */
   @Deprecated
   @ApiStatus.ScheduledForRemoval(
      inVersion = "5.0.0"
   )
   static @NotNull StringBinaryTag of(final @NotNull String value) {
      return new StringBinaryTagImpl(value);
   }

   default @NotNull BinaryTagType<StringBinaryTag> type() {
      return BinaryTagTypes.STRING;
   }

   @NotNull String value();
}
