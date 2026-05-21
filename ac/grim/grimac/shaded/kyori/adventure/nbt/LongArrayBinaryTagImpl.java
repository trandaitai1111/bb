package ac.grim.grimac.shaded.kyori.adventure.nbt;

import ac.grim.grimac.shaded.jetbrains.annotations.Debug;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.kyori.examination.ExaminableProperty;
import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.PrimitiveIterator;
import java.util.Spliterator;
import java.util.function.LongConsumer;
import java.util.stream.LongStream;
import java.util.stream.Stream;

@Debug.Renderer(
   text = "\"long[\" + this.value.length + \"]\"",
   childrenArray = "this.value",
   hasChildren = "this.value.length > 0"
)
final class LongArrayBinaryTagImpl extends ArrayBinaryTagImpl implements LongArrayBinaryTag {
   final long[] value;

   LongArrayBinaryTagImpl(final long[] value) {
      this.value = Arrays.copyOf(value, value.length);
   }

   public long @NotNull [] value() {
      return Arrays.copyOf(this.value, this.value.length);
   }

   public int size() {
      return this.value.length;
   }

   public long get(final int index) {
      checkIndex(index, this.value.length);
      return this.value[index];
   }

   public PrimitiveIterator.@NotNull OfLong iterator() {
      return new PrimitiveIterator.OfLong() {
         private int index;

         public boolean hasNext() {
            return this.index < LongArrayBinaryTagImpl.this.value.length - 1;
         }

         public long nextLong() {
            if (!this.hasNext()) {
               throw new NoSuchElementException();
            } else {
               return LongArrayBinaryTagImpl.this.value[this.index++];
            }
         }
      };
   }

   public Spliterator.@NotNull OfLong spliterator() {
      return Arrays.spliterator(this.value);
   }

   public @NotNull LongStream stream() {
      return Arrays.stream(this.value);
   }

   public void forEachLong(final @NotNull LongConsumer action) {
      int i = 0;

      for(int length = this.value.length; i < length; ++i) {
         action.accept(this.value[i]);
      }

   }

   static long[] value(final LongArrayBinaryTag tag) {
      return tag instanceof LongArrayBinaryTagImpl ? ((LongArrayBinaryTagImpl)tag).value : tag.value();
   }

   public boolean equals(final @Nullable Object other) {
      if (this == other) {
         return true;
      } else if (other != null && this.getClass() == other.getClass()) {
         LongArrayBinaryTagImpl that = (LongArrayBinaryTagImpl)other;
         return Arrays.equals(this.value, that.value);
      } else {
         return false;
      }
   }

   public int hashCode() {
      return Arrays.hashCode(this.value);
   }

   public @NotNull Stream<? extends ExaminableProperty> examinableProperties() {
      return Stream.of(ExaminableProperty.of("value", this.value));
   }
}
