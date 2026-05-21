package ac.grim.grimac.api.event.events;

import ac.grim.grimac.api.GrimUser;
import ac.grim.grimac.api.event.EventChannel;
import ac.grim.grimac.api.event.GrimEvent;
import ac.grim.grimac.api.plugin.GrimPlugin;
import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;

public final class GrimPlayerSetbackEvent extends GrimSetbackEvent<Channel> {
   private GrimPlayerSetbackEvent() {
   }

   public static final class Channel extends EventChannel<GrimPlayerSetbackEvent, Handler> {
      public Channel() {
         super(GrimPlayerSetbackEvent.class, Handler.class);
      }

      public void onPlayerSetback(@NotNull GrimPlugin plugin, @NotNull Handler handler) {
         this.subscribe(handler, 0, false, plugin, (Class)null);
      }

      public void onPlayerSetback(@NotNull GrimPlugin plugin, @NotNull Handler handler, int priority) {
         this.subscribe(handler, priority, false, plugin, (Class)null);
      }

      /** @deprecated */
      @Deprecated
      public void onPlayerSetback(@NotNull Object pluginContext, @NotNull Handler handler) {
         this.onPlayerSetback(this.resolvePlugin(pluginContext), handler);
      }

      /** @deprecated */
      @Deprecated
      public void onPlayerSetback(@NotNull Object pluginContext, @NotNull Handler handler, int priority) {
         this.onPlayerSetback(this.resolvePlugin(pluginContext), handler, priority);
      }

      public void fire(@NotNull GrimUser user, int teleportId, double x, double y, double z, long timestamp) {
         EventChannel.Entry<Handler>[] entries = this.entries();

         for(EventChannel.Entry<Handler> e : entries) {
            try {
               ((Handler)e.handler).onPlayerSetback(user, teleportId, x, y, z, timestamp);
            } catch (Throwable t) {
               t.printStackTrace();
            }
         }

      }

      protected boolean dispatchTypedFromLegacy(@NotNull GrimPlayerSetbackEvent event, @NotNull Handler handler, boolean cancelled) {
         throw new UnsupportedOperationException("GrimPlayerSetbackEvent has no legacy representation");
      }

      @ApiStatus.Internal
      public static @NotNull Handler bridgeFromSetback(GrimSetbackEvent.@NotNull Handler abstractHandler) {
         return (user, id, x, y, z, ts) -> abstractHandler.onAnySetback(user, ts);
      }

      @ApiStatus.Internal
      public static @NotNull Handler bridgeFromAny(GrimEvent.@NotNull Handler abstractHandler) {
         return (user, id, x, y, z, ts) -> abstractHandler.onAnyEvent(GrimPlayerSetbackEvent.class, false);
      }
   }

   @FunctionalInterface
   public interface Handler {
      void onPlayerSetback(@NotNull GrimUser var1, int var2, double var3, double var5, double var7, long var9);
   }
}
