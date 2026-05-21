package ac.grim.grimac.utils.data.packetentity;

import ac.grim.grimac.checks.impl.sprint.SprintD;
import ac.grim.grimac.player.GrimPlayer;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.PacketEvents;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.manager.server.ServerVersion;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.attribute.Attributes;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.entity.type.EntityTypes;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.item.enchantment.type.EnchantmentTypes;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.player.ClientVersion;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.player.GameMode;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.potion.PotionType;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.potion.PotionTypes;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerUpdateAttributes;
import ac.grim.grimac.utils.collisions.datatypes.SimpleCollisionBox;
import ac.grim.grimac.utils.data.attribute.ValuedAttribute;
import ac.grim.grimac.utils.inventory.EnchantmentHelper;
import ac.grim.grimac.utils.math.GrimMath;
import java.util.ArrayList;

public class PacketEntitySelf extends PacketEntity {
   private final GrimPlayer player;
   public int opLevel;

   public PacketEntitySelf(GrimPlayer player) {
      super(player, EntityTypes.PLAYER);
      this.player = player;
   }

   public PacketEntitySelf(GrimPlayer player, PacketEntitySelf old) {
      super(player, EntityTypes.PLAYER);
      this.player = player;
      this.opLevel = old.opLevel;
      this.attributeMap.putAll(old.attributeMap);
   }

