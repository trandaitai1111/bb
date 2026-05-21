package ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.entity.wolfvariant;

import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.mapper.AbstractMappedEntity;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.sound.Sound;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.sound.Sounds;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.util.mappings.TypesBuilderData;
import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import java.util.Objects;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public class StaticWolfSoundVariant extends AbstractMappedEntity implements WolfSoundVariant {
   private final WolfSoundSet adultSounds;
   private final WolfSoundSet babySounds;

   /** @deprecated */
   @Deprecated
   public StaticWolfSoundVariant(Sound ambientSound, Sound deathSound, Sound growlSound, Sound hurtSound, Sound pantSound, Sound whineSound) {
      this(new WolfSoundSet(ambientSound, deathSound, growlSound, hurtSound, pantSound, whineSound, Sounds.ENTITY_WOLF_STEP));
   }

   @ApiStatus.Obsolete
   public StaticWolfSoundVariant(WolfSoundSet sounds) {
      this((TypesBuilderData)null, sounds, sounds);
   }

   public StaticWolfSoundVariant(WolfSoundSet adultSounds, WolfSoundSet babySounds) {
      this((TypesBuilderData)null, adultSounds, babySounds);
   }

   @ApiStatus.Internal
   public StaticWolfSoundVariant(@Nullable TypesBuilderData data, WolfSoundSet adultSounds, WolfSoundSet babySounds) {
      super(data);
      this.adultSounds = adultSounds;
      this.babySounds = babySounds;
   }

   public WolfSoundVariant copy(@Nullable TypesBuilderData newData) {
      return new StaticWolfSoundVariant(newData, this.adultSounds, this.babySounds);
   }

   public WolfSoundSet getAdultSounds() {
      return this.adultSounds;
   }

   public WolfSoundSet getBabySounds() {
      return this.babySounds;
   }

   public boolean deepEquals(@Nullable Object obj) {
      if (!(obj instanceof StaticWolfSoundVariant)) {
         return false;
      } else {
         StaticWolfSoundVariant that = (StaticWolfSoundVariant)obj;
         return !this.adultSounds.equals(that.adultSounds) ? false : this.babySounds.equals(that.babySounds);
      }
   }

   public int deepHashCode() {
      return Objects.hash(new Object[]{this.adultSounds, this.babySounds});
   }
}
