package ac.grim.grimac.shaded.kyori.adventure.text.minimessage.tag;

import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.kyori.adventure.text.Component;
import ac.grim.grimac.shaded.kyori.adventure.text.ComponentLike;
import ac.grim.grimac.shaded.kyori.adventure.text.format.Style;
import ac.grim.grimac.shaded.kyori.adventure.text.format.StyleBuilderApplicable;
import java.util.Arrays;
import java.util.Locale;
import java.util.Objects;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.function.Consumer;

public interface Tag {
   static @NotNull PreProcess preProcessParsed(final @NotNull String content) {
      return new PreProcessTagImpl((String)Objects.requireNonNull(content, "content"));
   }

   static @NotNull Tag inserting(final @NotNull Component content) {
      return new InsertingImpl(true, (Component)Objects.requireNonNull(content, "content must not be null"));
   }

   static @NotNull Tag inserting(final @NotNull ComponentLike value) {
      return inserting(((ComponentLike)Objects.requireNonNull(value, "value")).asComponent());
   }

   static @NotNull Tag selfClosingInserting(final @NotNull Component content) {
      return new InsertingImpl(false, (Component)Objects.requireNonNull(content, "content must not be null"));
   }

   static @NotNull Tag selfClosingInserting(final @NotNull ComponentLike value) {
      return selfClosingInserting(((ComponentLike)Objects.requireNonNull(value, "value")).asComponent());
   }

   static @NotNull Tag styling(final Consumer<Style.Builder> styles) {
      return new CallbackStylingTagImpl(styles);
   }

   static @NotNull Tag styling(final @NotNull StyleBuilderApplicable... actions) {
      Objects.requireNonNull(actions, "actions");
      int i = 0;

      for(int length = actions.length; i < length; ++i) {
         if (actions[i] == null) {
            throw new NullPointerException("actions[" + i + "]");
         }
      }

      return new StylingTagImpl((StyleBuilderApplicable[])Arrays.copyOf(actions, actions.length));
   }

   @ApiStatus.NonExtendable
   public interface Argument {
      @NotNull String value();

      default @NotNull String lowerValue() {
         return this.value().toLowerCase(Locale.ROOT);
      }

      default boolean isTrue() {
         return "true".equals(this.value()) || "on".equals(this.value());
      }

      default boolean isFalse() {
         return "false".equals(this.value()) || "off".equals(this.value());
      }

      default @NotNull OptionalInt asInt() {
         try {
            return OptionalInt.of(Integer.parseInt(this.value()));
         } catch (NumberFormatException var2) {
            return OptionalInt.empty();
         }
      }

      default @NotNull OptionalDouble asDouble() {
         try {
            return OptionalDouble.of(Double.parseDouble(this.value()));
         } catch (NumberFormatException var2) {
            return OptionalDouble.empty();
         }
      }
   }
}
