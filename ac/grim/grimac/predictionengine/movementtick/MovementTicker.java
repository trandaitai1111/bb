package ac.grim.grimac.predictionengine.movementtick;

import ac.grim.grimac.player.GrimPlayer;
import ac.grim.grimac.predictionengine.PlayerBaseTick;
import ac.grim.grimac.predictionengine.UncertaintyHandler;
import ac.grim.grimac.predictionengine.predictions.PredictionEngine;
import ac.grim.grimac.predictionengine.predictions.PredictionEngineElytra;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.PacketEvents;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.manager.server.ServerVersion;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.attribute.Attributes;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.entity.type.EntityTypes;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.player.ClientVersion;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.player.GameMode;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.potion.PotionTypes;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.world.states.defaulttags.BlockTags;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.world.states.type.StateType;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.world.states.type.StateTypes;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.util.Vector3d;
import ac.grim.grimac.utils.collisions.datatypes.SimpleCollisionBox;
import ac.grim.grimac.utils.data.VectorData;
import ac.grim.grimac.utils.data.packetentity.PacketEntity;
import ac.grim.grimac.utils.data.packetentity.PacketEntityStrider;
import ac.grim.grimac.utils.enums.FluidTag;
import ac.grim.grimac.utils.math.GrimMath;
import ac.grim.grimac.utils.math.Vector3dm;
import ac.grim.grimac.utils.nmsutil.BlockProperties;
import ac.grim.grimac.utils.nmsutil.Collisions;
import ac.grim.grimac.utils.nmsutil.EntityTypeTags;
import ac.grim.grimac.utils.nmsutil.FluidFallingAdjustedMovement;
import ac.grim.grimac.utils.nmsutil.GetBoundingBox;
import ac.grim.grimac.utils.nmsutil.MainSupportingBlockPosFinder;
import ac.grim.grimac.utils.team.EntityPredicates;
import ac.grim.grimac.utils.team.EntityTeam;
import ac.grim.grimac.utils.team.TeamHandler;
import ac.grim.grimac.utils.viaversion.ViaVersionUtil;
import com.viaversion.viaversion.api.Via;
import lombok.Generated;

public class MovementTicker {
   public final GrimPlayer player;

   public static void handleEntityCollisions(GrimPlayer player) {
      boolean serverSupported = PacketEvents.getAPI().getServerManager().getVersion().isNewerThanOrEquals(ServerVersion.V_1_9);
      boolean hasEntityPushing = !player.getClientVersion().isOlderThan(ClientVersion.V_1_9) && (serverSupported || ViaVersionUtil.isAvailable && !Via.getConfig().isPreventCollision());
      if (hasEntityPushing) {
         int possibleCollidingEntities = 0;
         int possibleRiptideEntities = 0;
         if (!player.inVehicle() && player.gamemode != GameMode.SPECTATOR) {
            SimpleCollisionBox playerBox = GetBoundingBox.getBoundingBoxFromPosAndSize(player, player.lastX, player.lastY, player.lastZ, 0.6F, 1.8F);
            playerBox.encompass(GetBoundingBox.getBoundingBoxFromPosAndSize(player, player.x, player.y, player.z, 0.6F, 1.8F).expand(player.getMovementThreshold()));
            playerBox.expand(0.2);
            TeamHandler teamHandler = (TeamHandler)player.checkManager.getPacketCheck(TeamHandler.class);
            EntityTeam playerTeam = teamHandler != null ? teamHandler.getPlayerTeam() : null;

            for(PacketEntity entity : player.compensatedEntities.entityMap.values()) {
               SimpleCollisionBox entityBox = entity.getPossibleCollisionBoxes();
               if (playerBox.isCollided(entityBox)) {
                  ++possibleRiptideEntities;
                  if (entity.isPushable()) {
                     if (serverSupported) {
                        EntityTeam entityTeam = teamHandler != null ? teamHandler.getEntityTeam(entity) : null;
                        if (!EntityPredicates.canBePushedBy(entityTeam, playerTeam)) {
                           continue;
                        }
                     }

                     ++possibleCollidingEntities;
                  }
               }
            }
         }

         if (player.isGliding && possibleCollidingEntities > 0) {
            UncertaintyHandler var10000 = player.uncertaintyHandler;
            var10000.yNegativeUncertainty -= 0.05;
            var10000 = player.uncertaintyHandler;
            var10000.yPositiveUncertainty += 0.05;
         }

         player.uncertaintyHandler.riptideEntities.add(possibleRiptideEntities);
         player.uncertaintyHandler.collidingEntities.add(possibleCollidingEntities);
      }
   }

