package ac.grim.grimac.api.event.events;

import ac.grim.grimac.api.AbstractCheck;
import ac.grim.grimac.api.GrimUser;
import ac.grim.grimac.api.event.AbstractEventChannel;
import ac.grim.grimac.api.event.EventChannel;
import ac.grim.grimac.api.plugin.GrimPlugin;
import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;

public abstract class GrimVerboseCheckEvent<CHANNEL extends EventChannel<?, ?>> extends GrimCheckEvent<CHANNEL> {
   private String verbose;

   protected GrimVerboseCheckEvent() {
   }

   public GrimVerboseCheckEvent(GrimUser user, AbstractCheck check, String verbose) {
      super(user, check);
      this.verbose = verbose;
   }

   @ApiStatus.Internal
   protected void init(GrimUser user, AbstractCheck check, String verbose) {
      super.init(user, check);
      this.verbose = verbose;
   }

   public String getVerbose() {
      return this.verbose;
   }

   public static final class Channel extends AbstractEventChannel<GrimVerboseCheckEvent<?>, Handler> {
      public Channel() {
         super(GrimVerboseCheckEvent.class, Handler.class);
      }

      public void onVerboseCheck(@NotNull GrimPlugin plugin, @NotNull Handler handler) {
         this.subscribeAbstract(handler, 0, false, plugin);
      }

      public void onVerboseCheck(@NotNull GrimPlugin plugin, @NotNull Handler handler, int priority) {
         this.subscribeAbstract(handler, priority, false, plugin);
      }

      public void onVerboseCheck(@NotNull GrimPlugin plugin, @NotNull Handler handler, int priority, boolean ignoreCancelled) {
         this.subscribeAbstract(handler, priority, ignoreCancelled, plugin);
      }

      /** @deprecated */
      @Deprecated
      public void onVerboseCheck(@NotNull Object pluginContext, @NotNull Handler handler) {
         this.subscribeAbstractResolving(pluginContext, handler, 0, false);
      }

      /** @deprecated */
      @Deprecated
      public void onVerboseCheck(@NotNull Object pluginContext, @NotNull Handler handler, int priority) {
         this.subscribeAbstractResolving(pluginContext, handler, priority, false);
      }

      /** @deprecated */
      @Deprecated
      public void onVerboseCheck(@NotNull Object pluginContext, @NotNull Handler handler, int priority, boolean ignoreCancelled) {
         this.subscribeAbstractResolving(pluginContext, handler, priority, ignoreCancelled);
      }
   }

   @FunctionalInterface
   public interface Handler {
      boolean onVerboseCheck(@NotNull GrimUser var1, @NotNull AbstractCheck var2, @NotNull String var3, boolean var4);
   }
}
