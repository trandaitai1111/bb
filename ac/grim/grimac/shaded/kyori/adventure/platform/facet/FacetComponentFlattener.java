package ac.grim.grimac.shaded.kyori.adventure.platform.facet;

import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.kyori.adventure.text.Component;
import ac.grim.grimac.shaded.kyori.adventure.text.TranslatableComponent;
import ac.grim.grimac.shaded.kyori.adventure.text.flattener.ComponentFlattener;
import ac.grim.grimac.shaded.kyori.adventure.translation.GlobalTranslator;
import ac.grim.grimac.shaded.kyori.adventure.translation.TranslationRegistry;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@ApiStatus.Internal
public final class FacetComponentFlattener {
   private static final Pattern LOCALIZATION_PATTERN = Pattern.compile("%(?:(\\d+)\\$)?s");

   private FacetComponentFlattener() {
   }

   public static <V> ComponentFlattener get(final V instance, final Collection<? extends Translator<V>> candidates) {
      Translator<V> translator = (Translator)Facet.of(candidates, instance);
      ComponentFlattener.Builder flattenerBuilder = (ComponentFlattener.Builder)ComponentFlattener.basic().toBuilder();
      flattenerBuilder.complexMapper(TranslatableComponent.class, (translatable, consumer) -> {
         String key = translatable.key();

         for(ac.grim.grimac.shaded.kyori.adventure.translation.Translator registry : GlobalTranslator.translator().sources()) {
            if (registry instanceof TranslationRegistry && ((TranslationRegistry)registry).contains(key)) {
               consumer.accept(GlobalTranslator.render(translatable, Locale.getDefault()));
               return;
            }
         }

         String translated = translator == null ? key : translator.valueOrDefault(instance, key);
         Matcher matcher = LOCALIZATION_PATTERN.matcher(translated);
         List<Component> args = translatable.args();
         int argPosition = 0;
         int lastIdx = 0;

         while(matcher.find()) {
            if (lastIdx < matcher.start()) {
               consumer.accept(Component.text(translated.substring(lastIdx, matcher.start())));
            }

            lastIdx = matcher.end();
            String argIdx = matcher.group(1);
            if (argIdx != null) {
               try {
                  int idx = Integer.parseInt(argIdx) - 1;
                  if (idx < args.size()) {
                     consumer.accept((Component)args.get(idx));
                  }
               } catch (NumberFormatException var12) {
               }
            } else {
               int idx = argPosition++;
               if (idx < args.size()) {
                  consumer.accept((Component)args.get(idx));
               }
            }
         }

         if (lastIdx < translated.length()) {
            consumer.accept(Component.text(translated.substring(lastIdx)));
         }

      });
      return (ComponentFlattener)flattenerBuilder.build();
   }

   public interface Translator<V> extends Facet<V> {
      @NotNull String valueOrDefault(final @NotNull V game, final @NotNull String key);
   }
}
