package ac.grim.grimac.utils.math;

import ac.grim.grimac.player.GrimPlayer;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.player.ClientVersion;
import lombok.Generated;

public class TrigHandler {
   private final GrimPlayer player;
   private double buffer = (double)0.0F;
   private boolean isVanillaMath = true;

   public TrigHandler(GrimPlayer player) {
      this.player = player;
   }

   public void toggleShitMath() {
      this.isVanillaMath = !this.isVanillaMath;
   }

   public Vector3dm getVanillaMathMovement(Vector3dm wantedMovement, float f, float f2) {
      float radians = GrimMath.radians(f2);
      float f3;
      float f4;
      if (this.player.getClientVersion().isNewerThanOrEquals(ClientVersion.V_1_21_11)) {
         f3 = ModernVanillaMath.sin((double)radians);
         f4 = ModernVanillaMath.cos((double)radians);
      } else {
         f3 = VanillaMath.sin(radians);
         f4 = VanillaMath.cos(radians);
      }

      float bestTheoreticalX = (float)((double)f3 * wantedMovement.getZ() + (double)f4 * wantedMovement.getX()) / (f3 * f3 + f4 * f4) / f;
      float bestTheoreticalZ = (float)((double)(-f3) * wantedMovement.getX() + (double)f4 * wantedMovement.getZ()) / (f3 * f3 + f4 * f4) / f;
      return new Vector3dm(bestTheoreticalX, 0.0F, bestTheoreticalZ);
   }

   public Vector3dm getShitMathMovement(Vector3dm wantedMovement, float f, float f2) {
      float f3 = this.player.getClientVersion().isNewerThanOrEquals(ClientVersion.V_1_8) ? OptifineFastMath.sin(GrimMath.radians(f2)) : LegacyFastMath.sin(GrimMath.radians(f2));
      float f4 = this.player.getClientVersion().isNewerThanOrEquals(ClientVersion.V_1_8) ? OptifineFastMath.cos(GrimMath.radians(f2)) : LegacyFastMath.cos(GrimMath.radians(f2));
      float bestTheoreticalX = (float)((double)f3 * wantedMovement.getZ() + (double)f4 * wantedMovement.getX()) / (f3 * f3 + f4 * f4) / f;
      float bestTheoreticalZ = (float)((double)(-f3) * wantedMovement.getX() + (double)f4 * wantedMovement.getZ()) / (f3 * f3 + f4 * f4) / f;
      return new Vector3dm(bestTheoreticalX, 0.0F, bestTheoreticalZ);
   }

   public void setOffset(double offset) {
      if (offset != (double)0.0F && !(offset > 0.001)) {
         if (offset > 1.0E-5) {
            Vector3dm trueMovement = this.player.actualMovement.clone().subtract(this.player.startTickClientVel);
            Vector3dm correctMath = this.getVanillaMathMovement(trueMovement, 0.1F, this.player.yaw);
            Vector3dm fastMath = this.getShitMathMovement(trueMovement, 0.1F, this.player.yaw);
            correctMath = new Vector3dm(Math.abs(correctMath.getX()), (double)0.0F, Math.abs(correctMath.getZ()));
            fastMath = new Vector3dm(Math.abs(fastMath.getX()), (double)0.0F, Math.abs(fastMath.getZ()));
            double minCorrectHorizontal = Math.min(correctMath.getX(), correctMath.getZ());
            minCorrectHorizontal = Math.min(minCorrectHorizontal, Math.abs(correctMath.getX() - correctMath.getZ()));
            double minFastMathHorizontal = Math.min(fastMath.getX(), fastMath.getZ());
            minFastMathHorizontal = Math.min(minFastMathHorizontal, Math.abs(fastMath.getX() - fastMath.getZ()));
            boolean newVanilla = minCorrectHorizontal < minFastMathHorizontal;
            this.buffer += newVanilla != this.isVanillaMath ? (double)1.0F : (double)-0.25F;
            if (this.buffer > (double)5.0F) {
               this.buffer = (double)0.0F;
               this.isVanillaMath = !this.isVanillaMath;
            }

            this.buffer = Math.max((double)0.0F, this.buffer);
         }

      }
   }

   public float sin(float value) {
      if (this.isVanillaMath) {
         return this.player.getClientVersion().isNewerThanOrEquals(ClientVersion.V_1_21_11) ? ModernVanillaMath.sin((double)value) : VanillaMath.sin(value);
      } else {
         return this.player.getClientVersion().isNewerThanOrEquals(ClientVersion.V_1_8) ? OptifineFastMath.sin(value) : LegacyFastMath.sin(value);
      }
   }

   public float cos(float value) {
      if (this.isVanillaMath) {
         return this.player.getClientVersion().isNewerThanOrEquals(ClientVersion.V_1_21_11) ? ModernVanillaMath.cos((double)value) : VanillaMath.cos(value);
      } else {
         return this.player.getClientVersion().isNewerThanOrEquals(ClientVersion.V_1_8) ? OptifineFastMath.cos(value) : LegacyFastMath.cos(value);
      }
   }

   @Generated
   public boolean isVanillaMath() {
      return this.isVanillaMath;
   }
}
