package ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.entity.wolfvariant;

import ac.grim.grimac.shaded.com.github.retrooper.packetevents.manager.server.ServerVersion;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.nbt.NBTCompound;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.sound.Sound;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.sound.Sounds;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.util.NbtCodec;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.util.NbtCodecException;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.util.NbtMapCodec;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.util.mappings.VersionedRegistry;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.wrapper.PacketWrapper;
import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import java.util.Objects;
import org.jspecify.annotations.NullMarked;

@NullMarked
public final class WolfSoundSet {
   public static final NbtCodec<WolfSoundSet> CODEC = (new NbtMapCodec<WolfSoundSet>() {
      public WolfSoundSet decode(NBTCompound tag, PacketWrapper<?> wrapper) throws NbtCodecException {
         Sound ambientSound = (Sound)tag.getOrThrow("ambient_sound", Sound.CODEC, wrapper);
         Sound deathSound = (Sound)tag.getOrThrow("death_sound", Sound.CODEC, wrapper);
         Sound growlSound = (Sound)tag.getOrThrow("growl_sound", Sound.CODEC, wrapper);
         Sound hurtSound = (Sound)tag.getOrThrow("hurt_sound", Sound.CODEC, wrapper);
         Sound pantSound = (Sound)tag.getOrThrow("pant_sound", Sound.CODEC, wrapper);
         Sound whineSound = (Sound)tag.getOrThrow("whine_sound", Sound.CODEC, wrapper);
         Sound stepSound = wrapper.getServerVersion().isOlderThan(ServerVersion.V_26_1) ? Sounds.ENTITY_WOLF_STEP : (Sound)tag.getOrThrow("step_sound", Sound.CODEC, wrapper);
         return new WolfSoundSet(ambientSound, deathSound, growlSound, hurtSound, pantSound, whineSound, stepSound);
      }

      public void encode(NBTCompound tag, PacketWrapper<?> wrapper, WolfSoundSet value) throws NbtCodecException {
         tag.set("ambient_sound", value.ambientSound, Sound.CODEC, wrapper);
         tag.set("death_sound", value.deathSound, Sound.CODEC, wrapper);
         tag.set("growl_sound", value.growlSound, Sound.CODEC, wrapper);
         tag.set("hurt_sound", value.hurtSound, Sound.CODEC, wrapper);
         tag.set("pant_sound", value.pantSound, Sound.CODEC, wrapper);
         tag.set("whine_sound", value.whineSound, Sound.CODEC, wrapper);
         if (wrapper.getServerVersion().isNewerThanOrEquals(ServerVersion.V_26_1)) {
            tag.set("step_sound", value.stepSound, Sound.CODEC, wrapper);
         }

      }
   }).codec();
   private final Sound ambientSound;
   private final Sound deathSound;
   private final Sound growlSound;
   private final Sound hurtSound;
   private final Sound pantSound;
   private final Sound whineSound;
   private final Sound stepSound;

   public WolfSoundSet(Sound ambientSound, Sound deathSound, Sound growlSound, Sound hurtSound, Sound pantSound, Sound whineSound, Sound stepSound) {
      this.ambientSound = ambientSound;
      this.deathSound = deathSound;
      this.growlSound = growlSound;
      this.hurtSound = hurtSound;
      this.pantSound = pantSound;
      this.whineSound = whineSound;
      this.stepSound = stepSound;
   }

   @ApiStatus.Internal
   public static WolfSoundSet getOrThrow(String soundPrefix, Sound stepSound) {
      VersionedRegistry<Sound> soundRegistry = Sounds.getRegistry();
      Sound ambientSound = (Sound)soundRegistry.getByNameOrThrow(soundPrefix + "ambient");
      Sound deathSound = (Sound)soundRegistry.getByNameOrThrow(soundPrefix + "death");
      Sound growlSound = (Sound)soundRegistry.getByNameOrThrow(soundPrefix + "growl");
      Sound hurtSound = (Sound)soundRegistry.getByNameOrThrow(soundPrefix + "hurt");
      Sound pantSound = (Sound)soundRegistry.getByNameOrThrow(soundPrefix + "pant");
      Sound whineSound = (Sound)soundRegistry.getByNameOrThrow(soundPrefix + "whine");
      return new WolfSoundSet(ambientSound, deathSound, growlSound, hurtSound, pantSound, whineSound, stepSound);
   }

   public Sound getAmbientSound() {
      return this.ambientSound;
   }

   public Sound getDeathSound() {
      return this.deathSound;
   }

   public Sound getGrowlSound() {
      return this.growlSound;
   }

   public Sound getHurtSound() {
      return this.hurtSound;
   }

   public Sound getPantSound() {
      return this.pantSound;
   }

   public Sound getWhineSound() {
      return this.whineSound;
   }

   public Sound getStepSound() {
      return this.stepSound;
   }

   public boolean equals(Object obj) {
      if (!(obj instanceof WolfSoundSet)) {
         return false;
      } else {
         WolfSoundSet that = (WolfSoundSet)obj;
         if (!this.ambientSound.equals(that.ambientSound)) {
            return false;
         } else if (!this.deathSound.equals(that.deathSound)) {
            return false;
         } else if (!this.growlSound.equals(that.growlSound)) {
            return false;
         } else if (!this.hurtSound.equals(that.hurtSound)) {
            return false;
         } else if (!this.pantSound.equals(that.pantSound)) {
            return false;
         } else {
            return !this.whineSound.equals(that.whineSound) ? false : this.stepSound.equals(that.stepSound);
         }
      }
   }

   public int hashCode() {
      return Objects.hash(new Object[]{this.ambientSound, this.deathSound, this.growlSound, this.hurtSound, this.pantSound, this.whineSound, this.stepSound});
   }
}
