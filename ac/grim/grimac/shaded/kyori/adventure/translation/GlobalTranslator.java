package ac.grim.grimac.shaded.kyori.adventure.translation;

import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.kyori.adventure.text.Component;
import ac.grim.grimac.shaded.kyori.adventure.text.renderer.TranslatableComponentRenderer;
import ac.grim.grimac.shaded.kyori.examination.Examinable;
import java.util.Locale;

public interface GlobalTranslator extends Translator, Examinable {
   static @NotNull GlobalTranslator translator() {
      return GlobalTranslatorImpl.INSTANCE;
   }

   /** @deprecated */
   @Deprecated
   @ApiStatus.ScheduledForRemoval(
      inVersion = "5.0.0"
   )
   static @NotNull GlobalTranslator get() {
      return GlobalTranslatorImpl.INSTANCE;
   }

   static @NotNull TranslatableComponentRenderer<Locale> renderer() {
      return GlobalTranslatorImpl.INSTANCE.renderer;
   }

   static @NotNull Component render(final @NotNull Component component, final @NotNull Locale locale) {
      return renderer().render(component, locale);
   }

   @NotNull Iterable<? extends Translator> sources();

   boolean addSource(final @NotNull Translator source);

   boolean removeSource(final @NotNull Translator source);
}
