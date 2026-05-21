package ac.grim.grimac.shaded.incendo.cloud.help;

import ac.grim.grimac.shaded.incendo.cloud.CommandManager;
import org.apiguardian.api.API;
import org.apiguardian.api.API.Status;
import org.checkerframework.checker.nullness.qual.NonNull;

@API(
   status = Status.STABLE
)
public interface HelpHandlerFactory<C> {
   static <C> @NonNull HelpHandlerFactory<C> standard(final @NonNull CommandManager<C> commandManager) {
      return new StandardHelpHandlerFactory<C>(commandManager);
   }

   @NonNull HelpHandler<C> createHelpHandler(@NonNull CommandPredicate<C> filter);
}