   private boolean isHorizontalCollisionSoft(Vector3dm collide) {
      double horizontalLengthSquared = collide.getX() * collide.getX() + collide.getZ() * collide.getZ();
      if (horizontalLengthSquared < (double)1.0E-5F) {
         return false;
      } else {
         float xxa = (float)this.player.predictedVelocity.input.getX();
         float zza = (float)this.player.predictedVelocity.input.getZ();
         float yawInRadians = this.player.yaw * ((float)Math.PI / 180F);
         double sin = (double)this.player.trigHandler.sin(yawInRadians);
         double cos = (double)this.player.trigHandler.cos(yawInRadians);
         double g = (double)xxa * cos - (double)zza * sin;
         double h = (double)zza * cos + (double)xxa * sin;
         double i = g * g + h * h;
         return i >= (double)1.0E-5F && Math.acos((g * collide.getX() + h * collide.getZ()) / Math.sqrt(i * horizontalLengthSquared)) < (double)0.13962634F;
      }
   }

   public void move(Vector3dm inputVel, Vector3dm collide) {
      if (this.player.stuckSpeedMultiplier.getX() < 0.99) {
         this.player.clientVelocity = new Vector3dm();
      }

      if (this.player.getClientVersion().isNewerThanOrEquals(ClientVersion.V_1_18_2)) {
         boolean xAxis = !GrimMath.equal(inputVel.getX(), collide.getX());
         boolean zAxis = !GrimMath.equal(inputVel.getZ(), collide.getZ());
         if (xAxis) {
            this.player.clientVelocity.setX(0);
         }

         if (zAxis) {
            this.player.clientVelocity.setZ(0);
         }

         this.player.horizontalCollision = xAxis || zAxis;
         this.player.softHorizontalCollision = this.player.horizontalCollision && this.isHorizontalCollisionSoft(collide);
      } else {
         if (inputVel.getX() != collide.getX()) {
            this.player.clientVelocity.setX(0);
         }

         if (inputVel.getZ() != collide.getZ()) {
            this.player.clientVelocity.setZ(0);
         }

         this.player.horizontalCollision = inputVel.getX() != collide.getX() || inputVel.getZ() != collide.getZ();
      }

      this.player.verticalCollision = inputVel.getY() != collide.getY();
      boolean calculatedOnGround = this.player.verticalCollision && inputVel.getY() < (double)0.0F;
      if (inputVel.getY() == -1.0E-7 && collide.getY() > -1.0E-7 && collide.getY() <= (double)0.0F && !this.player.inVehicle()) {
         calculatedOnGround = this.player.onGround;
      }

      this.player.clientClaimsLastOnGround = this.player.onGround;
      if (this.player.inVehicle() && this.player.clientControlledVerticalCollision && this.player.uncertaintyHandler.isStepMovement && (inputVel.getY() <= (double)0.0F || this.player.predictedVelocity.isSwimHop())) {
         calculatedOnGround = true;
      }

      if (this.player.inVehicle() || !this.player.exemptOnGround()) {
         this.player.onGround = calculatedOnGround;
      }

      this.player.boundingBox = GetBoundingBox.getCollisionBoxForPlayer(this.player, this.player.x, this.player.y, this.player.z);
      PacketEntity riding = this.player.compensatedEntities.self.getRiding();
      if (this.player.getClientVersion() != ClientVersion.V_1_21_4 && !this.player.wasTouchingWater && (riding == null || !riding.isBoat && !riding.isHappyGhast)) {
         if (this.player.getClientVersion().isOlderThanOrEquals(ClientVersion.V_1_21_11)) {
            PlayerBaseTick.updateInWaterStateAndDoWaterCurrentPushing(this.player);
         } else {
            PlayerBaseTick.updateFluidInteraction(this.player);
         }
      }

      if (this.player.onGround) {
         this.player.fallDistance = (double)0.0F;
      } else if (collide.getY() < (double)0.0F) {
         GrimPlayer var10000 = this.player;
         var10000.fallDistance -= collide.getY();
         this.player.vehicleData.lastYd = collide.getY();
      }

      if (riding instanceof PacketEntityStrider) {
         Collisions.handleInsideBlocks(this.player);
      }

      this.player.mainSupportingBlockData = MainSupportingBlockPosFinder.findMainSupportingBlockPos(this.player, this.player.mainSupportingBlockData, new Vector3d(collide.getX(), collide.getY(), collide.getZ()), this.player.boundingBox, this.player.onGround);
      StateType onBlock = BlockProperties.getOnPos(this.player, this.player.mainSupportingBlockData, new Vector3d(this.player.x, this.player.y, this.player.z));
      if (inputVel.getY() != collide.getY()) {
         if (this.player.getClientVersion().isNewerThanOrEquals(ClientVersion.V_1_8) && (onBlock == StateTypes.SLIME_BLOCK || onBlock == StateTypes.HONEY_BLOCK && this.player.getClientVersion().isOlderThanOrEquals(ClientVersion.V_1_14_4))) {
            if (this.player.isSneaking) {
               this.player.clientVelocity.setY(0);
            } else if (this.player.clientVelocity.getY() < (double)0.0F) {
               this.player.clientVelocity.setY(-this.player.clientVelocity.getY() * (riding != null && !riding.isLivingEntity ? 0.8 : (double)1.0F));
            }
         } else if (BlockTags.BEDS.contains(onBlock) && this.player.getClientVersion().isNewerThanOrEquals(ClientVersion.V_1_12)) {
            if (this.player.isSneaking) {
               this.player.clientVelocity.setY(0);
            } else if (this.player.clientVelocity.getY() < (double)0.0F) {
               this.player.clientVelocity.setY(-this.player.clientVelocity.getY() * (double)0.66F * (riding != null && !riding.isLivingEntity ? 0.8 : (double)1.0F));
            }
         } else {
            this.player.clientVelocity.setY(0);
         }
      }

      collide = PredictionEngine.clampMovementToHardBorder(this.player, collide);
      if (!(collide.lengthSquared() <= 1.0E-7) || !this.player.getClientVersion().isOlderThan(ClientVersion.V_1_21_2) && !(inputVel.lengthSquared() - collide.lengthSquared() >= 1.0E-7)) {
         if (this.player.getClientVersion().isNewerThanOrEquals(ClientVersion.V_1_21_5)) {
            Vector3d from = new Vector3d(this.player.lastX, this.player.lastY, this.player.lastZ);
            Vector3d to = new Vector3d(this.player.x, this.player.y, this.player.z);
            this.player.addMovementThisTick(new GrimPlayer.Movement(from, to, new Vector3d(inputVel.getX(), inputVel.getY(), inputVel.getZ())));
         }
      } else {
         collide = new Vector3dm();
      }

      this.player.predictedVelocity = new VectorData(collide.clone(), this.player.predictedVelocity.lastVector, this.player.predictedVelocity.vectorType);
      float f = BlockProperties.getBlockSpeedFactor(this.player, this.player.mainSupportingBlockData, new Vector3d(this.player.x, this.player.y, this.player.z));
      this.player.clientVelocity.multiply((double)f, (double)1.0F, (double)f);
      if (!this.player.getClientVersion().isNewerThanOrEquals(ClientVersion.V_1_21_2)) {
         if (this.player.stuckSpeedMultiplier.getX() < 0.99) {
            this.player.uncertaintyHandler.lastStuckSpeedMultiplier.reset();
         }

         this.player.stuckSpeedMultiplier = new Vector3dm(1, 1, 1);
         if (this.player.getClientVersion().isOlderThan(ClientVersion.V_1_16)) {
            this.player.wasTouchingLava = false;
         }

         Collisions.handleInsideBlocks(this.player);
         if (this.player.stuckSpeedMultiplier.getX() < 0.9) {
            this.player.fallDistance = (double)0.0F;
         }

         if (this.player.isFlying) {
            this.player.stuckSpeedMultiplier = new Vector3dm(1, 1, 1);
         }

      }
   }

