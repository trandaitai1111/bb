package ac.grim.grimac.shaded.fastutil.longs;

import java.util.Objects;
import java.util.Spliterator;
import java.util.function.Consumer;

public interface LongSpliterator extends Spliterator.OfLong {
   /** @deprecated */
   @Deprecated
   default boolean tryAdvance(Consumer<? super Long> action) {
      java.util.function.LongConsumer var10001;
      if (action instanceof java.util.function.LongConsumer) {
         var10001 = (java.util.function.LongConsumer)action;
      } else {
         Objects.requireNonNull(action);
         var10001 = action::accept;
      }

      return this.tryAdvance(var10001);
   }

   default boolean tryAdvance(LongConsumer action) {
      return this.tryAdvance(action);
   }

   /** @deprecated */
   @Deprecated
   default void forEachRemaining(Consumer<? super Long> action) {
      java.util.function.LongConsumer var10001;
      if (action instanceof java.util.function.LongConsumer) {
         var10001 = (java.util.function.LongConsumer)action;
      } else {
         Objects.requireNonNull(action);
         var10001 = action::accept;
      }

      this.forEachRemaining(var10001);
   }

   default void forEachRemaining(LongConsumer action) {
      this.forEachRemaining(action);
   }

   default long skip(long n) {
      if (n < 0L) {
         throw new IllegalArgumentException("Argument must be nonnegative: " + n);
      } else {
         long i = n;

         while(i-- != 0L && this.tryAdvance((LongConsumer)((unused) -> {
         }))) {
         }

         return n - i - 1L;
      }
   }

   LongSpliterator trySplit();

   default LongComparator getComparator() {
      throw new IllegalStateException();
   }
}
