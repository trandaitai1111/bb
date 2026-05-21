package ac.grim.grimac.shaded.kyori.adventure.text;

import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.kyori.examination.Examinable;
import java.util.Objects;

@ApiStatus.NonExtendable
public interface TranslationArgument extends TranslationArgumentLike, Examinable {
   static @NotNull TranslationArgument bool(final boolean value) {
      return new TranslationArgumentImpl(value);
   }

   static @NotNull TranslationArgument numeric(final @NotNull Number value) {
      return new TranslationArgumentImpl(Objects.requireNonNull(value, "value"));
   }

   static @NotNull TranslationArgument component(final @NotNull ComponentLike value) {
      return (TranslationArgument)(value instanceof TranslationArgumentLike ? ((TranslationArgumentLike)value).asTranslationArgument() : new TranslationArgumentImpl(Objects.requireNonNull(((ComponentLike)Objects.requireNonNull(value, "value")).asComponent(), "value.asComponent()")));
   }

   @NotNull Object value();

   default @NotNull TranslationArgument asTranslationArgument() {
      return this;
   }
}
