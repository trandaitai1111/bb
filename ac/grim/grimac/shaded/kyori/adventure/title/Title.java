package ac.grim.grimac.shaded.kyori.adventure.title;

import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.jetbrains.annotations.UnknownNullability;
import ac.grim.grimac.shaded.kyori.adventure.text.Component;
import ac.grim.grimac.shaded.kyori.adventure.util.Ticks;
import ac.grim.grimac.shaded.kyori.examination.Examinable;
import java.time.Duration;

@ApiStatus.NonExtendable
public interface Title extends Examinable {
   Times DEFAULT_TIMES = Title.Times.times(Ticks.duration(10L), Ticks.duration(70L), Ticks.duration(20L));

   static @NotNull Title title(final @NotNull Component title, final @NotNull Component subtitle) {
      return title(title, subtitle, DEFAULT_TIMES);
   }

   static @NotNull Title title(final @NotNull Component title, final @NotNull Component subtitle, final @Nullable Times times) {
      return new TitleImpl(title, subtitle, times);
   }

   static @NotNull Title title(final @NotNull Component title, final @NotNull Component subtitle, final int fadeInTicks, final int stayTicks, final int fadeOutTicks) {
      return new TitleImpl(title, subtitle, Title.Times.times(Ticks.duration((long)fadeInTicks), Ticks.duration((long)stayTicks), Ticks.duration((long)fadeOutTicks)));
   }

   @NotNull Component title();

   @NotNull Component subtitle();

   @Nullable Times times();

   <T> @UnknownNullability T part(final @NotNull TitlePart<T> part);

   @ApiStatus.NonExtendable
   public interface Times extends Examinable {
      /** @deprecated */
      @Deprecated
      @ApiStatus.ScheduledForRemoval(
         inVersion = "5.0.0"
      )
      static @NotNull Times of(final @NotNull Duration fadeIn, final @NotNull Duration stay, final @NotNull Duration fadeOut) {
         return times(fadeIn, stay, fadeOut);
      }

      static @NotNull Times times(final @NotNull Duration fadeIn, final @NotNull Duration stay, final @NotNull Duration fadeOut) {
         return new TitleImpl.TimesImpl(fadeIn, stay, fadeOut);
      }

      @NotNull Duration fadeIn();

      @NotNull Duration stay();

      @NotNull Duration fadeOut();
   }
}
