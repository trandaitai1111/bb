package ac.grim.grimac.shaded.incendo.cloud.services;

import ac.grim.grimac.shaded.geantyref.TypeToken;
import ac.grim.grimac.shaded.incendo.cloud.services.type.Service;
import org.checkerframework.checker.nullness.qual.NonNull;

public final class ServicePump<Context> {
   private final ServicePipeline servicePipeline;
   private final Context context;

   ServicePump(final @NonNull ServicePipeline servicePipeline, final @NonNull Context context) {
      this.servicePipeline = servicePipeline;
      this.context = context;
   }

   public <Result> @NonNull ServiceSpigot<@NonNull Context, @NonNull Result> through(final @NonNull TypeToken<? extends Service<@NonNull Context, @NonNull Result>> type) {
      return new ServiceSpigot<Context, Result>(this.servicePipeline, this.context, type);
   }

   public <Result> @NonNull ServiceSpigot<@NonNull Context, @NonNull Result> through(final @NonNull Class<? extends Service<@NonNull Context, @NonNull Result>> clazz) {
      return this.through(TypeToken.get(clazz));
   }
}
