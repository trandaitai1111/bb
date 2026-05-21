package ac.grim.grimac.shaded.kyori.adventure.bossbar;

import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.kyori.adventure.internal.Internals;
import ac.grim.grimac.shaded.kyori.adventure.text.Component;
import ac.grim.grimac.shaded.kyori.adventure.util.Services;
import ac.grim.grimac.shaded.kyori.examination.ExaminableProperty;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import java.util.stream.Stream;

final class BossBarImpl extends HackyBossBarPlatformBridge implements BossBar {
   private final List<BossBar.Listener> listeners;
   private Component name;
   private float progress;
   private BossBar.Color color;
   private BossBar.Overlay overlay;
   private final Set<BossBar.Flag> flags;
   @Nullable BossBarImplementation implementation;

   BossBarImpl(final @NotNull Component name, final float progress, final BossBar.@NotNull Color color, final BossBar.@NotNull Overlay overlay) {
      this.listeners = new CopyOnWriteArrayList();
      this.flags = EnumSet.noneOf(BossBar.Flag.class);
      this.name = (Component)Objects.requireNonNull(name, "name");
      this.progress = progress;
      this.color = (BossBar.Color)Objects.requireNonNull(color, "color");
      this.overlay = (BossBar.Overlay)Objects.requireNonNull(overlay, "overlay");
   }

   BossBarImpl(final @NotNull Component name, final float progress, final BossBar.@NotNull Color color, final BossBar.@NotNull Overlay overlay, final @NotNull Set<BossBar.Flag> flags) {
      this(name, progress, color, overlay);
      this.flags.addAll(flags);
   }

   public @NotNull Component name() {
      return this.name;
   }

   public @NotNull BossBar name(final @NotNull Component newName) {
      Objects.requireNonNull(newName, "name");
      Component oldName = this.name;
      this.name = newName;
      this.forEachListener((listener) -> listener.bossBarNameChanged(this, oldName, newName));
      return this;
   }

   public float progress() {
      return this.progress;
   }

   public @NotNull BossBar progress(final float newProgress) {
      checkProgress(newProgress);
      float oldProgress = this.progress;
      if (newProgress != oldProgress) {
         this.progress = newProgress;
         this.forEachListener((listener) -> listener.bossBarProgressChanged(this, oldProgress, newProgress));
      }

      return this;
   }

   static void checkProgress(final float progress) {
      if (progress < 0.0F || progress > 1.0F) {
         throw new IllegalArgumentException("progress must be between 0.0 and 1.0, was " + progress);
      }
   }

   public BossBar.@NotNull Color color() {
      return this.color;
   }

   public @NotNull BossBar color(final BossBar.@NotNull Color newColor) {
      Objects.requireNonNull(newColor, "color");
      BossBar.Color oldColor = this.color;
      if (newColor != oldColor) {
         this.color = newColor;
         this.forEachListener((listener) -> listener.bossBarColorChanged(this, oldColor, newColor));
      }

      return this;
   }

   public BossBar.@NotNull Overlay overlay() {
      return this.overlay;
   }

   public @NotNull BossBar overlay(final BossBar.@NotNull Overlay newOverlay) {
      Objects.requireNonNull(newOverlay, "overlay");
      BossBar.Overlay oldOverlay = this.overlay;
      if (newOverlay != oldOverlay) {
         this.overlay = newOverlay;
         this.forEachListener((listener) -> listener.bossBarOverlayChanged(this, oldOverlay, newOverlay));
      }

      return this;
   }

   public @NotNull Set<BossBar.Flag> flags() {
      return Collections.unmodifiableSet(this.flags);
   }

   public @NotNull BossBar flags(final @NotNull Set<BossBar.Flag> newFlags) {
      if (newFlags.isEmpty() && !this.flags.isEmpty()) {
         Set<BossBar.Flag> oldFlags = EnumSet.copyOf(this.flags);
         this.flags.clear();
         this.forEachListener((listener) -> listener.bossBarFlagsChanged(this, Collections.emptySet(), oldFlags));
      } else if (!this.flags.equals(newFlags)) {
         Set<BossBar.Flag> oldFlags = EnumSet.copyOf(this.flags);
         this.flags.clear();
         this.flags.addAll(newFlags);
         Set<BossBar.Flag> added = EnumSet.copyOf(newFlags);
         Objects.requireNonNull(oldFlags);
         added.removeIf(oldFlags::contains);
         Set<BossBar.Flag> removed = EnumSet.copyOf(oldFlags);
         Set var10001 = this.flags;
         Objects.requireNonNull(var10001);
         removed.removeIf(var10001::contains);
         this.forEachListener((listener) -> listener.bossBarFlagsChanged(this, added, removed));
      }

      return this;
   }

   public boolean hasFlag(final BossBar.@NotNull Flag flag) {
      return this.flags.contains(flag);
   }

   public @NotNull BossBar addFlag(final BossBar.@NotNull Flag flag) {
      return this.editFlags(flag, Set::add, BossBarImpl::onFlagsAdded);
   }

