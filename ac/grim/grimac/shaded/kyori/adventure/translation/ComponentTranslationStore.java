package ac.grim.grimac.shaded.kyori.adventure.translation;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.kyori.adventure.key.Key;
import ac.grim.grimac.shaded.kyori.adventure.text.Component;
import ac.grim.grimac.shaded.kyori.adventure.text.TranslatableComponent;
import java.text.MessageFormat;
import java.util.Locale;

final class ComponentTranslationStore extends AbstractTranslationStore<Component> {
   ComponentTranslationStore(final @NotNull Key name) {
      super(name);
   }

   public @Nullable MessageFormat translate(final @NotNull String key, final @NotNull Locale locale) {
      return null;
   }

   public @Nullable Component translate(final @NotNull TranslatableComponent component, final @NotNull Locale locale) {
      Component translatedComponent = (Component)this.translationValue(component.key(), locale);
      return translatedComponent == null ? null : translatedComponent.append(component.children());
   }
}
