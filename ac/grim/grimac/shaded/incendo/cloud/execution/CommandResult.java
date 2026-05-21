package ac.grim.grimac.shaded.incendo.cloud.execution;

import ac.grim.grimac.shaded.incendo.cloud.context.CommandContext;
import org.apiguardian.api.API;
import org.apiguardian.api.API.Status;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.immutables.value.Value.Immutable;

@API(
   status = Status.STABLE
)
@Immutable
public interface CommandResult<C> {
   static <C> @NonNull CommandResult<C> of(final @NonNull CommandContext<C> context) {
      return CommandResultImpl.<C>of(context);
   }

   @NonNull CommandContext<C> commandContext();
}
