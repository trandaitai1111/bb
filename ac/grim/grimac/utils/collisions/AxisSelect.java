package ac.grim.grimac.utils.collisions;

import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.world.BlockFace;
import ac.grim.grimac.shaded.jetbrains.annotations.Contract;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.utils.collisions.datatypes.SimpleCollisionBox;

public enum AxisSelect {
   EAST {
      public SimpleCollisionBox modify(SimpleCollisionBox box) {
         box.maxX = (double)1.0F;
         return box;
      }
   },
   WEST {
      public SimpleCollisionBox modify(SimpleCollisionBox box) {
         box.minX = (double)0.0F;
         return box;
      }
   },
   NORTH {
      public SimpleCollisionBox modify(SimpleCollisionBox box) {
         box.minZ = (double)0.0F;
         return box;
      }
   },
   SOUTH {
      public SimpleCollisionBox modify(SimpleCollisionBox box) {
         box.maxZ = (double)1.0F;
         return box;
      }
   },
   UP {
      public SimpleCollisionBox modify(SimpleCollisionBox box) {
         box.minY = (double)0.0F;
         return box;
      }
   },
   DOWN {
      public SimpleCollisionBox modify(SimpleCollisionBox box) {
         box.maxY = (double)1.0F;
         return box;
      }
   };

   public abstract SimpleCollisionBox modify(SimpleCollisionBox var1);

   @Contract(
      pure = true
   )
   public static AxisSelect byFace(@NotNull BlockFace face) {
      AxisSelect var10000;
      switch (face) {
         case EAST -> var10000 = EAST;
         case WEST -> var10000 = WEST;
         case NORTH -> var10000 = NORTH;
         case SOUTH -> var10000 = SOUTH;
         case UP -> var10000 = UP;
         default -> var10000 = DOWN;
      }

      return var10000;
   }

   // $FF: synthetic method
   private static AxisSelect[] $values() {
      return new AxisSelect[]{EAST, WEST, NORTH, SOUTH, UP, DOWN};
   }
}
