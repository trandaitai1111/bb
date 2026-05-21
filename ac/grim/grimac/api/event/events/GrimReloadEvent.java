package ac.grim.grimac.api.event.events;

import ac.grim.grimac.api.event.EventChannel;
import ac.grim.grimac.api.event.GrimEvent;
import ac.grim.grimac.api.plugin.GrimPlugin;
import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;

public class GrimReloadEvent extends GrimEvent<Channel> {
   private boolean success;

   public GrimReloadEvent() {
      super(true);
   }

   public GrimReloadEvent(boolean success) {
      super(true);
      this.success = success;
   }

   @ApiStatus.Internal
   public void init(boolean success) {
      this.resetForReuse();
      this.success = success;
   }

   public boolean isSuccess() {
      return this.success;
   }

   public static final class Channel extends EventChannel<GrimReloadEvent, Handler> {
      private final ThreadLocal<GrimReloadEvent> legacyPool = ThreadLocal.withInitial(GrimReloadEvent::new);

      public Channel() {
         super(GrimReloadEvent.class, Handler.class);
      }

      public void onReload(@NotNull GrimPlugin plugin, @NotNull Handler handler) {
         this.subscribe(handler, 0, false, plugin, (Class)null);
      }

      public void onReload(@NotNull GrimPlugin plugin, @NotNull Handler handler, int priority) {
         this.subscribe(handler, priority, false, plugin, (Class)null);
      }

      /** @deprecated */
      @Deprecated
      public void onReload(@NotNull Object pluginContext, @NotNull Handler handler) {
         this.onReload(this.resolvePlugin(pluginContext), handler);
      }

      /** @deprecated */
      @Deprecated
      public void onReload(@NotNull Object pluginContext, @NotNull Handler handler, int priority) {
         this.onReload(this.resolvePlugin(pluginContext), handler, priority);
      }

      public void fire(boolean success) {
         EventChannel.Entry<Handler>[] entries = this.entries();
         if (entries.length != 0) {
            if (!this.hasLegacy()) {
               for(EventChannel.Entry<Handler> e : entries) {
                  try {
                     ((Handler)e.handler).onReload(success);
                  } catch (Throwable t) {
                     t.printStackTrace();
                  }
               }

            } else {
               GrimReloadEvent pooled = (GrimReloadEvent)this.legacyPool.get();
               pooled.init(success);

               for(EventChannel.Entry<Handler> e : entries) {
                  try {
                     if (e.legacyListener != null) {
                        e.legacyListenerAs().handle(pooled);
                     } else {
                        ((Handler)e.handler).onReload(success);
                     }
                  } catch (Throwable t) {
                     t.printStackTrace();
                  }
               }

            }
         }
      }

      protected boolean dispatchTypedFromLegacy(@NotNull GrimReloadEvent event, @NotNull Handler handler, boolean cancelled) {
         handler.onReload(event.isSuccess());
         return false;
      }

      @ApiStatus.Internal
      public static @NotNull Handler bridgeFromAny(GrimEvent.@NotNull Handler abstractHandler) {
         return (success) -> abstractHandler.onAnyEvent(GrimReloadEvent.class, false);
      }
   }

   @FunctionalInterface
   public interface Handler {
      void onReload(boolean var1);
   }
}
