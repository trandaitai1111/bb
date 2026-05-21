package ac.grim.grimac.platform.bukkit.scheduler.bukkit;

import ac.grim.grimac.platform.api.scheduler.PlatformScheduler;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import lombok.Generated;

public class BukkitPlatformScheduler implements PlatformScheduler {
   private final @NotNull BukkitAsyncScheduler asyncScheduler = new BukkitAsyncScheduler();
   private final @NotNull BukkitGlobalRegionScheduler globalRegionScheduler = new BukkitGlobalRegionScheduler();
   private final @NotNull BukkitEntityScheduler entityScheduler = new BukkitEntityScheduler();
   private final @NotNull BukkitRegionScheduler regionScheduler = new BukkitRegionScheduler();

   @Generated
   public @NotNull BukkitAsyncScheduler getAsyncScheduler() {
      return this.asyncScheduler;
   }

   @Generated
   public @NotNull BukkitGlobalRegionScheduler getGlobalRegionScheduler() {
      return this.globalRegionScheduler;
   }

   @Generated
   public @NotNull BukkitEntityScheduler getEntityScheduler() {
      return this.entityScheduler;
   }

   @Generated
   public @NotNull BukkitRegionScheduler getRegionScheduler() {
      return this.regionScheduler;
   }
}
