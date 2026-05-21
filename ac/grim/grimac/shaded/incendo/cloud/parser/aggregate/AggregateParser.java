package ac.grim.grimac.shaded.incendo.cloud.parser.aggregate;

import ac.grim.grimac.shaded.geantyref.GenericTypeReflector;
import ac.grim.grimac.shaded.geantyref.TypeFactory;
import ac.grim.grimac.shaded.geantyref.TypeToken;
import ac.grim.grimac.shaded.incendo.cloud.caption.CaptionVariable;
import ac.grim.grimac.shaded.incendo.cloud.caption.StandardCaptionKeys;
import ac.grim.grimac.shaded.incendo.cloud.component.CommandComponent;
import ac.grim.grimac.shaded.incendo.cloud.context.CommandContext;
import ac.grim.grimac.shaded.incendo.cloud.context.CommandInput;
import ac.grim.grimac.shaded.incendo.cloud.exception.parsing.ParserException;
import ac.grim.grimac.shaded.incendo.cloud.key.CloudKey;
import ac.grim.grimac.shaded.incendo.cloud.parser.ArgumentParseResult;
import ac.grim.grimac.shaded.incendo.cloud.parser.ArgumentParser;
import ac.grim.grimac.shaded.incendo.cloud.parser.ParserDescriptor;
import ac.grim.grimac.shaded.incendo.cloud.suggestion.SuggestionProvider;
import ac.grim.grimac.shaded.incendo.cloud.type.tuple.Pair;
import ac.grim.grimac.shaded.incendo.cloud.type.tuple.Triplet;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import org.apiguardian.api.API;
import org.apiguardian.api.API.Status;
import org.checkerframework.checker.nullness.qual.NonNull;

@API(
   status = Status.STABLE
)
public interface AggregateParser<C, O> extends ArgumentParser.FutureArgumentParser<C, O>, ParserDescriptor<C, O> {
   static <C> @NonNull AggregateParserBuilder<C> builder() {
      return new AggregateParserBuilder<C>();
   }

   static <C, U, V> @NonNull AggregateParserPairBuilder<C, U, V, Pair<U, V>> pairBuilder(final @NonNull String firstName, final @NonNull ParserDescriptor<C, U> firstParser, final @NonNull String secondName, final @NonNull ParserDescriptor<C, V> secondParser) {
      return new AggregateParserPairBuilder<C, U, V, Pair<U, V>>(CommandComponent.builder(firstName, firstParser).build(), CommandComponent.builder(secondName, secondParser).build(), AggregateParserPairBuilder.defaultMapper(), TypeToken.get(TypeFactory.parameterizedClass(Pair.class, GenericTypeReflector.box(firstParser.valueType().getType()), GenericTypeReflector.box(secondParser.valueType().getType()))));
   }

   static <C, U, V, Z> @NonNull AggregateParserTripletBuilder<C, U, V, Z, Triplet<U, V, Z>> tripletBuilder(final @NonNull String firstName, final @NonNull ParserDescriptor<C, U> firstParser, final @NonNull String secondName, final @NonNull ParserDescriptor<C, V> secondParser, final @NonNull String thirdName, final @NonNull ParserDescriptor<C, Z> thirdParser) {
      return new AggregateParserTripletBuilder<C, U, V, Z, Triplet<U, V, Z>>(CommandComponent.builder(firstName, firstParser).build(), CommandComponent.builder(secondName, secondParser).build(), CommandComponent.builder(thirdName, thirdParser).build(), AggregateParserTripletBuilder.defaultMapper(), TypeToken.get(TypeFactory.parameterizedClass(Triplet.class, GenericTypeReflector.box(firstParser.valueType().getType()), GenericTypeReflector.box(secondParser.valueType().getType()), GenericTypeReflector.box(thirdParser.valueType().getType()))));
   }

   @NonNull List<@NonNull CommandComponent<C>> components();

   @NonNull AggregateResultMapper<C, O> mapper();

   default @NonNull CompletableFuture<@NonNull ArgumentParseResult<O>> parseFuture(final @NonNull CommandContext<@NonNull C> commandContext, final @NonNull CommandInput commandInput) {
      AggregateParsingContext<C> aggregateParsingContext = AggregateParsingContext.<C>argumentContext(this);
      CompletableFuture<ArgumentParseResult<Object>> future = CompletableFuture.completedFuture((Object)null);

      for(CommandComponent<C> component : this.components()) {
         future = future.thenCompose((result) -> {
            if (result != null && result.failure().isPresent()) {
               return ArgumentParseResult.failureFuture((Throwable)result.failure().get());
            } else {
               commandInput.skipWhitespace(1);
               return commandInput.isEmpty() ? ArgumentParseResult.failureFuture(new AggregateParseException(commandContext, component)) : component.parser().parseFuture(commandContext, commandInput).thenApply((value) -> {
                  if (value.parsedValue().isPresent()) {
                     CloudKey key = CloudKey.of(component.name(), component.valueType());
                     aggregateParsingContext.store(key, value.parsedValue().get());
                  } else if (value.failure().isPresent()) {
                     return ArgumentParseResult.failure(new AggregateParseException(commandContext, "", component, (Throwable)value.failure().get()));
                  }

                  return value;
               });
            }
         });
      }

      return future.thenCompose((result) -> result != null && result.failure().isPresent() ? result.asFuture() : this.mapper().map(commandContext, aggregateParsingContext));
   }

   default @NonNull SuggestionProvider<C> suggestionProvider() {
      return new AggregateSuggestionProvider<C>(this);
   }

   default @NonNull ArgumentParser<C, O> parser() {
      return this;
   }

   @API(
      status = Status.STABLE
   )
   public static final class AggregateParseException extends ParserException {
      private AggregateParseException(final @NonNull CommandContext<?> context, final @NonNull String input, final @NonNull CommandComponent<?> component, final @NonNull Throwable cause) {
         super(cause, AggregateParser.class, context, StandardCaptionKeys.ARGUMENT_PARSE_FAILURE_AGGREGATE_COMPONENT_FAILURE, CaptionVariable.of("input", input), CaptionVariable.of("component", component.name()), CaptionVariable.of("failure", cause.getMessage()));
      }

      private AggregateParseException(final @NonNull CommandContext<?> context, final @NonNull CommandComponent<?> component) {
         super(AggregateParser.class, context, StandardCaptionKeys.ARGUMENT_PARSE_FAILURE_AGGREGATE_MISSING_INPUT, CaptionVariable.of("component", component.name()));
      }
   }
}
