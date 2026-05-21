package ac.grim.grimac.shaded.kyori.adventure.text.format;

import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.kyori.adventure.key.Key;
import ac.grim.grimac.shaded.kyori.adventure.text.event.ClickEvent;
import ac.grim.grimac.shaded.kyori.adventure.text.event.HoverEventSource;
import ac.grim.grimac.shaded.kyori.adventure.util.ARGBLike;
import java.util.EnumMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@ApiStatus.NonExtendable
public interface StyleSetter<T extends StyleSetter<?>> {
   @NotNull T font(final @Nullable Key font);

   @NotNull T color(final @Nullable TextColor color);

   @NotNull T colorIfAbsent(final @Nullable TextColor color);

   @NotNull T shadowColor(final @Nullable ARGBLike argb);

   @NotNull T shadowColorIfAbsent(final @Nullable ARGBLike argb);

   default @NotNull T decorate(final @NotNull TextDecoration decoration) {
      return (T)this.decoration(decoration, TextDecoration.State.TRUE);
   }

   default @NotNull T decorate(final @NotNull TextDecoration... decorations) {
      Map<TextDecoration, TextDecoration.State> map = new EnumMap(TextDecoration.class);
      int i = 0;

      for(int length = decorations.length; i < length; ++i) {
         map.put(decorations[i], TextDecoration.State.TRUE);
      }

      return (T)this.decorations(map);
   }

   default @NotNull T decoration(final @NotNull TextDecoration decoration, final boolean flag) {
      return (T)this.decoration(decoration, TextDecoration.State.byBoolean(flag));
   }

   @NotNull T decoration(final @NotNull TextDecoration decoration, final TextDecoration.@NotNull State state);

   @NotNull T decorationIfAbsent(final @NotNull TextDecoration decoration, final TextDecoration.@NotNull State state);

   @NotNull T decorations(final @NotNull Map<TextDecoration, TextDecoration.State> decorations);

   default @NotNull T decorations(final @NotNull Set<TextDecoration> decorations, final boolean flag) {
      return (T)this.decorations((Map)decorations.stream().collect(Collectors.toMap(Function.identity(), (decoration) -> TextDecoration.State.byBoolean(flag))));
   }

   @NotNull T clickEvent(final @Nullable ClickEvent event);

   @NotNull T hoverEvent(final @Nullable HoverEventSource<?> source);

   @NotNull T insertion(final @Nullable String insertion);
}
