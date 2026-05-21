package ac.grim.grimac.checks.impl.velocity;

import ac.grim.grimac.api.config.ConfigManager;
import ac.grim.grimac.checks.Check;
import ac.grim.grimac.checks.CheckData;
import ac.grim.grimac.checks.type.PostPredictionCheck;
import ac.grim.grimac.player.GrimPlayer;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.event.PacketSendEvent;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.packettype.PacketType;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.util.Vector3d;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityVelocity;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.utils.anticheat.update.PredictionComplete;
import ac.grim.grimac.utils.data.Pair;
import ac.grim.grimac.utils.data.VectorData;
import ac.grim.grimac.utils.data.VelocityData;
import ac.grim.grimac.utils.math.Vector3dm;
import java.util.Deque;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import lombok.Generated;

@CheckData(
   name = "AntiKB",
   stableKey = "grim.velocity.anti_knockback",
   alternativeName = "AntiKnockback",
   configName = "Knockback",
   setback = (double)10.0F,
   decay = 0.025
)
public class KnockbackHandler extends Check implements PostPredictionCheck {
   private final Deque<VelocityData> firstBreadMap = new LinkedList();
   private final Deque<VelocityData> lastKnockbackKnownTaken = new LinkedList();
   private VelocityData firstBreadOnlyKnockback = null;
   private boolean knockbackPointThree = false;
   private double offsetToFlag;
   private double maxAdv;
   private double immediate;
   private double ceiling;
   private double multiplier;
   private double threshold;

   public KnockbackHandler(GrimPlayer player) {
      super(player);
   }

   public void onPacketSend(PacketSendEvent event) {
      if (event.getPacketType() == PacketType.Play.Server.ENTITY_VELOCITY) {
         WrapperPlayServerEntityVelocity velocity = new WrapperPlayServerEntityVelocity(event);
         int entityId = velocity.getEntityId();
         if (this.player.compensatedEntities.serverPlayerVehicle != null && entityId != this.player.compensatedEntities.serverPlayerVehicle) {
            return;
         }

         if (this.player.compensatedEntities.serverPlayerVehicle == null && entityId != this.player.entityID) {
            return;
         }

         Vector3d playerVelocity = velocity.getVelocity();
         if (playerVelocity.getY() == -0.04) {
            velocity.setVelocity(playerVelocity.add(new Vector3d((double)0.0F, 1.25E-4, (double)0.0F)));
            playerVelocity = velocity.getVelocity();
            event.markForReEncode(true);
         }

         playerVelocity = VectorPrecisionConverter.convert(this.player.getClientVersion(), playerVelocity);
         this.player.sendTransaction();
         this.addPlayerKnockback(entityId, this.player.lastTransactionSent.get(), new Vector3dm(playerVelocity.getX(), playerVelocity.getY(), playerVelocity.getZ()));
         List var10000 = event.getTasksAfterSend();
         GrimPlayer var10001 = this.player;
         Objects.requireNonNull(var10001);
         var10000.add(var10001::sendTransaction);
      }

   }

   public @NotNull Pair<VelocityData, Vector3dm> getFutureKnockback() {
      if (!this.firstBreadMap.isEmpty()) {
         VelocityData data = (VelocityData)this.firstBreadMap.peek();
         return new Pair<VelocityData, Vector3dm>(data, data != null ? data.vector : null);
      } else if (!this.lastKnockbackKnownTaken.isEmpty()) {
         VelocityData data = (VelocityData)this.lastKnockbackKnownTaken.peek();
         return new Pair<VelocityData, Vector3dm>(data, data != null ? data.vector : null);
      } else if (this.player.firstBreadKB != null && this.player.likelyKB == null) {
         VelocityData data = this.player.firstBreadKB;
         return new Pair<VelocityData, Vector3dm>(data, data.vector.clone());
      } else if (this.player.likelyKB != null) {
         VelocityData data = this.player.likelyKB;
         return new Pair<VelocityData, Vector3dm>(data, data.vector.clone());
      } else {
         return new Pair<VelocityData, Vector3dm>((Object)null, (Object)null);
      }
   }

   private void addPlayerKnockback(int entityID, int breadOne, Vector3dm knockback) {
      this.firstBreadMap.add(new VelocityData(entityID, breadOne, this.player.getSetbackTeleportUtil().isSendingSetback, knockback));
   }

   public VelocityData calculateRequiredKB(int entityID, int transaction, boolean isJustTesting) {
      this.tickKnockback(transaction);
      VelocityData returnLastKB = null;

      for(VelocityData data : this.lastKnockbackKnownTaken) {
         if (data.entityID == entityID) {
            returnLastKB = data;
         }
      }

      if (!isJustTesting) {
         this.lastKnockbackKnownTaken.clear();
      }

      return returnLastKB;
   }

