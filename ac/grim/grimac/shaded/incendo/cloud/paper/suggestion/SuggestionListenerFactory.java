package ac.grim.grimac.shaded.incendo.cloud.paper.suggestion;

import ac.grim.grimac.shaded.incendo.cloud.bukkit.internal.CraftBukkitReflection;
import ac.grim.grimac.shaded.incendo.cloud.paper.LegacyPaperCommandManager;
import org.apiguardian.api.API;
import org.apiguardian.api.API.Status;
import org.checkerframework.checker.nullness.qual.NonNull;

@API(
   status = Status.INTERNAL,
   since = "2.0.0"
)
public interface SuggestionListenerFactory<C> {
   static <C> @NonNull SuggestionListenerFactory<C> create(final @NonNull LegacyPaperCommandManager<C> commandManager) {
      return new SuggestionListenerFactoryImpl<C>(commandManager);
   }

   @NonNull SuggestionListener<C> createListener();

   public static final class SuggestionListenerFactoryImpl<C> implements SuggestionListenerFactory<C> {
      private final LegacyPaperCommandManager<C> commandManager;

      private SuggestionListenerFactoryImpl(final @NonNull LegacyPaperCommandManager<C> commandManager) {
         this.commandManager = commandManager;
      }

      public SuggestionListener<C> createListener() {
         Class<?> completionCls = CraftBukkitReflection.findClass("com.destroystokyo.paper.event.server.AsyncTabCompleteEvent$Completion");
         return (SuggestionListener<C>)(completionCls != null ? new BrigadierAsyncCommandSuggestionListener(this.commandManager) : new AsyncCommandSuggestionListener(this.commandManager));
      }
   }
}
