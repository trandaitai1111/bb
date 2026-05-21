package ac.grim.grimac.shaded.kyori.adventure.platform.facet;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.kyori.adventure.bossbar.BossBar;
import ac.grim.grimac.shaded.kyori.adventure.text.Component;
import java.util.Set;
import java.util.function.Function;

class FacetBossBarListener<V> implements Facet.BossBar<V> {
   private final Facet.BossBar<V> facet;
   private final Function<Component, Component> translator;

   FacetBossBarListener(final Facet.@NotNull BossBar<V> facet, final @NotNull Function<Component, Component> translator) {
      this.facet = facet;
      this.translator = translator;
   }

   public void bossBarInitialized(final @NotNull BossBar bar) {
      this.facet.bossBarInitialized(bar);
      this.bossBarNameChanged(bar, bar.name(), bar.name());
   }

   public void bossBarNameChanged(final @NotNull BossBar bar, final @NotNull Component oldName, final @NotNull Component newName) {
      this.facet.bossBarNameChanged(bar, oldName, (Component)this.translator.apply(newName));
   }

   public void bossBarProgressChanged(final @NotNull BossBar bar, final float oldPercent, final float newPercent) {
      this.facet.bossBarProgressChanged(bar, oldPercent, newPercent);
   }

   public void bossBarColorChanged(final @NotNull BossBar bar, final BossBar.@NotNull Color oldColor, final BossBar.@NotNull Color newColor) {
      this.facet.bossBarColorChanged(bar, oldColor, newColor);
   }

   public void bossBarOverlayChanged(final @NotNull BossBar bar, final BossBar.@NotNull Overlay oldOverlay, final BossBar.@NotNull Overlay newOverlay) {
      this.facet.bossBarOverlayChanged(bar, oldOverlay, newOverlay);
   }

   public void bossBarFlagsChanged(final @NotNull BossBar bar, final @NotNull Set<BossBar.Flag> flagsAdded, final @NotNull Set<BossBar.Flag> flagsRemoved) {
      this.facet.bossBarFlagsChanged(bar, flagsAdded, flagsRemoved);
   }

   public void addViewer(final @NotNull V viewer) {
      this.facet.addViewer(viewer);
   }

   public void removeViewer(final @NotNull V viewer) {
      this.facet.removeViewer(viewer);
   }

   public boolean isEmpty() {
      return this.facet.isEmpty();
   }

   public void close() {
      this.facet.close();
   }
}
