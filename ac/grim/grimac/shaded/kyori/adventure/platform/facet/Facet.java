package ac.grim.grimac.shaded.kyori.adventure.platform.facet;

import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.kyori.adventure.audience.MessageType;
import ac.grim.grimac.shaded.kyori.adventure.identity.Identity;
import ac.grim.grimac.shaded.kyori.adventure.sound.SoundStop;
import ac.grim.grimac.shaded.kyori.adventure.text.Component;
import java.io.Closeable;
import java.time.Duration;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

@ApiStatus.Internal
public interface Facet<V> {
   @SafeVarargs
   static <V, F extends Facet<? extends V>> @NotNull Collection<F> of(final Supplier<F>... suppliers) {
      List<F> facets = new LinkedList();

      for(Supplier<F> supplier : suppliers) {
         F facet;
         try {
            facet = (F)(supplier.get());
         } catch (NoClassDefFoundError var8) {
            Knob.logMessage("Skipped facet: %s", supplier.getClass().getName());
            continue;
         } catch (Throwable error) {
            Knob.logError(error, "Failed facet: %s", supplier);
            continue;
         }

         if (!facet.isSupported()) {
            Knob.logMessage("Skipped facet: %s", facet);
         } else {
            facets.add(facet);
            Knob.logMessage("Added facet: %s", facet);
         }
      }

      return facets;
   }

   static <V, F extends Facet<V>> @Nullable F of(final @Nullable Collection<F> facets, final @Nullable V viewer) {
      if (facets != null && viewer != null) {
         for(F facet : facets) {
            try {
               if (facet.isApplicable(viewer)) {
                  Knob.logMessage("Selected facet: %s for %s", facet, viewer);
                  return facet;
               }

               if (Knob.DEBUG) {
                  Knob.logMessage("Not selecting %s for %s", facet, viewer);
               }
            } catch (ClassCastException error) {
               if (Knob.DEBUG) {
                  Knob.logMessage("Exception while getting facet %s for %s: %s", facet, viewer, error.getMessage());
               }
            }
         }

         return null;
      } else {
         return null;
      }
   }

   default boolean isSupported() {
      return true;
   }

   default boolean isApplicable(final @NotNull V viewer) {
      return true;
   }

   public interface ChatPacket<V, M> extends Chat<V, M> {
      byte TYPE_CHAT = 0;
      byte TYPE_SYSTEM = 1;
      byte TYPE_ACTION_BAR = 2;

      default byte createMessageType(final @NotNull MessageType type) {
         if (type == MessageType.CHAT) {
            return 0;
         } else if (type == MessageType.SYSTEM) {
            return 1;
         } else {
            Knob.logUnsupported(this, type);
            return 0;
         }
      }
   }

   public interface Title<V, M, C, T> extends Message<V, M> {
      int PROTOCOL_ACTION_BAR = 310;
      long MAX_SECONDS = 461168601842738790L;

      @NotNull C createTitleCollection();

      void contributeTitle(final @NotNull C coll, final @NotNull M title);

      void contributeSubtitle(final @NotNull C coll, final @NotNull M subtitle);

      void contributeTimes(final @NotNull C coll, final int inTicks, final int stayTicks, final int outTicks);

      @Nullable T completeTitle(final @NotNull C coll);

      void showTitle(final @NotNull V viewer, final @NotNull T title);

      void clearTitle(final @NotNull V viewer);

      void resetTitle(final @NotNull V viewer);

      default int toTicks(final @Nullable Duration duration) {
         if (duration != null && !duration.isNegative()) {
            return duration.getSeconds() > 461168601842738790L ? Integer.MAX_VALUE : (int)(duration.getSeconds() * 20L + (long)(duration.getNano() / 50000000));
         } else {
            return -1;
         }
      }
   }

   public interface BossBar<V> extends ac.grim.grimac.shaded.kyori.adventure.bossbar.BossBar.Listener, Closeable {
      int PROTOCOL_BOSS_BAR = 356;

      default void bossBarInitialized(final ac.grim.grimac.shaded.kyori.adventure.bossbar.@NotNull BossBar bar) {
         this.bossBarNameChanged(bar, bar.name(), bar.name());
         this.bossBarColorChanged(bar, bar.color(), bar.color());
         this.bossBarProgressChanged(bar, bar.progress(), bar.progress());
         this.bossBarFlagsChanged(bar, bar.flags(), Collections.emptySet());
         this.bossBarOverlayChanged(bar, bar.overlay(), bar.overlay());
      }

