package ac.grim.grimac.shaded.kyori.adventure.text;

import ac.grim.grimac.shaded.intellij.lang.annotations.RegExp;
import ac.grim.grimac.shaded.jetbrains.annotations.Contract;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.kyori.adventure.builder.AbstractBuilder;
import ac.grim.grimac.shaded.kyori.adventure.util.Buildable;
import ac.grim.grimac.shaded.kyori.adventure.util.IntFunction2;
import ac.grim.grimac.shaded.kyori.examination.Examinable;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;

public interface TextReplacementConfig extends Buildable<TextReplacementConfig, Builder>, Examinable {
   static @NotNull Builder builder() {
      return new TextReplacementConfigImpl.Builder();
   }

   @NotNull Pattern matchPattern();

   public interface Builder extends AbstractBuilder<TextReplacementConfig>, Buildable.Builder<TextReplacementConfig> {
      @Contract("_ -> this")
      default Builder matchLiteral(final String literal) {
         return this.match(Pattern.compile(literal, 16));
      }

      @Contract("_ -> this")
      default @NotNull Builder match(@RegExp final @NotNull String pattern) {
         return this.match(Pattern.compile(pattern));
      }

      @Contract("_ -> this")
      @NotNull Builder match(final @NotNull Pattern pattern);

      default @NotNull Builder once() {
         return this.times(1);
      }

      @Contract("_ -> this")
      default @NotNull Builder times(final int times) {
         return this.condition((IntFunction2)((index, replaced) -> replaced < times ? PatternReplacementResult.REPLACE : PatternReplacementResult.STOP));
      }

      @Contract("_ -> this")
      default @NotNull Builder condition(final @NotNull IntFunction2<PatternReplacementResult> condition) {
         return this.condition((Condition)((result, matchCount, replaced) -> condition.apply(matchCount, replaced)));
      }

      @Contract("_ -> this")
      @NotNull Builder condition(final @NotNull Condition condition);

      @Contract("_ -> this")
      default @NotNull Builder replacement(final @NotNull String replacement) {
         Objects.requireNonNull(replacement, "replacement");
         return this.replacement((Function)((builder) -> builder.content(replacement)));
      }

      @Contract("_ -> this")
      @NotNull
      default Builder replacement(@Nullable final ComponentLike replacement) {
         Component baked = ComponentLike.unbox(replacement);
         return this.replacement((BiFunction)((result, input) -> baked));
      }

      @Contract("_ -> this")
      default @NotNull Builder replacement(final @NotNull Function<TextComponent.Builder, @Nullable ComponentLike> replacement) {
         Objects.requireNonNull(replacement, "replacement");
         return this.replacement((BiFunction)((result, input) -> (ComponentLike)replacement.apply(input)));
      }

      @Contract("_ -> this")
      @NotNull Builder replacement(final @NotNull BiFunction<MatchResult, TextComponent.Builder, @Nullable ComponentLike> replacement);

      @Contract("_ -> this")
      @NotNull Builder replaceInsideHoverEvents(final boolean replace);
   }

   @FunctionalInterface
   public interface Condition {
      @NotNull PatternReplacementResult shouldReplace(final @NotNull MatchResult result, final int matchCount, final int replaced);
   }
}
