package ac.grim.grimac.utils.collisions.blocks;

import ac.grim.grimac.player.GrimPlayer;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.PacketEvents;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.manager.server.ServerVersion;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.player.ClientVersion;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.world.states.WrappedBlockState;
import ac.grim.grimac.utils.collisions.datatypes.CollisionBox;
import ac.grim.grimac.utils.collisions.datatypes.CollisionFactory;
import ac.grim.grimac.utils.collisions.datatypes.ComplexCollisionBox;
import ac.grim.grimac.utils.collisions.datatypes.HexCollisionBox;
import ac.grim.grimac.utils.collisions.datatypes.SimpleCollisionBox;

public class PistonHeadCollision implements CollisionFactory {
   public CollisionBox fetch(GrimPlayer player, ClientVersion version, WrappedBlockState block, int x, int y, int z) {
      double longAmount = PacketEvents.getAPI().getServerManager().getVersion().isNewerThanOrEquals(ServerVersion.V_1_13) && block.isShort() ? (double)0.0F : (double)4.0F;
      if (version.isOlderThanOrEquals(ClientVersion.V_1_12_2) || PacketEvents.getAPI().getServerManager().getVersion().isOlderThanOrEquals(ServerVersion.V_1_12_2)) {
         longAmount = (double)4.0F;
      }

      if (version.isOlderThan(ClientVersion.V_1_9) || PacketEvents.getAPI().getServerManager().getVersion().isOlderThan(ServerVersion.V_1_9)) {
         longAmount = (double)0.0F;
      }

      ComplexCollisionBox var10000;
      switch (block.getFacing()) {
         case UP -> var10000 = new ComplexCollisionBox(2, new SimpleCollisionBox[]{new HexCollisionBox((double)0.0F, (double)12.0F, (double)0.0F, (double)16.0F, (double)16.0F, (double)16.0F), new HexCollisionBox((double)6.0F, (double)0.0F - longAmount, (double)6.0F, (double)10.0F, (double)12.0F, (double)10.0F)});
         case NORTH -> var10000 = new ComplexCollisionBox(2, new SimpleCollisionBox[]{new HexCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)16.0F, (double)16.0F, (double)4.0F), new HexCollisionBox((double)6.0F, (double)6.0F, (double)4.0F, (double)10.0F, (double)10.0F, (double)16.0F + longAmount)});
         case SOUTH -> var10000 = version.isOlderThanOrEquals(ClientVersion.V_1_8) ? new ComplexCollisionBox(2, new SimpleCollisionBox[]{new HexCollisionBox((double)0.0F, (double)0.0F, (double)12.0F, (double)16.0F, (double)16.0F, (double)16.0F), new HexCollisionBox((double)4.0F, (double)6.0F, (double)0.0F, (double)12.0F, (double)10.0F, (double)12.0F)}) : new ComplexCollisionBox(2, new SimpleCollisionBox[]{new HexCollisionBox((double)0.0F, (double)0.0F, (double)12.0F, (double)16.0F, (double)16.0F, (double)16.0F), new HexCollisionBox((double)6.0F, (double)6.0F, (double)0.0F - longAmount, (double)10.0F, (double)10.0F, (double)12.0F)});
         case WEST -> var10000 = version.isOlderThanOrEquals(ClientVersion.V_1_8) ? new ComplexCollisionBox(2, new SimpleCollisionBox[]{new HexCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)4.0F, (double)16.0F, (double)16.0F), new HexCollisionBox((double)6.0F, (double)4.0F, (double)4.0F, (double)10.0F, (double)12.0F, (double)16.0F)}) : new ComplexCollisionBox(2, new SimpleCollisionBox[]{new HexCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)4.0F, (double)16.0F, (double)16.0F), new HexCollisionBox((double)4.0F, (double)6.0F, (double)6.0F, (double)16.0F + longAmount, (double)10.0F, (double)10.0F)});
         case EAST -> var10000 = new ComplexCollisionBox(2, new SimpleCollisionBox[]{new HexCollisionBox((double)12.0F, (double)0.0F, (double)0.0F, (double)16.0F, (double)16.0F, (double)16.0F), new HexCollisionBox((double)0.0F - longAmount, (double)6.0F, (double)4.0F, (double)12.0F, (double)10.0F, (double)12.0F)});
         default -> var10000 = new ComplexCollisionBox(2, new SimpleCollisionBox[]{new HexCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)16.0F, (double)4.0F, (double)16.0F), new HexCollisionBox((double)6.0F, (double)4.0F, (double)6.0F, (double)10.0F, (double)16.0F + longAmount, (double)10.0F)});
      }

      return var10000;
   }
}
