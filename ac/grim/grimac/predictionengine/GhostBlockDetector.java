package ac.grim.grimac.predictionengine;

import ac.grim.grimac.checks.Check;
import ac.grim.grimac.checks.type.PostPredictionCheck;
import ac.grim.grimac.player.GrimPlayer;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.player.ClientVersion;
import ac.grim.grimac.utils.anticheat.update.PredictionComplete;
import ac.grim.grimac.utils.collisions.datatypes.SimpleCollisionBox;
import ac.grim.grimac.utils.data.packetentity.PacketEntity;

public class GhostBlockDetector extends Check implements PostPredictionCheck {
   public GhostBlockDetector(GrimPlayer player) {
      super(player);
   }

   public static boolean isGhostBlock(GrimPlayer player) {
      if (player.uncertaintyHandler.isOrWasNearGlitchyBlock) {
         return true;
      } else {
         if (player.getClientVersion().isOlderThan(ClientVersion.V_1_9)) {
            SimpleCollisionBox largeExpandedBB = player.boundingBox.copy().expand((double)12.0F, (double)0.5F, (double)12.0F);

            for(PacketEntity entity : player.compensatedEntities.entityMap.values()) {
               if (entity.isBoat && entity.getPossibleCollisionBoxes().isIntersected(largeExpandedBB)) {
                  return true;
               }
            }
         }

         return false;
      }
   }

   public void onPredictionComplete(PredictionComplete predictionComplete) {
      if (!(predictionComplete.getOffset() < 0.001) || this.player.clientClaimsLastOnGround != this.player.onGround && !this.player.inVehicle()) {
         boolean shouldResync = isGhostBlock(this.player);
         if (shouldResync) {
            if (this.player.clientClaimsLastOnGround != this.player.onGround) {
               this.player.onGround = this.player.clientClaimsLastOnGround;
            }

            predictionComplete.setOffset((double)0.0F);
            this.player.getSetbackTeleportUtil().executeForceResync();
         }

      }
   }
}
