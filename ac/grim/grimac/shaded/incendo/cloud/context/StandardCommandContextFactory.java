package ac.grim.grimac.shaded.incendo.cloud.context;

import ac.grim.grimac.shaded.incendo.cloud.CommandManager;
import org.apiguardian.api.API;
import org.apiguardian.api.API.Status;
import org.checkerframework.checker.nullness.qual.NonNull;

@API(
   status = Status.INTERNAL,
   consumers = {"ac.grim.grimac.shaded.incendo.cloud.*"}
)
public final class StandardCommandContextFactory<C> implements CommandContextFactory<C> {
   private final CommandManager<C> commandManager;

   public StandardCommandContextFactory(final @NonNull CommandManager<C> commandManager) {
      this.commandManager = commandManager;
   }

   public @NonNull CommandContext<C> create(final boolean suggestions, final @NonNull C sender) {
      return new CommandContext<C>(suggestions, sender, this.commandManager);
   }
}
