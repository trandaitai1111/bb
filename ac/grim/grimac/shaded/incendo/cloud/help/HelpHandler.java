package ac.grim.grimac.shaded.incendo.cloud.help;

import ac.grim.grimac.shaded.incendo.cloud.help.result.HelpQueryResult;
import ac.grim.grimac.shaded.incendo.cloud.help.result.IndexCommandResult;
import org.apiguardian.api.API;
import org.apiguardian.api.API.Status;
import org.checkerframework.checker.nullness.qual.NonNull;

@API(
   status = Status.STABLE
)
public interface HelpHandler<C> {
   @NonNull HelpQueryResult<C> query(@NonNull HelpQuery<C> query);

   default @NonNull IndexCommandResult<C> queryRootIndex(final @NonNull C sender) {
      return (IndexCommandResult)this.query(HelpQuery.of(sender, ""));
   }
}
