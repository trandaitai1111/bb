package ac.grim.grimac.shaded.kyori.adventure.text.flattener;

import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.jetbrains.annotations.Range;
import ac.grim.grimac.shaded.kyori.adventure.builder.AbstractBuilder;
import ac.grim.grimac.shaded.kyori.adventure.text.Component;
import ac.grim.grimac.shaded.kyori.adventure.util.Buildable;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;

@ApiStatus.NonExtendable
public interface ComponentFlattener extends Buildable<ComponentFlattener, Builder> {
   int NO_NESTING_LIMIT = -1;

   static @NotNull Builder builder() {
      return new ComponentFlattenerImpl.BuilderImpl();
   }

   static @NotNull ComponentFlattener basic() {
      return ComponentFlattenerImpl.BASIC;
   }

   static @NotNull ComponentFlattener textOnly() {
      return ComponentFlattenerImpl.TEXT_ONLY;
   }

   void flatten(final @NotNull Component input, final @NotNull FlattenerListener listener);

   @ApiStatus.NonExtendable
   public interface Builder extends AbstractBuilder<ComponentFlattener>, Buildable.Builder<ComponentFlattener> {
      <T extends Component> @NotNull Builder mapper(final @NotNull Class<T> type, final @NotNull Function<T, String> converter);

      <T extends Component> @NotNull Builder complexMapper(final @NotNull Class<T> type, final @NotNull BiConsumer<T, Consumer<Component>> converter);

      @NotNull Builder unknownMapper(final @Nullable Function<Component, String> converter);

      @NotNull Builder nestingLimit(final @Range(
   from = 1L,
   to = 2147483647L
) int limit);
   }
}
