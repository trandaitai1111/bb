package ac.grim.grimac.shaded.incendo.cloud.services;

import ac.grim.grimac.shaded.geantyref.TypeToken;
import ac.grim.grimac.shaded.incendo.cloud.services.type.ConsumerService;
import ac.grim.grimac.shaded.incendo.cloud.services.type.Service;
import ac.grim.grimac.shaded.incendo.cloud.services.type.SideEffectService;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import org.checkerframework.checker.nullness.qual.NonNull;

public final class ServiceSpigot<Context, Result> {
   private final Context context;
   private final ServicePipeline pipeline;
   private final ServiceRepository<Context, Result> repository;

   ServiceSpigot(final @NonNull ServicePipeline pipeline, final @NonNull Context context, final @NonNull TypeToken<? extends Service<@NonNull Context, @NonNull Result>> type) {
      this.context = context;
      this.pipeline = pipeline;
      this.repository = pipeline.<Context, Result>getRepository(type);
   }

   public Result complete() throws IllegalStateException, PipelineException {
      LinkedList<? extends ServiceRepository<Context, Result>.ServiceWrapper<? extends Service<Context, Result>>> queue = this.repository.queue();
      queue.sort((Comparator)null);
      boolean consumerService = false;

      ServiceRepository<Context, Result>.ServiceWrapper<? extends Service<Context, Result>> wrapper;
      while((wrapper = (ServiceRepository.ServiceWrapper)queue.pollLast()) != null) {
         consumerService = wrapper.implementation() instanceof ConsumerService;
         if (ServiceFilterHandler.INSTANCE.passes(wrapper, this.context)) {
            Result result;
            try {
               result = wrapper.implementation().handle(this.context);
            } catch (Exception e) {
               throw new PipelineException(String.format("Failed to retrieve result from %s", wrapper), e);
            }

            if (wrapper.implementation() instanceof SideEffectService) {
               if (result == null) {
                  throw new IllegalStateException(String.format("SideEffectService '%s' returned null", wrapper));
               }

               if (result == State.ACCEPTED) {
                  return result;
               }
            } else if (result != null) {
               return result;
            }
         }
      }

      if (consumerService) {
         return (Result)State.ACCEPTED;
      } else {
         throw new IllegalStateException("No service consumed the context. This means that the pipeline was not constructed properly.");
      }
   }

   public void complete(final @NonNull BiConsumer<Result, Throwable> consumer) {
      try {
         consumer.accept(this.complete(), (Object)null);
      } catch (PipelineException pipelineException) {
         consumer.accept((Object)null, pipelineException.getCause());
      } catch (Exception e) {
         consumer.accept((Object)null, e);
      }

   }

   public @NonNull CompletableFuture<Result> completeAsynchronously() {
      return CompletableFuture.supplyAsync(this::complete, this.pipeline.executor());
   }

   public @NonNull ServicePump<Result> forward() {
      return this.pipeline.<Result>pump(this.complete());
   }

   public @NonNull CompletableFuture<ServicePump<Result>> forwardAsynchronously() {
      CompletableFuture var10000 = this.completeAsynchronously();
      ServicePipeline var10001 = this.pipeline;
      Objects.requireNonNull(var10001);
      return var10000.thenApply(var10001::pump);
   }
}
