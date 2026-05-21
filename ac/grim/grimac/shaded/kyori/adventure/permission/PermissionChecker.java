package ac.grim.grimac.shaded.kyori.adventure.permission;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.kyori.adventure.key.Key;
import ac.grim.grimac.shaded.kyori.adventure.pointer.Pointer;
import ac.grim.grimac.shaded.kyori.adventure.util.TriState;
import java.util.Objects;
import java.util.function.Predicate;

public interface PermissionChecker extends Predicate<String> {
   Pointer<PermissionChecker> POINTER = Pointer.<PermissionChecker>pointer(PermissionChecker.class, Key.key("adventure", "permission"));

   static @NotNull PermissionChecker always(final @NotNull TriState state) {
      Objects.requireNonNull(state);
      if (state == TriState.TRUE) {
         return PermissionCheckers.TRUE;
      } else {
         return state == TriState.FALSE ? PermissionCheckers.FALSE : PermissionCheckers.NOT_SET;
      }
   }

   @NotNull TriState value(final @NotNull String permission);

   default boolean test(final @NotNull String permission) {
      return this.value(permission) == TriState.TRUE;
   }
}
