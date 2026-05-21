package ac.grim.grimac.utils.collisions.datatypes;

import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.world.states.type.StateType;

public class HexOffsetCollisionBox extends OffsetCollisionBox {
   public HexOffsetCollisionBox(StateType block, double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
      super(block, minX / (double)16.0F, minY / (double)16.0F, minZ / (double)16.0F, maxX / (double)16.0F, maxY / (double)16.0F, maxZ / (double)16.0F);
   }
}
