package ac.grim.grimac.shaded.incendo.cloud.parser.standard;

import ac.grim.grimac.shaded.incendo.cloud.component.CommandComponent;
import ac.grim.grimac.shaded.incendo.cloud.context.CommandContext;
import ac.grim.grimac.shaded.incendo.cloud.context.CommandInput;
import ac.grim.grimac.shaded.incendo.cloud.exception.parsing.NumberParseException;
import ac.grim.grimac.shaded.incendo.cloud.parser.ArgumentParseResult;
import ac.grim.grimac.shaded.incendo.cloud.parser.ParserDescriptor;
import ac.grim.grimac.shaded.incendo.cloud.suggestion.BlockingSuggestionProvider;
import ac.grim.grimac.shaded.incendo.cloud.type.range.Range;
import ac.grim.grimac.shaded.incendo.cloud.type.range.ShortRange;
import org.apiguardian.api.API;
import org.apiguardian.api.API.Status;
import org.checkerframework.checker.nullness.qual.NonNull;

@API(
   status = Status.STABLE
)
public final class ShortParser<C> extends NumberParser<C, Short, ShortRange> implements BlockingSuggestionProvider.Strings<C> {
   @API(
      status = Status.STABLE
   )
   public static final short DEFAULT_MINIMUM = Short.MIN_VALUE;
   @API(
      status = Status.STABLE
   )
   public static final short DEFAULT_MAXIMUM = Short.MAX_VALUE;

   @API(
      status = Status.STABLE
   )
   public static <C> @NonNull ParserDescriptor<C, Short> shortParser() {
      return shortParser((short)Short.MIN_VALUE, (short)32767);
   }

   @API(
      status = Status.STABLE
   )
   public static <C> @NonNull ParserDescriptor<C, Short> shortParser(final short minValue) {
      return ParserDescriptor.of(new ShortParser(minValue, (short)32767), Short.class);
   }

   @API(
      status = Status.STABLE
   )
   public static <C> @NonNull ParserDescriptor<C, Short> shortParser(final short minValue, final short maxValue) {
      return ParserDescriptor.of(new ShortParser(minValue, maxValue), Short.class);
   }

   @API(
      status = Status.STABLE
   )
   public static <C> CommandComponent.@NonNull Builder<C, Short> shortComponent() {
      return CommandComponent.builder().parser(shortParser());
   }

   public ShortParser(final short min, final short max) {
      super(Range.shortRange(min, max));
   }

   public @NonNull ArgumentParseResult<Short> parse(final @NonNull CommandContext<C> commandContext, final @NonNull CommandInput commandInput) {
      return !commandInput.isValidShort((ShortRange)this.range()) ? ArgumentParseResult.failure(new ShortParseException(commandInput.peekString(), this, commandContext)) : ArgumentParseResult.success(commandInput.readShort());
   }

   public boolean hasMax() {
      return ((ShortRange)this.range()).maxShort() != 32767;
   }

   public boolean hasMin() {
      return ((ShortRange)this.range()).minShort() != Short.MIN_VALUE;
   }

   public @NonNull Iterable<@NonNull String> stringSuggestions(final @NonNull CommandContext<C> commandContext, final @NonNull CommandInput input) {
      return IntegerParser.getSuggestions(this.range(), input);
   }

   @API(
      status = Status.STABLE
   )
   public static final class ShortParseException extends NumberParseException {
      @API(
         status = Status.STABLE
      )
      public ShortParseException(final @NonNull String input, final @NonNull ShortParser<?> parser, final @NonNull CommandContext<?> commandContext) {
         super(input, parser, commandContext);
      }

      public @NonNull String numberType() {
         return "short";
      }
   }
}
