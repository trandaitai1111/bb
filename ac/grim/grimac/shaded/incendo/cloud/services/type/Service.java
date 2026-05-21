package ac.grim.grimac.shaded.incendo.cloud.services.type;

import ac.grim.grimac.shaded.incendo.cloud.services.ExecutionOrder;
import ac.grim.grimac.shaded.incendo.cloud.services.PipelineException;
import java.util.function.Function;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

@FunctionalInterface
public interface Service<Context, Result> extends Function<@NonNull Context, @Nullable Result> {
   @Nullable Result handle(@NonNull Context context) throws Exception;

   default @Nullable Result apply(@NonNull Context context) {
      try {
         return (Result)this.handle(context);
      } catch (Exception exception) {
         throw new PipelineException(exception);
      }
   }

   default @Nullable ExecutionOrder order() {
      return null;
   }
}
