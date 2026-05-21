package ac.grim.grimac.shaded.kyori.adventure.sound;

import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.kyori.adventure.key.Key;
import ac.grim.grimac.shaded.kyori.examination.Examinable;
import java.util.Objects;
import java.util.function.Supplier;

@ApiStatus.NonExtendable
public interface SoundStop extends Examinable {
   static @NotNull SoundStop all() {
      return SoundStopImpl.ALL;
   }

   static @NotNull SoundStop named(final @NotNull Key sound) {
      Objects.requireNonNull(sound, "sound");
      return new SoundStopImpl((Sound.Source)null) {
         public @NotNull Key sound() {
            return sound;
         }
      };
   }

   static @NotNull SoundStop named(final Sound.@NotNull Type sound) {
      Objects.requireNonNull(sound, "sound");
      return new SoundStopImpl((Sound.Source)null) {
         public @NotNull Key sound() {
            return sound.key();
         }
      };
   }

   static @NotNull SoundStop named(final @NotNull Supplier<? extends Sound.Type> sound) {
      Objects.requireNonNull(sound, "sound");
      return new SoundStopImpl((Sound.Source)null) {
         public @NotNull Key sound() {
            return ((Sound.Type)sound.get()).key();
         }
      };
   }

   static @NotNull SoundStop source(final Sound.@NotNull Source source) {
      Objects.requireNonNull(source, "source");
      return new SoundStopImpl(source) {
         public @Nullable Key sound() {
            return null;
         }
      };
   }

   static @NotNull SoundStop namedOnSource(final @NotNull Key sound, final Sound.@NotNull Source source) {
      Objects.requireNonNull(sound, "sound");
      Objects.requireNonNull(source, "source");
      return new SoundStopImpl(source) {
         public @NotNull Key sound() {
            return sound;
         }
      };
   }

   static @NotNull SoundStop namedOnSource(final Sound.@NotNull Type sound, final Sound.@NotNull Source source) {
      Objects.requireNonNull(sound, "sound");
      return namedOnSource(sound.key(), source);
   }

   static @NotNull SoundStop namedOnSource(final @NotNull Supplier<? extends Sound.Type> sound, final Sound.@NotNull Source source) {
      Objects.requireNonNull(sound, "sound");
      Objects.requireNonNull(source, "source");
      return new SoundStopImpl(source) {
         public @NotNull Key sound() {
            return ((Sound.Type)sound.get()).key();
         }
      };
   }

   @Nullable Key sound();

   Sound.@Nullable Source source();
}
