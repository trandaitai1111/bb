package ac.grim.grimac.shaded.incendo.cloud.execution.preprocessor;

import ac.grim.grimac.shaded.incendo.cloud.context.CommandContext;
import ac.grim.grimac.shaded.incendo.cloud.context.CommandInput;
import org.apiguardian.api.API;
import org.apiguardian.api.API.Status;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.immutables.value.Value.Immutable;

@API(
   status = Status.STABLE
)
@Immutable
public interface CommandPreprocessingContext<C> {
   static <C> @NonNull CommandPreprocessingContext<C> of(final @NonNull CommandContext<C> commandContext, final @NonNull CommandInput commandInput) {
      return CommandPreprocessingContextImpl.<C>of(commandContext, commandInput);
   }

   @NonNull CommandContext<@NonNull C> commandContext();

   @NonNull CommandInput commandInput();
}
