package ac.grim.grimac.api.event.events;

import ac.grim.grimac.api.GrimUser;
import ac.grim.grimac.api.event.EventChannel;
import ac.grim.grimac.api.event.GrimEvent;
import ac.grim.grimac.api.plugin.GrimPlugin;
import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;

public final class GrimTransactionReceivedEvent extends GrimEvent<Channel> {
   private GrimTransactionReceivedEvent() {
   }

   public static final class Channel extends EventChannel<GrimTransactionReceivedEvent, Handler> {
      public Channel() {
         super(GrimTransactionReceivedEvent.class, Handler.class);
      }

      public void onTransactionReceived(@NotNull GrimPlugin plugin, @NotNull Handler handler) {
         this.subscribe(handler, 0, false, plugin, (Class)null);
      }

      public void onTransactionReceived(@NotNull GrimPlugin plugin, @NotNull Handler handler, int priority) {
         this.subscribe(handler, priority, false, plugin, (Class)null);
      }

      /** @deprecated */
      @Deprecated
      public void onTransactionReceived(@NotNull Object pluginContext, @NotNull Handler handler) {
         this.onTransactionReceived(this.resolvePlugin(pluginContext), handler);
      }

      /** @deprecated */
      @Deprecated
      public void onTransactionReceived(@NotNull Object pluginContext, @NotNull Handler handler, int priority) {
         this.onTransactionReceived(this.resolvePlugin(pluginContext), handler, priority);
      }

      public void fire(@NotNull GrimUser user, int transactionId, boolean packetCancelled, long timestamp) {
         EventChannel.Entry<Handler>[] entries = this.entries();

         for(EventChannel.Entry<Handler> e : entries) {
            try {
               ((Handler)e.handler).onTransactionReceived(user, transactionId, packetCancelled, timestamp);
            } catch (Throwable t) {
               t.printStackTrace();
            }
         }

      }

      protected boolean dispatchTypedFromLegacy(@NotNull GrimTransactionReceivedEvent event, @NotNull Handler handler, boolean cancelled) {
         throw new UnsupportedOperationException("GrimTransactionReceivedEvent has no legacy representation");
      }

      @ApiStatus.Internal
      public static @NotNull Handler bridgeFromAny(GrimEvent.@NotNull Handler abstractHandler) {
         return (user, id, c, ts) -> abstractHandler.onAnyEvent(GrimTransactionReceivedEvent.class, false);
      }
   }

   @FunctionalInterface
   public interface Handler {
      void onTransactionReceived(@NotNull GrimUser var1, int var2, boolean var3, long var4);
   }
}
