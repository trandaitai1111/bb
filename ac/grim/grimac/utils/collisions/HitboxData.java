package ac.grim.grimac.utils.collisions;

import ac.grim.grimac.player.GrimPlayer;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.PacketEvents;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.manager.server.ServerVersion;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.player.ClientVersion;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.world.BlockFace;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.world.states.WrappedBlockState;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.world.states.defaulttags.BlockTags;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.world.states.enums.East;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.world.states.enums.Face;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.world.states.enums.Half;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.world.states.enums.Leaves;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.world.states.enums.North;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.world.states.enums.South;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.world.states.enums.Tilt;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.world.states.enums.West;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.world.states.type.StateType;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.world.states.type.StateTypes;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.world.states.type.StateValue;
import ac.grim.grimac.utils.collisions.blocks.connecting.DynamicHitboxFence;
import ac.grim.grimac.utils.collisions.blocks.connecting.DynamicHitboxPane;
import ac.grim.grimac.utils.collisions.blocks.connecting.DynamicHitboxWall;
import ac.grim.grimac.utils.collisions.datatypes.CollisionBox;
import ac.grim.grimac.utils.collisions.datatypes.ComplexCollisionBox;
import ac.grim.grimac.utils.collisions.datatypes.HexCollisionBox;
import ac.grim.grimac.utils.collisions.datatypes.HexOffsetCollisionBox;
import ac.grim.grimac.utils.collisions.datatypes.HitBoxFactory;
import ac.grim.grimac.utils.collisions.datatypes.NoCollisionBox;
import ac.grim.grimac.utils.collisions.datatypes.OffsetCollisionBox;
import ac.grim.grimac.utils.collisions.datatypes.SimpleCollisionBox;
import ac.grim.grimac.utils.lists.ArrayUtils;
import ac.grim.grimac.utils.nmsutil.Materials;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public enum HitboxData implements HitBoxFactory {
   VINE((player, item, version, datax, isTargetBlock, x, y, z) -> {
      ComplexCollisionBox boxes = new ComplexCollisionBox(5);
      if (datax.getWest() == West.TRUE) {
         boxes.add(new HexCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)1.0F, (double)16.0F, (double)16.0F));
      }

      if (datax.getEast() == East.TRUE) {
         boxes.add(new HexCollisionBox((double)15.0F, (double)0.0F, (double)0.0F, (double)16.0F, (double)16.0F, (double)16.0F));
      }

      if (datax.getNorth() == North.TRUE) {
         boxes.add(new HexCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)16.0F, (double)16.0F, (double)1.0F));
      }

      if (datax.getSouth() == South.TRUE) {
         boxes.add(new HexCollisionBox((double)0.0F, (double)0.0F, (double)15.0F, (double)16.0F, (double)16.0F, (double)16.0F));
      }

      if (player.getClientVersion().isOlderThanOrEquals(ClientVersion.V_1_12_2) && boxes.size() > 1) {
         return new SimpleCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)1.0F, (double)1.0F, (double)1.0F, true);
      } else {
         if (PacketEvents.getAPI().getServerManager().getVersion().isNewerThanOrEquals(ServerVersion.V_1_13) && datax.isUp()) {
            boxes.add(new HexCollisionBox((double)0.0F, (double)15.0F, (double)0.0F, (double)16.0F, (double)16.0F, (double)16.0F));
         }

         return boxes;
      }
   }, new StateType[]{StateTypes.VINE}),
   RAILS((player, item, version, datax, isTargetBlock, x, y, z) -> {
      Object var10000;
      switch (datax.getShape()) {
         case ASCENDING_NORTH:
         case ASCENDING_SOUTH:
         case ASCENDING_EAST:
         case ASCENDING_WEST:
            if (version.isOlderThan(ClientVersion.V_1_8)) {
               StateType railType = datax.getType();
               var10000 = railType != StateTypes.ACTIVATOR_RAIL && (railType != StateTypes.POWERED_RAIL || !datax.isPowered()) ? new SimpleCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)1.0F, (double)0.625F, (double)1.0F, false) : new SimpleCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)1.0F, (double)0.125F, (double)1.0F, false);
            } else {
               var10000 = version.isOlderThan(ClientVersion.V_1_9) ? new SimpleCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)1.0F, (double)0.625F, (double)1.0F, false) : (version.isNewerThanOrEquals(ClientVersion.V_1_9) && version.isOlderThan(ClientVersion.V_1_10) ? new SimpleCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)1.0F, (double)0.15625F, (double)1.0F, false) : (version.isOlderThan(ClientVersion.V_1_11) ? new SimpleCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)1.0F, (double)1.0F, (double)1.0F, true) : new HexCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)16.0F, (double)8.0F, (double)16.0F)));
            }
            break;
         default:
            var10000 = new HexCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)16.0F, (double)2.0F, (double)16.0F);
      }

      return (CollisionBox)var10000;
   }, (StateType[])BlockTags.RAILS.getStates().toArray(new StateType[0])),
   END_PORTAL((player, item, version, datax, isTargetBlock, x, y, z) -> {
      if (version.isOlderThan(ClientVersion.V_1_9)) {
         return new SimpleCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)1.0F, (double)0.0625F, (double)1.0F);
      } else {
         return (CollisionBox)(version.isOlderThan(ClientVersion.V_1_17) ? new SimpleCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)1.0F, (double)0.75F, (double)1.0F) : new HexCollisionBox((double)0.0F, (double)6.0F, (double)0.0F, (double)16.0F, (double)12.0F, (double)16.0F));
      }
   }, new StateType[]{StateTypes.END_PORTAL}),
   FENCE_GATE((player, item, version, datax, isTargetBlock, x, y, z) -> {
      boolean isXAxis = datax.getFacing() == BlockFace.WEST || datax.getFacing() == BlockFace.EAST;
      boolean isInWall;
      if (isXAxis) {
         boolean zPosWall = Materials.isWall(player.compensatedWorld.getBlockType((double)x, (double)y, (double)(z + 1)));
         boolean zNegWall = Materials.isWall(player.compensatedWorld.getBlockType((double)x, (double)y, (double)(z - 1)));
         isInWall = zPosWall || zNegWall;
      } else {
         boolean xPosWall = Materials.isWall(player.compensatedWorld.getBlockType((double)(x + 1), (double)y, (double)z));
         boolean xNegWall = Materials.isWall(player.compensatedWorld.getBlockType((double)(x - 1), (double)y, (double)z));
         isInWall = xPosWall || xNegWall;
      }

      if (isInWall) {
         return isXAxis ? new HexCollisionBox((double)6.0F, (double)0.0F, (double)0.0F, (double)10.0F, (double)13.0F, (double)16.0F) : new HexCollisionBox((double)0.0F, (double)0.0F, (double)6.0F, (double)16.0F, (double)13.0F, (double)10.0F);
      } else {
         return isXAxis ? new HexCollisionBox((double)6.0F, (double)0.0F, (double)0.0F, (double)10.0F, (double)16.0F, (double)16.0F) : new HexCollisionBox((double)0.0F, (double)0.0F, (double)6.0F, (double)16.0F, (double)16.0F, (double)10.0F);
      }
   }, (StateType[])BlockTags.FENCE_GATES.getStates().toArray(new StateType[0])),
   FENCE(new DynamicHitboxFence(), (StateType[])BlockTags.FENCES.getStates().toArray(new StateType[0])),
   PANE(new DynamicHitboxPane(), (StateType[])Materials.getPanes().toArray(new StateType[0])),
   LEVER((player, item, version, datax, isTargetBlock, x, y, z) -> {
      Face face = datax.getFace();
      BlockFace facing = datax.getFacing();
      if (version.isOlderThan(ClientVersion.V_1_13)) {
         double f = (double)0.1875F;
         switch (face) {
            case WALL:
               switch (facing) {
                  case SOUTH -> {
                     return new SimpleCollisionBox((double)0.5F - f, 0.2, (double)0.0F, (double)0.5F + f, 0.8, f * (double)2.0F, false);
                  }
                  case WEST -> {
                     return new SimpleCollisionBox((double)1.0F - f * (double)2.0F, 0.2, (double)0.5F - f, (double)1.0F, 0.8, (double)0.5F + f, false);
                  }
                  case NORTH -> {
                     return new SimpleCollisionBox((double)0.5F - f, 0.2, (double)1.0F - f * (double)2.0F, (double)0.5F + f, 0.8, (double)1.0F, false);
                  }
                  case EAST -> {
                     return new SimpleCollisionBox((double)0.0F, 0.2, (double)0.5F - f, f * (double)2.0F, 0.8, (double)0.5F + f, false);
                  }
               }
            case CEILING:
               return new SimpleCollisionBox((double)0.25F, 0.4, (double)0.25F, (double)0.75F, (double)1.0F, (double)0.75F, false);
            case FLOOR:
               return new SimpleCollisionBox((double)0.25F, (double)0.0F, (double)0.25F, (double)0.75F, 0.6, (double)0.75F, false);
         }
      }

      SimpleCollisionBox var10000;
      switch (face) {
         case WALL:
            switch (facing) {
               case SOUTH:
                  var10000 = new SimpleCollisionBox((double)0.3125F, (double)0.25F, (double)0.0F, (double)0.6875F, (double)0.75F, (double)0.375F, false);
                  return var10000;
               case WEST:
                  var10000 = new SimpleCollisionBox((double)0.625F, (double)0.25F, (double)0.3125F, (double)1.0F, (double)0.75F, (double)0.6875F, false);
                  return var10000;
               case NORTH:
               default:
                  var10000 = new SimpleCollisionBox((double)0.3125F, (double)0.25F, (double)0.625F, (double)0.6875F, (double)0.75F, (double)1.0F, false);
                  return var10000;
               case EAST:
                  var10000 = new SimpleCollisionBox((double)0.0F, (double)0.25F, (double)0.3125F, (double)0.375F, (double)0.75F, (double)0.6875F, false);
                  return var10000;
            }
         case FLOOR:
            var10000 = facing != BlockFace.EAST && facing != BlockFace.WEST ? new SimpleCollisionBox((double)0.3125F, (double)0.0F, (double)0.25F, (double)0.6875F, (double)0.375F, (double)0.75F, false) : new SimpleCollisionBox((double)0.25F, (double)0.0F, (double)0.3125F, (double)0.75F, (double)0.375F, (double)0.6875F, false);
            break;
         default:
            var10000 = facing != BlockFace.EAST && facing != BlockFace.WEST ? new SimpleCollisionBox((double)0.3125F, (double)0.625F, (double)0.25F, (double)0.6875F, (double)1.0F, (double)0.75F, false) : new SimpleCollisionBox((double)0.25F, (double)0.625F, (double)0.3125F, (double)0.75F, (double)1.0F, (double)0.6875F, false);
      }

      return var10000;
   }, new StateType[]{StateTypes.LEVER}),
   BUTTON((player, item, version, datax, isTargetBlock, x, y, z) -> {
      Face face = datax.getFace();
      BlockFace facing = datax.getFacing();
      boolean powered = datax.isPowered();
      if (version.isOlderThan(ClientVersion.V_1_13)) {
         double f2 = (double)((float)(datax.isPowered() ? 1 : 2)) / (double)16.0F;
         switch (face) {
            case WALL:
               switch (facing) {
                  case SOUTH -> {
                     return new SimpleCollisionBox((double)0.3125F, (double)0.375F, (double)0.0F, (double)0.6875F, (double)0.625F, f2, false);
                  }
                  case WEST -> {
                     return new SimpleCollisionBox((double)1.0F - f2, (double)0.375F, (double)0.3125F, (double)1.0F, (double)0.625F, (double)0.6875F, false);
                  }
                  case NORTH -> {
                     return new SimpleCollisionBox((double)0.3125F, (double)0.375F, (double)1.0F - f2, (double)0.6875F, (double)0.625F, (double)1.0F, false);
                  }
                  case EAST -> {
                     return new SimpleCollisionBox((double)0.0F, (double)0.375F, (double)0.3125F, f2, (double)0.625F, (double)0.6875F, false);
                  }
               }
            case CEILING:
               return new SimpleCollisionBox((double)0.3125F, (double)1.0F - f2, (double)0.375F, (double)0.6875F, (double)1.0F, (double)0.625F, false);
            case FLOOR:
               return new SimpleCollisionBox((double)0.3125F, (double)0.0F, (double)0.375F, (double)0.6875F, (double)0.0F + f2, (double)0.625F, false);
         }
      }

      switch (face) {
         case WALL:
            Object var10000;
            switch (facing) {
               case SOUTH:
                  var10000 = powered ? new HexCollisionBox((double)5.0F, (double)6.0F, (double)0.0F, (double)11.0F, (double)10.0F, (double)1.0F) : new HexCollisionBox((double)5.0F, (double)6.0F, (double)0.0F, (double)11.0F, (double)10.0F, (double)2.0F);
                  break;
               case WEST:
                  var10000 = powered ? new HexCollisionBox((double)15.0F, (double)6.0F, (double)5.0F, (double)16.0F, (double)10.0F, (double)11.0F) : new HexCollisionBox((double)14.0F, (double)6.0F, (double)5.0F, (double)16.0F, (double)10.0F, (double)11.0F);
                  break;
               case NORTH:
               case UP:
               case DOWN:
                  var10000 = powered ? new HexCollisionBox((double)5.0F, (double)6.0F, (double)15.0F, (double)11.0F, (double)10.0F, (double)16.0F) : new HexCollisionBox((double)5.0F, (double)6.0F, (double)14.0F, (double)11.0F, (double)10.0F, (double)16.0F);
                  break;
               case EAST:
                  var10000 = powered ? new HexCollisionBox((double)0.0F, (double)6.0F, (double)5.0F, (double)1.0F, (double)10.0F, (double)11.0F) : new HexCollisionBox((double)0.0F, (double)6.0F, (double)5.0F, (double)2.0F, (double)10.0F, (double)11.0F);
                  break;
               default:
                  var10000 = NoCollisionBox.INSTANCE;
            }

            return (CollisionBox)var10000;
         case CEILING:
            if (player.getClientVersion().isOlderThan(ClientVersion.V_1_8)) {
               return LEVER.dynamic.fetch(player, item, version, datax, isTargetBlock, x, y, z);
            } else {
               if (facing != BlockFace.EAST && facing != BlockFace.WEST) {
                  return powered ? new HexCollisionBox((double)5.0F, (double)15.0F, (double)6.0F, (double)11.0F, (double)16.0F, (double)10.0F) : new HexCollisionBox((double)5.0F, (double)14.0F, (double)6.0F, (double)11.0F, (double)16.0F, (double)10.0F);
               }

               return powered ? new HexCollisionBox((double)6.0F, (double)15.0F, (double)5.0F, (double)10.0F, (double)16.0F, (double)11.0F) : new HexCollisionBox((double)6.0F, (double)14.0F, (double)5.0F, (double)10.0F, (double)16.0F, (double)11.0F);
            }
         case FLOOR:
            if (player.getClientVersion().isOlderThan(ClientVersion.V_1_8)) {
               return LEVER.dynamic.fetch(player, item, version, datax, isTargetBlock, x, y, z);
            } else {
               if (facing != BlockFace.EAST && facing != BlockFace.WEST) {
                  return powered ? new HexCollisionBox((double)5.0F, (double)0.0F, (double)6.0F, (double)11.0F, (double)1.0F, (double)10.0F) : new HexCollisionBox((double)5.0F, (double)0.0F, (double)6.0F, (double)11.0F, (double)2.0F, (double)10.0F);
               }

               return powered ? new HexCollisionBox((double)6.0F, (double)0.0F, (double)5.0F, (double)10.0F, (double)1.0F, (double)11.0F) : new HexCollisionBox((double)6.0F, (double)0.0F, (double)5.0F, (double)10.0F, (double)2.0F, (double)11.0F);
            }
         default:
            throw new IllegalStateException();
      }
   }, (StateType[])BlockTags.BUTTONS.getStates().toArray(new StateType[0])),
   WALL(new DynamicHitboxWall(), (StateType[])BlockTags.WALLS.getStates().toArray(new StateType[0])),
   WALL_SIGN((player, item, version, datax, isTargetBlock, x, y, z) -> {
      Object var10000;
      switch (datax.getFacing()) {
         case SOUTH -> var10000 = new HexCollisionBox((double)0.0F, (double)4.5F, (double)0.0F, (double)16.0F, (double)12.5F, (double)2.0F);
         case WEST -> var10000 = new HexCollisionBox((double)14.0F, (double)4.5F, (double)0.0F, (double)16.0F, (double)12.5F, (double)16.0F);
         case NORTH -> var10000 = new HexCollisionBox((double)0.0F, (double)4.5F, (double)14.0F, (double)16.0F, (double)12.5F, (double)16.0F);
         case EAST -> var10000 = new HexCollisionBox((double)0.0F, (double)4.5F, (double)0.0F, (double)2.0F, (double)12.5F, (double)16.0F);
         default -> var10000 = NoCollisionBox.INSTANCE;
      }

      return (CollisionBox)var10000;
   }, (StateType[])BlockTags.WALL_SIGNS.getStates().toArray(new StateType[0])),
   CEILING_HANGING_SIGNS((player, item, version, datax, isTargetBlock, x, y, z) -> {
      HexCollisionBox var10000;
      switch (datax.getRotation()) {
         case 0:
         case 8:
            var10000 = new HexCollisionBox((double)1.0F, (double)0.0F, (double)7.0F, (double)15.0F, (double)10.0F, (double)9.0F);
            break;
         case 4:
         case 12:
            var10000 = new HexCollisionBox((double)7.0F, (double)0.0F, (double)1.0F, (double)9.0F, (double)10.0F, (double)15.0F);
            break;
         default:
            var10000 = new HexCollisionBox((double)3.0F, (double)0.0F, (double)3.0F, (double)13.0F, (double)16.0F, (double)13.0F);
      }

      return var10000;
   }, (StateType[])BlockTags.CEILING_HANGING_SIGNS.getStates().toArray(new StateType[0])),
   WALL_HANGING_SIGN((player, item, version, datax, isTargetBlock, x, y, z) -> {
      ComplexCollisionBox var10000;
      switch (datax.getFacing()) {
         case SOUTH:
         case NORTH:
            var10000 = new ComplexCollisionBox(2, new SimpleCollisionBox[]{new HexCollisionBox((double)0.0F, (double)14.0F, (double)6.0F, (double)16.0F, (double)16.0F, (double)10.0F), new HexCollisionBox((double)1.0F, (double)0.0F, (double)7.0F, (double)15.0F, (double)10.0F, (double)9.0F)});
            break;
         default:
            var10000 = new ComplexCollisionBox(2, new SimpleCollisionBox[]{new HexCollisionBox((double)6.0F, (double)14.0F, (double)0.0F, (double)10.0F, (double)16.0F, (double)16.0F), new HexCollisionBox((double)7.0F, (double)0.0F, (double)1.0F, (double)9.0F, (double)10.0F, (double)15.0F)});
      }

      return var10000;
   }, (StateType[])BlockTags.WALL_HANGING_SIGNS.getStates().toArray(new StateType[0])),
   STANDING_SIGN((player, item, version, datax, isTargetBlock, x, y, z) -> new HexCollisionBox((double)4.0F, (double)0.0F, (double)4.0F, (double)12.0F, (double)16.0F, (double)12.0F), (StateType[])BlockTags.STANDING_SIGNS.getStates().toArray(new StateType[0])),
   SAPLING(new HexCollisionBox((double)2.0F, (double)0.0F, (double)2.0F, (double)14.0F, (double)12.0F, (double)14.0F), (StateType[])BlockTags.SAPLINGS.getStates().stream().filter((s) -> s != StateTypes.AZALEA && s != StateTypes.FLOWERING_AZALEA).toArray((x$0) -> new StateType[x$0])),
   ROOTS(new HexCollisionBox((double)2.0F, (double)0.0F, (double)2.0F, (double)14.0F, (double)13.0F, (double)14.0F), new StateType[]{StateTypes.WARPED_ROOTS, StateTypes.CRIMSON_ROOTS}),
   BANNER(new HexCollisionBox((double)4.0F, (double)0.0F, (double)4.0F, (double)12.0F, (double)16.0F, (double)12.0F), new StateType[]{StateTypes.WHITE_BANNER, StateTypes.ORANGE_BANNER, StateTypes.MAGENTA_BANNER, StateTypes.LIGHT_BLUE_BANNER, StateTypes.YELLOW_BANNER, StateTypes.LIME_BANNER, StateTypes.PINK_BANNER, StateTypes.GRAY_BANNER, StateTypes.LIGHT_GRAY_BANNER, StateTypes.CYAN_BANNER, StateTypes.PURPLE_BANNER, StateTypes.BLUE_BANNER, StateTypes.BROWN_BANNER, StateTypes.GREEN_BANNER, StateTypes.RED_BANNER, StateTypes.BLACK_BANNER}),
   WALL_BANNER((player, item, version, datax, isTargetBlock, x, y, z) -> {
      if (version.isOlderThan(ClientVersion.V_1_8)) {
         return WALL_SIGN.dynamic.fetch(player, item, version, datax, isTargetBlock, x, y, z);
      } else {
         HexCollisionBox var10000;
         switch (datax.getFacing()) {
            case SOUTH -> var10000 = new HexCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)16.0F, (double)12.5F, (double)2.0F);
            case WEST -> var10000 = new HexCollisionBox((double)14.0F, (double)0.0F, (double)0.0F, (double)16.0F, (double)12.5F, (double)16.0F);
            case NORTH -> var10000 = new HexCollisionBox((double)0.0F, (double)0.0F, (double)14.0F, (double)16.0F, (double)12.5F, (double)16.0F);
            case EAST -> var10000 = new HexCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)2.0F, (double)12.5F, (double)16.0F);
            default -> throw new IllegalStateException("Impossible Banner Facing State; Something very wrong is going on");
         }

         return var10000;
      }
   }, new StateType[]{StateTypes.WHITE_WALL_BANNER, StateTypes.ORANGE_WALL_BANNER, StateTypes.MAGENTA_WALL_BANNER, StateTypes.LIGHT_BLUE_WALL_BANNER, StateTypes.YELLOW_WALL_BANNER, StateTypes.LIME_WALL_BANNER, StateTypes.PINK_WALL_BANNER, StateTypes.GRAY_WALL_BANNER, StateTypes.LIGHT_GRAY_WALL_BANNER, StateTypes.CYAN_WALL_BANNER, StateTypes.PURPLE_WALL_BANNER, StateTypes.BLUE_WALL_BANNER, StateTypes.BROWN_WALL_BANNER, StateTypes.GREEN_WALL_BANNER, StateTypes.RED_WALL_BANNER, StateTypes.BLACK_WALL_BANNER}),
   BREWING_STAND((player, item, version, block, isTargetBlock, x, y, z) -> {
      if (version.isOlderThan(ClientVersion.V_1_13)) {
         return (CollisionBox)(isTargetBlock && block.getType() == StateTypes.BREWING_STAND && player.getClientVersion().equals(ClientVersion.V_1_8) ? new ComplexCollisionBox(2, new SimpleCollisionBox[]{new SimpleCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)1.0F, (double)0.125F, (double)1.0F), new SimpleCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)1.0F, (double)1.0F, (double)1.0F, true)}) : new SimpleCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)1.0F, (double)0.125F, (double)1.0F));
      } else {
         return new ComplexCollisionBox(2, new SimpleCollisionBox[]{new HexCollisionBox((double)1.0F, (double)0.0F, (double)1.0F, (double)15.0F, (double)2.0F, (double)15.0F), new SimpleCollisionBox((double)0.4375F, (double)0.0F, (double)0.4375F, (double)0.5625F, (double)0.875F, (double)0.5625F, false)});
      }
   }, new StateType[]{StateTypes.BREWING_STAND}),
   SMALL_FLOWER((player, item, version, datax, isTargetBlock, x, y, z) -> (CollisionBox)(player.getClientVersion().isOlderThan(ClientVersion.V_1_13) ? new SimpleCollisionBox((double)0.3125F, (double)0.0F, (double)0.3125F, (double)0.6875F, (double)0.625F, (double)0.6875F) : new OffsetCollisionBox(datax.getType(), (double)0.3125F, (double)0.0F, (double)0.3125F, (double)0.6875F, (double)0.625F, (double)0.6875F)), (StateType[])BlockTags.SMALL_FLOWERS.getStates().toArray(new StateType[0])),
   TALL_FLOWERS(new SimpleCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)1.0F, (double)1.0F, (double)1.0F, true), (StateType[])BlockTags.TALL_FLOWERS.getStates().toArray(new StateType[0])),
   FIRE((player, item, version, datax, isTargetBlock, x, y, z) -> {
      if (version.isNewerThanOrEquals(ClientVersion.V_1_16)) {
         ComplexCollisionBox boxes = new ComplexCollisionBox(5);
         if (datax.getWest() == West.TRUE) {
            boxes.add(new HexCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)1.0F, (double)16.0F, (double)16.0F));
         }

         if (datax.getEast() == East.TRUE) {
            boxes.add(new HexCollisionBox((double)15.0F, (double)0.0F, (double)0.0F, (double)16.0F, (double)16.0F, (double)16.0F));
         }

         if (datax.getNorth() == North.TRUE) {
            boxes.add(new HexCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)16.0F, (double)16.0F, (double)1.0F));
         }

         if (datax.getSouth() == South.TRUE) {
            boxes.add(new HexCollisionBox((double)0.0F, (double)0.0F, (double)15.0F, (double)16.0F, (double)16.0F, (double)16.0F));
         }

         if (datax.hasProperty(StateValue.UP) && datax.isUp()) {
            boxes.add(new HexCollisionBox((double)0.0F, (double)15.0F, (double)0.0F, (double)16.0F, (double)16.0F, (double)16.0F));
         }

         return (CollisionBox)(boxes.isNull() ? new HexCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)16.0F, (double)1.0F, (double)16.0F) : boxes);
      } else {
         return NoCollisionBox.INSTANCE;
      }
   }, (StateType[])BlockTags.FIRE.getStates().toArray(new StateType[0])),
   HONEY_BLOCK(new SimpleCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)1.0F, (double)1.0F, (double)1.0F, true), new StateType[]{StateTypes.HONEY_BLOCK}),
   POWDER_SNOW(new SimpleCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)1.0F, (double)1.0F, (double)1.0F, true), new StateType[]{StateTypes.POWDER_SNOW}),
   SOUL_SAND(new SimpleCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)1.0F, (double)1.0F, (double)1.0F, true), new StateType[]{StateTypes.SOUL_SAND}),
   CACTUS((player, item, version, datax, isTargetBlock, x, y, z) -> (CollisionBox)(version.isOlderThan(ClientVersion.V_1_13) ? new SimpleCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)1.0F, (double)1.0F, (double)1.0F, true) : new HexCollisionBox((double)1.0F, (double)0.0F, (double)1.0F, (double)15.0F, (double)16.0F, (double)15.0F)), new StateType[]{StateTypes.CACTUS}),
   SNOW((player, item, version, datax, isTargetBlock, x, y, z) -> new SimpleCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)1.0F, (double)datax.getLayers() * (double)0.125F, (double)1.0F), new StateType[]{StateTypes.SNOW}),
   LECTERN_BLOCK((player, item, version, datax, isTargetBlock, x, y, z) -> {
      ComplexCollisionBox common = new ComplexCollisionBox(5, new SimpleCollisionBox[]{new HexCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)16.0F, (double)2.0F, (double)16.0F), new HexCollisionBox((double)4.0F, (double)2.0F, (double)4.0F, (double)12.0F, (double)14.0F, (double)12.0F)});
      if (datax.getFacing() == BlockFace.WEST) {
         common.add(new HexCollisionBox((double)1.0F, (double)10.0F, (double)0.0F, 5.333333, (double)14.0F, (double)16.0F));
         common.add(new HexCollisionBox(5.333333, (double)12.0F, (double)0.0F, 9.666667, (double)16.0F, (double)16.0F));
         common.add(new HexCollisionBox(9.666667, (double)14.0F, (double)0.0F, (double)14.0F, (double)18.0F, (double)16.0F));
      } else if (datax.getFacing() == BlockFace.NORTH) {
         common.add(new HexCollisionBox((double)0.0F, (double)10.0F, (double)1.0F, (double)16.0F, (double)14.0F, 5.333333));
         common.add(new HexCollisionBox((double)0.0F, (double)12.0F, 5.333333, (double)16.0F, (double)16.0F, 9.666667));
         common.add(new HexCollisionBox((double)0.0F, (double)14.0F, 9.666667, (double)16.0F, (double)18.0F, (double)14.0F));
      } else if (datax.getFacing() == BlockFace.EAST) {
         common.add(new HexCollisionBox(10.666667, (double)10.0F, (double)0.0F, (double)15.0F, (double)14.0F, (double)16.0F));
         common.add(new HexCollisionBox(6.333333, (double)12.0F, (double)0.0F, 10.666667, (double)16.0F, (double)16.0F));
         common.add(new HexCollisionBox((double)2.0F, (double)14.0F, (double)0.0F, 6.333333, (double)18.0F, (double)16.0F));
      } else {
         common.add(new HexCollisionBox((double)0.0F, (double)10.0F, 10.666667, (double)16.0F, (double)14.0F, (double)15.0F));
         common.add(new HexCollisionBox((double)0.0F, (double)12.0F, 6.333333, (double)16.0F, (double)16.0F, 10.666667));
         common.add(new HexCollisionBox((double)0.0F, (double)14.0F, (double)2.0F, (double)16.0F, (double)18.0F, 6.333333));
      }

      return common;
   }, new StateType[]{StateTypes.LECTERN}),
   GLOW_LICHEN_SCULK_VEIN((player, item, version, datax, isTargetBlock, x, y, z) -> {
      if (version.isNewerThan(ClientVersion.V_1_16_4)) {
         ComplexCollisionBox box = new ComplexCollisionBox(6);
         if (datax.isUp()) {
            box.add(new HexCollisionBox((double)0.0F, (double)15.0F, (double)0.0F, (double)16.0F, (double)16.0F, (double)16.0F));
         }

         if (datax.isDown()) {
            box.add(new HexCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)16.0F, (double)1.0F, (double)16.0F));
         }

         if (datax.getWest() == West.TRUE) {
            box.add(new HexCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)1.0F, (double)16.0F, (double)16.0F));
         }

         if (datax.getEast() == East.TRUE) {
            box.add(new HexCollisionBox((double)15.0F, (double)0.0F, (double)0.0F, (double)16.0F, (double)16.0F, (double)16.0F));
         }

         if (datax.getNorth() == North.TRUE) {
            box.add(new HexCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)16.0F, (double)16.0F, (double)1.0F));
         }

         if (datax.getSouth() == South.TRUE) {
            box.add(new HexCollisionBox((double)0.0F, (double)0.0F, (double)15.0F, (double)16.0F, (double)16.0F, (double)16.0F));
         }

         return box;
      } else {
         return NoCollisionBox.INSTANCE;
      }
   }, new StateType[]{StateTypes.GLOW_LICHEN, StateTypes.SCULK_VEIN, StateTypes.RESIN_CLUMP}),
   SPORE_BLOSSOM((player, item, version, datax, isTargetBlock, x, y, z) -> (CollisionBox)(version.isNewerThan(ClientVersion.V_1_16_4) ? new HexCollisionBox((double)2.0F, (double)13.0F, (double)2.0F, (double)14.0F, (double)16.0F, (double)14.0F) : new SimpleCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)1.0F, (double)1.0F, (double)1.0F, true)), new StateType[]{StateTypes.SPORE_BLOSSOM}),
   PITCHER_CROP((player, item, version, datax, isTargetBlock, x, y, z) -> {
      if (version.isNewerThan(ClientVersion.V_1_19_4)) {
         SimpleCollisionBox FULL_UPPER_SHAPE = new HexCollisionBox((double)3.0F, (double)0.0F, (double)3.0F, (double)13.0F, (double)15.0F, (double)13.0F);
         SimpleCollisionBox FULL_LOWER_SHAPE = new HexCollisionBox((double)3.0F, (double)-1.0F, (double)3.0F, (double)13.0F, (double)16.0F, (double)13.0F);
         SimpleCollisionBox COLLISION_SHAPE_BULB = new HexCollisionBox((double)5.0F, (double)-1.0F, (double)5.0F, (double)11.0F, (double)3.0F, (double)11.0F);
         new HexCollisionBox((double)3.0F, (double)-1.0F, (double)3.0F, (double)13.0F, (double)5.0F, (double)13.0F);
         SimpleCollisionBox[] UPPER_SHAPE_BY_AGE = new SimpleCollisionBox[]{new HexCollisionBox((double)3.0F, (double)0.0F, (double)3.0F, (double)13.0F, (double)11.0F, (double)13.0F), FULL_UPPER_SHAPE};
         SimpleCollisionBox[] LOWER_SHAPE_BY_AGE = new SimpleCollisionBox[]{COLLISION_SHAPE_BULB, new HexCollisionBox((double)3.0F, (double)-1.0F, (double)3.0F, (double)13.0F, (double)14.0F, (double)13.0F), FULL_LOWER_SHAPE, FULL_LOWER_SHAPE, FULL_LOWER_SHAPE};
         return datax.getHalf() == Half.UPPER ? UPPER_SHAPE_BY_AGE[Math.min(Math.abs(4 - (datax.getAge() + 1)), UPPER_SHAPE_BY_AGE.length - 1)] : LOWER_SHAPE_BY_AGE[datax.getAge()];
      } else {
         return new SimpleCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)1.0F, (double)1.0F, (double)1.0F, true);
      }
   }, new StateType[]{StateTypes.PITCHER_CROP}),
   WHEAT_BEETROOTS((player, item, version, datax, isTargetBlock, x, y, z) -> new HexCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)16.0F, (double)((datax.getAge() + 1) * 2), (double)16.0F), new StateType[]{StateTypes.WHEAT, StateTypes.BEETROOTS}),
   CARROT_POTATOES((player, item, version, datax, isTargetBlock, x, y, z) -> new HexCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)16.0F, (double)(datax.getAge() + 2), (double)16.0F), new StateType[]{StateTypes.CARROTS, StateTypes.POTATOES}),
   NETHER_WART((player, item, version, datax, isTargetBlock, x, y, z) -> new HexCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)16.0F, (double)(5 + datax.getAge() * 3), (double)16.0F), new StateType[]{StateTypes.NETHER_WART}),
   ATTACHED_PUMPKIN_STEM((player, item, version, datax, isTargetBlock, x, y, z) -> {
      if (version.isOlderThan(ClientVersion.V_1_13)) {
         return new HexCollisionBox((double)7.0F, (double)0.0F, (double)7.0F, (double)9.0F, (double)16.0F, (double)9.0F);
      } else {
         HexCollisionBox var10000;
         switch (datax.getFacing()) {
            case SOUTH -> var10000 = new HexCollisionBox((double)6.0F, (double)0.0F, (double)6.0F, (double)10.0F, (double)10.0F, (double)16.0F);
            case WEST -> var10000 = new HexCollisionBox((double)0.0F, (double)0.0F, (double)6.0F, (double)10.0F, (double)10.0F, (double)10.0F);
            case NORTH -> var10000 = new HexCollisionBox((double)6.0F, (double)0.0F, (double)0.0F, (double)10.0F, (double)10.0F, (double)10.0F);
            default -> var10000 = new HexCollisionBox((double)6.0F, (double)0.0F, (double)6.0F, (double)16.0F, (double)10.0F, (double)10.0F);
         }

         return var10000;
      }
   }, new StateType[]{StateTypes.ATTACHED_MELON_STEM, StateTypes.ATTACHED_PUMPKIN_STEM}),
   PUMPKIN_STEM((player, item, version, datax, isTargetBlock, x, y, z) -> new HexCollisionBox((double)7.0F, (double)0.0F, (double)7.0F, (double)9.0F, (double)(2 * (datax.getAge() + 1)), (double)9.0F), new StateType[]{StateTypes.PUMPKIN_STEM, StateTypes.MELON_STEM}),
   COCOA_BEANS((player, item, version, datax, isTargetBlock, x, y, z) -> CollisionData.getCocoa(version, datax.getAge(), datax.getFacing()), new StateType[]{StateTypes.COCOA}),
   REDSTONE_WIRE(NoCollisionBox.INSTANCE, new StateType[]{StateTypes.REDSTONE_WIRE}),
   SWEET_BERRY((player, item, version, datax, isTargetBlock, x, y, z) -> {
      if (datax.getAge() == 0) {
         return new HexCollisionBox((double)3.0F, (double)0.0F, (double)3.0F, (double)13.0F, (double)8.0F, (double)13.0F);
      } else {
         return (CollisionBox)(datax.getAge() < 3 ? new HexCollisionBox((double)1.0F, (double)0.0F, (double)1.0F, (double)15.0F, (double)16.0F, (double)15.0F) : new SimpleCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)1.0F, (double)1.0F, (double)1.0F, true));
      }
   }, new StateType[]{StateTypes.SWEET_BERRY_BUSH}),
   CORAL_PLANTS(new HexCollisionBox((double)2.0F, (double)0.0F, (double)2.0F, (double)14.0F, (double)15.0F, (double)14.0F), ArrayUtils.combine(BlockTags.CORAL_PLANTS.getStates(), StateTypes.DEAD_TUBE_CORAL, StateTypes.DEAD_BRAIN_CORAL, StateTypes.DEAD_BUBBLE_CORAL, StateTypes.DEAD_FIRE_CORAL, StateTypes.DEAD_HORN_CORAL)),
   CORAL_FAN(new HexCollisionBox((double)2.0F, (double)0.0F, (double)2.0F, (double)14.0F, (double)4.0F, (double)14.0F), new StateType[]{StateTypes.TUBE_CORAL_FAN, StateTypes.BRAIN_CORAL_FAN, StateTypes.BUBBLE_CORAL_FAN, StateTypes.FIRE_CORAL_FAN, StateTypes.HORN_CORAL_FAN, StateTypes.DEAD_TUBE_CORAL_FAN, StateTypes.DEAD_BRAIN_CORAL_FAN, StateTypes.DEAD_BUBBLE_CORAL_FAN, StateTypes.DEAD_FIRE_CORAL_FAN, StateTypes.DEAD_HORN_CORAL_FAN}),
   CORAL_WALL_FAN((player, item, version, datax, isTargetBlock, x, y, z) -> {
      HexCollisionBox var10000;
      switch (datax.getFacing()) {
         case SOUTH -> var10000 = new HexCollisionBox((double)0.0F, (double)4.0F, (double)0.0F, (double)16.0F, (double)12.0F, (double)11.0F);
         case WEST -> var10000 = new HexCollisionBox((double)5.0F, (double)4.0F, (double)0.0F, (double)16.0F, (double)12.0F, (double)16.0F);
         case NORTH -> var10000 = new HexCollisionBox((double)0.0F, (double)4.0F, (double)5.0F, (double)16.0F, (double)12.0F, (double)16.0F);
         case EAST -> var10000 = new HexCollisionBox((double)0.0F, (double)4.0F, (double)0.0F, (double)11.0F, (double)12.0F, (double)16.0F);
         default -> throw new UnsupportedOperationException();
      }

      return var10000;
   }, ArrayUtils.combine(BlockTags.WALL_CORALS.getStates(), StateTypes.DEAD_TUBE_CORAL_WALL_FAN, StateTypes.DEAD_BRAIN_CORAL_WALL_FAN, StateTypes.DEAD_BUBBLE_CORAL_WALL_FAN, StateTypes.DEAD_FIRE_CORAL_WALL_FAN, StateTypes.DEAD_HORN_CORAL_WALL_FAN)),
   TORCHFLOWER_CROP((player, item, version, datax, isTargetBlock, x, y, z) -> datax.getAge() == 0 ? new HexCollisionBox((double)5.0F, (double)0.0F, (double)5.0F, (double)11.0F, (double)6.0F, (double)11.0F) : new HexCollisionBox((double)5.0F, (double)0.0F, (double)5.0F, (double)11.0F, (double)10.0F, (double)11.0F), new StateType[]{StateTypes.TORCHFLOWER_CROP}),
   DEAD_BUSH(new HexCollisionBox((double)2.0F, (double)0.0F, (double)2.0F, (double)14.0F, (double)13.0F, (double)14.0F), new StateType[]{StateTypes.DEAD_BUSH}),
   SUGARCANE(new HexCollisionBox((double)2.0F, (double)0.0F, (double)2.0F, (double)14.0F, (double)16.0F, (double)14.0F), new StateType[]{StateTypes.SUGAR_CANE}),
   NETHER_SPROUTS(new HexCollisionBox((double)2.0F, (double)0.0F, (double)2.0F, (double)14.0F, (double)3.0F, (double)14.0F), new StateType[]{StateTypes.NETHER_SPROUTS}),
   HANGING_ROOTS(new HexCollisionBox((double)2.0F, (double)10.0F, (double)2.0F, (double)14.0F, (double)16.0F, (double)14.0F), new StateType[]{StateTypes.HANGING_ROOTS}),
   HANGING_MOSS((player, item, version, datax, isTargetBlock, x, y, z) -> (CollisionBox)(version.isOlderThan(ClientVersion.V_1_21_2) ? HANGING_ROOTS.fetch(player, item, version, datax, isTargetBlock, x, y, z) : new HexCollisionBox((double)1.0F, datax.isTip() ? (double)2.0F : (double)0.0F, (double)1.0F, (double)15.0F, (double)16.0F, (double)15.0F)), new StateType[]{StateTypes.PALE_HANGING_MOSS}),
   GRASS_FERN((player, item, version, datax, isTargetBlock, x, y, z) -> (CollisionBox)(version.isOlderThan(ClientVersion.V_1_13) ? new SimpleCollisionBox((double)0.1F, (double)0.0F, (double)0.1F, (double)0.9F, (double)0.8F, (double)0.9F) : new HexCollisionBox((double)2.0F, (double)0.0F, (double)2.0F, (double)14.0F, (double)13.0F, (double)14.0F)), new StateType[]{StateTypes.SHORT_GRASS, StateTypes.FERN}),
   SEA_GRASS(new HexCollisionBox((double)2.0F, (double)0.0F, (double)2.0F, (double)14.0F, (double)12.0F, (double)14.0F), new StateType[]{StateTypes.SEAGRASS}),
   TALL_SEAGRASS(new HexCollisionBox((double)2.0F, (double)0.0F, (double)2.0F, (double)14.0F, (double)16.0F, (double)14.0F), new StateType[]{StateTypes.TALL_SEAGRASS}),
   SMALL_DRIPLEAF(new HexCollisionBox((double)2.0F, (double)0.0F, (double)2.0F, (double)14.0F, (double)13.0F, (double)14.0F), new StateType[]{StateTypes.SMALL_DRIPLEAF}),
   CAVE_VINES(new HexCollisionBox((double)1.0F, (double)0.0F, (double)1.0F, (double)15.0F, (double)16.0F, (double)15.0F), new StateType[]{StateTypes.CAVE_VINES, StateTypes.CAVE_VINES_PLANT}),
   MUSHROOM(new HexCollisionBox((double)5.0F, (double)0.0F, (double)5.0F, (double)11.0F, (double)6.0F, (double)11.0F), new StateType[]{StateTypes.BROWN_MUSHROOM, StateTypes.RED_MUSHROOM}),
   FUNGUS(new HexCollisionBox((double)4.0F, (double)0.0F, (double)4.0F, (double)12.0F, (double)9.0F, (double)12.0F), new StateType[]{StateTypes.CRIMSON_FUNGUS, StateTypes.WARPED_FUNGUS}),
   TWISTING_VINES_BLOCK((player, item, version, datax, isTargetBlock, x, y, z) -> getVineCollisionBox(version, false, true), new StateType[]{StateTypes.TWISTING_VINES}),
   WEEPING_VINES_BLOCK((player, item, version, datax, isTargetBlock, x, y, z) -> getVineCollisionBox(version, true, true), new StateType[]{StateTypes.WEEPING_VINES}),
   TWISTING_VINES((player, item, version, datax, isTargetBlock, x, y, z) -> getVineCollisionBox(version, false, false), new StateType[]{StateTypes.TWISTING_VINES_PLANT}),
   WEEPING_VINES((player, item, version, datax, isTargetBlock, x, y, z) -> getVineCollisionBox(version, true, false), new StateType[]{StateTypes.WEEPING_VINES_PLANT}),
   TALL_PLANT(new SimpleCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)1.0F, (double)1.0F, (double)1.0F, true), new StateType[]{StateTypes.TALL_GRASS, StateTypes.LARGE_FERN}),
   BAMBOO((player, item, version, datax, isTargetBlock, x, y, z) -> datax.getLeaves() == Leaves.LARGE ? new HexOffsetCollisionBox(datax.getType(), (double)3.0F, (double)0.0F, (double)3.0F, (double)13.0F, (double)16.0F, (double)13.0F) : new HexOffsetCollisionBox(datax.getType(), (double)5.0F, (double)0.0F, (double)5.0F, (double)11.0F, (double)16.0F, (double)11.0F), new StateType[]{StateTypes.BAMBOO}),
   BAMBOO_SAPLING((player, item, version, datax, isTargetBlock, x, y, z) -> new HexOffsetCollisionBox(datax.getType(), (double)4.0F, (double)0.0F, (double)4.0F, (double)12.0F, (double)12.0F, (double)12.0F), new StateType[]{StateTypes.BAMBOO_SAPLING}),
   SCAFFOLDING((player, item, version, datax, isTargetBlock, x, y, z) -> {
      if (item != StateTypes.SCAFFOLDING && !version.isOlderThan(ClientVersion.V_1_14)) {
         ComplexCollisionBox box = new ComplexCollisionBox(9, new SimpleCollisionBox[]{new HexCollisionBox((double)0.0F, (double)14.0F, (double)0.0F, (double)16.0F, (double)16.0F, (double)16.0F), new HexCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)2.0F, (double)16.0F, (double)2.0F), new HexCollisionBox((double)14.0F, (double)0.0F, (double)0.0F, (double)16.0F, (double)16.0F, (double)2.0F), new HexCollisionBox((double)0.0F, (double)0.0F, (double)14.0F, (double)2.0F, (double)16.0F, (double)16.0F), new HexCollisionBox((double)14.0F, (double)0.0F, (double)14.0F, (double)16.0F, (double)16.0F, (double)16.0F)});
         if (datax.isBottom()) {
            box.add(new HexCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)2.0F, (double)2.0F, (double)16.0F));
            box.add(new HexCollisionBox((double)14.0F, (double)0.0F, (double)0.0F, (double)16.0F, (double)2.0F, (double)16.0F));
            box.add(new HexCollisionBox((double)0.0F, (double)0.0F, (double)14.0F, (double)16.0F, (double)2.0F, (double)16.0F));
            box.add(new HexCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)16.0F, (double)2.0F, (double)2.0F));
         }

         return box;
      } else {
         return new SimpleCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)1.0F, (double)1.0F, (double)1.0F, true);
      }
   }, new StateType[]{StateTypes.SCAFFOLDING}),
   DRIPLEAF((player, item, version, datax, isTargetBlock, x, y, z) -> {
      if (version.isOlderThanOrEquals(ClientVersion.V_1_16_4)) {
         return new SimpleCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)1.0F, (double)1.0F, (double)1.0F, true);
      } else {
         ComplexCollisionBox box = new ComplexCollisionBox(2);
         if (datax.getFacing() == BlockFace.NORTH) {
            box.add(new HexCollisionBox((double)5.0F, (double)0.0F, (double)9.0F, (double)11.0F, (double)15.0F, (double)15.0F));
         } else if (datax.getFacing() == BlockFace.SOUTH) {
            box.add(new HexCollisionBox((double)5.0F, (double)0.0F, (double)1.0F, (double)11.0F, (double)15.0F, (double)7.0F));
         } else if (datax.getFacing() == BlockFace.EAST) {
            box.add(new HexCollisionBox((double)1.0F, (double)0.0F, (double)5.0F, (double)7.0F, (double)15.0F, (double)11.0F));
         } else {
            box.add(new HexCollisionBox((double)9.0F, (double)0.0F, (double)5.0F, (double)15.0F, (double)15.0F, (double)11.0F));
         }

         if (datax.getTilt() != Tilt.NONE && datax.getTilt() != Tilt.UNSTABLE) {
            if (datax.getTilt() == Tilt.PARTIAL) {
               box.add(new HexCollisionBox((double)0.0F, (double)11.0F, (double)0.0F, (double)16.0F, (double)13.0F, (double)16.0F));
            }
         } else {
            box.add(new HexCollisionBox((double)0.0F, (double)11.0F, (double)0.0F, (double)16.0F, (double)15.0F, (double)16.0F));
         }

         return box;
      }
   }, new StateType[]{StateTypes.BIG_DRIPLEAF}),
   PINK_PETALS_BLOCK((player, item, version, datax, isTargetBlock, x, y, z) -> {
      if (version.isNewerThan(ClientVersion.V_1_20_2)) {
         return getSegmentedHitBox(datax.getFlowerAmount(), datax.getFacing(), 3);
      } else if (version.isNewerThan(ClientVersion.V_1_19_3)) {
         return new SimpleCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)1.0F, (double)0.1875F, (double)1.0F);
      } else {
         return version.isNewerThan(ClientVersion.V_1_12_2) ? CORAL_FAN.box.copy() : GRASS_FERN.dynamic.fetch(player, item, version, datax, isTargetBlock, x, y, z);
      }
   }, new StateType[]{StateTypes.PINK_PETALS}),
   MANGROVE_PROPAGULE((player, item, version, datax, isTargetBlock, x, y, z) -> datax.isHanging() ? new HexOffsetCollisionBox(datax.getType(), (double)7.0F, (double)0.0F, (double)7.0F, (double)9.0F, (double)16.0F, (double)9.0F) : new HexOffsetCollisionBox(datax.getType(), (double)7.0F, (double)getPropaguleMinHeight(datax.getAge()), (double)7.0F, (double)9.0F, (double)16.0F, (double)9.0F), new StateType[]{StateTypes.MANGROVE_PROPAGULE}),
   FROGSPAWN((player, item, version, datax, isTargetBlock, x, y, z) -> (CollisionBox)(version.isNewerThan(ClientVersion.V_1_18_2) ? new HexCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)16.0F, (double)1.5F, (double)16.0F) : NoCollisionBox.INSTANCE), new StateType[]{StateTypes.FROGSPAWN}),
   BUSH((player, heldItem, version, block, isTargetBlock, x, y, z) -> (CollisionBox)(version.isNewerThan(ClientVersion.V_1_21_4) ? new SimpleCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)1.0F, (double)0.8125F, (double)1.0F) : GRASS_FERN.dynamic.fetch(player, heldItem, version, block, isTargetBlock, x, y, z)), new StateType[]{StateTypes.BUSH}),
   SHORT_DRY_GRASS((player, heldItem, version, block, isTargetBlock, x, y, z) -> (CollisionBox)(version.isNewerThan(ClientVersion.V_1_21_4) ? new SimpleCollisionBox((double)0.125F, (double)0.0F, (double)0.125F, (double)0.875F, (double)0.625F, (double)0.875F) : GRASS_FERN.dynamic.fetch(player, heldItem, version, block, isTargetBlock, x, y, z)), new StateType[]{StateTypes.SHORT_DRY_GRASS}),
   TALL_DRY_GRASS((player, heldItem, version, block, isTargetBlock, x, y, z) -> (CollisionBox)(version.isNewerThan(ClientVersion.V_1_21_4) ? new SimpleCollisionBox((double)0.0625F, (double)0.0F, (double)0.0625F, (double)0.9375F, (double)1.0F, (double)0.9375F) : GRASS_FERN.dynamic.fetch(player, heldItem, version, block, isTargetBlock, x, y, z)), new StateType[]{StateTypes.TALL_DRY_GRASS}),
   LEAF_LITTER((player, item, version, datax, isTargetBlock, x, y, z) -> (CollisionBox)(version.isNewerThan(ClientVersion.V_1_21_4) ? getSegmentedHitBox(datax.getSegmentAmount(), datax.getFacing(), 1) : new HexCollisionBox((double)0.0F, (double)15.0F, (double)0.0F, (double)16.0F, (double)16.0F, (double)16.0F)), new StateType[]{StateTypes.LEAF_LITTER}),
   WILDFLOWERS((player, item, version, datax, isTargetBlock, x, y, z) -> (CollisionBox)(version.isNewerThan(ClientVersion.V_1_21_4) ? getSegmentedHitBox(datax.getFlowerAmount(), datax.getFacing(), 3) : new HexCollisionBox((double)0.0F, (double)15.0F, (double)0.0F, (double)16.0F, (double)16.0F, (double)16.0F)), new StateType[]{StateTypes.WILDFLOWERS}),
   CACTUS_FLOWER((player, item, version, datax, isTargetBlock, x, y, z) -> (CollisionBox)(version.isNewerThan(ClientVersion.V_1_21_4) ? new SimpleCollisionBox((double)0.0625F, (double)0.0F, (double)0.0625F, (double)0.9375F, (double)0.75F, (double)0.9375F) : CORAL_FAN.box.copy()), new StateType[]{StateTypes.CACTUS_FLOWER}),
   SCULK_SHRIEKER(new SimpleCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)1.0F, (double)1.0F, (double)1.0F, true), new StateType[]{StateTypes.SCULK_SHRIEKER});

   private static final Map<StateType, HitboxData> lookup = new HashMap();
   private final StateType[] materials;
   private CollisionBox box;
   private HitBoxFactory dynamic;

   private HitboxData(CollisionBox box, StateType... materials) {
      this.box = box;
      Set<StateType> mList = new HashSet(Arrays.asList(materials));
      mList.remove((Object)null);
      this.materials = (StateType[])mList.toArray(new StateType[0]);
   }

   private HitboxData(HitBoxFactory dynamic, StateType... materials) {
      this.dynamic = dynamic;
      Set<StateType> mList = new HashSet(Arrays.asList(materials));
      mList.remove((Object)null);
      this.materials = (StateType[])mList.toArray(new StateType[0]);
   }

   public CollisionBox fetch(GrimPlayer player, StateType heldItem, ClientVersion version, WrappedBlockState block, boolean isTargetBlock, int x, int y, int z) {
      return this.box != null ? this.box.copy() : this.dynamic.fetch(player, heldItem, version, block, isTargetBlock, x, y, z);
   }

   public static HitboxData getData(StateType material) {
      return (HitboxData)lookup.get(material);
   }

   public static CollisionBox getBlockHitbox(GrimPlayer player, StateType heldItem, ClientVersion version, WrappedBlockState block, boolean isTargetBlock, int x, int y, int z) {
      HitboxData data = getData(block.getType());
      return data == null ? CollisionData.getRawData(block.getType()).getMovementCollisionBox(player, version, block, x, y, z) : data.fetch(player, heldItem, version, block, isTargetBlock, x, y, z).offset((double)x, (double)y, (double)z);
   }

   private static int getPropaguleMinHeight(int age) {
      int var10000;
      switch (age) {
         case 0:
         case 1:
         case 2:
            var10000 = 13 - age * 3;
            break;
         case 3:
         case 4:
            var10000 = (4 - age) * 3;
            break;
         default:
            throw new IllegalStateException("Impossible Propagule Height");
      }

      return var10000;
   }

   private static CollisionBox getVineCollisionBox(ClientVersion version, boolean isWeeping, boolean isBlock) {
      if (version.isNewerThan(ClientVersion.V_1_15_2)) {
         return isWeeping ? (isBlock ? new SimpleCollisionBox((double)0.25F, (double)0.5625F, (double)0.25F, (double)0.75F, (double)1.0F, (double)0.75F) : new SimpleCollisionBox((double)0.0625F, (double)0.0F, (double)0.0625F, (double)0.9375F, (double)1.0F, (double)0.9375F)) : new SimpleCollisionBox((double)0.25F, (double)0.0F, (double)0.25F, (double)0.75F, isBlock ? (double)0.9375F : (double)1.0F, (double)0.75F);
      } else {
         return new ComplexCollisionBox(4, new SimpleCollisionBox[]{new SimpleCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)0.0625F, (double)1.0F, (double)1.0F), new SimpleCollisionBox((double)0.9375F, (double)0.0F, (double)0.0F, (double)1.0F, (double)1.0F, (double)1.0F), new SimpleCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)1.0F, (double)1.0F, (double)0.0625F), new SimpleCollisionBox((double)0.0F, (double)0.0F, (double)0.9375F, (double)1.0F, (double)1.0F, (double)1.0F)});
      }
   }

   private static CollisionBox getSegmentedHitBox(int segments, BlockFace facing, int height) {
      Object var10000;
      switch (segments) {
         case 0:
            var10000 = NoCollisionBox.INSTANCE;
            break;
         case 1:
            switch (facing) {
               case SOUTH:
                  var10000 = new SimpleCollisionBox((double)0.5F, (double)0.0F, (double)0.5F, (double)1.0F, (double)height / (double)16.0F, (double)1.0F, false);
                  return (CollisionBox)var10000;
               case WEST:
                  var10000 = new SimpleCollisionBox((double)0.5F, (double)0.0F, (double)0.0F, (double)1.0F, (double)height / (double)16.0F, (double)0.5F, false);
                  return (CollisionBox)var10000;
               case NORTH:
                  var10000 = new SimpleCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)0.5F, (double)height / (double)16.0F, (double)0.5F, false);
                  return (CollisionBox)var10000;
               case EAST:
                  var10000 = new SimpleCollisionBox((double)0.0F, (double)0.0F, (double)0.5F, (double)0.5F, (double)height / (double)16.0F, (double)1.0F, false);
                  return (CollisionBox)var10000;
               default:
                  throw new IllegalStateException("Unexpected value: " + String.valueOf(facing));
            }
         case 2:
            switch (facing) {
               case SOUTH:
                  var10000 = new SimpleCollisionBox((double)0.5F, (double)0.0F, (double)0.0F, (double)1.0F, (double)height / (double)16.0F, (double)1.0F, false);
                  return (CollisionBox)var10000;
               case WEST:
                  var10000 = new SimpleCollisionBox((double)0.0F, (double)0.0F, (double)0.5F, (double)1.0F, (double)height / (double)16.0F, (double)1.0F, false);
                  return (CollisionBox)var10000;
               case NORTH:
                  var10000 = new SimpleCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)0.5F, (double)height / (double)16.0F, (double)1.0F, false);
                  return (CollisionBox)var10000;
               case EAST:
                  var10000 = new SimpleCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)1.0F, (double)height / (double)16.0F, (double)0.5F, false);
                  return (CollisionBox)var10000;
               default:
                  throw new IllegalStateException("Unexpected value: " + String.valueOf(facing));
            }
         case 3:
         case 4:
            var10000 = new SimpleCollisionBox((double)0.0F, (double)0.0F, (double)0.0F, (double)1.0F, (double)height / (double)16.0F, (double)1.0F, false);
            break;
         default:
            throw new IllegalStateException("Unexpected value: " + segments);
      }

      return (CollisionBox)var10000;
   }

   // $FF: synthetic method
   private static HitboxData[] $values() {
      return new HitboxData[]{VINE, RAILS, END_PORTAL, FENCE_GATE, FENCE, PANE, LEVER, BUTTON, WALL, WALL_SIGN, CEILING_HANGING_SIGNS, WALL_HANGING_SIGN, STANDING_SIGN, SAPLING, ROOTS, BANNER, WALL_BANNER, BREWING_STAND, SMALL_FLOWER, TALL_FLOWERS, FIRE, HONEY_BLOCK, POWDER_SNOW, SOUL_SAND, CACTUS, SNOW, LECTERN_BLOCK, GLOW_LICHEN_SCULK_VEIN, SPORE_BLOSSOM, PITCHER_CROP, WHEAT_BEETROOTS, CARROT_POTATOES, NETHER_WART, ATTACHED_PUMPKIN_STEM, PUMPKIN_STEM, COCOA_BEANS, REDSTONE_WIRE, SWEET_BERRY, CORAL_PLANTS, CORAL_FAN, CORAL_WALL_FAN, TORCHFLOWER_CROP, DEAD_BUSH, SUGARCANE, NETHER_SPROUTS, HANGING_ROOTS, HANGING_MOSS, GRASS_FERN, SEA_GRASS, TALL_SEAGRASS, SMALL_DRIPLEAF, CAVE_VINES, MUSHROOM, FUNGUS, TWISTING_VINES_BLOCK, WEEPING_VINES_BLOCK, TWISTING_VINES, WEEPING_VINES, TALL_PLANT, BAMBOO, BAMBOO_SAPLING, SCAFFOLDING, DRIPLEAF, PINK_PETALS_BLOCK, MANGROVE_PROPAGULE, FROGSPAWN, BUSH, SHORT_DRY_GRASS, TALL_DRY_GRASS, LEAF_LITTER, WILDFLOWERS, CACTUS_FLOWER, SCULK_SHRIEKER};
   }

   static {
      for(HitboxData data : values()) {
         for(StateType type : data.materials) {
            lookup.put(type, data);
         }
      }

   }
}
