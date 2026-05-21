package ac.grim.grimac.utils.nmsutil;

import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.entity.type.EntityType;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.entity.type.EntityTypes;
import lombok.Generated;

public final class EntityTypeTags {
   public static final EntityTag CAN_FLOAT_WHILE_RIDDEN;

   @Generated
   private EntityTypeTags() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }

   static {
      CAN_FLOAT_WHILE_RIDDEN = new EntityTag(new EntityType[]{EntityTypes.HORSE, EntityTypes.ZOMBIE_HORSE, EntityTypes.MULE, EntityTypes.DONKEY, EntityTypes.CAMEL, EntityTypes.CAMEL_HUSK});
   }

   public static record EntityTag(EntityType... tags) {
      public boolean anyOf(EntityType tested) {
         for(EntityType type : this.tags) {
            if (tested.isInstanceOf(type)) {
               return true;
            }
         }

         return false;
      }
   }
}
