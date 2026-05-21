package ac.grim.grimac.shaded.io.github.retrooper.packetevents.adventure.serializer;

import ac.grim.grimac.shaded.jetbrains.annotations.Contract;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.kyori.adventure.text.Component;

public interface ComponentDecoder<S, O extends Component> {
   @NotNull O deserialize(final @NotNull S input);

   @Contract(
      value = "!null -> !null; null -> null",
      pure = true
   )
   default @Nullable O deserializeOrNull(final @Nullable S input) {
      return (O)this.deserializeOr(input, (Component)null);
   }

   @Contract(
      value = "!null, _ -> !null; null, _ -> param2",
      pure = true
   )
   default @Nullable O deserializeOr(final @Nullable S input, final @Nullable O fallback) {
      return (O)(input == null ? fallback : this.deserialize(input));
   }
}
