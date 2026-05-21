package ac.grim.grimac.shaded.incendo.cloud.help.result;

import ac.grim.grimac.shaded.incendo.cloud.help.HelpQuery;
import org.apiguardian.api.API;
import org.apiguardian.api.API.Status;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.immutables.value.Value.Immutable;

@API(
   status = Status.STABLE
)
@Immutable
public interface VerboseCommandResult<C> extends HelpQueryResult<C> {
   static <C> @NonNull VerboseCommandResult<C> of(final @NonNull HelpQuery<C> query, final @NonNull CommandEntry<C> entry) {
      return VerboseCommandResultImpl.<C>of(query, entry);
   }

   @NonNull HelpQuery<C> query();

   @NonNull CommandEntry<C> entry();
}
