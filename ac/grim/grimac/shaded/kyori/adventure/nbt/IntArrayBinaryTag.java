package ac.grim.grimac.shaded.kyori.adventure.nbt;

import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import java.util.PrimitiveIterator;
import java.util.Spliterator;
import java.util.function.IntConsumer;
import java.util.stream.IntStream;

@ApiStatus.NonExtendable
public interface IntArrayBinaryTag extends ArrayBinaryTag, Iterable<Integer> {
   static @NotNull IntArrayBinaryTag intArrayBinaryTag(final @NotNull int... value) {
      return new IntArrayBinaryTagImpl(value);
   }

   /** @deprecated */
   @Deprecated
   @ApiStatus.ScheduledForRemoval(
      inVersion = "5.0.0"
   )
   static @NotNull IntArrayBinaryTag of(final @NotNull int... value) {
      return new IntArrayBinaryTagImpl(value);
   }

   default @NotNull BinaryTagType<IntArrayBinaryTag> type() {
      return BinaryTagTypes.INT_ARRAY;
   }

   int @NotNull [] value();

   int size();

   int get(final int index);

   PrimitiveIterator.@NotNull OfInt iterator();

   Spliterator.@NotNull OfInt spliterator();

   @NotNull IntStream stream();

   void forEachInt(final @NotNull IntConsumer action);
}
