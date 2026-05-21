package ac.grim.grimac.api.event.events;

import ac.grim.grimac.api.AbstractCheck;
import ac.grim.grimac.api.GrimUser;
import ac.grim.grimac.api.event.EventChannel;
import ac.grim.grimac.api.event.GrimEvent;
import ac.grim.grimac.api.plugin.GrimPlugin;
import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;

public class FlagEvent extends GrimVerboseCheckEvent<Channel> {
   public FlagEvent() {
   }

   public FlagEvent(GrimUser user, AbstractCheck check, String verbose) {
      super(user, check, verbose);
   }

   @ApiStatus.Internal
   public void init(GrimUser user, AbstractCheck check, String verbose) {
      super.init(user, check, verbose);
   }

   public static final class Channel extends EventChannel<FlagEvent, Handler> {
      private final ThreadLocal<FlagEvent> legacyPool = ThreadLocal.withInitial(FlagEvent::new);

      public Channel() {
         super(FlagEvent.class, Handler.class);
      }

      public void onFlag(@NotNull GrimPlugin plugin, @NotNull Handler handler) {
         this.subscribe(handler, 0, false, plugin, (Class)null);
      }

      public void onFlag(@NotNull GrimPlugin plugin, @NotNull Handler handler, int priority) {
         this.subscribe(handler, priority, false, plugin, (Class)null);
      }

      public void onFlag(@NotNull GrimPlugin plugin, @NotNull Handler handler, int priority, boolean ignoreCancelled) {
         this.subscribe(handler, priority, ignoreCancelled, plugin, (Class)null);
      }

      /** @deprecated */
      @Deprecated
      public void onFlag(@NotNull Object pluginContext, @NotNull Handler handler) {
         this.onFlag(this.resolvePlugin(pluginContext), handler);
      }

      /** @deprecated */
      @Deprecated
      public void onFlag(@NotNull Object pluginContext, @NotNull Handler handler, int priority) {
         this.onFlag(this.resolvePlugin(pluginContext), handler, priority);
      }

      /** @deprecated */
      @Deprecated
      public void onFlag(@NotNull Object pluginContext, @NotNull Handler handler, int priority, boolean ignoreCancelled) {
         this.onFlag(this.resolvePlugin(pluginContext), handler, priority, ignoreCancelled);
      }

      public boolean fire(@NotNull GrimUser user, @NotNull AbstractCheck check, @NotNull String verbose) {
         EventChannel.Entry<Handler>[] entries = this.entries();
         if (entries.length == 0) {
            return false;
         } else {
            boolean cancelled = false;
            if (!this.hasLegacy()) {
               for(EventChannel.Entry<Handler> e : entries) {
                  if (!cancelled || e.ignoreCancelled) {
                     try {
                        cancelled = ((Handler)e.handler).onFlag(user, check, verbose, cancelled);
                     } catch (Throwable t) {
                        t.printStackTrace();
                     }
                  }
               }

               return cancelled;
            } else {
               FlagEvent pooled = (FlagEvent)this.legacyPool.get();
               pooled.init(user, check, verbose);

               for(EventChannel.Entry<Handler> e : entries) {
                  if (!cancelled || e.ignoreCancelled) {
                     try {
                        if (e.legacyListener != null) {
                           pooled.setCancelled(cancelled);
                           e.legacyListenerAs().handle(pooled);
                           cancelled = pooled.isCancelled();
                        } else {
                           cancelled = ((Handler)e.handler).onFlag(user, check, verbose, cancelled);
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

      protected boolean dispatchTypedFromLegacy(@NotNull FlagEvent event, @NotNull Handler handler, boolean cancelled) {
         return handler.onFlag(event.getUser(), event.getCheck(), event.getVerbose(), cancelled);
      }

      @ApiStatus.Internal
      public static @NotNull Handler bridgeFromCheck(GrimCheckEvent.@NotNull Handler abstractHandler) {
         return (user, check, verbose, cancelled) -> abstractHandler.onCheck(user, check, cancelled);
      }

      @ApiStatus.Internal
      public static @NotNull Handler bridgeFromVerboseCheck(GrimVerboseCheckEvent.@NotNull Handler abstractHandler) {
         return (user, check, verbose, cancelled) -> abstractHandler.onVerboseCheck(user, check, verbose, cancelled);
      }

      @ApiStatus.Internal
      public static @NotNull Handler bridgeFromAny(GrimEvent.@NotNull Handler abstractHandler) {
         return (user, check, verbose, cancelled) -> {
            abstractHandler.onAnyEvent(FlagEvent.class, cancelled);
            return cancelled;
         };
      }
   }

   @FunctionalInterface
   public interface Handler {
      boolean onFlag(@NotNull GrimUser var1, @NotNull AbstractCheck var2, @NotNull String var3, boolean var4);
   }
}
