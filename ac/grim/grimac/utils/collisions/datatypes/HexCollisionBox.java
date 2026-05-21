package ac.grim.grimac.utils.collisions.datatypes;

public class HexCollisionBox extends SimpleCollisionBox {
   public HexCollisionBox(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
      this.minX = minX / (double)16.0F;
      this.minY = minY / (double)16.0F;
      this.minZ = minZ / (double)16.0F;
      this.maxX = maxX / (double)16.0F;
      this.maxY = maxY / (double)16.0F;
      this.maxZ = maxZ / (double)16.0F;
   }
}
