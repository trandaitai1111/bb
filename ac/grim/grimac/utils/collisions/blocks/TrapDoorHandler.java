package ac.grim.grimac.utils.collisions.blocks;

import ac.grim.grimac.player.GrimPlayer;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.player.ClientVersion;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.world.states.WrappedBlockState;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.world.states.enums.Half;
import ac.grim.grimac.utils.collisions.datatypes.CollisionBox;
import ac.grim.grimac.utils.collisions.datatypes.CollisionFactory;
import ac.grim.grimac.utils.collisions.datatypes.NoCollisionBox;
import ac.grim.grimac.utils.collisions.datatypes.SimpleCollisionBox;

public class TrapDoorHandler implements CollisionFactory {
   public CollisionBox fetch(GrimPlayer player, ClientVersion version, WrappedBlockState block, int x, int y, int z) {
      double var2 = (double)0.1875F;
      if (block.isOpen()) {
         switch (block.getFacing()) {
            case SOUTH -> {
               return new SimpleCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)1.0F, (double)1.0F, var2, false);
            }
            case NORTH -> {
               return new SimpleCollisionBox((double)0.0F, (double)0.0F, (double)1.0F - var2, (double)1.0F, (double)1.0F, (double)1.0F, false);
            }
            case EAST -> {
               return new SimpleCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, var2, (double)1.0F, (double)1.0F, false);
            }
            case WEST -> {
               return new SimpleCollisionBox((double)1.0F - var2, (double)0.0F, (double)0.0F, (double)1.0F, (double)1.0F, (double)1.0F, false);
            }
            default -> {
               return NoCollisionBox.INSTANCE;
            }
         }
      } else {
         return block.getHalf() == Half.BOTTOM ? new SimpleCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)1.0F, var2, (double)1.0F, false) : new SimpleCollisionBox((double)0.0F, (double)1.0F - var2, (double)0.0F, (double)1.0F, (double)1.0F, (double)1.0F, false);
      }
   }
}
