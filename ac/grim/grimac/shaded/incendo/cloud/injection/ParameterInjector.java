package ac.grim.grimac.shaded.incendo.cloud.injection;

import ac.grim.grimac.shaded.incendo.cloud.context.CommandContext;
import ac.grim.grimac.shaded.incendo.cloud.util.annotation.AnnotationAccessor;
import java.util.Objects;
import org.apiguardian.api.API;
import org.apiguardian.api.API.Status;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

@FunctionalInterface
@API(
   status = Status.STABLE
)
public interface ParameterInjector<C, T> {
   @API(
      status = Status.STABLE
   )
   static <C, T> @NonNull ParameterInjector<C, T> constantInjector(final @NonNull T value) {
      return new ConstantInjector<C, T>(value);
   }

   @Nullable T create(@NonNull CommandContext<C> context, @NonNull AnnotationAccessor annotationAccessor);

   public static final class ConstantInjector<C, T> implements ParameterInjector<C, T> {
      private final T value;

      private ConstantInjector(final @NonNull T value) {
         this.value = value;
      }

      public @NonNull T create(final @NonNull CommandContext<C> context, final @NonNull AnnotationAccessor annotationAccessor) {
         return this.value;
      }

      public boolean equals(final Object o) {
         if (this == o) {
            return true;
         } else if (o != null && this.getClass() == o.getClass()) {
            ConstantInjector<?, ?> that = (ConstantInjector)o;
            return Objects.equals(this.value, that.value);
         } else {
            return false;
         }
      }

      public int hashCode() {
         return Objects.hash(new Object[]{this.value});
      }

      public String toString() {
         return "ConstantInjector{value=" + this.value + '}';
      }
   }
}
