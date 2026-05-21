package ac.grim.grimac.shaded.kyori.adventure.text.format;

import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.Contract;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

@ApiStatus.NonExtendable
public interface MutableStyleSetter<T extends MutableStyleSetter<?>> extends StyleSetter<T> {
   @Contract("_ -> this")
   default @NotNull T decorate(final @NotNull TextDecoration... decorations) {
      int i = 0;

      for(int length = decorations.length; i < length; ++i) {
         this.decorate((TextDecoration)decorations[i]);
      }

      return (T)this;
   }

   @Contract("_ -> this")
   default @NotNull T decorations(final @NotNull Map<TextDecoration, TextDecoration.State> decorations) {
      Objects.requireNonNull(decorations, "decorations");

      for(Map.Entry<TextDecoration, TextDecoration.State> entry : decorations.entrySet()) {
         this.decoration((TextDecoration)entry.getKey(), (TextDecoration.State)entry.getValue());
      }

      return (T)this;
   }

   @Contract("_, _ -> this")
   default @NotNull T decorations(final @NotNull Set<TextDecoration> decorations, final boolean flag) {
      TextDecoration.State state = TextDecoration.State.byBoolean(flag);
      decorations.forEach((decoration) -> this.decoration(decoration, state));
      return (T)this;
   }
}
