package ac.grim.grimac.api.event.events;

import ac.grim.grimac.api.GrimUser;
import ac.grim.grimac.api.event.EventChannel;
import ac.grim.grimac.api.event.GrimEvent;
import ac.grim.grimac.api.plugin.GrimPlugin;
import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;

public class GrimJoinEvent extends GrimEvent<Channel> implements GrimUserEvent {
   private GrimUser user;

   public GrimJoinEvent() {
      super(true);
   }

   public GrimJoinEvent(GrimUser user) {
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

   public static final class Channel extends EventChannel<GrimJoinEvent, Handler> {
      private final ThreadLocal<GrimJoinEvent> legacyPool = ThreadLocal.withInitial(GrimJoinEvent::new);

      public Channel() {
         super(GrimJoinEvent.class, Handler.class);
      }

      public void onJoin(@NotNull GrimPlugin plugin, @NotNull Handler handler) {
         this.subscribe(handler, 0, false, plugin, (Class)null);
      }

      public void onJoin(@NotNull GrimPlugin plugin, @NotNull Handler handler, int priority) {
         this.subscribe(handler, priority, false, plugin, (Class)null);
      }

      /** @deprecated */
      @Deprecated
      public void onJoin(@NotNull Object pluginContext, @NotNull Handler handler) {
         this.onJoin(this.resolvePlugin(pluginContext), handler);
      }

      /** @deprecated */
      @Deprecated
      public void onJoin(@NotNull Object pluginContext, @NotNull Handler handler, int priority) {
         this.onJoin(this.resolvePlugin(pluginContext), handler, priority);
      }

      public void fire(@NotNull GrimUser user) {
         EventChannel.Entry<Handler>[] entries = this.entries();
         if (entries.length != 0) {
            if (!this.hasLegacy()) {
               for(EventChannel.Entry<Handler> e : entries) {
                  try {
                     ((Handler)e.handler).onJoin(user);
                  } catch (Throwable t) {
                     t.printStackTrace();
                  }
               }

            } else {
               GrimJoinEvent pooled = (GrimJoinEvent)this.legacyPool.get();
               pooled.init(user);

               for(EventChannel.Entry<Handler> e : entries) {
                  try {
                     if (e.legacyListener != null) {
                        e.legacyListenerAs().handle(pooled);
                     } else {
                        ((Handler)e.handler).onJoin(user);
                     }
                  } catch (Throwable t) {
                     t.printStackTrace();
                  }
               }

            }
         }
      }

      protected boolean dispatchTypedFromLegacy(@NotNull GrimJoinEvent event, @NotNull Handler handler, boolean cancelled) {
         handler.onJoin(event.getUser());
         return false;
      }

      @ApiStatus.Internal
      public static @NotNull Handler bridgeFromAny(GrimEvent.@NotNull Handler abstractHandler) {
         return (user) -> abstractHandler.onAnyEvent(GrimJoinEvent.class, false);
      }
   }

   @FunctionalInterface
   public interface Handler {
      void onJoin(@NotNull GrimUser var1);
   }
}
