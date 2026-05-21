package ac.grim.grimac.shaded.kyori.adventure.nbt;

import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;

@ApiStatus.NonExtendable
public interface ByteArrayBinaryTag extends ArrayBinaryTag, Iterable<Byte> {
   static @NotNull ByteArrayBinaryTag byteArrayBinaryTag(final @NotNull byte... value) {
      return new ByteArrayBinaryTagImpl(value);
   }

   /** @deprecated */
   @Deprecated
   @ApiStatus.ScheduledForRemoval(
      inVersion = "5.0.0"
   )
   static @NotNull ByteArrayBinaryTag of(final @NotNull byte... value) {
      return new ByteArrayBinaryTagImpl(value);
   }

   default @NotNull BinaryTagType<ByteArrayBinaryTag> type() {
      return BinaryTagTypes.BYTE_ARRAY;
   }

   byte @NotNull [] value();

   int size();

   byte get(final int index);
}
