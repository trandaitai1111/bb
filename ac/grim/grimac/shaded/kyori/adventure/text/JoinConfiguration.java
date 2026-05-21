package ac.grim.grimac.shaded.kyori.adventure.text;

import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.Contract;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.kyori.adventure.builder.AbstractBuilder;
import ac.grim.grimac.shaded.kyori.adventure.text.format.Style;
import ac.grim.grimac.shaded.kyori.adventure.util.Buildable;
import ac.grim.grimac.shaded.kyori.examination.Examinable;
import java.util.function.Function;
import java.util.function.Predicate;

@ApiStatus.NonExtendable
public interface JoinConfiguration extends Buildable<JoinConfiguration, Builder>, Examinable {
   static @NotNull Builder builder() {
      return new JoinConfigurationImpl.BuilderImpl();
   }

   static @NotNull JoinConfiguration noSeparators() {
      return JoinConfigurationImpl.NULL;
   }

   static @NotNull JoinConfiguration newlines() {
      return JoinConfigurationImpl.STANDARD_NEW_LINES;
   }

   static @NotNull JoinConfiguration spaces() {
      return JoinConfigurationImpl.STANDARD_SPACES;
   }

   static @NotNull JoinConfiguration commas(final boolean spaces) {
      return spaces ? JoinConfigurationImpl.STANDARD_COMMA_SPACE_SEPARATED : JoinConfigurationImpl.STANDARD_COMMA_SEPARATED;
   }

   static @NotNull JoinConfiguration arrayLike() {
      return JoinConfigurationImpl.STANDARD_ARRAY_LIKE;
   }

   static @NotNull JoinConfiguration separator(final @Nullable ComponentLike separator) {
      return (JoinConfiguration)(separator == null ? JoinConfigurationImpl.NULL : (JoinConfiguration)builder().separator(separator).build());
   }

   static @NotNull JoinConfiguration separators(final @Nullable ComponentLike separator, final @Nullable ComponentLike lastSeparator) {
      return (JoinConfiguration)(separator == null && lastSeparator == null ? JoinConfigurationImpl.NULL : (JoinConfiguration)builder().separator(separator).lastSeparator(lastSeparator).build());
   }

   @Nullable Component prefix();

   @Nullable Component suffix();

   @Nullable Component separator();

   @Nullable Component lastSeparator();

   @Nullable Component lastSeparatorIfSerial();

   @NotNull Function<ComponentLike, Component> convertor();

   @NotNull Predicate<ComponentLike> predicate();

   @NotNull Style parentStyle();

   public interface Builder extends AbstractBuilder<JoinConfiguration>, Buildable.Builder<JoinConfiguration> {
      @Contract("_ -> this")
      @NotNull Builder prefix(final @Nullable ComponentLike prefix);

      @Contract("_ -> this")
      @NotNull Builder suffix(final @Nullable ComponentLike suffix);

      @Contract("_ -> this")
      @NotNull Builder separator(final @Nullable ComponentLike separator);

      @Contract("_ -> this")
      @NotNull Builder lastSeparator(final @Nullable ComponentLike lastSeparator);

      @Contract("_ -> this")
      @NotNull Builder lastSeparatorIfSerial(final @Nullable ComponentLike lastSeparatorIfSerial);

      @Contract("_ -> this")
      @NotNull Builder convertor(final @NotNull Function<ComponentLike, Component> convertor);

      @Contract("_ -> this")
      @NotNull Builder predicate(final @NotNull Predicate<ComponentLike> predicate);

      @Contract("_ -> this")
      @NotNull Builder parentStyle(final @NotNull Style parentStyle);
   }
}
