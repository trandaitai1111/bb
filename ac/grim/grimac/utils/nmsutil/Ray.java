package ac.grim.grimac.utils.nmsutil;

import ac.grim.grimac.player.GrimPlayer;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.util.Vector3d;
import ac.grim.grimac.shaded.jetbrains.annotations.Contract;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.utils.data.Pair;

public record Ray(@NotNull Vector3d origin, @NotNull Vector3d direction) implements Cloneable {
   public Ray(@NotNull GrimPlayer player, double x, double y, double z, float xRot, float yRot) {
      this(new Vector3d(x, y, z), calculateDirection(player, xRot, yRot));
   }

   public static @NotNull Vector3d calculateDirection(@NotNull GrimPlayer player, float xRot, float yRot) {
      float rotX = (float)Math.toRadians((double)xRot);
      float rotY = (float)Math.toRadians((double)yRot);
      double xz = (double)player.trigHandler.cos(rotY);
      return new Vector3d(-xz * (double)player.trigHandler.sin(rotX), (double)(-player.trigHandler.sin(rotY)), xz * (double)player.trigHandler.cos(rotX));
   }

   @Contract(" -> this")
   public @NotNull Ray clone() {
      return this;
   }

   public @NotNull Vector3d getPointAtDistance(double distance) {
      return this.origin.add(this.direction.multiply(distance));
   }

   public @NotNull Pair<@NotNull Vector3d, @NotNull Vector3d> closestPointsBetweenLines(@NotNull Ray other) {
      Vector3d n1 = this.direction.crossProduct(other.direction.crossProduct(this.direction));
      Vector3d n2 = other.direction.crossProduct(this.direction.crossProduct(other.direction));
      Vector3d c1 = this.origin.add(this.direction.multiply(other.origin.subtract(this.origin).dot(n2) / this.direction.dot(n2)));
      Vector3d c2 = other.origin.add(other.direction.multiply(this.origin.subtract(other.origin).dot(n1) / other.direction.dot(n1)));
      return new Pair<Vector3d, Vector3d>(c1, c2);
   }
}
