package ac.grim.grimac.shaded.kyori.adventure.util;

import ac.grim.grimac.shaded.jetbrains.annotations.CheckReturnValue;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.kyori.adventure.builder.AbstractBuilder;

public interface InheritanceAwareMap<C, V> {
   static <K, E> @NotNull InheritanceAwareMap<K, E> empty() {
      return InheritanceAwareMapImpl.EMPTY;
   }

   static <K, E> @NotNull Builder<K, E> builder() {
      return new InheritanceAwareMapImpl.BuilderImpl<K, E>();
   }

   static <K, E> @NotNull Builder<K, E> builder(final InheritanceAwareMap<? extends K, ? extends E> existing) {
      return (new InheritanceAwareMapImpl.BuilderImpl<K, E>()).putAll(existing);
   }

   boolean containsKey(final @NotNull Class<? extends C> clazz);

   @Nullable V get(final @NotNull Class<? extends C> clazz);

   @CheckReturnValue
   @NotNull InheritanceAwareMap<C, V> with(final @NotNull Class<? extends C> clazz, final @NotNull V value);

   @CheckReturnValue
   @NotNull InheritanceAwareMap<C, V> without(final @NotNull Class<? extends C> clazz);

   public interface Builder<C, V> extends AbstractBuilder<InheritanceAwareMap<C, V>> {
      @NotNull Builder<C, V> strict(final boolean strict);

      @NotNull Builder<C, V> put(final @NotNull Class<? extends C> clazz, final @NotNull V value);

      @NotNull Builder<C, V> remove(final @NotNull Class<? extends C> clazz);

      @NotNull Builder<C, V> putAll(final @NotNull InheritanceAwareMap<? extends C, ? extends V> map);
   }
}
