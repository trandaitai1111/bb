package ac.grim.grimac.api.event.events;

import ac.grim.grimac.api.AbstractCheck;
import ac.grim.grimac.api.GrimUser;
import ac.grim.grimac.api.event.EventChannel;
import ac.grim.grimac.api.event.GrimEvent;
import ac.grim.grimac.api.plugin.GrimPlugin;
import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;

public class CommandExecuteEvent extends GrimVerboseCheckEvent<Channel> {
   private String command;

   public CommandExecuteEvent() {
   }

   public CommandExecuteEvent(GrimUser player, AbstractCheck check, String verbose, String command) {
      super(player, check, verbose);
      this.command = command;
   }

   @ApiStatus.Internal
   public void init(GrimUser user, AbstractCheck check, String verbose, String command) {
      super.init(user, check, verbose);
      this.command = command;
   }

   public String getCommand() {
      return this.command;
   }

   public static final class Channel extends EventChannel<CommandExecuteEvent, Handler> {
      private final ThreadLocal<CommandExecuteEvent> legacyPool = ThreadLocal.withInitial(CommandExecuteEvent::new);

      public Channel() {
         super(CommandExecuteEvent.class, Handler.class);
      }

      public void onCommandExecute(@NotNull GrimPlugin plugin, @NotNull Handler handler) {
         this.subscribe(handler, 0, false, plugin, (Class)null);
      }

      public void onCommandExecute(@NotNull GrimPlugin plugin, @NotNull Handler handler, int priority) {
         this.subscribe(handler, priority, false, plugin, (Class)null);
      }

      public void onCommandExecute(@NotNull GrimPlugin plugin, @NotNull Handler handler, int priority, boolean ignoreCancelled) {
         this.subscribe(handler, priority, ignoreCancelled, plugin, (Class)null);
      }

      /** @deprecated */
      @Deprecated
      public void onCommandExecute(@NotNull Object pluginContext, @NotNull Handler handler) {
         this.onCommandExecute(this.resolvePlugin(pluginContext), handler);
      }

      /** @deprecated */
      @Deprecated
      public void onCommandExecute(@NotNull Object pluginContext, @NotNull Handler handler, int priority) {
         this.onCommandExecute(this.resolvePlugin(pluginContext), handler, priority);
      }

      /** @deprecated */
      @Deprecated
      public void onCommandExecute(@NotNull Object pluginContext, @NotNull Handler handler, int priority, boolean ignoreCancelled) {
         this.onCommandExecute(this.resolvePlugin(pluginContext), handler, priority, ignoreCancelled);
      }

      public boolean fire(@NotNull GrimUser user, @NotNull AbstractCheck check, @NotNull String verbose, @NotNull String command) {
         EventChannel.Entry<Handler>[] entries = this.entries();
         if (entries.length == 0) {
            return false;
         } else {
            boolean cancelled = false;
            if (!this.hasLegacy()) {
               for(EventChannel.Entry<Handler> e : entries) {
                  if (!cancelled || e.ignoreCancelled) {
                     try {
                        cancelled = ((Handler)e.handler).onCommandExecute(user, check, verbose, command, cancelled);
                     } catch (Throwable t) {
                        t.printStackTrace();
                     }
                  }
               }

               return cancelled;
            } else {
               CommandExecuteEvent pooled = (CommandExecuteEvent)this.legacyPool.get();
               pooled.init(user, check, verbose, command);

               for(EventChannel.Entry<Handler> e : entries) {
                  if (!cancelled || e.ignoreCancelled) {
                     try {
                        if (e.legacyListener != null) {
                           pooled.setCancelled(cancelled);
                           e.legacyListenerAs().handle(pooled);
                           cancelled = pooled.isCancelled();
                        } else {
                           cancelled = ((Handler)e.handler).onCommandExecute(user, check, verbose, command, cancelled);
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

      protected boolean dispatchTypedFromLegacy(@NotNull CommandExecuteEvent event, @NotNull Handler handler, boolean cancelled) {
         return handler.onCommandExecute(event.getUser(), event.getCheck(), event.getVerbose(), event.getCommand(), cancelled);
      }

      @ApiStatus.Internal
      public static @NotNull Handler bridgeFromCheck(GrimCheckEvent.@NotNull Handler abstractHandler) {
         return (user, check, verbose, command, cancelled) -> abstractHandler.onCheck(user, check, cancelled);
      }

      @ApiStatus.Internal
      public static @NotNull Handler bridgeFromVerboseCheck(GrimVerboseCheckEvent.@NotNull Handler abstractHandler) {
         return (user, check, verbose, command, cancelled) -> abstractHandler.onVerboseCheck(user, check, verbose, cancelled);
      }

      @ApiStatus.Internal
      public static @NotNull Handler bridgeFromAny(GrimEvent.@NotNull Handler abstractHandler) {
         return (user, check, verbose, command, cancelled) -> {
            abstractHandler.onAnyEvent(CommandExecuteEvent.class, cancelled);
            return cancelled;
         };
      }
   }

   @FunctionalInterface
   public interface Handler {
      boolean onCommandExecute(@NotNull GrimUser var1, @NotNull AbstractCheck var2, @NotNull String var3, @NotNull String var4, boolean var5);
   }
}
