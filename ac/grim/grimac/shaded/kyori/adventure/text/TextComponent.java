package ac.grim.grimac.shaded.kyori.adventure.text;

import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.Contract;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.kyori.examination.ExaminableProperty;
import java.util.stream.Stream;

public interface TextComponent extends BuildableComponent<TextComponent, Builder>, ScopedComponent<TextComponent> {
   /** @deprecated */
   @Deprecated
   @ApiStatus.ScheduledForRemoval(
      inVersion = "5.0.0"
   )
   static @NotNull TextComponent ofChildren(final @NotNull ComponentLike... components) {
      return Component.textOfChildren(components);
   }

   @NotNull String content();

   @Contract(
      pure = true
   )
   @NotNull TextComponent content(final @NotNull String content);

   default @NotNull Stream<? extends ExaminableProperty> examinableProperties() {
      return Stream.concat(Stream.of(ExaminableProperty.of("content", this.content())), BuildableComponent.super.examinableProperties());
   }

   public interface Builder extends ComponentBuilder<TextComponent, Builder> {
      @NotNull String content();

      @Contract("_ -> this")
      @NotNull Builder content(final @NotNull String content);
   }
}
