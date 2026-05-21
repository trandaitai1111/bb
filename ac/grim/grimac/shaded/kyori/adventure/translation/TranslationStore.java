package ac.grim.grimac.shaded.kyori.adventure.translation;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.kyori.adventure.key.Key;
import ac.grim.grimac.shaded.kyori.adventure.text.Component;
import java.nio.file.Path;
import java.text.MessageFormat;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.function.Function;

public interface TranslationStore<T> extends Translator {
   static @NotNull TranslationStore<Component> component(final @NotNull Key name) {
      return new ComponentTranslationStore((Key)Objects.requireNonNull(name, "name"));
   }

   static @NotNull StringBased<MessageFormat> messageFormat(final @NotNull Key name) {
      return new MessageFormatTranslationStore((Key)Objects.requireNonNull(name, "name"));
   }

   boolean contains(final @NotNull String key);

   boolean contains(final @NotNull String key, final @NotNull Locale locale);

   default boolean canTranslate(final @NotNull String key, final @NotNull Locale locale) {
      return Translator.super.canTranslate(key, locale);
   }

   void defaultLocale(final @NotNull Locale locale);

   void register(final @NotNull String key, final @NotNull Locale locale, final T translation);

   void registerAll(final @NotNull Locale locale, final @NotNull Map<String, T> translations);

   void registerAll(final @NotNull Locale locale, final @NotNull Set<String> keys, Function<String, T> function);

   void unregister(final @NotNull String key);

   public interface StringBased<T> extends TranslationStore<T> {
      void registerAll(final @NotNull Locale locale, final @NotNull Path path, final boolean escapeSingleQuotes);

      void registerAll(final @NotNull Locale locale, final @NotNull ResourceBundle bundle, final boolean escapeSingleQuotes);
   }
}
