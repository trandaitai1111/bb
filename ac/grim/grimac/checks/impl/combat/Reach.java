package ac.grim.grimac.checks.impl.combat;

import ac.grim.grimac.api.config.ConfigManager;
import ac.grim.grimac.checks.Check;
import ac.grim.grimac.checks.CheckData;
import ac.grim.grimac.checks.type.PacketCheck;
import ac.grim.grimac.player.GrimPlayer;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.PacketEvents;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.event.PacketReceiveEvent;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.manager.server.ServerVersion;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.attribute.Attributes;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.component.ComponentTypes;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.component.builtin.item.ItemAttackRange;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.entity.type.EntityType;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.entity.type.EntityTypes;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.item.ItemStack;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.packettype.PacketType;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.player.ClientVersion;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.player.GameMode;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.player.InteractionHand;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.util.Vector3d;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientAttack;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientInteractEntity;
import ac.grim.grimac.shaded.fastutil.ints.Int2ObjectMap;
import ac.grim.grimac.shaded.fastutil.ints.Int2ObjectOpenHashMap;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.utils.collisions.datatypes.SimpleCollisionBox;
import ac.grim.grimac.utils.data.packetentity.PacketEntity;
import ac.grim.grimac.utils.data.packetentity.PacketEntitySizeable;
import ac.grim.grimac.utils.data.packetentity.dragon.PacketEntityEnderDragonPart;
import ac.grim.grimac.utils.math.Vector3dm;
import ac.grim.grimac.utils.nmsutil.ReachUtils;
import ac.grim.grimac.utils.viaversion.ViaVersionUtil;
import com.viaversion.viaversion.api.Via;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@CheckData(
   name = "Reach",
   stableKey = "grim.combat.reach",
   setback = (double)10.0F
)
public class Reach extends Check implements PacketCheck {
   private static final List<EntityType> blacklisted;
   private static final CheckResult NONE;
   private final Int2ObjectMap<InteractionData> playerAttackQueue = new Int2ObjectOpenHashMap<InteractionData>();
   private boolean cancelImpossibleHits;
   private double threshold;
   private double cancelBuffer;
   private static final boolean ATTACK_RANGE_COMPONENT_EXISTS;
   private static final boolean USE_1_8_HITBOX_MARGIN;

   public Reach(GrimPlayer player) {
      super(player);
   }

   public void onPacketReceive(PacketReceiveEvent event) {
      if (!this.player.disableGrim && event.getPacketType() == PacketType.Play.Client.ATTACK) {
         WrapperPlayClientAttack packet = new WrapperPlayClientAttack(event);
         this.onInteract(event, packet.getEntityId(), InteractionHand.MAIN_HAND);
      }

      if (!this.player.disableGrim && event.getPacketType() == PacketType.Play.Client.INTERACT_ENTITY) {
         WrapperPlayClientInteractEntity packet = new WrapperPlayClientInteractEntity(event);
         this.onInteract(event, packet.getEntityId(), packet.getAction() == WrapperPlayClientInteractEntity.InteractAction.ATTACK ? InteractionHand.MAIN_HAND : packet.getHand());
      }

      if (this.isUpdate(event.getPacketType())) {
         this.tickBetterReachCheckWithAngle();
      }

   }