   public void livingEntityAIStep() {
      handleEntityCollisions(this.player);
      SimpleCollisionBox oldBB = this.player.boundingBox.copy();
      if (!this.player.inVehicle()) {
         this.playerEntityTravel();
      } else {
         this.livingEntityTravel();
      }

      this.player.uncertaintyHandler.xNegativeUncertainty = (double)0.0F;
      this.player.uncertaintyHandler.xPositiveUncertainty = (double)0.0F;
      this.player.uncertaintyHandler.yNegativeUncertainty = (double)0.0F;
      this.player.uncertaintyHandler.yPositiveUncertainty = (double)0.0F;
      this.player.uncertaintyHandler.zNegativeUncertainty = (double)0.0F;
      this.player.uncertaintyHandler.zPositiveUncertainty = (double)0.0F;
      if (this.player.uncertaintyHandler.lastTeleportTicks.hasOccurredSince(0)) {
         UncertaintyHandler var10000 = this.player.uncertaintyHandler;
         var10000.yNegativeUncertainty -= 0.02;
      }

      if (this.player.isFlying) {
         SimpleCollisionBox playerBox = GetBoundingBox.getCollisionBoxForPlayer(this.player, this.player.lastX, this.player.lastY, this.player.lastZ);
         if (!Collisions.isEmpty(this.player, playerBox.copy().offset((double)0.0F, 0.1, (double)0.0F))) {
            this.player.uncertaintyHandler.yPositiveUncertainty = (double)(this.player.flySpeed * 5.0F);
         }

         if (!Collisions.isEmpty(this.player, playerBox.copy().offset((double)0.0F, -0.1, (double)0.0F))) {
            this.player.uncertaintyHandler.yNegativeUncertainty = (double)(this.player.flySpeed * -5.0F);
         }
      }

      if (!this.player.getClientVersion().isOlderThan(ClientVersion.V_1_14) && !this.player.getClientVersion().isNewerThanOrEquals(ClientVersion.V_1_18_2)) {
         oldBB.expand(-1.0E-7);
         double posX = Math.max((double)0.0F, this.player.predictedVelocity.vector.getX()) + 1.0E-7;
         double negX = Math.min((double)0.0F, this.player.predictedVelocity.vector.getX()) - 1.0E-7;
         double posZ = Math.max((double)0.0F, this.player.predictedVelocity.vector.getZ()) + 1.0E-7;
         double negZ = Math.min((double)0.0F, this.player.predictedVelocity.vector.getZ()) - 1.0E-7;
         boolean xAxisCollision = !Collisions.isEmpty(this.player, oldBB.expandMin(negX, (double)0.0F, (double)0.0F).expandMax(posX, (double)0.0F, (double)0.0F));
         boolean zAxisCollision = !Collisions.isEmpty(this.player, oldBB.expandMin((double)0.0F, (double)0.0F, negZ).expandMax((double)0.0F, (double)0.0F, posZ));
         zAxisCollision = zAxisCollision || this.player.actualMovement.getZ() == (double)0.0F;
         if (zAxisCollision && xAxisCollision) {
            double playerSpeed = this.player.speed;
            if (this.player.wasTouchingWater) {
               float swimSpeed = 0.02F;
               if (this.player.depthStriderLevel > 0.0F) {
                  swimSpeed = (float)((double)swimSpeed + (this.player.speed - (double)swimSpeed) * (double)this.player.depthStriderLevel / (double)3.0F);
               }

               playerSpeed = (double)swimSpeed;
            } else if (this.player.wasTouchingLava) {
               playerSpeed = (double)0.02F;
            } else if (this.player.isGliding) {
               playerSpeed = 0.4;
               UncertaintyHandler var17 = this.player.uncertaintyHandler;
               var17.yNegativeUncertainty -= 0.05;
               var17 = this.player.uncertaintyHandler;
               var17.yPositiveUncertainty += 0.05;
            }

            UncertaintyHandler var19 = this.player.uncertaintyHandler;
            var19.xNegativeUncertainty -= playerSpeed * (double)3.0F;
            var19 = this.player.uncertaintyHandler;
            var19.xPositiveUncertainty += playerSpeed * (double)3.0F;
         }

      }
   }

