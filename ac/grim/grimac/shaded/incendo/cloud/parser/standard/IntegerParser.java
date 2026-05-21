package ac.grim.grimac.shaded.incendo.cloud.parser.standard;

import ac.grim.grimac.shaded.incendo.cloud.component.CommandComponent;
import ac.grim.grimac.shaded.incendo.cloud.context.CommandContext;
import ac.grim.grimac.shaded.incendo.cloud.context.CommandInput;
import ac.grim.grimac.shaded.incendo.cloud.exception.parsing.NumberParseException;
import ac.grim.grimac.shaded.incendo.cloud.parser.ArgumentParseResult;
import ac.grim.grimac.shaded.incendo.cloud.parser.ParserDescriptor;
import ac.grim.grimac.shaded.incendo.cloud.suggestion.BlockingSuggestionProvider;
import ac.grim.grimac.shaded.incendo.cloud.type.range.IntRange;
import ac.grim.grimac.shaded.incendo.cloud.type.range.Range;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import org.apiguardian.api.API;
import org.apiguardian.api.API.Status;
import org.checkerframework.checker.nullness.qual.NonNull;

@API(
   status = Status.STABLE
)
public final class IntegerParser<C> extends NumberParser<C, Integer, IntRange> implements BlockingSuggestionProvider.Strings<C> {
   @API(
      status = Status.STABLE
   )
   public static final int DEFAULT_MINIMUM = Integer.MIN_VALUE;
   @API(
      status = Status.STABLE
   )
   public static final int DEFAULT_MAXIMUM = Integer.MAX_VALUE;
   private static final int MAX_SUGGESTIONS_INCREMENT = 10;
   private static final int NUMBER_SHIFT_MULTIPLIER = 10;

   @API(
      status = Status.STABLE
   )
   public static <C> @NonNull ParserDescriptor<C, Integer> integerParser() {
      return integerParser(Integer.MIN_VALUE, Integer.MAX_VALUE);
   }

   @API(
      status = Status.STABLE
   )
   public static <C> @NonNull ParserDescriptor<C, Integer> integerParser(final int minValue) {
      return ParserDescriptor.of(new IntegerParser(minValue, Integer.MAX_VALUE), Integer.class);
   }

   @API(
      status = Status.STABLE
   )
   public static <C> @NonNull ParserDescriptor<C, Integer> integerParser(final int minValue, final int maxValue) {
      return ParserDescriptor.of(new IntegerParser(minValue, maxValue), Integer.class);
   }

   @API(
      status = Status.STABLE
   )
   public static <C> CommandComponent.@NonNull Builder<C, Integer> integerComponent() {
      return CommandComponent.builder().parser(integerParser());
   }

   public IntegerParser(final int min, final int max) {
      super(Range.intRange(min, max));
   }

   public static @NonNull List<@NonNull String> getSuggestions(final @NonNull Range<? extends Number> range, final @NonNull CommandInput input) {
      Set<Long> numbers = new TreeSet();
      String token = input.peekString();

      try {
         long inputNum = Long.parseLong(token.equals("-") ? "-0" : (token.isEmpty() ? "0" : token));
         long inputNumAbsolute = Math.abs(inputNum);
         long min = range.min().longValue();
         long max = range.max().longValue();
         numbers.add(inputNumAbsolute);

         for(int i = 0; i < 10 && inputNum * 10L + (long)i <= max; ++i) {
            numbers.add(inputNumAbsolute * 10L + (long)i);
         }

         List<String> suggestions = new LinkedList();

         for(long number : numbers) {
            if (token.startsWith("-")) {
               number = -number;
            }

            if (number >= min && number <= max) {
               suggestions.add(String.valueOf(number));
            }
         }

         return suggestions;
      } catch (Exception var16) {
         return Collections.emptyList();
      }
   }

   public @NonNull ArgumentParseResult<Integer> parse(final @NonNull CommandContext<C> commandContext, final @NonNull CommandInput commandInput) {
      return !commandInput.isValidInteger((IntRange)this.range()) ? ArgumentParseResult.failure(new IntegerParseException(commandInput.peekString(), this, commandContext)) : ArgumentParseResult.success(commandInput.readInteger());
   }

   public boolean hasMax() {
      return ((IntRange)this.range()).maxInt() != Integer.MAX_VALUE;
   }

   public boolean hasMin() {
      return ((IntRange)this.range()).minInt() != Integer.MIN_VALUE;
   }

   public @NonNull Iterable<@NonNull String> stringSuggestions(final @NonNull CommandContext<C> commandContext, final @NonNull CommandInput input) {
      return getSuggestions(this.range(), input);
   }

   @API(
      status = Status.STABLE
   )
   public static final class IntegerParseException extends NumberParseException {
      @API(
         status = Status.STABLE
      )
      public IntegerParseException(final @NonNull String input, final @NonNull IntegerParser<?> parser, final @NonNull CommandContext<?> commandContext) {
         super(input, parser, commandContext);
      }

      public @NonNull String numberType() {
         return "integer";
      }
   }
}
