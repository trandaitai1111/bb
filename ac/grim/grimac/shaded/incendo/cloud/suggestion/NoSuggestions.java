package ac.grim.grimac.shaded.incendo.cloud.suggestion;

import ac.grim.grimac.shaded.incendo.cloud.context.CommandContext;
import ac.grim.grimac.shaded.incendo.cloud.context.CommandInput;
import java.util.Collections;
import java.util.concurrent.CompletableFuture;
import org.checkerframework.checker.nullness.qual.NonNull;

final class NoSuggestions implements SuggestionProvider<Object> {
   private static final SuggestionProvider<?> INSTANCE = new NoSuggestions();
   private final CompletableFuture<? extends @NonNull Iterable<? extends @NonNull Suggestion>> result = CompletableFuture.completedFuture(Collections.emptyList());

   private NoSuggestions() {
   }

   public @NonNull CompletableFuture<? extends @NonNull Iterable<? extends @NonNull Suggestion>> suggestionsFuture(final @NonNull CommandContext<Object> context, final @NonNull CommandInput input) {
      return this.result;
   }

   static <C> @NonNull SuggestionProvider<C> instance() {
      return INSTANCE;
   }
}