   public void playerEntityTravel() {
      if (this.player.isFlying && !this.player.inVehicle()) {
         double oldY = this.player.clientVelocity.getY();
         double oldYJumping = oldY + (double)(this.player.flySpeed * 3.0F);
         this.livingEntityTravel();
         if (!this.player.predictedVelocity.isKnockback() && !this.player.predictedVelocity.isTrident() && this.player.uncertaintyHandler.yPositiveUncertainty == (double)0.0F && this.player.uncertaintyHandler.yNegativeUncertainty == (double)0.0F && !this.player.isGliding) {
            if (Math.abs(oldY - this.player.actualMovement.getY()) < oldYJumping - this.player.actualMovement.getY()) {
               this.player.clientVelocity.setY(oldY * 0.6);
            } else {
               this.player.clientVelocity.setY(oldYJumping * 0.6);
            }
         } else {
            this.player.clientVelocity.setY(this.player.actualMovement.getY() * 0.6);
         }
      } else {
         this.livingEntityTravel();
      }

   }

   public void doWaterMove(float swimSpeed, boolean isFalling, float swimFriction) {
   }

   public void doLavaMove() {
   }

   public void doNormalMove(float blockFriction) {
   }

   public void livingEntityTravel() {
      double playerGravity = !this.player.inVehicle() ? this.player.compensatedEntities.self.getAttributeValue(Attributes.GRAVITY) : this.player.compensatedEntities.self.getRiding().getAttributeValue(Attributes.GRAVITY);
      boolean isFalling = this.player.actualMovement.getY() <= (double)0.0F;
      if (isFalling && this.player.compensatedEntities.getSlowFallingAmplifier().isPresent()) {
         playerGravity = this.player.getClientVersion().isOlderThan(ClientVersion.V_1_20_5) ? 0.01 : Math.min(playerGravity, 0.01);
         this.player.fallDistance = (double)0.0F;
      }

      this.player.gravity = playerGravity;
      double lavaLevel = (double)0.0F;
      if (this.canStandOnLava()) {
         lavaLevel = (double)this.player.compensatedWorld.getLavaFluidLevelAt(GrimMath.floor(this.player.lastX), GrimMath.floor(this.player.lastY), GrimMath.floor(this.player.lastZ));
      }

      if (this.player.wasTouchingWater && !this.player.isFlying) {
         boolean isSkeletonHorse = this.player.inVehicle() && this.player.compensatedEntities.self.getRiding().getType() == EntityTypes.SKELETON_HORSE && this.player.getClientVersion().isNewerThanOrEquals(ClientVersion.V_1_13);
         float swimFriction = this.player.isSprinting && this.player.getClientVersion().isNewerThanOrEquals(ClientVersion.V_1_13) ? 0.9F : (isSkeletonHorse ? 0.96F : 0.8F);
         float swimSpeed = 0.02F;
         if (this.player.getClientVersion().isOlderThan(ClientVersion.V_1_21) && this.player.depthStriderLevel > 3.0F) {
            this.player.depthStriderLevel = 3.0F;
         }

         if (!this.player.lastOnGround) {
            GrimPlayer var10000 = this.player;
            var10000.depthStriderLevel *= 0.5F;
         }

         if (this.player.depthStriderLevel > 0.0F) {
            float divisor = this.player.getClientVersion().isNewerThanOrEquals(ClientVersion.V_1_21) ? 1.0F : 3.0F;
            swimFriction += (0.54600006F - swimFriction) * this.player.depthStriderLevel / divisor;
            swimSpeed = (float)((double)swimSpeed + (this.player.speed - (double)swimSpeed) * (double)this.player.depthStriderLevel / (double)divisor);
         }

         if (this.player.compensatedEntities.getPotionLevelForPlayer(PotionTypes.DOLPHINS_GRACE).isPresent()) {
            swimFriction = 0.96F;
         }

         this.player.friction = swimFriction;
         this.doWaterMove(swimSpeed, isFalling, swimFriction);
         this.player.isClimbing = Collisions.onClimbable(this.player, this.player.x, this.player.y, this.player.z);
         if (this.player.getClientVersion().isNewerThanOrEquals(ClientVersion.V_1_14) && this.player.isClimbing) {
            this.player.lastWasClimbing = FluidFallingAdjustedMovement.getFluidFallingAdjustedMovement(this.player, playerGravity, isFalling, this.player.clientVelocity.clone().setY(0.1600000023841858)).getY();
         }

         this.floatInWaterWhileRidden();
      } else {
         this.player.canFloatWhileRidden = false;
         if (!this.player.wasTouchingLava || this.player.isFlying || lavaLevel > (double)0.0F && this.canStandOnLava()) {
            if (this.player.isGliding) {
               if (this.player.getClientVersion().isNewerThanOrEquals(ClientVersion.V_1_21_5) && Collisions.onClimbable(this.player, this.player.lastX, this.player.lastY, this.player.lastZ)) {
                  float blockFriction = BlockProperties.getFriction(this.player, this.player.mainSupportingBlockData, new Vector3d(this.player.lastX, this.player.lastY, this.player.lastZ));
                  this.player.friction = this.player.lastOnGround ? blockFriction * 0.91F : 0.91F;
                  this.doNormalMove(blockFriction);
                  this.player.isGliding = false;
                  this.player.pointThreeEstimator.updatePlayerGliding();
               } else {
                  this.player.friction = 0.99F;
                  if (this.player.clientVelocity.getY() > (double)-0.5F) {
                     this.player.fallDistance = (double)1.0F;
                  }

                  (new PredictionEngineElytra()).guessBestMovement(0.0F, this.player);
               }
            } else {
               float blockFriction = BlockProperties.getFriction(this.player, this.player.mainSupportingBlockData, new Vector3d(this.player.lastX, this.player.lastY, this.player.lastZ));
               this.player.friction = this.player.lastOnGround ? blockFriction * 0.91F : 0.91F;
               this.doNormalMove(blockFriction);
            }
         } else {
            this.player.friction = 0.5F;
            this.doLavaMove();
            if (this.player.getClientVersion().isNewerThanOrEquals(ClientVersion.V_1_16) && this.player.getFluidHeight(FluidTag.LAVA) <= 0.4) {
               this.player.clientVelocity = this.player.clientVelocity.multiply((double)0.5F, (double)0.8F, (double)0.5F);
               this.player.clientVelocity = FluidFallingAdjustedMovement.getFluidFallingAdjustedMovement(this.player, playerGravity, isFalling, this.player.clientVelocity);
            } else {
               this.player.clientVelocity.multiply((double)0.5F);
            }

            if (this.player.hasGravity) {
               this.player.clientVelocity.add((double)0.0F, -playerGravity / (double)4.0F, (double)0.0F);
            }
         }
      }

      Collisions.applyEffectsFromBlocks(this.player);
   }

   private boolean canFloatWhileRidden() {
      if (!this.player.getClientVersion().isOlderThan(ClientVersion.V_1_21_11) && this.player.inVehicle()) {
         PacketEntity vehicle = this.player.getVehicle();
         double fluidHeight = this.player.getFluidHeight(FluidTag.WATER);
         return EntityTypeTags.CAN_FLOAT_WHILE_RIDDEN.anyOf(vehicle.getType()) && fluidHeight > 0.4;
      } else {
         return false;
      }
   }

   private void floatInWaterWhileRidden() {
      this.player.canFloatWhileRidden = this.canFloatWhileRidden();
      if (this.player.canFloatWhileRidden) {
         this.player.clientVelocity.add((double)0.0F, (double)0.04F, (double)0.0F);
      }

   }

   public boolean canStandOnLava() {
      return false;
   }

   @Generated
   public MovementTicker(GrimPlayer player) {
      this.player = player;
   }
}
