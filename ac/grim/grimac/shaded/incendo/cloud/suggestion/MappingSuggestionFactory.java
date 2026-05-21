package ac.grim.grimac.shaded.incendo.cloud.suggestion;

import ac.grim.grimac.shaded.incendo.cloud.context.CommandContext;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.checkerframework.checker.nullness.qual.NonNull;

final class MappingSuggestionFactory<C, S extends Suggestion> implements SuggestionFactory<C, S> {
   private final SuggestionFactory<C, ?> other;
   private final SuggestionMapper<S> suggestionMapper;

   MappingSuggestionFactory(final @NonNull SuggestionFactory<C, ?> other, final @NonNull SuggestionMapper<S> suggestionMapper) {
      this.other = other;
      this.suggestionMapper = suggestionMapper;
   }

   public @NonNull CompletableFuture<@NonNull Suggestions<C, S>> suggest(final @NonNull CommandContext<C> context, final @NonNull String input) {
      return this.map(this.other.suggest(context, input));
   }

   public @NonNull CompletableFuture<@NonNull Suggestions<C, S>> suggest(final @NonNull C sender, final @NonNull String input) {
      return this.map(this.other.suggest(sender, input));
   }

   public <S2 extends Suggestion> @NonNull SuggestionFactory<C, S2> mapped(final @NonNull SuggestionMapper<S2> mapper) {
      return new MappingSuggestionFactory<C, S2>(this.other, this.suggestionMapper.then(mapper));
   }

   private <S1 extends Suggestion> @NonNull CompletableFuture<@NonNull Suggestions<C, S>> map(final @NonNull CompletableFuture<Suggestions<C, S1>> future) {
      return future.thenApply((suggestions) -> {
         CommandContext var10000 = suggestions.commandContext();
         Stream var10001 = suggestions.list().stream();
         SuggestionMapper var10002 = this.suggestionMapper;
         Objects.requireNonNull(var10002);
         return Suggestions.create(var10000, (List)var10001.map(var10002::map).collect(Collectors.toList()), suggestions.commandInput());
      });
   }
}
