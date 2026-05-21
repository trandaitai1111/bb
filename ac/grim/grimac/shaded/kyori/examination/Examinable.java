package ac.grim.grimac.shaded.kyori.examination;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import java.util.stream.Stream;

public interface Examinable {
   default @NotNull String examinableName() {
      return this.getClass().getSimpleName();
   }

   default @NotNull Stream<? extends ExaminableProperty> examinableProperties() {
      return Stream.empty();
   }

   default <R> @NotNull R examine(final @NotNull Examiner<R> examiner) {
      return (R)examiner.examine(this);
   }
}
