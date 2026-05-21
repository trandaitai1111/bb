package ac.grim.grimac.shaded.incendo.cloud.execution.postprocessor;

import ac.grim.grimac.shaded.incendo.cloud.Command;
import ac.grim.grimac.shaded.incendo.cloud.context.CommandContext;
import org.apiguardian.api.API;
import org.apiguardian.api.API.Status;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.immutables.value.Value.Immutable;

@API(
   status = Status.STABLE
)
@Immutable
public interface CommandPostprocessingContext<C> {
   static <C> @NonNull CommandPostprocessingContext<C> of(final @NonNull CommandContext<C> commandContext, final @NonNull Command<C> command) {
      return CommandPostprocessingContextImpl.<C>of(commandContext, command);
   }

   @NonNull CommandContext<@NonNull C> commandContext();

   @NonNull Command<@NonNull C> command();
}
