package ac.grim.grimac.shaded.incendo.cloud.services;

import ac.grim.grimac.shaded.geantyref.TypeToken;
import ac.grim.grimac.shaded.incendo.cloud.services.type.Service;
import java.util.function.Predicate;
import org.checkerframework.checker.nullness.qual.NonNull;

enum ServiceFilterHandler {
   INSTANCE;

   <Context> boolean passes(final ServiceRepository<Context, ?>.@NonNull ServiceWrapper<? extends Service<Context, ?>> service, final @NonNull Context context) {
      if (!service.isDefaultImplementation()) {
         for(Predicate<Context> predicate : service.filters()) {
            try {
               if (!predicate.test(context)) {
                  return false;
               }
            } catch (Exception e) {
               throw new PipelineException(String.format("Failed to evaluate filter '%s' for '%s'", TypeToken.get(predicate.getClass()).getType().getTypeName(), service), e);
            }
         }
      }

      return true;
   }

   // $FF: synthetic method
   private static ServiceFilterHandler[] $values() {
      return new ServiceFilterHandler[]{INSTANCE};
   }
}
