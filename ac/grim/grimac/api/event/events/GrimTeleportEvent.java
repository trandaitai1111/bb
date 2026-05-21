package ac.grim.grimac.api.event.events;

import ac.grim.grimac.api.GrimUser;
import ac.grim.grimac.api.event.EventChannel;
import ac.grim.grimac.api.event.GrimEvent;
import ac.grim.grimac.api.plugin.GrimPlugin;
import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;

public final class GrimTeleportEvent extends GrimEvent<Channel> {
   private GrimTeleportEvent() {
   }

   public static final class Channel extends EventChannel<GrimTeleportEvent, Handler> {
      public Channel() {
         super(GrimTeleportEvent.class, Handler.class);
      }

      public void onTeleport(@NotNull GrimPlugin plugin, @NotNull Handler handler) {
         this.subscribe(handler, 0, false, plugin, (Class)null);
      }

      public void onTeleport(@NotNull GrimPlugin plugin, @NotNull Handler handler, int priority) {
         this.subscribe(handler, priority, false, plugin, (Class)null);
      }

      /** @deprecated */
      @Deprecated
      public void onTeleport(@NotNull Object pluginContext, @NotNull Handler handler) {
         this.onTeleport(this.resolvePlugin(pluginContext), handler);
      }

      /** @deprecated */
      @Deprecated
      public void onTeleport(@NotNull Object pluginContext, @NotNull Handler handler, int priority) {
         this.onTeleport(this.resolvePlugin(pluginContext), handler, priority);
      }

      public void fire(@NotNull GrimUser user, int teleportId, long timestamp) {
         EventChannel.Entry<Handler>[] entries = this.entries();

         for(EventChannel.Entry<Handler> e : entries) {
            try {
               ((Handler)e.handler).onTeleport(user, teleportId, timestamp);
            } catch (Throwable t) {
               t.printStackTrace();
            }
         }

      }

      protected boolean dispatchTypedFromLegacy(@NotNull GrimTeleportEvent event, @NotNull Handler handler, boolean cancelled) {
         throw new UnsupportedOperationException("GrimTeleportEvent has no legacy representation");
      }

      @ApiStatus.Internal
      public static @NotNull Handler bridgeFromAny(GrimEvent.@NotNull Handler abstractHandler) {
         return (user, id, ts) -> abstractHandler.onAnyEvent(GrimTeleportEvent.class, false);
      }
   }

   @FunctionalInterface
   public interface Handler {
      void onTeleport(@NotNull GrimUser var1, int var2, long var3);
   }
}
