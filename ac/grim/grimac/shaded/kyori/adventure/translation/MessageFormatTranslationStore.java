package ac.grim.grimac.shaded.kyori.adventure.translation;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.kyori.adventure.key.Key;
import java.text.MessageFormat;
import java.util.Locale;

final class MessageFormatTranslationStore extends AbstractTranslationStore.StringBased<MessageFormat> implements TranslationRegistry {
   MessageFormatTranslationStore(final Key name) {
      super(name);
   }

   protected @NotNull MessageFormat parse(final @NotNull String string, final @NotNull Locale locale) {
      return new MessageFormat(string, locale);
   }

   public @Nullable MessageFormat translate(final @NotNull String key, final @NotNull Locale locale) {
      return (MessageFormat)this.translationValue(key, locale);
   }
}
