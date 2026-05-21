package ac.grim.grimac.shaded.io.github.retrooper.packetevents.adventure.serializer;

import ac.grim.grimac.shaded.jetbrains.annotations.Contract;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.kyori.adventure.text.Component;

public interface ComponentEncoder<I extends Component, R> {
   @NotNull R serialize(final @NotNull I component);

   @Contract(
      value = "!null -> !null; null -> null",
      pure = true
   )
   default @Nullable R serializeOrNull(final @Nullable I component) {
      return (R)this.serializeOr(component, (Object)null);
   }

   @Contract(
      value = "!null, _ -> !null; null, _ -> param2",
      pure = true
   )
   default @Nullable R serializeOr(final @Nullable I component, final @Nullable R fallback) {
      return (R)(component == null ? fallback : this.serialize(component));
   }
}