   private void onInteract(PacketReceiveEvent event, int entityId, InteractionHand hand) {
      if (this.player.getSetbackTeleportUtil().shouldBlockMovement()) {
         event.setCancelled(true);
         this.player.onPacketCancel();
      } else {
         PacketEntity entity = this.player.compensatedEntities.entityMap.get(entityId);
         if (entity != null && !(entity instanceof PacketEntityEnderDragonPart)) {
            if (!entity.isDead) {
               if (entity.getType() != EntityTypes.ARMOR_STAND || !this.player.getClientVersion().isOlderThan(ClientVersion.V_1_8)) {
                  if (entity.getType() != EntityTypes.HAPPY_GHAST || !this.player.getClientVersion().isOlderThan(ClientVersion.V_1_21_6)) {
                     if (this.player.gamemode != GameMode.CREATIVE && this.player.gamemode != GameMode.SPECTATOR) {
                        if (!this.player.inVehicle()) {
                           if (entity.riding == null) {
                              ItemStack currentStack = this.player.inventory.getItemInHand(hand);
                              ItemStack startStack = this.player.inventory.getStartOfTickStack();
                              boolean hasRange = false;
                              float maxReach = 0.0F;
                              float hitboxMargin = 0.0F;
                              boolean clientAttackRangeExists = this.player.getClientVersion().isNewerThanOrEquals(ClientVersion.V_1_21_11);
                              boolean clientAndServerAgrees = clientAttackRangeExists && ATTACK_RANGE_COMPONENT_EXISTS;
                              boolean viaVersionAvailable = false;
                              if (USE_1_8_HITBOX_MARGIN && ViaVersionUtil.isAvailable) {
                                 viaVersionAvailable = Via.getConfig().getValues().containsKey("use-1_8-hitbox-margin") && Via.getConfig().use1_8HitboxMargin();
                              }

                              boolean clientAndViaVersion = clientAttackRangeExists && viaVersionAvailable;
                              if (clientAndServerAgrees || clientAndViaVersion) {
                                 ItemAttackRange startRange = (ItemAttackRange)startStack.getComponentOr(ComponentTypes.ATTACK_RANGE, (Object)null);
                                 ItemAttackRange currentRange = (ItemAttackRange)currentStack.getComponentOr(ComponentTypes.ATTACK_RANGE, (Object)null);
                                 if (clientAndViaVersion) {
                                    if (startStack != ItemStack.EMPTY) {
                                       startRange = new ItemAttackRange(0.0F, 3.0F, 0.0F, 4.0F, 0.1F, 1.0F);
                                    }

                                    if (currentStack != ItemStack.EMPTY) {
                                       currentRange = new ItemAttackRange(0.0F, 3.0F, 0.0F, 4.0F, 0.1F, 1.0F);
                                    }
                                 }

                                 if (startRange != null) {
                                    hasRange = true;
                                    if (currentRange == null) {
                                       maxReach = startRange.getMaxRange();
                                       hitboxMargin = startRange.getHitboxMargin();
                                    } else {
                                       maxReach = Math.min(startRange.getMaxRange(), currentRange.getMaxRange());
                                       hitboxMargin = Math.min(startRange.getHitboxMargin(), currentRange.getHitboxMargin());
                                    }
                                 }
                              }

                              boolean tooManyAttacks = this.playerAttackQueue.size() > 10;
                              if (!tooManyAttacks) {
                                 this.playerAttackQueue.put(entityId, new InteractionData(this.player.x, this.player.y, this.player.z, hasRange, maxReach, hitboxMargin));
                              }

                              boolean knownInvalid = this.isKnownInvalid(entity, hasRange, maxReach, hitboxMargin);
                              if (this.shouldModifyPackets() && this.cancelImpossibleHits && knownInvalid || tooManyAttacks) {
                                 event.setCancelled(true);
                                 this.player.onPacketCancel();
                              }

                           }
                        }
                     }
                  }
               }
            }
         } else {
            if (this.shouldModifyPackets() && this.player.compensatedEntities.serverPositionsMap.containsKey(entityId)) {
               event.setCancelled(true);
               this.player.onPacketCancel();
            }

         }
      }
   }

