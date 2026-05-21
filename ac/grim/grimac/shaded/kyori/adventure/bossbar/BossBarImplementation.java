package ac.grim.grimac.shaded.kyori.adventure.bossbar;

import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import java.util.Collections;

@ApiStatus.Internal
public interface BossBarImplementation {
   @ApiStatus.Internal
   static <I extends BossBarImplementation> @NotNull I get(final @NotNull BossBar bar, final @NotNull Class<I> type) {
      return (I)BossBarImpl.ImplementationAccessor.get(bar, type);
   }

   @ApiStatus.Internal
   default @NotNull Iterable<? extends BossBarViewer> viewers() {
      return Collections.emptyList();
   }

   @ApiStatus.Internal
   public interface Provider {
      @ApiStatus.Internal
      @NotNull BossBarImplementation create(final @NotNull BossBar bar);
   }
}
