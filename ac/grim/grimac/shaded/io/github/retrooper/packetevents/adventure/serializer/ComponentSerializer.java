package ac.grim.grimac.shaded.io.github.retrooper.packetevents.adventure.serializer;

import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.Contract;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.kyori.adventure.text.Component;

public interface ComponentSerializer<I extends Component, O extends Component, R> extends ComponentEncoder<I, R>, ComponentDecoder<R, O> {
   @NotNull O deserialize(final @NotNull R input);

   /** @deprecated */
   @Deprecated
   @ApiStatus.ScheduledForRemoval(
      inVersion = "5.0.0"
   )
   @Contract(
      value = "!null -> !null; null -> null",
      pure = true
   )
   default @Nullable O deseializeOrNull(final @Nullable R input) {
      return (O)ComponentDecoder.super.deserializeOrNull(input);
   }

   @Contract(
      value = "!null -> !null; null -> null",
      pure = true
   )
   default @Nullable O deserializeOrNull(final @Nullable R input) {
      return (O)ComponentDecoder.super.deserializeOr(input, (Component)null);
   }

   @Contract(
      value = "!null, _ -> !null; null, _ -> param2",
      pure = true
   )
   default @Nullable O deserializeOr(final @Nullable R input, final @Nullable O fallback) {
      return (O)ComponentDecoder.super.deserializeOr(input, fallback);
   }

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
