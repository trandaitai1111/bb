package ac.grim.grimac.shaded.kyori.adventure.text;

import ac.grim.grimac.shaded.jetbrains.annotations.Contract;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.kyori.examination.ExaminableProperty;
import java.util.stream.Stream;

public interface SelectorComponent extends BuildableComponent<SelectorComponent, Builder>, ScopedComponent<SelectorComponent> {
   @NotNull String pattern();

   @Contract(
      pure = true
   )
   @NotNull SelectorComponent pattern(final @NotNull String pattern);

   @Nullable Component separator();

   @NotNull SelectorComponent separator(final @Nullable ComponentLike separator);

   default @NotNull Stream<? extends ExaminableProperty> examinableProperties() {
      return Stream.concat(Stream.of(ExaminableProperty.of("pattern", this.pattern()), ExaminableProperty.of("separator", (Object)this.separator())), BuildableComponent.super.examinableProperties());
   }

   public interface Builder extends ComponentBuilder<SelectorComponent, Builder> {
      @Contract("_ -> this")
      @NotNull Builder pattern(final @NotNull String pattern);

      @Contract("_ -> this")
      @NotNull Builder separator(final @Nullable ComponentLike separator);
   }
}
