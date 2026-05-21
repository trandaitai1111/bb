package ac.grim.grimac.shaded.incendo.cloud.suggestion;

import ac.grim.grimac.shaded.incendo.cloud.context.CommandContext;
import ac.grim.grimac.shaded.incendo.cloud.context.CommandInput;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import org.apiguardian.api.API;
import org.apiguardian.api.API.Status;
import org.checkerframework.checker.nullness.qual.NonNull;

@FunctionalInterface
@API(
   status = Status.STABLE
)
public interface BlockingSuggestionProvider<C> extends SuggestionProvider<C> {
   @NonNull Iterable<? extends @NonNull Suggestion> suggestions(@NonNull CommandContext<C> context, @NonNull CommandInput input);

   default @NonNull CompletableFuture<? extends @NonNull Iterable<? extends @NonNull Suggestion>> suggestionsFuture(final @NonNull CommandContext<C> context, final @NonNull CommandInput input) {
      return CompletableFuture.completedFuture(this.suggestions(context, input));
   }

   @FunctionalInterface
   @API(
      status = Status.STABLE
   )
   public interface Strings<C> extends BlockingSuggestionProvider<C> {
      @NonNull Iterable<@NonNull String> stringSuggestions(@NonNull CommandContext<C> commandContext, @NonNull CommandInput input);

      default @NonNull Iterable<@NonNull Suggestion> suggestions(final @NonNull CommandContext<C> context, final @NonNull CommandInput input) {
         return (Iterable)StreamSupport.stream(this.stringSuggestions(context, input).spliterator(), false).map(Suggestion::suggestion).collect(Collectors.toList());
      }
   }
}
