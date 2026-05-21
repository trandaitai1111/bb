package ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.attribute;

import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.player.ClientVersion;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.resources.ResourceLocation;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.util.mappings.VersionedRegistry;
import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;

public final class Attributes {
   private static final VersionedRegistry<Attribute> REGISTRY = new VersionedRegistry<Attribute>("attribute");
   public static final Attribute ARMOR = define("armor", "generic", (double)0.0F, (double)0.0F, (double)30.0F);
   public static final Attribute ARMOR_TOUGHNESS = define("armor_toughness", "generic", (double)0.0F, (double)0.0F, (double)20.0F);
   public static final Attribute ATTACK_DAMAGE = define("attack_damage", "generic", (double)2.0F, (double)0.0F, (double)2048.0F);
   public static final Attribute ATTACK_KNOCKBACK = define("attack_knockback", "generic", (double)0.0F, (double)0.0F, (double)5.0F);
   public static final Attribute ATTACK_SPEED = define("attack_speed", "generic", (double)4.0F, (double)0.0F, (double)1024.0F);
   public static final Attribute FLYING_SPEED = define("flying_speed", "generic", 0.4, (double)0.0F, (double)1024.0F);
   public static final Attribute FOLLOW_RANGE = define("follow_range", "generic", (double)32.0F, (double)0.0F, (double)2048.0F);
   public static final Attribute KNOCKBACK_RESISTANCE = define("knockback_resistance", "generic", (double)0.0F, (double)0.0F, (double)1.0F);
   public static final Attribute LUCK = define("luck", "generic", (double)0.0F, (double)-1024.0F, (double)1024.0F);
   public static final Attribute MAX_HEALTH = define("max_health", "generic", (double)20.0F, (double)1.0F, (double)1024.0F);
   public static final Attribute MOVEMENT_SPEED = define("movement_speed", "generic", 0.7, (double)0.0F, (double)1024.0F);
   public static final Attribute SPAWN_REINFORCEMENTS = define("spawn_reinforcements", "zombie", (double)0.0F, (double)0.0F, (double)1.0F);
   public static final Attribute MAX_ABSORPTION = define("max_absorption", "generic", (double)0.0F, (double)0.0F, (double)2048.0F);
   public static final Attribute BLOCK_BREAK_SPEED = define("block_break_speed", "player", (double)1.0F, (double)0.0F, (double)1024.0F);
   public static final Attribute BLOCK_INTERACTION_RANGE = define("block_interaction_range", "player", (double)4.5F, (double)0.0F, (double)64.0F);
   public static final Attribute ENTITY_INTERACTION_RANGE = define("entity_interaction_range", "player", (double)3.0F, (double)0.0F, (double)64.0F);
   public static final Attribute FALL_DAMAGE_MULTIPLIER = define("fall_damage_multiplier", "generic", (double)1.0F, (double)0.0F, (double)100.0F);
   public static final Attribute GRAVITY = define("gravity", "generic", 0.08, (double)-1.0F, (double)1.0F);
   public static final Attribute JUMP_STRENGTH = define("jump_strength", "generic", 0.42, (double)0.0F, (double)32.0F);
   public static final Attribute SAFE_FALL_DISTANCE = define("safe_fall_distance", "generic", (double)3.0F, (double)0.0F, (double)1024.0F);
   public static final Attribute SCALE = define("scale", "generic", (double)1.0F, (double)0.0625F, (double)16.0F);
   public static final Attribute STEP_HEIGHT = define("step_height", "generic", 0.6, (double)0.0F, (double)10.0F);
   public static final Attribute BURNING_TIME = define("burning_time", "generic", (double)0.0F, (double)1.0F, (double)1024.0F);
   public static final Attribute EXPLOSION_KNOCKBACK_RESISTANCE = define("explosion_knockback_resistance", "generic", (double)0.0F, (double)0.0F, (double)1.0F);
   public static final Attribute MINING_EFFICIENCY = define("mining_efficiency", "player", (double)0.0F, (double)0.0F, (double)1024.0F);
   public static final Attribute MOVEMENT_EFFICIENCY = define("movement_efficiency", "generic", (double)0.0F, (double)0.0F, (double)1.0F);
   public static final Attribute OXYGEN_BONUS = define("oxygen_bonus", "generic", (double)0.0F, (double)0.0F, (double)1024.0F);
   public static final Attribute SNEAKING_SPEED = define("sneaking_speed", "player", 0.3, (double)0.0F, (double)1.0F);
   public static final Attribute SUBMERGED_MINING_SPEED = define("submerged_mining_speed", "player", 0.2, (double)0.0F, (double)20.0F);
   public static final Attribute SWEEPING_DAMAGE_RATIO = define("sweeping_damage_ratio", "player", (double)0.0F, (double)0.0F, (double)1.0F);
   public static final Attribute WATER_MOVEMENT_EFFICIENCY = define("water_movement_efficiency", "generic", (double)0.0F, (double)0.0F, (double)1.0F);
   public static final Attribute TEMPT_RANGE = define("tempt_range", (String)null, (double)10.0F, (double)0.0F, (double)2048.0F);
   public static final Attribute CAMERA_DISTANCE = define("camera_distance", (String)null, (double)4.0F, (double)0.0F, (double)32.0F);
   public static final Attribute WAYPOINT_TRANSMIT_RANGE = define("waypoint_transmit_range", (String)null, (double)0.0F, (double)0.0F, (double)6.0E7F);
   public static final Attribute WAYPOINT_RECEIVE_RANGE = define("waypoint_receive_range", (String)null, (double)0.0F, (double)0.0F, (double)6.0E7F);
   @ApiStatus.Obsolete
   public static final Attribute HORSE_JUMP_STRENGTH = define("horse.jump_strength", (String)null, 0.7, (double)0.0F, (double)2.0F);
   /** @deprecated */
   @Deprecated
   public static final Attribute GENERIC_ARMOR;
   /** @deprecated */
   @Deprecated
   public static final Attribute GENERIC_ARMOR_TOUGHNESS;
   /** @deprecated */
   @Deprecated
   public static final Attribute GENERIC_ATTACK_DAMAGE;
   /** @deprecated */
   @Deprecated
   public static final Attribute GENERIC_ATTACK_KNOCKBACK;
   /** @deprecated */
   @Deprecated
   public static final Attribute GENERIC_ATTACK_SPEED;
   /** @deprecated */
   @Deprecated
   public static final Attribute GENERIC_FLYING_SPEED;
   /** @deprecated */
   @Deprecated
   public static final Attribute GENERIC_FOLLOW_RANGE;
   /** @deprecated */
   @Deprecated
   public static final Attribute GENERIC_KNOCKBACK_RESISTANCE;
   /** @deprecated */
   @Deprecated
   public static final Attribute GENERIC_LUCK;
   /** @deprecated */
   @Deprecated
   public static final Attribute GENERIC_MAX_HEALTH;
   /** @deprecated */
   @Deprecated
   public static final Attribute GENERIC_MOVEMENT_SPEED;
   /** @deprecated */
   @Deprecated
   public static final Attribute ZOMBIE_SPAWN_REINFORCEMENTS;
   /** @deprecated */
   @Deprecated
   public static final Attribute GENERIC_MAX_ABSORPTION;
   /** @deprecated */
   @Deprecated
   public static final Attribute PLAYER_BLOCK_BREAK_SPEED;
   /** @deprecated */
   @Deprecated
   public static final Attribute PLAYER_BLOCK_INTERACTION_RANGE;
   /** @deprecated */
   @Deprecated
   public static final Attribute PLAYER_ENTITY_INTERACTION_RANGE;
   /** @deprecated */
   @Deprecated
   public static final Attribute GENERIC_FALL_DAMAGE_MULTIPLIER;
   /** @deprecated */
   @Deprecated
   public static final Attribute GENERIC_GRAVITY;
   /** @deprecated */
   @Deprecated
   public static final Attribute GENERIC_JUMP_STRENGTH;
   /** @deprecated */
   @Deprecated
   public static final Attribute GENERIC_SAFE_FALL_DISTANCE;
   /** @deprecated */
   @Deprecated
   public static final Attribute GENERIC_SCALE;
   /** @deprecated */
   @Deprecated
   public static final Attribute GENERIC_STEP_HEIGHT;
   /** @deprecated */
   @Deprecated
   public static final Attribute GENERIC_BURNING_TIME;
   /** @deprecated */
   @Deprecated
   public static final Attribute GENERIC_EXPLOSION_KNOCKBACK_RESISTANCE;
   /** @deprecated */
   @Deprecated
   public static final Attribute PLAYER_MINING_EFFICIENCY;
   /** @deprecated */
   @Deprecated
   public static final Attribute GENERIC_MOVEMENT_EFFICIENCY;
   /** @deprecated */
   @Deprecated
   public static final Attribute GENERIC_OXYGEN_BONUS;
   /** @deprecated */
   @Deprecated
   public static final Attribute PLAYER_SNEAKING_SPEED;
   /** @deprecated */
   @Deprecated
   public static final Attribute PLAYER_SUBMERGED_MINING_SPEED;
   /** @deprecated */
   @Deprecated
   public static final Attribute PLAYER_SWEEPING_DAMAGE_RATIO;
   /** @deprecated */
   @Deprecated
   public static final Attribute GENERIC_WATER_MOVEMENT_EFFICIENCY;

