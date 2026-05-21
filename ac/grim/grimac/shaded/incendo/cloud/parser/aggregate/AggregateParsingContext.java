package ac.grim.grimac.shaded.incendo.cloud.parser.aggregate;

import ac.grim.grimac.shaded.incendo.cloud.key.MutableCloudKeyContainer;
import org.apiguardian.api.API;
import org.apiguardian.api.API.Status;
import org.checkerframework.checker.nullness.qual.NonNull;

@API(
   status = Status.STABLE
)
public interface AggregateParsingContext<C> extends MutableCloudKeyContainer {
   static <C> @NonNull AggregateParsingContext<C> argumentContext(final @NonNull AggregateParser<C, ?> parser) {
      return new AggregateParsingContextImpl<C>(parser);
   }
}
