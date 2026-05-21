package ac.grim.grimac.utils.collisions.blocks;

import ac.grim.grimac.player.GrimPlayer;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.player.ClientVersion;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.world.states.WrappedBlockState;
import ac.grim.grimac.utils.collisions.datatypes.CollisionBox;
import ac.grim.grimac.utils.collisions.datatypes.CollisionFactory;
import ac.grim.grimac.utils.collisions.datatypes.HexCollisionBox;
import ac.grim.grimac.utils.collisions.datatypes.SimpleCollisionBox;

public class PistonBaseCollision implements CollisionFactory {
   public CollisionBox fetch(GrimPlayer player, ClientVersion version, WrappedBlockState block, int x, int y, int z) {
      if (!block.isExtended()) {
         return new SimpleCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)1.0F, (double)1.0F, (double)1.0F, true);
      } else {
         HexCollisionBox var10000;
         switch (block.getFacing()) {
            case UP -> var10000 = new HexCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)16.0F, (double)12.0F, (double)16.0F);
            case NORTH -> var10000 = new HexCollisionBox((double)0.0F, (double)0.0F, (double)4.0F, (double)16.0F, (double)16.0F, (double)16.0F);
            case SOUTH -> var10000 = new HexCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)16.0F, (double)16.0F, (double)12.0F);
            case WEST -> var10000 = new HexCollisionBox((double)4.0F, (double)0.0F, (double)0.0F, (double)16.0F, (double)16.0F, (double)16.0F);
            case EAST -> var10000 = new HexCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)12.0F, (double)16.0F, (double)16.0F);
            default -> var10000 = new HexCollisionBox((double)0.0F, (double)4.0F, (double)0.0F, (double)16.0F, (double)16.0F, (double)16.0F);
         }

         return var10000;
      }
   }
}
