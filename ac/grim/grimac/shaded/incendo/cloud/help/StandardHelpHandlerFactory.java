package ac.grim.grimac.shaded.incendo.cloud.help;

import ac.grim.grimac.shaded.incendo.cloud.CommandManager;
import org.apiguardian.api.API;
import org.apiguardian.api.API.Status;
import org.checkerframework.checker.nullness.qual.NonNull;

@API(
   status = Status.INTERNAL,
   consumers = {"ac.grim.grimac.shaded.incendo.cloud.*"}
)
final class StandardHelpHandlerFactory<C> implements HelpHandlerFactory<C> {
   private final CommandManager<C> commandManager;

   StandardHelpHandlerFactory(final @NonNull CommandManager<C> commandManager) {
      this.commandManager = commandManager;
   }

   public @NonNull HelpHandler<C> createHelpHandler(final @NonNull CommandPredicate<C> filter) {
      return new StandardHelpHandler<C>(this.commandManager, filter);
   }
}
