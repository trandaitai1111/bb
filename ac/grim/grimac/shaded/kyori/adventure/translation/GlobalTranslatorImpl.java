package ac.grim.grimac.shaded.kyori.adventure.translation;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.kyori.adventure.key.Key;
import ac.grim.grimac.shaded.kyori.adventure.text.Component;
import ac.grim.grimac.shaded.kyori.adventure.text.TranslatableComponent;
import ac.grim.grimac.shaded.kyori.adventure.text.renderer.TranslatableComponentRenderer;
import ac.grim.grimac.shaded.kyori.adventure.util.TriState;
import ac.grim.grimac.shaded.kyori.examination.ExaminableProperty;
import java.text.MessageFormat;
import java.util.Collections;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

final class GlobalTranslatorImpl implements GlobalTranslator {
   private static final Key NAME = Key.key("adventure", "global");
   static final GlobalTranslatorImpl INSTANCE = new GlobalTranslatorImpl();
   final TranslatableComponentRenderer<Locale> renderer = TranslatableComponentRenderer.usingTranslationSource(this);
   private final Set<Translator> sources = Collections.newSetFromMap(new ConcurrentHashMap());

   private GlobalTranslatorImpl() {
   }

   public @NotNull Key name() {
      return NAME;
   }

   public @NotNull Iterable<? extends Translator> sources() {
      return Collections.unmodifiableSet(this.sources);
   }

   public boolean addSource(final @NotNull Translator source) {
      Objects.requireNonNull(source, "source");
      if (source == this) {
         throw new IllegalArgumentException("GlobalTranslationSource");
      } else {
         return this.sources.add(source);
      }
   }

   public boolean removeSource(final @NotNull Translator source) {
      Objects.requireNonNull(source, "source");
      return this.sources.remove(source);
   }

   public @NotNull TriState hasAnyTranslations() {
      return !this.sources.isEmpty() ? TriState.TRUE : TriState.FALSE;
   }

   public boolean canTranslate(final @NotNull String key, final @NotNull Locale locale) {
      Objects.requireNonNull(key, "key");
      Objects.requireNonNull(locale, "locale");

      for(Translator source : this.sources) {
         if (source.canTranslate(key, locale)) {
            return true;
         }
      }

      return false;
   }

   public @Nullable MessageFormat translate(final @NotNull String key, final @NotNull Locale locale) {
      Objects.requireNonNull(key, "key");
      Objects.requireNonNull(locale, "locale");

      for(Translator source : this.sources) {
         MessageFormat translation = source.translate(key, locale);
         if (translation != null) {
            return translation;
         }
      }

      return null;
   }

   public @Nullable Component translate(final @NotNull TranslatableComponent component, final @NotNull Locale locale) {
      Objects.requireNonNull(component, "component");
      Objects.requireNonNull(locale, "locale");

      for(Translator source : this.sources) {
         Component translation = source.translate(component, locale);
         if (translation != null) {
            return translation;
         }
      }

      return null;
   }

   public @NotNull Stream<? extends ExaminableProperty> examinableProperties() {
      return Stream.of(ExaminableProperty.of("sources", (Object)this.sources));
   }
}
