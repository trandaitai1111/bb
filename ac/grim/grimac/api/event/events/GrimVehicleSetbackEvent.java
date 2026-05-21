package ac.grim.grimac.api.event.events;

import ac.grim.grimac.api.GrimUser;
import ac.grim.grimac.api.event.EventChannel;
import ac.grim.grimac.api.event.GrimEvent;
import ac.grim.grimac.api.plugin.GrimPlugin;
import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;

public final class GrimVehicleSetbackEvent extends GrimSetbackEvent<Channel> {
   private GrimVehicleSetbackEvent() {
   }

   public static final class Channel extends EventChannel<GrimVehicleSetbackEvent, Handler> {
      public Channel() {
         super(GrimVehicleSetbackEvent.class, Handler.class);
      }

      public void onVehicleSetback(@NotNull GrimPlugin plugin, @NotNull Handler handler) {
         this.subscribe(handler, 0, false, plugin, (Class)null);
      }

      public void onVehicleSetback(@NotNull GrimPlugin plugin, @NotNull Handler handler, int priority) {
         this.subscribe(handler, priority, false, plugin, (Class)null);
      }

      /** @deprecated */
      @Deprecated
      public void onVehicleSetback(@NotNull Object pluginContext, @NotNull Handler handler) {
         this.onVehicleSetback(this.resolvePlugin(pluginContext), handler);
      }

      /** @deprecated */
      @Deprecated
      public void onVehicleSetback(@NotNull Object pluginContext, @NotNull Handler handler, int priority) {
         this.onVehicleSetback(this.resolvePlugin(pluginContext), handler, priority);
      }

      public void fire(@NotNull GrimUser user, double x, double y, double z, long timestamp) {
         EventChannel.Entry<Handler>[] entries = this.entries();

         for(EventChannel.Entry<Handler> e : entries) {
            try {
               ((Handler)e.handler).onVehicleSetback(user, x, y, z, timestamp);
            } catch (Throwable t) {
               t.printStackTrace();
            }
         }

      }

      protected boolean dispatchTypedFromLegacy(@NotNull GrimVehicleSetbackEvent event, @NotNull Handler handler, boolean cancelled) {
         throw new UnsupportedOperationException("GrimVehicleSetbackEvent has no legacy representation");
      }

      @ApiStatus.Internal
      public static @NotNull Handler bridgeFromSetback(GrimSetbackEvent.@NotNull Handler abstractHandler) {
         return (user, x, y, z, ts) -> abstractHandler.onAnySetback(user, ts);
      }

      @ApiStatus.Internal
      public static @NotNull Handler bridgeFromAny(GrimEvent.@NotNull Handler abstractHandler) {
         return (user, x, y, z, ts) -> abstractHandler.onAnyEvent(GrimVehicleSetbackEvent.class, false);
      }
   }

   @FunctionalInterface
   public interface Handler {
      void onVehicleSetback(@NotNull GrimUser var1, double var2, double var4, double var6, long var8);
   }
}
