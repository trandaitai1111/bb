package ac.grim.grimac.shaded.kyori.adventure.text.event;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import java.util.function.UnaryOperator;

public interface HoverEventSource<V> {
   static <V> @Nullable HoverEvent<V> unbox(final @Nullable HoverEventSource<V> source) {
      return source != null ? source.asHoverEvent() : null;
   }

   default @NotNull HoverEvent<V> asHoverEvent() {
      return this.asHoverEvent(UnaryOperator.identity());
   }

   @NotNull HoverEvent<V> asHoverEvent(final @NotNull UnaryOperator<V> op);
}
