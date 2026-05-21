package ac.grim.grimac.shaded.incendo.cloud.permission;

import ac.grim.grimac.shaded.incendo.cloud.key.CloudKey;
import ac.grim.grimac.shaded.incendo.cloud.key.CloudKeyHolder;
import java.util.function.Predicate;
import org.apiguardian.api.API;
import org.apiguardian.api.API.Status;
import org.checkerframework.checker.nullness.qual.NonNull;

@FunctionalInterface
@API(
   status = Status.STABLE
)
public interface PredicatePermission<C> extends Permission, CloudKeyHolder<Void> {
   static <C> PredicatePermission<C> of(final @NonNull CloudKey<Void> key, final @NonNull Predicate<C> predicate) {
      return new WrappingPredicatePermission<C>(key, predicate);
   }

   static <C> PredicatePermission<C> of(final @NonNull Predicate<C> predicate) {
      return new PredicatePermission<C>() {
         public @NonNull PermissionResult testPermission(final @NonNull C sender) {
            return PermissionResult.of(predicate.test(sender), this);
         }
      };
   }

   default @NonNull CloudKey<Void> key() {
      return CloudKey.of(this.getClass().getSimpleName());
   }

   default @NonNull String permissionString() {
      return this.key().name();
   }

   @API(
      status = Status.STABLE
   )
   @NonNull PermissionResult testPermission(@NonNull C sender);

   default boolean isEmpty() {
      return false;
   }
}