   private Attributes() {
   }

   private static Attribute define(String key, @Nullable String legacyPrefix, double def, double min, double max) {
      return (Attribute)REGISTRY.define(key, (data) -> new StaticAttribute(data, legacyPrefix, def, min, max));
   }

   public static VersionedRegistry<Attribute> getRegistry() {
      return REGISTRY;
   }

   public static Attribute getByName(String name) {
      String normedName = ResourceLocation.normString(name);
      if (normedName.startsWith("minecraft:generic.") || normedName.startsWith("minecraft:player.") || normedName.startsWith("minecraft:zombie.")) {
         normedName = normedName.substring(normedName.indexOf(46) + 1);
      }

      return (Attribute)REGISTRY.getByName(normedName);
   }

   public static Attribute getById(ClientVersion version, int id) {
      return REGISTRY.getById(version, id);
   }

   static {
      GENERIC_ARMOR = ARMOR;
      GENERIC_ARMOR_TOUGHNESS = ARMOR_TOUGHNESS;
      GENERIC_ATTACK_DAMAGE = ATTACK_DAMAGE;
      GENERIC_ATTACK_KNOCKBACK = ATTACK_KNOCKBACK;
      GENERIC_ATTACK_SPEED = ATTACK_SPEED;
      GENERIC_FLYING_SPEED = FLYING_SPEED;
      GENERIC_FOLLOW_RANGE = FOLLOW_RANGE;
      GENERIC_KNOCKBACK_RESISTANCE = KNOCKBACK_RESISTANCE;
      GENERIC_LUCK = LUCK;
      GENERIC_MAX_HEALTH = MAX_HEALTH;
      GENERIC_MOVEMENT_SPEED = MOVEMENT_SPEED;
      ZOMBIE_SPAWN_REINFORCEMENTS = SPAWN_REINFORCEMENTS;
      GENERIC_MAX_ABSORPTION = MAX_ABSORPTION;
      PLAYER_BLOCK_BREAK_SPEED = BLOCK_BREAK_SPEED;
      PLAYER_BLOCK_INTERACTION_RANGE = BLOCK_INTERACTION_RANGE;
      PLAYER_ENTITY_INTERACTION_RANGE = ENTITY_INTERACTION_RANGE;
      GENERIC_FALL_DAMAGE_MULTIPLIER = FALL_DAMAGE_MULTIPLIER;
      GENERIC_GRAVITY = GRAVITY;
      GENERIC_JUMP_STRENGTH = JUMP_STRENGTH;
      GENERIC_SAFE_FALL_DISTANCE = SAFE_FALL_DISTANCE;
      GENERIC_SCALE = SCALE;
      GENERIC_STEP_HEIGHT = STEP_HEIGHT;
      GENERIC_BURNING_TIME = BURNING_TIME;
      GENERIC_EXPLOSION_KNOCKBACK_RESISTANCE = EXPLOSION_KNOCKBACK_RESISTANCE;
      PLAYER_MINING_EFFICIENCY = MINING_EFFICIENCY;
      GENERIC_MOVEMENT_EFFICIENCY = MOVEMENT_EFFICIENCY;
      GENERIC_OXYGEN_BONUS = OXYGEN_BONUS;
      PLAYER_SNEAKING_SPEED = SNEAKING_SPEED;
      PLAYER_SUBMERGED_MINING_SPEED = SUBMERGED_MINING_SPEED;
      PLAYER_SWEEPING_DAMAGE_RATIO = SWEEPING_DAMAGE_RATIO;
      GENERIC_WATER_MOVEMENT_EFFICIENCY = WATER_MOVEMENT_EFFICIENCY;
      REGISTRY.unloadMappings();
   }
}
