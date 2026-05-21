package ac.grim.grimac.shaded.kyori.adventure.text.minimessage;

import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.kyori.adventure.pointer.Pointered;
import ac.grim.grimac.shaded.kyori.adventure.text.Component;
import ac.grim.grimac.shaded.kyori.adventure.text.minimessage.tag.resolver.ArgumentQueue;
import ac.grim.grimac.shaded.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

@ApiStatus.NonExtendable
public interface Context {
   @Nullable Pointered target();

   @NotNull Pointered targetOrThrow();

   <T extends Pointered> @NotNull T targetAsType(final @NotNull Class<T> targetClass);

   @NotNull Component deserialize(final @NotNull String message);

   @NotNull Component deserialize(final @NotNull String message, final @NotNull TagResolver resolver);

   @NotNull Component deserialize(final @NotNull String message, final @NotNull TagResolver... resolvers);

   @NotNull ParsingException newException(final @NotNull String message, final @NotNull ArgumentQueue tags);

   @NotNull ParsingException newException(final @NotNull String message);

   @NotNull ParsingException newException(final @NotNull String message, final @Nullable Throwable cause, final @NotNull ArgumentQueue args);

   boolean emitVirtuals();
}
