package ac.grim.grimac.api.event.events;

import ac.grim.grimac.api.AbstractCheck;
import ac.grim.grimac.api.GrimUser;
import ac.grim.grimac.api.event.EventChannel;
import ac.grim.grimac.api.event.GrimEvent;
import ac.grim.grimac.api.plugin.GrimPlugin;
import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;

public class CompletePredictionEvent extends GrimCheckEvent<Channel> {
   private double offset;

   public CompletePredictionEvent() {
   }

   public CompletePredictionEvent(GrimUser player, AbstractCheck check, double offset) {
      super(player, check);
      this.offset = offset;
   }

   @ApiStatus.Internal
   public void init(GrimUser user, AbstractCheck check, double offset) {
      super.init(user, check);
      this.offset = offset;
   }

   public double getOffset() {
      return this.offset;
   }

   public static final class Channel extends EventChannel<CompletePredictionEvent, Handler> {
      private final ThreadLocal<CompletePredictionEvent> legacyPool = ThreadLocal.withInitial(CompletePredictionEvent::new);

      public Channel() {
         super(CompletePredictionEvent.class, Handler.class);
      }

      public void onCompletePrediction(@NotNull GrimPlugin plugin, @NotNull Handler handler) {
         this.subscribe(handler, 0, false, plugin, (Class)null);
      }

      public void onCompletePrediction(@NotNull GrimPlugin plugin, @NotNull Handler handler, int priority) {
         this.subscribe(handler, priority, false, plugin, (Class)null);
      }

      public void onCompletePrediction(@NotNull GrimPlugin plugin, @NotNull Handler handler, int priority, boolean ignoreCancelled) {
         this.subscribe(handler, priority, ignoreCancelled, plugin, (Class)null);
      }

      /** @deprecated */
      @Deprecated
      public void onCompletePrediction(@NotNull Object pluginContext, @NotNull Handler handler) {
         this.onCompletePrediction(this.resolvePlugin(pluginContext), handler);
      }

      /** @deprecated */
      @Deprecated
      public void onCompletePrediction(@NotNull Object pluginContext, @NotNull Handler handler, int priority) {
         this.onCompletePrediction(this.resolvePlugin(pluginContext), handler, priority);
      }

      /** @deprecated */
      @Deprecated
      public void onCompletePrediction(@NotNull Object pluginContext, @NotNull Handler handler, int priority, boolean ignoreCancelled) {
         this.onCompletePrediction(this.resolvePlugin(pluginContext), handler, priority, ignoreCancelled);
      }

      public boolean fire(@NotNull GrimUser user, @NotNull AbstractCheck check, double offset) {
         EventChannel.Entry<Handler>[] entries = this.entries();
         if (entries.length == 0) {
            return false;
         } else {
            boolean cancelled = false;
            if (!this.hasLegacy()) {
               for(EventChannel.Entry<Handler> e : entries) {
                  if (!cancelled || e.ignoreCancelled) {
                     try {
                        cancelled = ((Handler)e.handler).onCompletePrediction(user, check, offset, cancelled);
                     } catch (Throwable t) {
                        t.printStackTrace();
                     }
                  }
               }

               return cancelled;
            } else {
               CompletePredictionEvent pooled = (CompletePredictionEvent)this.legacyPool.get();
               pooled.init(user, check, offset);

               for(EventChannel.Entry<Handler> e : entries) {
                  if (!cancelled || e.ignoreCancelled) {
                     try {
                        if (e.legacyListener != null) {
                           pooled.setCancelled(cancelled);
                           e.legacyListenerAs().handle(pooled);
                           cancelled = pooled.isCancelled();
                        } else {
                           cancelled = ((Handler)e.handler).onCompletePrediction(user, check, offset, cancelled);
                        }
                     } catch (Throwable t) {
                        t.printStackTrace();
                     }
                  }
               }

               return cancelled;
            }
         }
      }

      protected boolean dispatchTypedFromLegacy(@NotNull CompletePredictionEvent event, @NotNull Handler handler, boolean cancelled) {
         return handler.onCompletePrediction(event.getUser(), event.getCheck(), event.getOffset(), cancelled);
      }

      @ApiStatus.Internal
      public static @NotNull Handler bridgeFromCheck(GrimCheckEvent.@NotNull Handler abstractHandler) {
         return (user, check, offset, cancelled) -> abstractHandler.onCheck(user, check, cancelled);
      }

      @ApiStatus.Internal
      public static @NotNull Handler bridgeFromAny(GrimEvent.@NotNull Handler abstractHandler) {
         return (user, check, offset, cancelled) -> {
            abstractHandler.onAnyEvent(CompletePredictionEvent.class, cancelled);
            return cancelled;
         };
      }
   }

   @FunctionalInterface
   public interface Handler {
      boolean onCompletePrediction(@NotNull GrimUser var1, @NotNull AbstractCheck var2, double var3, boolean var5);
   }
}
