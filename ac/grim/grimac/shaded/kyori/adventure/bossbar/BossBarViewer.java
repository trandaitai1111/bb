package ac.grim.grimac.shaded.kyori.adventure.bossbar;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.UnmodifiableView;

public interface BossBarViewer {
   @UnmodifiableView @NotNull Iterable<? extends BossBar> activeBossBars();
}
