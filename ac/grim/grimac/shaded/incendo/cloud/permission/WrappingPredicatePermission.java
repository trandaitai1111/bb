package ac.grim.grimac.shaded.incendo.cloud.permission;

import ac.grim.grimac.shaded.incendo.cloud.key.CloudKey;
import java.util.function.Predicate;
import org.apiguardian.api.API;
import org.apiguardian.api.API.Status;
import org.checkerframework.checker.nullness.qual.NonNull;

@API(
   status = Status.INTERNAL,
   consumers = {"ac.grim.grimac.shaded.incendo.cloud.*"}
)
final class WrappingPredicatePermission<C> implements PredicatePermission<C> {
   private final CloudKey<Void> key;
   private final Predicate<C> predicate;

   WrappingPredicatePermission(final @NonNull CloudKey<Void> key, final @NonNull Predicate<C> predicate) {
      this.key = key;
      this.predicate = predicate;
   }

   public @NonNull PermissionResult testPermission(final @NonNull C sender) {
      return PermissionResult.of(this.predicate.test(sender), this);
   }

   public @NonNull CloudKey<Void> key() {
      return this.key;
   }

   public String toString() {
      return this.key.name();
   }
}