   protected void initAttributes(GrimPlayer player) {
      super.initAttributes(player);
      if (player.getClientVersion().isOlderThan(ClientVersion.V_1_8)) {
         this.setAttribute(Attributes.STEP_HEIGHT, (double)0.5F);
      }

      ((ValuedAttribute)this.getAttribute(Attributes.SCALE).orElseThrow()).withSetRewriter((oldValue, newValue) -> {
         if (!player.getClientVersion().isOlderThanOrEquals(ClientVersion.V_1_20_5) && !newValue.equals(oldValue)) {
            player.possibleEyeHeights[2][0] = 0.4 * newValue;
            player.possibleEyeHeights[2][1] = 1.62 * newValue;
            player.possibleEyeHeights[2][2] = 1.27 * newValue;
            player.possibleEyeHeights[1][0] = 1.27 * newValue;
            player.possibleEyeHeights[1][1] = 1.62 * newValue;
            player.possibleEyeHeights[1][2] = 0.4 * newValue;
            player.possibleEyeHeights[0][0] = 1.62 * newValue;
            player.possibleEyeHeights[0][1] = 1.27 * newValue;
            player.possibleEyeHeights[0][2] = 0.4 * newValue;
            return newValue;
         } else {
            return oldValue;
         }
      });
      ValuedAttribute movementSpeed = ValuedAttribute.ranged(Attributes.MOVEMENT_SPEED, (double)0.1F, (double)0.0F, (double)1024.0F);
      movementSpeed.with(new WrapperPlayServerUpdateAttributes.Property(Attributes.MOVEMENT_SPEED, (double)0.1F, new ArrayList()));
      this.trackAttribute(movementSpeed);
      this.trackAttribute(ValuedAttribute.ranged(Attributes.ATTACK_DAMAGE, (double)2.0F, (double)0.0F, (double)2048.0F));
      this.trackAttribute(ValuedAttribute.ranged(Attributes.ATTACK_SPEED, (double)4.0F, (double)0.0F, (double)1024.0F).requiredVersion(player, ClientVersion.V_1_9).withGetRewriter((value) -> PacketEvents.getAPI().getServerManager().getVersion().isOlderThan(ServerVersion.V_1_9) ? (double)20.0F : value));
      this.trackAttribute(ValuedAttribute.ranged(Attributes.JUMP_STRENGTH, (double)0.42F, (double)0.0F, (double)32.0F).requiredVersion(player, ClientVersion.V_1_20_5));
      this.trackAttribute(ValuedAttribute.ranged(Attributes.BLOCK_BREAK_SPEED, (double)1.0F, (double)0.0F, (double)1024.0F).requiredVersion(player, ClientVersion.V_1_20_5));
      this.trackAttribute(ValuedAttribute.ranged(Attributes.MINING_EFFICIENCY, (double)0.0F, (double)0.0F, (double)1024.0F).requiredVersion(player, ClientVersion.V_1_21));
      this.trackAttribute(ValuedAttribute.ranged(Attributes.SUBMERGED_MINING_SPEED, 0.2, (double)0.0F, (double)20.0F).requiredVersion(player, ClientVersion.V_1_21));
      this.trackAttribute(ValuedAttribute.ranged(Attributes.ENTITY_INTERACTION_RANGE, (double)3.0F, (double)0.0F, (double)64.0F).requiredVersion(player, ClientVersion.V_1_20_5));
      this.trackAttribute(ValuedAttribute.ranged(Attributes.BLOCK_INTERACTION_RANGE, (double)4.5F, (double)0.0F, (double)64.0F).withGetRewriter((value) -> player.gamemode != GameMode.CREATIVE || !PacketEvents.getAPI().getServerManager().getVersion().isOlderThan(ServerVersion.V_1_20_5) && !player.getClientVersion().isOlderThan(ClientVersion.V_1_20_5) ? value : (double)5.0F).requiredVersion(player, ClientVersion.V_1_20_5));
      this.trackAttribute(ValuedAttribute.ranged(Attributes.WATER_MOVEMENT_EFFICIENCY, (double)0.0F, (double)0.0F, (double)1.0F).withGetRewriter((value) -> {
         if (player.getClientVersion().isOlderThan(ClientVersion.V_1_8)) {
            return (double)0.0F;
         } else {
            double depthStrider = (double)EnchantmentHelper.getMaximumEnchantLevel(player.inventory, EnchantmentTypes.DEPTH_STRIDER);
            if (player.getClientVersion().isOlderThan(ClientVersion.V_1_21)) {
               return depthStrider;
            } else {
               return PacketEvents.getAPI().getServerManager().getVersion().isOlderThan(ServerVersion.V_1_21) ? depthStrider / (double)3.0F : value;
            }
         }
      }).requiredVersion(player, ClientVersion.V_1_21));
      this.trackAttribute(ValuedAttribute.ranged(Attributes.MOVEMENT_EFFICIENCY, (double)0.0F, (double)0.0F, (double)1.0F).requiredVersion(player, ClientVersion.V_1_21));
      this.trackAttribute(ValuedAttribute.ranged(Attributes.SNEAKING_SPEED, 0.3, (double)0.0F, (double)1.0F).withGetRewriter((value) -> {
         if (player.getClientVersion().isOlderThan(ClientVersion.V_1_19)) {
            return (double)0.3F;
         } else {
            int swiftSneak = player.inventory.getLeggings().getEnchantmentLevel(EnchantmentTypes.SWIFT_SNEAK);
            double clamped = (double)GrimMath.clamp(0.3F + (float)swiftSneak * 0.15F, 0.0F, 1.0F);
            if (player.getClientVersion().isOlderThan(ClientVersion.V_1_21)) {
               return clamped;
            } else {
               return PacketEvents.getAPI().getServerManager().getVersion().isOlderThan(ServerVersion.V_1_21) ? clamped : value;
            }
         }
      }).requiredVersion(player, ClientVersion.V_1_21));
   }

   public boolean inVehicle() {
      return this.getRiding() != null;
   }

   public void addPotionEffect(PotionType effect, int amplifier) {
      if (effect == PotionTypes.BLINDNESS && !this.hasPotionEffect(PotionTypes.BLINDNESS)) {
         ((SprintD)this.player.checkManager.getPostPredictionCheck(SprintD.class)).startedSprintingBeforeBlind = this.player.isSprinting;
      }

      this.player.pointThreeEstimator.updatePlayerPotions(effect, amplifier);
      super.addPotionEffect(effect, amplifier);
   }

   public void removePotionEffect(PotionType effect) {
      this.player.pointThreeEstimator.updatePlayerPotions(effect, (Integer)null);
      super.removePotionEffect(effect);
   }

   public void onFirstTransaction(boolean relative, boolean hasPos, double relX, double relY, double relZ, GrimPlayer player) {
   }

   public void onSecondTransaction() {
   }

   public SimpleCollisionBox getPossibleCollisionBoxes() {
      return this.player.boundingBox.copy();
   }
}
