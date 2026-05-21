package ac.grim.grimac.shaded.kyori.adventure.sound;

import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Range;
import ac.grim.grimac.shaded.kyori.adventure.builder.AbstractBuilder;
import ac.grim.grimac.shaded.kyori.adventure.key.Key;
import ac.grim.grimac.shaded.kyori.adventure.key.Keyed;
import ac.grim.grimac.shaded.kyori.adventure.util.Index;
import ac.grim.grimac.shaded.kyori.examination.Examinable;
import java.util.Objects;
import java.util.OptionalLong;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

@ApiStatus.NonExtendable
public interface Sound extends Examinable {
   static @NotNull Builder sound() {
      return new SoundImpl.BuilderImpl();
   }

   static @NotNull Builder sound(final @NotNull Sound existing) {
      return new SoundImpl.BuilderImpl(existing);
   }

   static @NotNull Sound sound(final @NotNull Consumer<Builder> configurer) {
      return (Sound)AbstractBuilder.configureAndBuild(sound(), configurer);
   }

   static @NotNull Sound sound(final @NotNull Key name, final @NotNull Source source, final float volume, final float pitch) {
      return (Sound)sound().type(name).source(source).volume(volume).pitch(pitch).build();
   }

   static @NotNull Sound sound(final @NotNull Type type, final @NotNull Source source, final float volume, final float pitch) {
      Objects.requireNonNull(type, "type");
      return sound(type.key(), source, volume, pitch);
   }

   static @NotNull Sound sound(final @NotNull Supplier<? extends Type> type, final @NotNull Source source, final float volume, final float pitch) {
      return (Sound)sound().type(type).source(source).volume(volume).pitch(pitch).build();
   }

   static @NotNull Sound sound(final @NotNull Key name, final Source.@NotNull Provider source, final float volume, final float pitch) {
      return sound(name, source.soundSource(), volume, pitch);
   }

   static @NotNull Sound sound(final @NotNull Type type, final Source.@NotNull Provider source, final float volume, final float pitch) {
      return sound(type, source.soundSource(), volume, pitch);
   }

   static @NotNull Sound sound(final @NotNull Supplier<? extends Type> type, final Source.@NotNull Provider source, final float volume, final float pitch) {
      return sound(type, source.soundSource(), volume, pitch);
   }

   @NotNull Key name();

   @NotNull Source source();

   float volume();

   float pitch();

   @NotNull OptionalLong seed();

   @NotNull SoundStop asStop();

   public static enum Source {
      MASTER("master"),
      MUSIC("music"),
      RECORD("record"),
      WEATHER("weather"),
      BLOCK("block"),
      HOSTILE("hostile"),
      NEUTRAL("neutral"),
      PLAYER("player"),
      AMBIENT("ambient"),
      VOICE("voice"),
      UI("ui");

      public static final Index<String, Source> NAMES = Index.create(Source.class, (Function)((source) -> source.name));
      private final String name;

      private Source(final String name) {
         this.name = name;
      }

      // $FF: synthetic method
      private static Source[] $values() {
         return new Source[]{MASTER, MUSIC, RECORD, WEATHER, BLOCK, HOSTILE, NEUTRAL, PLAYER, AMBIENT, VOICE, UI};
      }

      public interface Provider {
         @NotNull Source soundSource();
      }
   }

   public interface Emitter {
      static @NotNull Emitter self() {
         return SoundImpl.EMITTER_SELF;
      }
   }

   @ApiStatus.NonExtendable
   public interface Builder extends AbstractBuilder<Sound> {
      @NotNull Builder type(final @NotNull Key type);

      @NotNull Builder type(final @NotNull Type type);

      @NotNull Builder type(final @NotNull Supplier<? extends Type> typeSupplier);

      @NotNull Builder source(final @NotNull Source source);

      @NotNull Builder source(final Source.@NotNull Provider source);

      @NotNull Builder volume(final @Range(
   from = 0L,
   to = 2147483647L
) float volume);

      @NotNull Builder pitch(final @Range(
   from = -1L,
   to = 1L
) float pitch);

      @NotNull Builder seed(final long seed);

      @NotNull Builder seed(final @NotNull OptionalLong seed);
   }

   public interface Type extends Keyed {
      @NotNull Key key();
   }
}
