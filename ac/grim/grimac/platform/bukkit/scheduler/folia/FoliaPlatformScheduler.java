package ac.grim.grimac.platform.bukkit.scheduler.folia;

import ac.grim.grimac.platform.api.scheduler.PlatformScheduler;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import lombok.Generated;

public class FoliaPlatformScheduler implements PlatformScheduler {
   private final @NotNull FoliaAsyncScheduler asyncScheduler = new FoliaAsyncScheduler();
   private final @NotNull FoliaGlobalRegionScheduler globalRegionScheduler = new FoliaGlobalRegionScheduler();
   private final @NotNull FoliaEntityScheduler entityScheduler = new FoliaEntityScheduler();
   private final @NotNull FoliaRegionScheduler regionScheduler = new FoliaRegionScheduler();

   @Generated
   public @NotNull FoliaAsyncScheduler getAsyncScheduler() {
      return this.asyncScheduler;
   }

   @Generated
   public @NotNull FoliaGlobalRegionScheduler getGlobalRegionScheduler() {
      return this.globalRegionScheduler;
   }

   @Generated
   public @NotNull FoliaEntityScheduler getEntityScheduler() {
      return this.entityScheduler;
   }

   @Generated
   public @NotNull FoliaRegionScheduler getRegionScheduler() {
      return this.regionScheduler;
   }
}
