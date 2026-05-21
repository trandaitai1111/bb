package ac.grim.grimac.shaded.incendo.cloud.injection;

import ac.grim.grimac.shaded.geantyref.GenericTypeReflector;
import ac.grim.grimac.shaded.geantyref.TypeToken;
import ac.grim.grimac.shaded.incendo.cloud.context.CommandContext;
import ac.grim.grimac.shaded.incendo.cloud.util.annotation.AnnotationAccessor;
import org.apiguardian.api.API;
import org.apiguardian.api.API.Status;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.immutables.value.Value.Derived;
import org.immutables.value.Value.Immutable;

@API(
   status = Status.STABLE
)
@Immutable
public interface InjectionRequest<C> {
   static <C> @NonNull InjectionRequest<C> of(final @NonNull CommandContext<C> context, final @NonNull TypeToken<?> injectedType, final @NonNull AnnotationAccessor annotationAccessor) {
      return InjectionRequestImpl.<C>of(context, injectedType, annotationAccessor);
   }

   static <C> @NonNull InjectionRequest<C> of(final @NonNull CommandContext<C> context, final @NonNull TypeToken<?> injectedType) {
      return InjectionRequestImpl.<C>of(context, injectedType, AnnotationAccessor.empty());
   }

   @NonNull CommandContext<C> commandContext();

   @NonNull TypeToken<?> injectedType();

   @Derived
   default @NonNull Class<?> injectedClass() {
      return GenericTypeReflector.erase(this.injectedType().getType());
   }

   @NonNull AnnotationAccessor annotationAccessor();
}
