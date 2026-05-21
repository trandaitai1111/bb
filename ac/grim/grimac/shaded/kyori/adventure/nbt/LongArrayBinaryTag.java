package ac.grim.grimac.shaded.kyori.adventure.nbt;

import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import java.util.PrimitiveIterator;
import java.util.Spliterator;
import java.util.function.LongConsumer;
import java.util.stream.LongStream;

@ApiStatus.NonExtendable
public interface LongArrayBinaryTag extends ArrayBinaryTag, Iterable<Long> {
   static @NotNull LongArrayBinaryTag longArrayBinaryTag(final @NotNull long... value) {
      return new LongArrayBinaryTagImpl(value);
   }

   /** @deprecated */
   @Deprecated
   @ApiStatus.ScheduledForRemoval(
      inVersion = "5.0.0"
   )
   static @NotNull LongArrayBinaryTag of(final @NotNull long... value) {
      return new LongArrayBinaryTagImpl(value);
   }

   default @NotNull BinaryTagType<LongArrayBinaryTag> type() {
      return BinaryTagTypes.LONG_ARRAY;
   }

   long @NotNull [] value();

   int size();

   long get(final int index);

   PrimitiveIterator.@NotNull OfLong iterator();

   Spliterator.@NotNull OfLong spliterator();

   @NotNull LongStream stream();

   void forEachLong(final @NotNull LongConsumer action);
}