   public @NotNull BossBar removeFlag(final BossBar.@NotNull Flag flag) {
      return this.editFlags(flag, Set::remove, BossBarImpl::onFlagsRemoved);
   }

   private @NotNull BossBar editFlags(final BossBar.@NotNull Flag flag, final @NotNull BiPredicate<Set<BossBar.Flag>, BossBar.Flag> predicate, final BiConsumer<BossBarImpl, Set<BossBar.Flag>> onChange) {
      if (predicate.test(this.flags, flag)) {
         onChange.accept(this, Collections.singleton(flag));
      }

      return this;
   }

   public @NotNull BossBar addFlags(final BossBar.@NotNull Flag... flags) {
      return this.editFlags(flags, Set::add, BossBarImpl::onFlagsAdded);
   }

   public @NotNull BossBar removeFlags(final BossBar.@NotNull Flag... flags) {
      return this.editFlags(flags, Set::remove, BossBarImpl::onFlagsRemoved);
   }

   private @NotNull BossBar editFlags(final BossBar.Flag[] flags, final BiPredicate<Set<BossBar.Flag>, BossBar.Flag> predicate, final BiConsumer<BossBarImpl, Set<BossBar.Flag>> onChange) {
      if (flags.length == 0) {
         return this;
      } else {
         Set<BossBar.Flag> changes = null;
         int i = 0;

         for(int length = flags.length; i < length; ++i) {
            if (predicate.test(this.flags, flags[i])) {
               if (changes == null) {
                  changes = EnumSet.noneOf(BossBar.Flag.class);
               }

               changes.add(flags[i]);
            }
         }

         if (changes != null) {
            onChange.accept(this, changes);
         }

         return this;
      }
   }

   public @NotNull BossBar addFlags(final @NotNull Iterable<BossBar.Flag> flags) {
      return this.editFlags(flags, Set::add, BossBarImpl::onFlagsAdded);
   }

   public @NotNull BossBar removeFlags(final @NotNull Iterable<BossBar.Flag> flags) {
      return this.editFlags(flags, Set::remove, BossBarImpl::onFlagsRemoved);
   }

   private @NotNull BossBar editFlags(final Iterable<BossBar.Flag> flags, final BiPredicate<Set<BossBar.Flag>, BossBar.Flag> predicate, final BiConsumer<BossBarImpl, Set<BossBar.Flag>> onChange) {
      Set<BossBar.Flag> changes = null;

      for(BossBar.Flag flag : flags) {
         if (predicate.test(this.flags, flag)) {
            if (changes == null) {
               changes = EnumSet.noneOf(BossBar.Flag.class);
            }

            changes.add(flag);
         }
      }

      if (changes != null) {
         onChange.accept(this, changes);
      }

      return this;
   }

   public @NotNull BossBar addListener(final BossBar.@NotNull Listener listener) {
      this.listeners.add(listener);
      return this;
   }

   public @NotNull BossBar removeListener(final BossBar.@NotNull Listener listener) {
      this.listeners.remove(listener);
      return this;
   }

   public @NotNull Iterable<? extends BossBarViewer> viewers() {
      return (Iterable<? extends BossBarViewer>)(this.implementation != null ? this.implementation.viewers() : Collections.emptyList());
   }

   private void forEachListener(final @NotNull Consumer<BossBar.Listener> consumer) {
      for(BossBar.Listener listener : this.listeners) {
         consumer.accept(listener);
      }

   }

   private static void onFlagsAdded(final BossBarImpl bar, final Set<BossBar.Flag> flagsAdded) {
      bar.forEachListener((listener) -> listener.bossBarFlagsChanged(bar, flagsAdded, Collections.emptySet()));
   }

   private static void onFlagsRemoved(final BossBarImpl bar, final Set<BossBar.Flag> flagsRemoved) {
      bar.forEachListener((listener) -> listener.bossBarFlagsChanged(bar, Collections.emptySet(), flagsRemoved));
   }

   public @NotNull Stream<? extends ExaminableProperty> examinableProperties() {
      return Stream.of(ExaminableProperty.of("name", (Object)this.name), ExaminableProperty.of("progress", this.progress), ExaminableProperty.of("color", (Object)this.color), ExaminableProperty.of("overlay", (Object)this.overlay), ExaminableProperty.of("flags", (Object)this.flags));
   }

   public String toString() {
      return Internals.toString(this);
   }

   @ApiStatus.Internal
   static final class ImplementationAccessor {
      private static final Optional<BossBarImplementation.Provider> SERVICE = Services.<BossBarImplementation.Provider>service(BossBarImplementation.Provider.class);

      private ImplementationAccessor() {
      }

      @NotNull
      static <I extends BossBarImplementation> I get(@NotNull final BossBar bar, @NotNull final Class<I> type) {
         BossBarImplementation implementation = ((BossBarImpl)bar).implementation;
         if (implementation == null) {
            implementation = ((BossBarImplementation.Provider)SERVICE.get()).create(bar);
            ((BossBarImpl)bar).implementation = implementation;
         }

         return (I)(type.cast(implementation));
      }
   }
}