      void addViewer(final @NotNull V viewer);

      void removeViewer(final @NotNull V viewer);

      boolean isEmpty();

      void close();

      @FunctionalInterface
      public interface Builder<V, B extends BossBar<V>> extends Facet<V> {
         @NotNull B createBossBar(final @NotNull Collection<V> viewer);
      }
   }

   public interface BossBarPacket<V> extends BossBar<V> {
      int ACTION_ADD = 0;
      int ACTION_REMOVE = 1;
      int ACTION_HEALTH = 2;
      int ACTION_TITLE = 3;
      int ACTION_STYLE = 4;
      int ACTION_FLAG = 5;

      default int createColor(final ac.grim.grimac.shaded.kyori.adventure.bossbar.BossBar.@NotNull Color color) {
         if (color == ac.grim.grimac.shaded.kyori.adventure.bossbar.BossBar.Color.PURPLE) {
            return 5;
         } else if (color == ac.grim.grimac.shaded.kyori.adventure.bossbar.BossBar.Color.PINK) {
            return 0;
         } else if (color == ac.grim.grimac.shaded.kyori.adventure.bossbar.BossBar.Color.BLUE) {
            return 1;
         } else if (color == ac.grim.grimac.shaded.kyori.adventure.bossbar.BossBar.Color.RED) {
            return 2;
         } else if (color == ac.grim.grimac.shaded.kyori.adventure.bossbar.BossBar.Color.GREEN) {
            return 3;
         } else if (color == ac.grim.grimac.shaded.kyori.adventure.bossbar.BossBar.Color.YELLOW) {
            return 4;
         } else if (color == ac.grim.grimac.shaded.kyori.adventure.bossbar.BossBar.Color.WHITE) {
            return 6;
         } else {
            Knob.logUnsupported(this, color);
            return 5;
         }
      }

      default int createOverlay(final ac.grim.grimac.shaded.kyori.adventure.bossbar.BossBar.@NotNull Overlay overlay) {
         if (overlay == ac.grim.grimac.shaded.kyori.adventure.bossbar.BossBar.Overlay.PROGRESS) {
            return 0;
         } else if (overlay == ac.grim.grimac.shaded.kyori.adventure.bossbar.BossBar.Overlay.NOTCHED_6) {
            return 1;
         } else if (overlay == ac.grim.grimac.shaded.kyori.adventure.bossbar.BossBar.Overlay.NOTCHED_10) {
            return 2;
         } else if (overlay == ac.grim.grimac.shaded.kyori.adventure.bossbar.BossBar.Overlay.NOTCHED_12) {
            return 3;
         } else if (overlay == ac.grim.grimac.shaded.kyori.adventure.bossbar.BossBar.Overlay.NOTCHED_20) {
            return 4;
         } else {
            Knob.logUnsupported(this, overlay);
            return 0;
         }
      }

      default byte createFlag(final byte flagBit, @NotNull final Set<ac.grim.grimac.shaded.kyori.adventure.bossbar.BossBar.Flag> flagsAdded, @NotNull final Set<ac.grim.grimac.shaded.kyori.adventure.bossbar.BossBar.Flag> flagsRemoved) {
         byte bit = flagBit;

         for(ac.grim.grimac.shaded.kyori.adventure.bossbar.BossBar.Flag flag : flagsAdded) {
            if (flag == ac.grim.grimac.shaded.kyori.adventure.bossbar.BossBar.Flag.DARKEN_SCREEN) {
               bit = (byte)(bit | 1);
            } else if (flag == ac.grim.grimac.shaded.kyori.adventure.bossbar.BossBar.Flag.PLAY_BOSS_MUSIC) {
               bit = (byte)(bit | 2);
            } else if (flag == ac.grim.grimac.shaded.kyori.adventure.bossbar.BossBar.Flag.CREATE_WORLD_FOG) {
               bit = (byte)(bit | 4);
            } else {
               Knob.logUnsupported(this, flag);
            }
         }

         for(ac.grim.grimac.shaded.kyori.adventure.bossbar.BossBar.Flag flag : flagsRemoved) {
            if (flag == ac.grim.grimac.shaded.kyori.adventure.bossbar.BossBar.Flag.DARKEN_SCREEN) {
               bit &= -2;
            } else if (flag == ac.grim.grimac.shaded.kyori.adventure.bossbar.BossBar.Flag.PLAY_BOSS_MUSIC) {
               bit &= -3;
            } else if (flag == ac.grim.grimac.shaded.kyori.adventure.bossbar.BossBar.Flag.CREATE_WORLD_FOG) {
               bit &= -5;
            } else {
               Knob.logUnsupported(this, flag);
            }
         }

         return bit;
      }
   }

