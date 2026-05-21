package ac.grim.grimac.shaded.kyori.adventure.translation;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.kyori.adventure.internal.Internals;
import ac.grim.grimac.shaded.kyori.adventure.key.Key;
import ac.grim.grimac.shaded.kyori.adventure.util.TriState;
import ac.grim.grimac.shaded.kyori.examination.Examinable;
import ac.grim.grimac.shaded.kyori.examination.ExaminableProperty;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.PropertyResourceBundle;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public abstract class AbstractTranslationStore<T> implements Examinable, TranslationStore<T> {
   private final @NotNull Key name;
   private final Map<String, AbstractTranslationStore<T>.Translation> translations = new ConcurrentHashMap();
   private volatile @NotNull Locale defaultLocale;

   protected AbstractTranslationStore(final @NotNull Key name) {
      this.defaultLocale = Locale.US;
      this.name = (Key)Objects.requireNonNull(name, "name");
   }

   protected @Nullable T translationValue(final @NotNull String key, final @NotNull Locale locale) {
      AbstractTranslationStore<T>.Translation translation = (Translation)this.translations.get(Objects.requireNonNull(key, "key"));
      return (T)(translation == null ? null : translation.translate((Locale)Objects.requireNonNull(locale, "locale")));
   }

   public final boolean contains(final @NotNull String key) {
      return this.translations.containsKey(key);
   }

   public final boolean contains(final @NotNull String key, final @NotNull Locale locale) {
      AbstractTranslationStore<T>.Translation translation = (Translation)this.translations.get(Objects.requireNonNull(key, "key"));
      if (translation == null) {
         return false;
      } else {
         return translation.translations.get(Objects.requireNonNull(locale, "locale")) != null;
      }
   }

   public final boolean canTranslate(final @NotNull String key, final @NotNull Locale locale) {
      AbstractTranslationStore<T>.Translation translation = (Translation)this.translations.get(Objects.requireNonNull(key, "key"));
      if (translation == null) {
         return false;
      } else {
         return translation.translate((Locale)Objects.requireNonNull(locale, "locale")) != null;
      }
   }

   public final void defaultLocale(final @NotNull Locale locale) {
      this.defaultLocale = (Locale)Objects.requireNonNull(locale, "locale");
   }

   public final void register(final @NotNull String key, final @NotNull Locale locale, final @NotNull T translation) {
      ((Translation)this.translations.computeIfAbsent(key, (x$0) -> new Translation(x$0))).register(locale, translation);
   }

   public final void registerAll(final @NotNull Locale locale, final @NotNull Map<String, T> translations) {
      Set var10002 = translations.keySet();
      Objects.requireNonNull(translations);
      this.registerAll(locale, var10002, translations::get);
   }

   public final void registerAll(final @NotNull Locale locale, final @NotNull Set<String> keys, final Function<String, T> function) {
      IllegalArgumentException firstError = null;
      int errorCount = 0;

      for(String key : keys) {
         try {
            this.register(key, locale, function.apply(key));
         } catch (IllegalArgumentException e) {
            if (firstError == null) {
               firstError = e;
            }

            ++errorCount;
         }
      }

      if (firstError != null) {
         if (errorCount == 1) {
            throw firstError;
         }

         if (errorCount > 1) {
            throw new IllegalArgumentException(String.format("Invalid key (and %d more)", errorCount - 1), firstError);
         }
      }

   }

   public final void unregister(final @NotNull String key) {
      this.translations.remove(key);
   }

   public final @NotNull Key name() {
      return this.name;
   }

   public final @NotNull TriState hasAnyTranslations() {
      return TriState.byBoolean(!this.translations.isEmpty());
   }

   public final @NotNull Stream<? extends ExaminableProperty> examinableProperties() {
      return Stream.of(ExaminableProperty.of("translations", (Object)this.translations));
   }

   public final boolean equals(final Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof AbstractTranslationStore)) {
         return false;
      } else {
         AbstractTranslationStore<?> that = (AbstractTranslationStore)other;
         return this.name.equals(that.name);
      }
   }

   public final int hashCode() {
      return this.name.hashCode();
   }

   public final @NotNull String toString() {
      return Internals.toString(this);
   }

   private final class Translation implements Examinable {
      private final String key;
      private final Map<Locale, T> translations;

      private Translation(final String key) {
         this.key = (String)Objects.requireNonNull(key, "key");
         this.translations = new ConcurrentHashMap();
      }

      private @Nullable T translate(final @NotNull Locale locale) {
         T format = (T)this.translations.get(Objects.requireNonNull(locale, "locale"));
         if (format == null) {
            format = (T)this.translations.get(new Locale(locale.getLanguage()));
            if (format == null) {
               format = (T)this.translations.get(AbstractTranslationStore.this.defaultLocale);
               if (format == null) {
                  format = (T)this.translations.get(TranslationLocales.global());
               }
            }
         }

         return format;
      }

      private void register(final @NotNull Locale locale, final @NotNull T translation) {
         if (this.translations.putIfAbsent((Locale)Objects.requireNonNull(locale, "locale"), Objects.requireNonNull(translation, "translation")) != null) {
            throw new IllegalArgumentException(String.format("Translation already exists: %s for %s", this.key, locale));
         }
      }

      public @NotNull Stream<? extends ExaminableProperty> examinableProperties() {
         return Stream.of(ExaminableProperty.of("key", this.key), ExaminableProperty.of("translations", (Object)this.translations));
      }

      public boolean equals(final Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof Translation)) {
            return false;
         } else {
            AbstractTranslationStore<?>.Translation that = (Translation)other;
            return this.key.equals(that.key) && this.translations.equals(that.translations);
         }
      }

      public int hashCode() {
         return Objects.hash(new Object[]{this.key, this.translations});
      }

      public String toString() {
         return Internals.toString(this);
      }
   }

   public abstract static class StringBased<T> extends AbstractTranslationStore<T> implements TranslationStore.StringBased<T> {
      private static final Pattern SINGLE_QUOTE_PATTERN = Pattern.compile("'");

      protected StringBased(final @NotNull Key name) {
         super(name);
      }

      protected abstract @NotNull T parse(final @NotNull String string, final @NotNull Locale locale);

      public final void registerAll(final @NotNull Locale locale, final @NotNull Path path, final boolean escapeSingleQuotes) {
         try {
            BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8);

            try {
               this.registerAll(locale, (ResourceBundle)(new PropertyResourceBundle(reader)), escapeSingleQuotes);
            } catch (Throwable var8) {
               if (reader != null) {
                  try {
                     reader.close();
                  } catch (Throwable var7) {
                     var8.addSuppressed(var7);
                  }
               }

               throw var8;
            }

            if (reader != null) {
               reader.close();
            }
         } catch (IOException var9) {
         }

      }

      public final void registerAll(final @NotNull Locale locale, final @NotNull ResourceBundle bundle, final boolean escapeSingleQuotes) {
         this.registerAll(locale, bundle.keySet(), (key) -> {
            String format = bundle.getString(key);
            return this.parse(escapeSingleQuotes ? SINGLE_QUOTE_PATTERN.matcher(format).replaceAll("''") : format, locale);
         });
      }
   }
}