   private boolean isKnownInvalid(PacketEntity reachEntity, boolean hasAttackRange, float itemMaxReach, float itemHitboxMargin) {
      if ((blacklisted.contains(reachEntity.getType()) || !reachEntity.isLivingEntity) && reachEntity.getType() != EntityTypes.END_CRYSTAL) {
         return false;
      } else if (this.player.gamemode != GameMode.CREATIVE && this.player.gamemode != GameMode.SPECTATOR) {
         if (this.player.inVehicle()) {
            return false;
         } else if (this.cancelBuffer != (double)0.0F) {
            CheckResult result = this.checkReach(reachEntity, this.player.x, this.player.y, this.player.z, hasAttackRange, itemMaxReach, itemHitboxMargin, true);
            return result.isFlag();
         } else {
            SimpleCollisionBox targetBox = this.getTargetBox(reachEntity);
            double maxReach = this.applyReachModifiers(targetBox, hasAttackRange, itemMaxReach, itemHitboxMargin, !this.player.packetStateData.didLastMovementIncludePosition);
            return ReachUtils.getMinReachToBox(this.player, targetBox) > maxReach;
         }
      } else {
         return false;
      }
   }

   private void tickBetterReachCheckWithAngle() {
      for(Int2ObjectMap.Entry<InteractionData> attack : this.playerAttackQueue.int2ObjectEntrySet()) {
         PacketEntity reachEntity = this.player.compensatedEntities.entityMap.get(attack.getIntKey());
         if (reachEntity != null) {
            InteractionData interactionData = (InteractionData)attack.getValue();
            CheckResult result = this.checkReach(reachEntity, interactionData.x, interactionData.y, interactionData.z, interactionData.hasAttackRange, interactionData.maxReach, interactionData.hitboxMargin, false);
            switch (result.type().ordinal()) {
               case 0:
                  String added = ", type=" + reachEntity.getType().getName().getKey();
                  if (reachEntity instanceof PacketEntitySizeable) {
                     PacketEntitySizeable sizeable = (PacketEntitySizeable)reachEntity;
                     added = added + ", size=" + sizeable.size;
                  }

                  String var10 = result.verbose();
                  this.flagAndAlert(var10 + added);
                  break;
               case 1:
                  String added = "type=" + reachEntity.getType().getName().getKey();
                  if (reachEntity instanceof PacketEntitySizeable) {
                     PacketEntitySizeable sizeable = (PacketEntitySizeable)reachEntity;
                     added = added + ", size=" + sizeable.size;
                  }

                  Hitboxes var10000 = (Hitboxes)this.player.checkManager.getCheck(Hitboxes.class);
                  String var10001 = result.verbose();
                  var10000.flagAndAlert(var10001 + added);
            }
         }
      }

      this.playerAttackQueue.clear();
   }

   private @NotNull CheckResult checkReach(PacketEntity reachEntity, double x, double y, double z, boolean hasAttackRange, float itemMaxReach, float itemHitboxMargin, boolean isPrediction) {
      SimpleCollisionBox targetBox = this.getTargetBox(reachEntity);
      double maxReach = this.applyReachModifiers(targetBox, hasAttackRange, itemMaxReach, itemHitboxMargin, !this.player.packetStateData.didLastLastMovementIncludePosition);
      double minDistance = Double.MAX_VALUE;
      List<Vector3dm> possibleLookDirs = new ArrayList(Collections.singletonList(ReachUtils.getLook(this.player, this.player.yaw, this.player.pitch)));
      if (!isPrediction && this.player.getClientVersion().isNewerThanOrEquals(ClientVersion.V_1_8)) {
         possibleLookDirs.add(ReachUtils.getLook(this.player, this.player.lastYaw, this.player.pitch));
         if (this.player.getClientVersion().isNewerThanOrEquals(ClientVersion.V_1_9)) {
            possibleLookDirs.add(ReachUtils.getLook(this.player, this.player.lastYaw, this.player.lastPitch));
         }
      }

      double distance = maxReach + (double)3.0F;
      double[] possibleEyeHeights = this.player.getPossibleEyeHeights();

      for(Vector3dm lookVec : possibleLookDirs) {
         lookVec.multiply(distance);

         for(double eye : possibleEyeHeights) {
            Vector3d eyePos = new Vector3d(x, y + eye, z);
            Vector3d endReachPos = eyePos.add(lookVec.getX(), lookVec.getY(), lookVec.getZ());
            Vector3d intercept = (Vector3d)ReachUtils.calculateIntercept(targetBox, eyePos, endReachPos).first();
            if (ReachUtils.isVecInside(targetBox, eyePos)) {
               minDistance = (double)0.0F;
               break;
            }

            if (intercept != null) {
               minDistance = Math.min(eyePos.distance(intercept), minDistance);
            }
         }
      }

      if (!blacklisted.contains(reachEntity.getType()) && reachEntity.isLivingEntity || reachEntity.getType() == EntityTypes.END_CRYSTAL) {
         if (minDistance == Double.MAX_VALUE) {
            this.cancelBuffer = (double)1.0F;
            return new CheckResult(Reach.ResultType.HITBOX, "");
         }

         if (minDistance > maxReach) {
            this.cancelBuffer = (double)1.0F;
            ResultType var10002 = Reach.ResultType.REACH;
            Object[] var10004 = new Object[]{minDistance};
            return new CheckResult(var10002, String.format("%.5f", var10004) + " blocks");
         }

         this.cancelBuffer = Math.max((double)0.0F, this.cancelBuffer - (double)0.25F);
      }

      return NONE;
   }