   public interface BossBarEntity<V, P> extends BossBar<V>, FakeEntity<V, P> {
      int OFFSET_PITCH = 30;
      int OFFSET_YAW = 0;
      int OFFSET_MAGNITUDE = 40;
      int INVULNERABLE_KEY = 20;
      int INVULNERABLE_TICKS = 890;

      default void bossBarProgressChanged(final ac.grim.grimac.shaded.kyori.adventure.bossbar.@NotNull BossBar bar, final float oldProgress, final float newProgress) {
         this.health(newProgress);
      }

      default void bossBarNameChanged(final ac.grim.grimac.shaded.kyori.adventure.bossbar.@NotNull BossBar bar, final @NotNull Component oldName, final @NotNull Component newName) {
         this.name(newName);
      }

      default void addViewer(final @NotNull V viewer) {
         this.teleport(viewer, this.createPosition(viewer));
      }

      default void removeViewer(final @NotNull V viewer) {
         this.teleport(viewer, (Object)null);
      }
   }

   public interface ActionBar<V, M> extends Message<V, M> {
      void sendMessage(final @NotNull V viewer, final @NotNull M message);
   }

   public interface Book<V, M, B> extends Message<V, M> {
      @Nullable B createBook(final @NotNull String title, final @NotNull String author, final @NotNull Iterable<M> pages);

      void openBook(final @NotNull V viewer, final @NotNull B book);
   }

   public interface Chat<V, M> extends Message<V, M> {
      void sendMessage(final @NotNull V viewer, final @NotNull Identity source, final @NotNull M message, final @NotNull Object type);
   }

   public interface EntitySound<V, M> extends Facet<V> {
      M createForSelf(final V viewer, final ac.grim.grimac.shaded.kyori.adventure.sound.@NotNull Sound sound);

      M createForEmitter(final ac.grim.grimac.shaded.kyori.adventure.sound.@NotNull Sound sound, final ac.grim.grimac.shaded.kyori.adventure.sound.Sound.@NotNull Emitter emitter);

      void playSound(final @NotNull V viewer, final M message);
   }

   public interface FakeEntity<V, P> extends Position<V, P>, Closeable {
      void teleport(final @NotNull V viewer, final @Nullable P position);

      void metadata(final int position, final @NotNull Object data);

      void invisible(final boolean invisible);

      void health(final float health);

      void name(final @NotNull Component name);

      void close();
   }

   public interface Message<V, M> extends Facet<V> {
      int PROTOCOL_HEX_COLOR = 713;
      int PROTOCOL_JSON = 5;

      @Nullable M createMessage(final @NotNull V viewer, final @NotNull Component message);
   }

   public interface Pointers<V> extends Facet<V> {
      void contributePointers(final V viewer, final ac.grim.grimac.shaded.kyori.adventure.pointer.Pointers.Builder builder);
   }

   public interface Position<V, P> extends Facet<V> {
      @Nullable P createPosition(final @NotNull V viewer);

      @NotNull P createPosition(final double x, final double y, final double z);
   }

   public interface Sound<V, P> extends Position<V, P> {
      void playSound(final @NotNull V viewer, final ac.grim.grimac.shaded.kyori.adventure.sound.@NotNull Sound sound, final @NotNull P position);

      void stopSound(final @NotNull V viewer, final @NotNull SoundStop sound);
   }

   public interface TabList<V, M> extends Message<V, M> {
      void send(final V viewer, final @Nullable M header, final @Nullable M footer);
   }

   public interface TitlePacket<V, M, C, T> extends Title<V, M, C, T> {
      int ACTION_TITLE = 0;
      int ACTION_SUBTITLE = 1;
      int ACTION_ACTIONBAR = 2;
      int ACTION_TIMES = 3;
      int ACTION_CLEAR = 4;
      int ACTION_RESET = 5;
   }
}
