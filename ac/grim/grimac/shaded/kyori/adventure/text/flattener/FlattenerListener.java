package ac.grim.grimac.shaded.kyori.adventure.text.flattener;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.kyori.adventure.text.format.Style;

@FunctionalInterface
public interface FlattenerListener {
   default void pushStyle(final @NotNull Style style) {
   }

   void component(final @NotNull String text);

   default boolean shouldContinue() {
      return true;
   }

   default void popStyle(final @NotNull Style style) {
   }
}
