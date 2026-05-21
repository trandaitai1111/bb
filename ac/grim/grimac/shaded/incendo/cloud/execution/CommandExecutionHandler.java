package ac.grim.grimac.shaded.incendo.cloud.execution;

import ac.grim.grimac.shaded.incendo.cloud.context.CommandContext;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import org.apiguardian.api.API;
import org.apiguardian.api.API.Status;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

@FunctionalInterface
@API(
   status = Status.STABLE
)
public interface CommandExecutionHandler<C> {
   @API(
      status = Status.STABLE
   )
   static <C> @NonNull CommandExecutionHandler<C> noOpCommandExecutionHandler() {
      return NullCommandExecutionHandler.INSTANCE;
   }

   @API(
      status = Status.STABLE
   )
   static <C> @NonNull CommandExecutionHandler<C> delegatingExecutionHandler(final List<CommandExecutionHandler<C>> handlers) {
      return new MulticastDelegateFutureCommandExecutionHandler<C>(handlers);
   }

   void execute(@NonNull CommandContext<C> commandContext);

   @API(
      status = Status.STABLE
   )
   default CompletableFuture<@Nullable Void> executeFuture(@NonNull CommandContext<C> commandContext) {
      CompletableFuture<Void> future = new CompletableFuture();

      try {
         this.execute(commandContext);
         future.complete((Object)null);
      } catch (Throwable throwable) {
         future.completeExceptionally(throwable);
      }

      return future;
   }

   @FunctionalInterface
   @API(
      status = Status.STABLE
   )
   public interface FutureCommandExecutionHandler<C> extends CommandExecutionHandler<C> {
      default void execute(@NonNull CommandContext<C> commandContext) {
         throw new UnsupportedOperationException("execute should not be called on FutureCommandExecutionHandlers, call executeFuture instead.");
      }

      CompletableFuture<@Nullable Void> executeFuture(@NonNull CommandContext<C> commandContext);
   }
}
