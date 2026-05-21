package ac.grim.grimac.shaded.incendo.cloud.execution;

import ac.grim.grimac.shaded.incendo.cloud.CommandTree;
import ac.grim.grimac.shaded.incendo.cloud.context.CommandContext;
import ac.grim.grimac.shaded.incendo.cloud.context.CommandInput;
import ac.grim.grimac.shaded.incendo.cloud.suggestion.Suggestion;
import ac.grim.grimac.shaded.incendo.cloud.suggestion.SuggestionMapper;
import ac.grim.grimac.shaded.incendo.cloud.suggestion.Suggestions;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.ForkJoinPool;
import org.apiguardian.api.API;
import org.apiguardian.api.API.Status;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.common.returnsreceiver.qual.This;
import org.checkerframework.dataflow.qual.Pure;

@API(
   status = Status.STABLE
)
public interface ExecutionCoordinator<C> {
   @Pure
   static <C> @NonNull Builder<C> builder() {
      return new ExecutionCoordinatorBuilderImpl<C>();
   }

   @Pure
   static <C> @NonNull ExecutionCoordinator<C> simpleCoordinator() {
      return builder().build();
   }

   @Pure
   static <C> @NonNull ExecutionCoordinator<C> coordinatorFor(final @NonNull Executor executor) {
      return builder().executor(executor).build();
   }

   @Pure
   static <C> @NonNull ExecutionCoordinator<C> asyncCoordinator() {
      return builder().commonPoolExecutor().build();
   }

   @NonNull CompletableFuture<CommandResult<C>> coordinateExecution(@NonNull CommandTree<C> commandTree, @NonNull CommandContext<C> commandContext, @NonNull CommandInput commandInput);

   <S extends Suggestion> @NonNull CompletableFuture<@NonNull Suggestions<C, S>> coordinateSuggestions(@NonNull CommandTree<C> commandTree, @NonNull CommandContext<C> context, @NonNull CommandInput commandInput, @NonNull SuggestionMapper<S> mapper);

   @Pure
   static @NonNull Executor nonSchedulingExecutor() {
      return ExecutionCoordinatorImpl.NON_SCHEDULING_EXECUTOR;
   }

   @API(
      status = Status.STABLE
   )
   public interface Builder<C> {
      default @This @NonNull Builder<C> executor(final @NonNull Executor executor) {
         return this.parsingExecutor(executor).suggestionsExecutor(executor).executionSchedulingExecutor(executor);
      }

      default @This @NonNull Builder<C> commonPoolExecutor() {
         return this.executor(ForkJoinPool.commonPool());
      }

      @This @NonNull Builder<C> parsingExecutor(@NonNull Executor executor);

      @This @NonNull Builder<C> suggestionsExecutor(@NonNull Executor executor);

      @This @NonNull Builder<C> executionSchedulingExecutor(@NonNull Executor executor);

      default @This @NonNull Builder<C> synchronizeExecution() {
         return this.synchronizeExecution(true);
      }

      @This @NonNull Builder<C> synchronizeExecution(boolean synchronizeExecution);

      @NonNull ExecutionCoordinator<C> build();
   }
}
