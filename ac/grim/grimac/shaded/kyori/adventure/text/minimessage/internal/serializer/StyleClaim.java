package ac.grim.grimac.shaded.kyori.adventure.text.minimessage.internal.serializer;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.kyori.adventure.text.format.Style;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Predicate;

public interface StyleClaim<V> {
   static <T> @NotNull StyleClaim<T> claim(final @NotNull String claimKey, final @NotNull Function<Style, @Nullable T> lens, final @NotNull BiConsumer<T, TokenEmitter> emitable) {
      return claim(claimKey, lens, ($) -> true, emitable);
   }

   static <T> @NotNull StyleClaim<T> claim(final @NotNull String claimKey, final @NotNull Function<Style, @Nullable T> lens, final @NotNull Predicate<T> filter, final @NotNull BiConsumer<T, TokenEmitter> emitable) {
      return new StyleClaimImpl<T>((String)Objects.requireNonNull(claimKey, "claimKey"), (Function)Objects.requireNonNull(lens, "lens"), (Predicate)Objects.requireNonNull(filter, "filter"), (BiConsumer)Objects.requireNonNull(emitable, "emitable"));
   }

   @NotNull String claimKey();

   @Nullable Emitable apply(final @NotNull Style style);
}
