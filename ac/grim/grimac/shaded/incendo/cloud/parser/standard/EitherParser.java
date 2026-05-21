package ac.grim.grimac.shaded.incendo.cloud.parser.standard;

import ac.grim.grimac.shaded.geantyref.GenericTypeReflector;
import ac.grim.grimac.shaded.geantyref.TypeFactory;
import ac.grim.grimac.shaded.geantyref.TypeToken;
import ac.grim.grimac.shaded.incendo.cloud.caption.CaptionVariable;
import ac.grim.grimac.shaded.incendo.cloud.caption.StandardCaptionKeys;
import ac.grim.grimac.shaded.incendo.cloud.context.CommandContext;
import ac.grim.grimac.shaded.incendo.cloud.context.CommandInput;
import ac.grim.grimac.shaded.incendo.cloud.exception.parsing.ParserException;
import ac.grim.grimac.shaded.incendo.cloud.parser.ArgumentParseResult;
import ac.grim.grimac.shaded.incendo.cloud.parser.ArgumentParser;
import ac.grim.grimac.shaded.incendo.cloud.parser.ParserDescriptor;
import ac.grim.grimac.shaded.incendo.cloud.suggestion.Suggestion;
import ac.grim.grimac.shaded.incendo.cloud.suggestion.SuggestionProvider;
import ac.grim.grimac.shaded.incendo.cloud.type.Either;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import org.apiguardian.api.API;
import org.apiguardian.api.API.Status;
import org.checkerframework.checker.nullness.qual.NonNull;

@API(
   status = Status.STABLE
)
public final class EitherParser<C, U, V> implements ArgumentParser.FutureArgumentParser<C, Either<U, V>>, SuggestionProvider<C> {
   private final ParserDescriptor<C, U> primary;
   private final ParserDescriptor<C, V> fallback;

   public static <C, U, V> ParserDescriptor<C, Either<U, V>> eitherParser(final @NonNull ParserDescriptor<C, U> primary, final @NonNull ParserDescriptor<C, V> fallback) {
      return ParserDescriptor.of(new EitherParser(primary, fallback), TypeToken.get(TypeFactory.parameterizedClass(Either.class, primary.valueType().getType(), fallback.valueType().getType())));
   }

   public EitherParser(final @NonNull ParserDescriptor<C, U> primary, final @NonNull ParserDescriptor<C, V> fallback) {
      this.primary = (ParserDescriptor)Objects.requireNonNull(primary, "primary");
      this.fallback = (ParserDescriptor)Objects.requireNonNull(fallback, "fallback");
   }

   public @NonNull ParserDescriptor<C, U> primary() {
      return this.primary;
   }

   public @NonNull ParserDescriptor<C, V> fallback() {
      return this.fallback;
   }

   public @NonNull CompletableFuture<@NonNull ArgumentParseResult<Either<U, V>>> parseFuture(final @NonNull CommandContext<@NonNull C> commandContext, final @NonNull CommandInput commandInput) {
      String input = commandInput.peekString();
      int originalCursor = commandInput.cursor();
      return this.primary.parser().parseFuture(commandContext, commandInput).thenCompose((primaryResult) -> {
         if (primaryResult.parsedValue().isPresent()) {
            return ArgumentParseResult.successFuture(Either.ofPrimary(primaryResult.parsedValue().get()));
         } else {
            commandInput.cursor(originalCursor);
            return this.fallback.parser().parseFuture(commandContext, commandInput).thenApply((fallbackResult) -> fallbackResult.parsedValue().isPresent() ? ArgumentParseResult.success(Either.ofFallback(fallbackResult.parsedValue().get())) : ArgumentParseResult.failure(new EitherParseException((Throwable)primaryResult.failure().get(), (Throwable)fallbackResult.failure().get(), this.primary.valueType(), this.fallback.valueType(), commandContext, input)));
         }
      });
   }

   public @NonNull CompletableFuture<? extends @NonNull Iterable<? extends @NonNull Suggestion>> suggestionsFuture(final @NonNull CommandContext<C> context, final @NonNull CommandInput input) {
      if (!(this.primary.parser() instanceof SuggestionProvider)) {
         return !(this.fallback.parser() instanceof SuggestionProvider) ? CompletableFuture.completedFuture(Collections.emptyList()) : ((SuggestionProvider)this.fallback.parser()).suggestionsFuture(context, input);
      } else if (!(this.fallback.parser() instanceof SuggestionProvider)) {
         return ((SuggestionProvider)this.primary.parser()).suggestionsFuture(context, input);
      } else {
         CompletableFuture<Iterable<Suggestion>>[] suggestionFutures = new CompletableFuture[]{((SuggestionProvider)this.primary.parser()).suggestionsFuture(context, input.copy()), ((SuggestionProvider)this.fallback.parser()).suggestionsFuture(context, input)};
         return CompletableFuture.allOf(suggestionFutures).thenApply((ignored) -> (List)Stream.concat(StreamSupport.stream(((Iterable)suggestionFutures[0].getNow(Collections.emptyList())).spliterator(), false), StreamSupport.stream(((Iterable)suggestionFutures[1].getNow(Collections.emptyList())).spliterator(), false)).collect(Collectors.toList()));
      }
   }

   public static final class EitherParseException extends ParserException {
      private final Throwable primaryFailure;
      private final Throwable fallbackFailure;
      private final TypeToken<?> primaryType;
      private final TypeToken<?> fallbackType;

      private EitherParseException(final @NonNull Throwable primaryFailure, final @NonNull Throwable fallbackFailure, final @NonNull TypeToken<?> primaryType, final @NonNull TypeToken<?> fallbackType, final @NonNull CommandContext<?> context, final @NonNull String input) {
         super(fallbackFailure, EitherParser.class, context, StandardCaptionKeys.ARGUMENT_PARSE_FAILURE_EITHER, CaptionVariable.of("input", input), CaptionVariable.of("primary", GenericTypeReflector.erase(primaryType.getType()).getSimpleName()), CaptionVariable.of("fallback", GenericTypeReflector.erase(fallbackType.getType()).getSimpleName()));
         this.primaryFailure = primaryFailure;
         this.fallbackFailure = fallbackFailure;
         this.primaryType = primaryType;
         this.fallbackType = fallbackType;
      }

      public @NonNull Throwable primaryFailure() {
         return this.primaryFailure;
      }

      public @NonNull Throwable fallbackFailure() {
         return this.fallbackFailure;
      }

      public @NonNull TypeToken<?> primaryType() {
         return this.primaryType;
      }

      public @NonNull TypeToken<?> fallbackType() {
         return this.fallbackType;
      }
   }
}
