package ac.grim.grimac.shaded.kyori.adventure.pointer;

import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.Contract;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.jetbrains.annotations.UnknownNullability;
import ac.grim.grimac.shaded.kyori.adventure.builder.AbstractBuilder;
import ac.grim.grimac.shaded.kyori.adventure.util.Buildable;
import java.util.Optional;
import java.util.function.Supplier;

@ApiStatus.NonExtendable
public interface Pointers extends Buildable<Pointers, Builder> {
   @Contract(
      pure = true
   )
   static @NotNull Pointers empty() {
      return PointersImpl.EMPTY;
   }

   @Contract(
      pure = true
   )
   static @NotNull Builder builder() {
      return new PointersImpl.BuilderImpl();
   }

   <T> @NotNull Optional<T> get(final @NotNull Pointer<T> pointer);

   @Contract("_, null -> _; _, !null -> !null")
   default <T> @Nullable T getOrDefault(final @NotNull Pointer<T> pointer, final @Nullable T defaultValue) {
      return (T)this.get(pointer).orElse(defaultValue);
   }

   default <T> @UnknownNullability T getOrDefaultFrom(final @NotNull Pointer<T> pointer, final @NotNull Supplier<? extends T> defaultValue) {
      return (T)this.get(pointer).orElseGet(defaultValue);
   }

   <T> boolean supports(final @NotNull Pointer<T> pointer);

   @ApiStatus.NonExtendable
   public interface Builder extends AbstractBuilder<Pointers>, Buildable.Builder<Pointers> {
      @Contract("_, _ -> this")
      default <T> @NotNull Builder withStatic(final @NotNull Pointer<T> pointer, final @Nullable T value) {
         return this.withDynamic(pointer, () -> value);
      }

      @Contract("_, _ -> this")
      <T> @NotNull Builder withDynamic(final @NotNull Pointer<T> pointer, @NotNull Supplier<@Nullable T> value);
   }
}
