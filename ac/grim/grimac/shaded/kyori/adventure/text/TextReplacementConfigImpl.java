package ac.grim.grimac.shaded.kyori.adventure.text;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.kyori.adventure.internal.Internals;
import ac.grim.grimac.shaded.kyori.examination.ExaminableProperty;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;
import java.util.stream.Stream;

final class TextReplacementConfigImpl implements TextReplacementConfig {
   private final Pattern matchPattern;
   private final BiFunction<MatchResult, TextComponent.Builder, @Nullable ComponentLike> replacement;
   private final TextReplacementConfig.Condition continuer;
   private final boolean replaceInsideHoverEvents;

   TextReplacementConfigImpl(final Builder builder) {
      this.matchPattern = builder.matchPattern;
      this.replacement = builder.replacement;
      this.continuer = builder.continuer;
      this.replaceInsideHoverEvents = builder.replaceInsideHoverEvents;
   }

   public @NotNull Pattern matchPattern() {
      return this.matchPattern;
   }

   TextReplacementRenderer.State createState() {
      return new TextReplacementRenderer.State(this.matchPattern, this.replacement, this.continuer, this.replaceInsideHoverEvents);
   }

   public TextReplacementConfig.@NotNull Builder toBuilder() {
      return new Builder(this);
   }

   public @NotNull Stream<? extends ExaminableProperty> examinableProperties() {
      return Stream.of(ExaminableProperty.of("matchPattern", (Object)this.matchPattern), ExaminableProperty.of("replacement", (Object)this.replacement), ExaminableProperty.of("continuer", (Object)this.continuer));
   }

   public String toString() {
      return Internals.toString(this);
   }

   static final class Builder implements TextReplacementConfig.Builder {
      @Nullable Pattern matchPattern;
      @Nullable BiFunction<MatchResult, TextComponent.Builder, @Nullable ComponentLike> replacement;
      TextReplacementConfig.Condition continuer = (matchResult, index, replacement) -> PatternReplacementResult.REPLACE;
      boolean replaceInsideHoverEvents = true;

      Builder() {
      }

      Builder(final TextReplacementConfigImpl instance) {
         this.matchPattern = instance.matchPattern;
         this.replacement = instance.replacement;
         this.continuer = instance.continuer;
      }

      public @NotNull Builder match(final @NotNull Pattern pattern) {
         this.matchPattern = (Pattern)Objects.requireNonNull(pattern, "pattern");
         return this;
      }

      public @NotNull Builder condition(final TextReplacementConfig.@NotNull Condition condition) {
         this.continuer = (TextReplacementConfig.Condition)Objects.requireNonNull(condition, "continuation");
         return this;
      }

      public @NotNull Builder replacement(final @NotNull BiFunction<MatchResult, TextComponent.Builder, @Nullable ComponentLike> replacement) {
         this.replacement = (BiFunction)Objects.requireNonNull(replacement, "replacement");
         return this;
      }

      public TextReplacementConfig.@NotNull Builder replaceInsideHoverEvents(final boolean replace) {
         this.replaceInsideHoverEvents = replace;
         return this;
      }

      public @NotNull TextReplacementConfig build() {
         if (this.matchPattern == null) {
            throw new IllegalStateException("A pattern must be provided to match against");
         } else if (this.replacement == null) {
            throw new IllegalStateException("A replacement action must be provided");
         } else {
            return new TextReplacementConfigImpl(this);
         }
      }
   }
}
