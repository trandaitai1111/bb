package ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.entity.pig;

import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.mapper.AbstractMappedEntity;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.util.mappings.TypesBuilderData;
import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import java.util.Objects;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public class StaticPigSoundVariant extends AbstractMappedEntity implements PigSoundVariant {
   private final PigSoundSet adultSounds;
   private final PigSoundSet babySounds;

   public StaticPigSoundVariant(PigSoundSet adultSounds, PigSoundSet babySounds) {
      this((TypesBuilderData)null, adultSounds, babySounds);
   }

   @ApiStatus.Internal
   public StaticPigSoundVariant(@Nullable TypesBuilderData data, PigSoundSet adultSounds, PigSoundSet babySounds) {
      super(data);
      this.adultSounds = adultSounds;
      this.babySounds = babySounds;
   }

   public PigSoundVariant copy(@Nullable TypesBuilderData newData) {
      return new StaticPigSoundVariant(newData, this.adultSounds, this.babySounds);
   }

   public PigSoundSet getAdultSounds() {
      return this.adultSounds;
   }

   public PigSoundSet getBabySounds() {
      return this.babySounds;
   }

   public boolean deepEquals(@Nullable Object obj) {
      if (!(obj instanceof StaticPigSoundVariant)) {
         return false;
      } else if (!super.equals(obj)) {
         return false;
      } else {
         StaticPigSoundVariant that = (StaticPigSoundVariant)obj;
         return !this.adultSounds.equals(that.adultSounds) ? false : this.babySounds.equals(that.babySounds);
      }
   }

   public int deepHashCode() {
      return Objects.hash(new Object[]{super.hashCode(), this.adultSounds, this.babySounds});
   }
}