   private SimpleCollisionBox getTargetBox(PacketEntity reachEntity) {
      return reachEntity.getType() == EntityTypes.END_CRYSTAL ? new SimpleCollisionBox(reachEntity.trackedServerPosition.getPos().subtract((double)1.0F, (double)0.0F, (double)1.0F), reachEntity.trackedServerPosition.getPos().add((double)1.0F, (double)2.0F, (double)1.0F)) : reachEntity.getPossibleCollisionBoxes();
   }

   private double applyReachModifiers(SimpleCollisionBox targetBox, boolean hasAttackRange, float itemMaxReach, float itemHitboxMargin, boolean giveMovementThreshold) {
      double hitboxMargin = this.threshold;
      double maxReach;
      if (hasAttackRange) {
         maxReach = (double)itemMaxReach;
         hitboxMargin += (double)itemHitboxMargin;
      } else {
         maxReach = this.player.compensatedEntities.self.getAttributeValue(Attributes.ENTITY_INTERACTION_RANGE);
         if (this.player.getClientVersion().isOlderThan(ClientVersion.V_1_9)) {
            hitboxMargin += (double)0.1F;
         }
      }

      if (giveMovementThreshold || this.player.canSkipTicks()) {
         hitboxMargin += this.player.getMovementThreshold();
      }

      targetBox.expand(hitboxMargin);
      return maxReach;
   }

   public void onReload(ConfigManager config) {
      this.cancelImpossibleHits = config.getBooleanElse("Reach.block-impossible-hits", true);
      this.threshold = config.getDoubleElse("Reach.threshold", 5.0E-4);
   }

   static {
      blacklisted = Arrays.asList(EntityTypes.BOAT, EntityTypes.CHEST_BOAT, EntityTypes.SHULKER);
      NONE = new CheckResult(Reach.ResultType.NONE, "");
      ATTACK_RANGE_COMPONENT_EXISTS = PacketEvents.getAPI().getServerManager().getVersion().isNewerThanOrEquals(ServerVersion.V_1_21_11);
      USE_1_8_HITBOX_MARGIN = PacketEvents.getAPI().getServerManager().getVersion().isOlderThanOrEquals(ServerVersion.V_1_8_8);
   }

   private static enum ResultType {
      REACH,
      HITBOX,
      NONE;

      // $FF: synthetic method
      private static ResultType[] $values() {
         return new ResultType[]{REACH, HITBOX, NONE};
      }
   }

   private static record CheckResult(ResultType type, String verbose) {
      public boolean isFlag() {
         return this.type != Reach.ResultType.NONE;
      }
   }

   private static record InteractionData(double x, double y, double z, boolean hasAttackRange, float maxReach, float hitboxMargin) {
   }
}
