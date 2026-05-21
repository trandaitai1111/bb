package ac.grim.grimac.shaded.incendo.cloud.parser.standard;

import ac.grim.grimac.shaded.incendo.cloud.caption.CaptionVariable;
import ac.grim.grimac.shaded.incendo.cloud.caption.StandardCaptionKeys;
import ac.grim.grimac.shaded.incendo.cloud.component.CommandComponent;
import ac.grim.grimac.shaded.incendo.cloud.context.CommandContext;
import ac.grim.grimac.shaded.incendo.cloud.context.CommandInput;
import ac.grim.grimac.shaded.incendo.cloud.exception.parsing.ParserException;
import ac.grim.grimac.shaded.incendo.cloud.parser.ArgumentParseResult;
import ac.grim.grimac.shaded.incendo.cloud.parser.ArgumentParser;
import ac.grim.grimac.shaded.incendo.cloud.parser.ParserDescriptor;
import ac.grim.grimac.shaded.incendo.cloud.suggestion.BlockingSuggestionProvider;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;
import org.apiguardian.api.API;
import org.apiguardian.api.API.Status;
import org.checkerframework.checker.nullness.qual.NonNull;

@API(
   status = Status.STABLE
)
public final class EnumParser<C, E extends Enum<E>> implements ArgumentParser<C, E>, BlockingSuggestionProvider.Strings<C> {
   private final Class<E> enumClass;
   private final EnumSet<E> acceptedValues;

   @API(
      status = Status.STABLE
   )
   public static <C, E extends Enum<E>> @NonNull ParserDescriptor<C, E> enumParser(final @NonNull Class<E> enumClass) {
      return ParserDescriptor.of(new EnumParser(enumClass), enumClass);
   }

   @API(
      status = Status.STABLE
   )
   public static <C, E extends Enum<E>> CommandComponent.@NonNull Builder<C, E> enumComponent(final @NonNull Class<E> enumClass) {
      return CommandComponent.builder().parser(enumParser(enumClass));
   }

   public EnumParser(final @NonNull Class<E> enumClass) {
      this.enumClass = enumClass;
      this.acceptedValues = EnumSet.allOf(enumClass);
   }

   public @NonNull Class<E> enumClass() {
      return this.enumClass;
   }

   public @NonNull Collection<@NonNull E> acceptedValues() {
      return Collections.unmodifiableSet(this.acceptedValues);
   }

   public @NonNull ArgumentParseResult<E> parse(final @NonNull CommandContext<C> commandContext, final @NonNull CommandInput commandInput) {
      String input = commandInput.readString();

      for(E value : this.acceptedValues) {
         if (value.name().equalsIgnoreCase(input)) {
            return ArgumentParseResult.<E>success(value);
         }
      }

      return ArgumentParseResult.<E>failure(new EnumParseException(input, this.enumClass, commandContext));
   }

   public @NonNull Iterable<@NonNull String> stringSuggestions(final @NonNull CommandContext<C> commandContext, final @NonNull CommandInput input) {
      return (Iterable)EnumSet.allOf(this.enumClass).stream().map((e) -> e.name().toLowerCase(Locale.ROOT)).collect(Collectors.toList());
   }

   @API(
      status = Status.STABLE
   )
   public static final class EnumParseException extends ParserException {
      private final String input;
      private final Class<? extends Enum<?>> enumClass;

      public EnumParseException(final @NonNull String input, final @NonNull Class<? extends Enum<?>> enumClass, final @NonNull CommandContext<?> context) {
         super(EnumParser.class, context, StandardCaptionKeys.ARGUMENT_PARSE_FAILURE_ENUM, CaptionVariable.of("input", input), CaptionVariable.of("acceptableValues", join(enumClass)));
         this.input = input;
         this.enumClass = enumClass;
      }

      private static @NonNull String join(final @NonNull Class<? extends Enum> clazz) {
         EnumSet<?> enumSet = EnumSet.allOf(clazz);
         return (String)enumSet.stream().map((e) -> e.toString().toLowerCase(Locale.ROOT)).collect(Collectors.joining(", "));
      }

      public @NonNull String input() {
         return this.input;
      }

      public @NonNull Class<? extends Enum<?>> enumClass() {
         return this.enumClass;
      }

      public boolean equals(final Object o) {
         if (this == o) {
            return true;
         } else if (o != null && this.getClass() == o.getClass()) {
            EnumParseException that = (EnumParseException)o;
            return this.input.equals(that.input) && this.enumClass.equals(that.enumClass);
         } else {
            return false;
         }
      }

      public int hashCode() {
         return Objects.hash(new Object[]{this.input, this.enumClass});
      }
   }
}
