package ac.grim.grimac.shaded.kyori.adventure.text.event;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.kyori.adventure.internal.Internals;
import ac.grim.grimac.shaded.kyori.examination.ExaminableProperty;
import java.time.Duration;
import java.time.temporal.TemporalAmount;
import java.util.Objects;
import java.util.stream.Stream;

final class ClickCallbackOptionsImpl implements ClickCallback.Options {
   static final ClickCallback.Options DEFAULT = (new BuilderImpl()).build();
   private final int uses;
   private final Duration lifetime;

   ClickCallbackOptionsImpl(final int uses, final Duration lifetime) {
      this.uses = uses;
      this.lifetime = lifetime;
   }

   public int uses() {
      return this.uses;
   }

   public @NotNull Duration lifetime() {
      return this.lifetime;
   }

   public @NotNull Stream<? extends ExaminableProperty> examinableProperties() {
      return Stream.of(ExaminableProperty.of("uses", this.uses), ExaminableProperty.of("expiration", (Object)this.lifetime));
   }

   public String toString() {
      return Internals.toString(this);
   }

   static final class BuilderImpl implements ClickCallback.Options.Builder {
      private static final int DEFAULT_USES = 1;
      private int uses;
      private Duration lifetime;

      BuilderImpl() {
         this.uses = 1;
         this.lifetime = ClickCallback.DEFAULT_LIFETIME;
      }

      BuilderImpl(final ClickCallback.@NotNull Options existing) {
         this.uses = existing.uses();
         this.lifetime = existing.lifetime();
      }

      public ClickCallback.@NotNull Options build() {
         return new ClickCallbackOptionsImpl(this.uses, this.lifetime);
      }

      public ClickCallback.Options.@NotNull Builder uses(final int uses) {
         this.uses = uses;
         return this;
      }

      public ClickCallback.Options.@NotNull Builder lifetime(final @NotNull TemporalAmount lifetime) {
         this.lifetime = lifetime instanceof Duration ? (Duration)lifetime : Duration.from((TemporalAmount)Objects.requireNonNull(lifetime, "lifetime"));
         return this;
      }
   }
}
