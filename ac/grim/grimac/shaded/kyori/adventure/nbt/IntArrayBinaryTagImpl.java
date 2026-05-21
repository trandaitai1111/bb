package ac.grim.grimac.shaded.kyori.adventure.nbt;

import ac.grim.grimac.shaded.jetbrains.annotations.Debug;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.kyori.examination.ExaminableProperty;
import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.PrimitiveIterator;
import java.util.Spliterator;
import java.util.function.IntConsumer;
import java.util.stream.IntStream;
import java.util.stream.Stream;

@Debug.Renderer(
   text = "\"int[\" + this.value.length + \"]\"",
   childrenArray = "this.value",
   hasChildren = "this.value.length > 0"
)
final class IntArrayBinaryTagImpl extends ArrayBinaryTagImpl implements IntArrayBinaryTag {
   final int[] value;

   IntArrayBinaryTagImpl(final int... value) {
      this.value = Arrays.copyOf(value, value.length);
   }

   public int @NotNull [] value() {
      return Arrays.copyOf(this.value, this.value.length);
   }

   public int size() {
      return this.value.length;
   }

   public int get(final int index) {
      checkIndex(index, this.value.length);
      return this.value[index];
   }

   public PrimitiveIterator.@NotNull OfInt iterator() {
      return new PrimitiveIterator.OfInt() {
         private int index;

         public boolean hasNext() {
            return this.index < IntArrayBinaryTagImpl.this.value.length - 1;
         }

         public int nextInt() {
            if (!this.hasNext()) {
               throw new NoSuchElementException();
            } else {
               return IntArrayBinaryTagImpl.this.value[this.index++];
            }
         }
      };
   }

   public Spliterator.@NotNull OfInt spliterator() {
      return Arrays.spliterator(this.value);
   }

   public @NotNull IntStream stream() {
      return Arrays.stream(this.value);
   }

   public void forEachInt(final @NotNull IntConsumer action) {
      int i = 0;

      for(int length = this.value.length; i < length; ++i) {
         action.accept(this.value[i]);
      }

   }

   static int[] value(final IntArrayBinaryTag tag) {
      return tag instanceof IntArrayBinaryTagImpl ? ((IntArrayBinaryTagImpl)tag).value : tag.value();
   }

   public boolean equals(final @Nullable Object other) {
      if (this == other) {
         return true;
      } else if (other != null && this.getClass() == other.getClass()) {
         IntArrayBinaryTagImpl that = (IntArrayBinaryTagImpl)other;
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
