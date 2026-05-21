package ac.grim.grimac.shaded.kyori.adventure.text;

import ac.grim.grimac.shaded.jetbrains.annotations.Contract;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.kyori.examination.ExaminableProperty;
import java.util.Objects;
import java.util.stream.Stream;

public interface KeybindComponent extends BuildableComponent<KeybindComponent, Builder>, ScopedComponent<KeybindComponent> {
   @NotNull String keybind();

   @Contract(
      pure = true
   )
   @NotNull KeybindComponent keybind(final @NotNull String keybind);

   @Contract(
      pure = true
   )
   default @NotNull KeybindComponent keybind(final @NotNull KeybindLike keybind) {
      return this.keybind(((KeybindLike)Objects.requireNonNull(keybind, "keybind")).asKeybind());
   }

   default @NotNull Stream<? extends ExaminableProperty> examinableProperties() {
      return Stream.concat(Stream.of(ExaminableProperty.of("keybind", this.keybind())), BuildableComponent.super.examinableProperties());
   }

   public interface Builder extends ComponentBuilder<KeybindComponent, Builder> {
      @Contract("_ -> this")
      @NotNull Builder keybind(final @NotNull String keybind);

      @Contract(
         pure = true
      )
      default @NotNull Builder keybind(final @NotNull KeybindLike keybind) {
         return this.keybind(((KeybindLike)Objects.requireNonNull(keybind, "keybind")).asKeybind());
      }
   }

   public interface KeybindLike {
      @NotNull String asKeybind();
   }
}
