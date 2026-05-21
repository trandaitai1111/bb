package ac.grim.grimac.shaded.kyori.examination;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import java.util.stream.Stream;

public interface Examiner<R> {
   default @NotNull R examine(final @NotNull Examinable examinable) {
      return (R)this.examine(examinable.examinableName(), examinable.examinableProperties());
   }

   @NotNull R examine(final @NotNull String name, final @NotNull Stream<? extends ExaminableProperty> properties);

   @NotNull R examine(final @Nullable Object value);

   @NotNull R examine(final boolean value);

   @NotNull R examine(final boolean @Nullable [] values);

   @NotNull R examine(final byte value);

   @NotNull R examine(final byte @Nullable [] values);

   @NotNull R examine(final char value);

   @NotNull R examine(final char @Nullable [] values);

   @NotNull R examine(final double value);

   @NotNull R examine(final double @Nullable [] values);

   @NotNull R examine(final float value);

   @NotNull R examine(final float @Nullable [] values);

   @NotNull R examine(final int value);

   @NotNull R examine(final int @Nullable [] values);

   @NotNull R examine(final long value);

   @NotNull R examine(final long @Nullable [] values);

   @NotNull R examine(final short value);

   @NotNull R examine(final short @Nullable [] values);

   @NotNull R examine(final @Nullable String value);
}
