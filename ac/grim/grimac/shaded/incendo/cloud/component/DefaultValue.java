package ac.grim.grimac.shaded.incendo.cloud.component;

import ac.grim.grimac.shaded.incendo.cloud.context.CommandContext;
import ac.grim.grimac.shaded.incendo.cloud.parser.ArgumentParseResult;
import java.util.Objects;
import org.apiguardian.api.API;
import org.apiguardian.api.API.Status;
import org.checkerframework.checker.nullness.qual.NonNull;

@API(
   status = Status.STABLE
)
@FunctionalInterface
public interface DefaultValue<C, T> {
   static <C, T> @NonNull DefaultValue<C, T> constant(final @NonNull T value) {
      return new ConstantDefaultValue<C, T>(Objects.requireNonNull(value, "value"));
   }

   static <C, T> @NonNull DefaultValue<C, T> dynamic(final @NonNull DefaultValueProvider<C, T> expression) {
      Objects.requireNonNull(expression, "expression");
      return failableDynamic((ctx) -> ArgumentParseResult.success(expression.evaluateDefault(ctx)));
   }

   static <C, T> @NonNull DefaultValue<C, T> failableDynamic(final @NonNull DefaultValue<C, T> expression) {
      return new DynamicDefaultValue<C, T>((DefaultValue)Objects.requireNonNull(expression, "expression"));
   }

   static <C, T> @NonNull DefaultValue<C, T> parsed(final @NonNull String value) {
      return new ParsedDefaultValue<C, T>(value);
   }

   @NonNull ArgumentParseResult<T> evaluateDefault(@NonNull CommandContext<C> context);

   public static final class ConstantDefaultValue<C, T> implements DefaultValue<C, T> {
      private final ArgumentParseResult<T> value;

      private ConstantDefaultValue(final @NonNull T value) {
         this.value = ArgumentParseResult.<T>success(value);
      }

      public @NonNull ArgumentParseResult<T> evaluateDefault(final @NonNull CommandContext<C> context) {
         return this.value;
      }

      public boolean equals(final Object object) {
         if (this == object) {
            return true;
         } else if (object != null && this.getClass() == object.getClass()) {
            ConstantDefaultValue<?, ?> that = (ConstantDefaultValue)object;
            return Objects.equals(this.value.parsedValue().get(), that.value.parsedValue().get());
         } else {
            return false;
         }
      }

      public int hashCode() {
         return Objects.hash(new Object[]{this.value});
      }
   }

   public static final class DynamicDefaultValue<C, T> implements DefaultValue<C, T> {
      private final DefaultValue<C, T> defaultValue;

      private DynamicDefaultValue(final @NonNull DefaultValue<C, T> defaultValue) {
         this.defaultValue = defaultValue;
      }

      public @NonNull ArgumentParseResult<T> evaluateDefault(final @NonNull CommandContext<C> context) {
         return this.defaultValue.evaluateDefault(context);
      }

      public boolean equals(final Object object) {
         if (this == object) {
            return true;
         } else if (object != null && this.getClass() == object.getClass()) {
            DynamicDefaultValue<?, ?> that = (DynamicDefaultValue)object;
            return Objects.equals(this.defaultValue, that.defaultValue);
         } else {
            return false;
         }
      }

      public int hashCode() {
         return Objects.hash(new Object[]{this.defaultValue});
      }
   }

   public static final class ParsedDefaultValue<C, T> implements DefaultValue<C, T> {
      private final String value;

      private ParsedDefaultValue(final @NonNull String string) {
         this.value = string;
      }

      public @NonNull ArgumentParseResult<T> evaluateDefault(final @NonNull CommandContext<C> context) {
         throw new UnsupportedOperationException();
      }

      public @NonNull String value() {
         return this.value;
      }

      public boolean equals(final Object object) {
         if (this == object) {
            return true;
         } else if (object != null && this.getClass() == object.getClass()) {
            ParsedDefaultValue<?, ?> that = (ParsedDefaultValue)object;
            return Objects.equals(this.value, that.value);
         } else {
            return false;
         }
      }

      public int hashCode() {
         return Objects.hash(new Object[]{this.value});
      }
   }

   @API(
      status = Status.STABLE
   )
   @FunctionalInterface
   public interface DefaultValueProvider<C, T> {
      @NonNull T evaluateDefault(@NonNull CommandContext<C> context);
   }
}
