package ac.grim.grimac.shaded.kyori.adventure.pointer;

import ac.grim.grimac.shaded.jetbrains.annotations.Contract;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.jetbrains.annotations.UnknownNullability;
import java.util.Optional;
import java.util.function.Supplier;

public interface Pointered {
   default <T> @NotNull Optional<T> get(final @NotNull Pointer<T> pointer) {
      return this.pointers().<T>get(pointer);
   }

   @Contract("_, null -> _; _, !null -> !null")
   default <T> @Nullable T getOrDefault(final @NotNull Pointer<T> pointer, final @Nullable T defaultValue) {
      return (T)this.pointers().getOrDefault(pointer, defaultValue);
   }

   default <T> @UnknownNullability T getOrDefaultFrom(final @NotNull Pointer<T> pointer, final @NotNull Supplier<? extends T> defaultValue) {
      return (T)this.pointers().getOrDefaultFrom(pointer, defaultValue);
   }

   default @NotNull Pointers pointers() {
      return Pointers.empty();
   }
}
