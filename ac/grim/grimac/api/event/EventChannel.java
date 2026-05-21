package ac.grim.grimac.api.event;

import ac.grim.grimac.api.plugin.GrimPlugin;
import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import java.util.Arrays;
import java.util.function.Predicate;

public abstract class EventChannel<E extends GrimEvent<?>, H> {
   private final Class<E> eventClass;
   private final Class<H> handlerType;
   private final Object writeLock = new Object();
   private volatile Entry<H>[] entries;
   private volatile int legacyCount;
   private volatile @Nullable PluginResolver pluginResolver;

   protected EventChannel(@NotNull Class<E> eventClass, @NotNull Class<H> handlerType) {
      this.eventClass = eventClass;
      this.handlerType = handlerType;
      this.entries = new Entry[0];
   }

   public final @NotNull Class<E> eventClass() {
      return this.eventClass;
   }

   public final @NotNull Class<H> handlerType() {
      return this.handlerType;
   }

   protected final @NotNull EventChannel.Entry<H>[] entries() {
      return this.entries;
   }

   public final boolean hasLegacy() {
      return this.legacyCount != 0;
   }

   public final boolean isEmpty() {
      return this.entries.length == 0;
   }

   protected final void subscribe(@NotNull H handler, int priority, boolean ignoreCancelled, @Nullable Object pluginContext, @Nullable Class<?> declaringClass) {
      this.addEntry(new Entry(handler, (GrimEventListener)null, (Class)null, priority, ignoreCancelled, pluginContext, declaringClass));
   }

   @ApiStatus.Internal
   public final void subscribeTyped(@NotNull H handler, int priority, boolean ignoreCancelled, @Nullable Object pluginContext) {
      this.subscribe(handler, priority, ignoreCancelled, pluginContext, (Class)null);
   }

   @ApiStatus.Internal
   protected final @NotNull GrimPlugin resolvePlugin(@NotNull Object pluginContext) {
      if (pluginContext instanceof GrimPlugin) {
         return (GrimPlugin)pluginContext;
      } else {
         PluginResolver r = this.pluginResolver;
         if (r == null) {
            throw new IllegalStateException("EventChannel " + this.eventClass.getSimpleName() + " has no plugin resolver installed; pass a GrimPlugin directly instead of a platform-specific context.");
         } else {
            return r.resolve(pluginContext);
         }
      }
   }

   @ApiStatus.Internal
   public final void setPluginResolver(@Nullable PluginResolver resolver) {
      this.pluginResolver = resolver;
   }

   public void unsubscribe(@NotNull H handler) {
      this.removeMatching((e) -> e.handler == handler);
   }

   @ApiStatus.Internal
   public final <GE extends GrimEvent<?>> void subscribeLegacy(@NotNull GrimEventListener<GE> listener, @NotNull Class<GE> legacyEventClass, int priority, boolean ignoreCancelled, @Nullable Object pluginContext, @Nullable Class<?> declaringClass) {
      this.addEntry(new Entry((Object)null, listener, legacyEventClass, priority, ignoreCancelled, pluginContext, declaringClass));
   }

   @ApiStatus.Internal
   public final void unsubscribeLegacy(@NotNull GrimEventListener<?> listener) {
      this.removeMatching((e) -> e.legacyListener == listener);
   }

   @ApiStatus.Internal
   public final void unsubscribeAllFromPlugin(@NotNull Object pluginContext) {
      this.removeMatching((e) -> pluginContext.equals(e.pluginContext));
   }

   @ApiStatus.Internal
   public final void unsubscribeLegacyFromClass(@NotNull Object pluginContext, @NotNull Class<?> declaringClass) {
      this.removeMatching((e) -> e.legacyListener != null && pluginContext.equals(e.pluginContext) && declaringClass.equals(e.declaringClass));
   }

   @ApiStatus.Internal
   public final void dispatchLegacy(@NotNull E event) {
      Entry<H>[] arr = this.entries;
      if (arr.length != 0) {
         boolean isCan = event instanceof Cancellable;
         boolean cancelled = isCan && ((Cancellable)event).isCancelled();

         for(Entry<H> e : arr) {
            if (!cancelled || e.ignoreCancelled) {
               try {
                  if (e.legacyListener != null) {
                     if (isCan) {
                        ((Cancellable)event).setCancelled(cancelled);
                     }

                     GrimEventListener<E> listener = e.legacyListener;
                     listener.handle(event);
                     if (isCan) {
                        cancelled = ((Cancellable)event).isCancelled();
                     }
                  } else {
                     cancelled = this.dispatchTypedFromLegacy(event, e.handler, cancelled);
                  }
               } catch (Throwable t) {
                  t.printStackTrace();
               }
            }
         }

      }
   }

   protected abstract boolean dispatchTypedFromLegacy(@NotNull E var1, @NotNull H var2, boolean var3);

   private void addEntry(Entry<H> entry) {
      synchronized(this.writeLock) {
         Entry<H>[] old = this.entries;
         Entry<H>[] next = (Entry[])Arrays.copyOf(old, old.length + 1);

         int i;
         for(i = old.length; i > 0 && old[i - 1].priority > entry.priority; --i) {
            next[i] = old[i - 1];
         }

         next[i] = entry;
         this.entries = next;
         if (entry.legacyListener != null) {
            ++this.legacyCount;
         }

      }
   }

   private void removeMatching(@NotNull Predicate<Entry<H>> filter) {
      synchronized(this.writeLock) {
         Entry<H>[] old = this.entries;
         int keep = 0;

         for(Entry<H> e : old) {
            if (!filter.test(e)) {
               ++keep;
            }
         }

         if (keep != old.length) {
            Entry<H>[] next = new Entry[keep];
            int removedLegacy = 0;
            int idx = 0;

            for(Entry<H> e : old) {
               if (filter.test(e)) {
                  if (e.legacyListener != null) {
                     ++removedLegacy;
                  }
               } else {
                  next[idx++] = e;
               }
            }

            this.entries = next;
            this.legacyCount -= removedLegacy;
         }
      }
   }

   public static final class Entry<H> {
      public final @Nullable H handler;
      public final @Nullable GrimEventListener<? extends GrimEvent<?>> legacyListener;
      public final @Nullable Class<? extends GrimEvent<?>> legacyEventClass;
      public final int priority;
      public final boolean ignoreCancelled;
      public final @Nullable Object pluginContext;
      public final @Nullable Class<?> declaringClass;

      Entry(@Nullable H handler, @Nullable GrimEventListener<? extends GrimEvent<?>> legacyListener, @Nullable Class<? extends GrimEvent<?>> legacyEventClass, int priority, boolean ignoreCancelled, @Nullable Object pluginContext, @Nullable Class<?> declaringClass) {
         this.handler = handler;
         this.legacyListener = legacyListener;
         this.legacyEventClass = legacyEventClass;
         this.priority = priority;
         this.ignoreCancelled = ignoreCancelled;
         this.pluginContext = pluginContext;
         this.declaringClass = declaringClass;
      }

      public boolean isLegacy() {
         return this.legacyListener != null;
      }

      public <GE extends GrimEvent<?>> @NotNull GrimEventListener<GE> legacyListenerAs() {
         return this.legacyListener;
      }
   }

   @FunctionalInterface
   public interface PluginResolver {
      @NotNull GrimPlugin resolve(@NotNull Object var1);
   }
}
