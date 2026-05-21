package ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.entity.tropicalfish;

import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.mapper.MappedEntity;

public interface TropicalFishPattern extends MappedEntity {
   Base getBase();

   public static enum Base {
      SMALL,
      LARGE;

      // $FF: synthetic method
      private static Base[] $values() {
         return new Base[]{SMALL, LARGE};
      }
   }
}