   private void tickKnockback(int transactionID) {
      this.firstBreadOnlyKnockback = null;
      if (!this.firstBreadMap.isEmpty()) {
         for(VelocityData data = (VelocityData)this.firstBreadMap.peek(); data != null; data = (VelocityData)this.firstBreadMap.peek()) {
            if (data.transaction == transactionID) {
               this.firstBreadOnlyKnockback = new VelocityData(data.entityID, data.transaction, data.isSetback, data.vector);
               break;
            }

            if (data.transaction >= transactionID) {
               break;
            }

            if (this.firstBreadOnlyKnockback != null) {
               this.lastKnockbackKnownTaken.add(new VelocityData(data.entityID, data.transaction, data.vector, data.isSetback, data.offset));
            } else {
               this.lastKnockbackKnownTaken.add(new VelocityData(data.entityID, data.transaction, data.isSetback, data.vector));
            }

            this.firstBreadOnlyKnockback = null;
            this.firstBreadMap.poll();
         }

      }
   }

   public void forceExempt() {
      if (this.player.firstBreadKB != null) {
         this.player.firstBreadKB.offset = (double)0.0F;
      }

      if (this.player.likelyKB != null) {
         this.player.likelyKB.offset = (double)0.0F;
      }

   }

   public void setPointThree(boolean isPointThree) {
      this.knockbackPointThree = this.knockbackPointThree || isPointThree;
   }

   public void handlePredictionAnalysis(double offset) {
      if (this.player.firstBreadKB != null) {
         this.player.firstBreadKB.offset = Math.min(this.player.firstBreadKB.offset, offset);
      }

      if (this.player.likelyKB != null) {
         this.player.likelyKB.offset = Math.min(this.player.likelyKB.offset, offset);
      }

   }

   public void onPredictionComplete(PredictionComplete predictionComplete) {
      double offset = predictionComplete.getOffset();
      if (predictionComplete.isChecked() && !predictionComplete.getData().isTeleport()) {
         boolean wasZero = this.knockbackPointThree;
         this.knockbackPointThree = false;
         if (this.player.likelyKB != null || this.player.firstBreadKB != null) {
            if (this.player.predictedVelocity.isFirstBreadKb()) {
               this.firstBreadOnlyKnockback = null;
               this.firstBreadMap.poll();
            }

            if (wasZero || this.player.predictedVelocity.isKnockback()) {
               if (this.player.firstBreadKB != null) {
                  this.player.firstBreadKB.offset = Math.min(this.player.firstBreadKB.offset, offset);
               }

               if (this.player.likelyKB != null) {
                  this.player.likelyKB.offset = Math.min(this.player.likelyKB.offset, offset);
               }
            }

            if (this.player.likelyKB != null) {
               if (this.player.likelyKB.offset > this.offsetToFlag) {
                  this.threshold = Math.min(this.threshold + this.player.likelyKB.offset, this.ceiling);
                  if (this.player.likelyKB.isSetback) {
                     if (!this.isNoSetbackPermission()) {
                        this.player.getSetbackTeleportUtil().executeViolationSetback();
                     }
                  } else if (this.flagAndAlert(this.player.likelyKB.offset == (double)Integer.MAX_VALUE ? "ignored knockback" : "o: " + this.formatOffset(this.player.likelyKB.offset))) {
                     if (this.player.likelyKB.offset >= this.immediate || this.threshold >= this.maxAdv) {
                        this.setbackIfAboveSetbackVL();
                     }
                  } else {
                     this.reward();
                  }
               } else if (this.threshold > 0.05) {
                  this.threshold *= this.multiplier;
               }
            }

         }
      } else {
         this.forceExempt();
      }
   }

   public boolean shouldIgnoreForPrediction(VectorData data) {
      if (data.isKnockback() && data.isFirstBreadKb()) {
         return this.player.firstBreadKB.offset > this.offsetToFlag;
      } else {
         return false;
      }
   }

   public boolean wouldFlag() {
      return this.player.likelyKB != null && this.player.likelyKB.offset > this.offsetToFlag || this.player.firstBreadKB != null && this.player.firstBreadKB.offset > this.offsetToFlag;
   }

   public VelocityData calculateFirstBreadKnockback(int entityID, int transaction) {
      this.tickKnockback(transaction);
      return this.firstBreadOnlyKnockback != null && this.firstBreadOnlyKnockback.entityID == entityID ? this.firstBreadOnlyKnockback : null;
   }

   public void onReload(ConfigManager config) {
      this.offsetToFlag = config.getDoubleElse("Knockback.threshold", 0.001);
      this.maxAdv = config.getDoubleElse("Knockback.max-advantage", (double)1.0F);
      this.immediate = config.getDoubleElse("Knockback.immediate-setback-threshold", 0.1);
      this.multiplier = config.getDoubleElse("Knockback.setback-decay-multiplier", 0.999);
      this.ceiling = config.getDoubleElse("Knockback.max-ceiling", (double)4.0F);
      if (this.maxAdv < (double)0.0F) {
         this.maxAdv = Double.MAX_VALUE;
      }

      if (this.immediate < (double)0.0F) {
         this.immediate = Double.MAX_VALUE;
      }

   }

   @Generated
   public boolean isKnockbackPointThree() {
      return this.knockbackPointThree;
   }
}
