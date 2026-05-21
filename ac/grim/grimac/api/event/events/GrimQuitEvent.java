package ac.grim.grimac.api.event.events;

import ac.grim.grimac.api.GrimUser;
import ac.grim.grimac.api.event.EventChannel;
import ac.grim.grimac.api.event.GrimEvent;
import ac.grim.grimac.api.plugin.GrimPlugin;
import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;

public class GrimQuitEvent extends GrimEvent<Channel> implements GrimUserEvent {
   private GrimUser user;

   public GrimQuitEvent() {
      super(true);
   }

   public GrimQuitEvent(GrimUser user) {
      super(true);
      this.user = user;
   }

   @ApiStatus.Internal
   public void init(GrimUser user) {
      this.resetForReuse();
      this.user = user;
   }

   public GrimUser getUser() {
      return this.user;
   }

   public static final class Channel extends EventChannel<GrimQuitEvent, Handler> {
      private final ThreadLocal<GrimQuitEvent> legacyPool = ThreadLocal.withInitial(GrimQuitEvent::new);

      public Channel() {
         super(GrimQuitEvent.class, Handler.class);
      }

      public void onQuit(@NotNull GrimPlugin plugin, @NotNull Handler handler) {
         this.subscribe(handler, 0, false, plugin, (Class)null);
      }

      public void onQuit(@NotNull GrimPlugin plugin, @NotNull Handler handler, int priority) {
         this.subscribe(handler, priority, false, plugin, (Class)null);
      }

      /** @deprecated */
      @Deprecated
      public void onQuit(@NotNull Object pluginContext, @NotNull Handler handler) {
         this.onQuit(this.resolvePlugin(pluginContext), handler);
      }

      /** @deprecated */
      @Deprecated
      public void onQuit(@NotNull Object pluginContext, @NotNull Handler handler, int priority) {
         this.onQuit(this.resolvePlugin(pluginContext), handler, priority);
      }

      public void fire(@NotNull GrimUser user) {
         EventChannel.Entry<Handler>[] entries = this.entries();
         if (entries.length != 0) {
            if (!this.hasLegacy()) {
               for(EventChannel.Entry<Handler> e : entries) {
                  try {
                     ((Handler)e.handler).onQuit(user);
                  } catch (Throwable t) {
                     t.printStackTrace();
                  }
               }

            } else {
               GrimQuitEvent pooled = (GrimQuitEvent)this.legacyPool.get();
               pooled.init(user);

               for(EventChannel.Entry<Handler> e : entries) {
                  try {
                     if (e.legacyListener != null) {
                        e.legacyListenerAs().handle(pooled);
                     } else {
                        ((Handler)e.handler).onQuit(user);
                     }
                  } catch (Throwable t) {
                     t.printStackTrace();
                  }
               }

            }
         }
      }

      protected boolean dispatchTypedFromLegacy(@NotNull GrimQuitEvent event, @NotNull Handler handler, boolean cancelled) {
         handler.onQuit(event.getUser());
         return false;
      }

      @ApiStatus.Internal
      public static @NotNull Handler bridgeFromAny(GrimEvent.@NotNull Handler abstractHandler) {
         return (user) -> abstractHandler.onAnyEvent(GrimQuitEvent.class, false);
      }
   }

   @FunctionalInterface
   public interface Handler {
      void onQuit(@NotNull GrimUser var1);
   }
}
