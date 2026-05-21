package ac.grim.grimac.api.event.events;

import ac.grim.grimac.api.GrimUser;
import ac.grim.grimac.api.event.AbstractEventChannel;
import ac.grim.grimac.api.event.EventChannel;
import ac.grim.grimac.api.event.GrimEvent;
import ac.grim.grimac.api.plugin.GrimPlugin;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;

public abstract class GrimSetbackEvent<CHANNEL extends EventChannel<?, ?>> extends GrimEvent<CHANNEL> {
   protected GrimSetbackEvent() {
      super(true);
   }

   public static final class Channel extends AbstractEventChannel<GrimSetbackEvent<?>, Handler> {
      public Channel() {
         super(GrimSetbackEvent.class, Handler.class);
      }

      public void onAnySetback(@NotNull GrimPlugin plugin, @NotNull Handler handler) {
         this.subscribeAbstract(handler, 0, false, plugin);
      }

      public void onAnySetback(@NotNull GrimPlugin plugin, @NotNull Handler handler, int priority) {
         this.subscribeAbstract(handler, priority, false, plugin);
      }

      /** @deprecated */
      @Deprecated
      public void onAnySetback(@NotNull Object pluginContext, @NotNull Handler handler) {
         this.subscribeAbstractResolving(pluginContext, handler, 0, false);
      }

      /** @deprecated */
      @Deprecated
      public void onAnySetback(@NotNull Object pluginContext, @NotNull Handler handler, int priority) {
         this.subscribeAbstractResolving(pluginContext, handler, priority, false);
      }
   }

   @FunctionalInterface
   public interface Handler {
      void onAnySetback(@NotNull GrimUser var1, long var2);
   }
}
