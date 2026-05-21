package ac.grim.grimac.api.event.events;

import ac.grim.grimac.api.GrimUser;
import ac.grim.grimac.api.event.EventChannel;
import ac.grim.grimac.api.event.GrimEvent;
import ac.grim.grimac.api.plugin.GrimPlugin;
import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;

public final class GrimTransactionSendEvent extends GrimEvent<Channel> {
   private GrimTransactionSendEvent() {
   }

   public static final class Channel extends EventChannel<GrimTransactionSendEvent, Handler> {
      public Channel() {
         super(GrimTransactionSendEvent.class, Handler.class);
      }

      public void onTransactionSend(@NotNull GrimPlugin plugin, @NotNull Handler handler) {
         this.subscribe(handler, 0, false, plugin, (Class)null);
      }

      public void onTransactionSend(@NotNull GrimPlugin plugin, @NotNull Handler handler, int priority) {
         this.subscribe(handler, priority, false, plugin, (Class)null);
      }

      /** @deprecated */
      @Deprecated
      public void onTransactionSend(@NotNull Object pluginContext, @NotNull Handler handler) {
         this.onTransactionSend(this.resolvePlugin(pluginContext), handler);
      }

      /** @deprecated */
      @Deprecated
      public void onTransactionSend(@NotNull Object pluginContext, @NotNull Handler handler, int priority) {
         this.onTransactionSend(this.resolvePlugin(pluginContext), handler, priority);
      }

      public void fire(@NotNull GrimUser user, int transactionId, long timestamp) {
         EventChannel.Entry<Handler>[] entries = this.entries();

         for(EventChannel.Entry<Handler> e : entries) {
            try {
               ((Handler)e.handler).onTransactionSend(user, transactionId, timestamp);
            } catch (Throwable t) {
               t.printStackTrace();
            }
         }

      }

      protected boolean dispatchTypedFromLegacy(@NotNull GrimTransactionSendEvent event, @NotNull Handler handler, boolean cancelled) {
         throw new UnsupportedOperationException("GrimTransactionSendEvent has no legacy representation");
      }

      @ApiStatus.Internal
      public static @NotNull Handler bridgeFromAny(GrimEvent.@NotNull Handler abstractHandler) {
         return (user, id, ts) -> abstractHandler.onAnyEvent(GrimTransactionSendEvent.class, false);
      }
   }

   @FunctionalInterface
   public interface Handler {
      void onTransactionSend(@NotNull GrimUser var1, int var2, long var3);
   }
}
