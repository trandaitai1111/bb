package ac.grim.grimac.shaded.incendo.cloud.util.annotation;

import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedElement;
import java.util.Collection;
import java.util.Collections;
import org.apiguardian.api.API;
import org.apiguardian.api.API.Status;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

@API(
   status = Status.STABLE
)
public interface AnnotationAccessor {
   @API(
      status = Status.STABLE
   )
   static @NonNull AnnotationAccessor empty() {
      return new NullAnnotationAccessor();
   }

   static @NonNull AnnotationAccessor of(final @NonNull AnnotatedElement element) {
      return new AnnotatedElementAccessor(element);
   }

   @API(
      status = Status.STABLE
   )
   static @NonNull AnnotationAccessor of(final @NonNull AnnotationAccessor... accessors) {
      return new MultiDelegateAnnotationAccessor(accessors);
   }

   <A extends Annotation> @Nullable A annotation(@NonNull Class<A> clazz);

   @NonNull Collection<@NonNull Annotation> annotations();

   @API(
      status = Status.INTERNAL,
      consumers = {"ac.grim.grimac.shaded.incendo.cloud.*"}
   )
   public static final class NullAnnotationAccessor implements AnnotationAccessor {
      public <A extends Annotation> @Nullable A annotation(final @NonNull Class<A> clazz) {
         return null;
      }

      public @NonNull Collection<@NonNull Annotation> annotations() {
         return Collections.emptyList();
      }
   }
}
