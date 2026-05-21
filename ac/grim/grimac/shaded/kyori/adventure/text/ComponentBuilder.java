package ac.grim.grimac.shaded.kyori.adventure.text;

import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.Contract;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.kyori.adventure.builder.AbstractBuilder;
import ac.grim.grimac.shaded.kyori.adventure.key.Key;
import ac.grim.grimac.shaded.kyori.adventure.text.event.ClickEvent;
import ac.grim.grimac.shaded.kyori.adventure.text.event.HoverEventSource;
import ac.grim.grimac.shaded.kyori.adventure.text.format.MutableStyleSetter;
import ac.grim.grimac.shaded.kyori.adventure.text.format.Style;
import ac.grim.grimac.shaded.kyori.adventure.text.format.TextColor;
import ac.grim.grimac.shaded.kyori.adventure.text.format.TextDecoration;
import ac.grim.grimac.shaded.kyori.adventure.util.Buildable;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;

@ApiStatus.NonExtendable
public interface ComponentBuilder<C extends BuildableComponent<C, B>, B extends ComponentBuilder<C, B>> extends AbstractBuilder<C>, Buildable.Builder<C>, ComponentBuilderApplicable, ComponentLike, MutableStyleSetter<B> {
   @Contract("_ -> this")
   @NotNull B append(final @NotNull Component component);

   @Contract("_ -> this")
   default @NotNull B append(final @NotNull ComponentLike component) {
      return (B)this.append(component.asComponent());
   }

   @Contract("_ -> this")
   default @NotNull B append(final @NotNull ComponentBuilder<?, ?> builder) {
      return (B)this.append((Component)builder.build());
   }

   @Contract("_ -> this")
   @NotNull B append(final @NotNull Component... components);

   @Contract("_ -> this")
   @NotNull B append(final @NotNull ComponentLike... components);

   @Contract("_ -> this")
   @NotNull B append(final @NotNull Iterable<? extends ComponentLike> components);

   default @NotNull B appendNewline() {
      return (B)this.append((Component)Component.newline());
   }

   default @NotNull B appendSpace() {
      return (B)this.append((Component)Component.space());
   }

   @Contract("_ -> this")
   default @NotNull B apply(final @NotNull Consumer<? super ComponentBuilder<?, ?>> consumer) {
      consumer.accept(this);
      return (B)this;
   }

   @Contract("_ -> this")
   @NotNull B applyDeep(final @NotNull Consumer<? super ComponentBuilder<?, ?>> action);

   @Contract("_ -> this")
   @NotNull B mapChildren(final @NotNull Function<BuildableComponent<?, ?>, ? extends BuildableComponent<?, ?>> function);

   @Contract("_ -> this")
   @NotNull B mapChildrenDeep(final @NotNull Function<BuildableComponent<?, ?>, ? extends BuildableComponent<?, ?>> function);

   @NotNull List<Component> children();

   @Contract("_ -> this")
   @NotNull B style(final @NotNull Style style);

   @Contract("_ -> this")
   @NotNull B style(final @NotNull Consumer<Style.Builder> consumer);

   @Contract("_ -> this")
   @NotNull B font(final @Nullable Key font);

   @Contract("_ -> this")
   @NotNull B color(final @Nullable TextColor color);

   @Contract("_ -> this")
   @NotNull B colorIfAbsent(final @Nullable TextColor color);

   @Contract("_, _ -> this")
   default @NotNull B decorations(final @NotNull Set<TextDecoration> decorations, final boolean flag) {
      return (B)(MutableStyleSetter.super.decorations(decorations, flag));
   }

   @Contract("_ -> this")
   default @NotNull B decorate(final @NotNull TextDecoration decoration) {
      return (B)this.decoration(decoration, TextDecoration.State.TRUE);
   }

   @Contract("_ -> this")
   default @NotNull B decorate(final @NotNull TextDecoration... decorations) {
      return (B)(MutableStyleSetter.super.decorate(decorations));
   }

   @Contract("_, _ -> this")
   default @NotNull B decoration(final @NotNull TextDecoration decoration, final boolean flag) {
      return (B)this.decoration(decoration, TextDecoration.State.byBoolean(flag));
   }

   @Contract("_ -> this")
   default @NotNull B decorations(final @NotNull Map<TextDecoration, TextDecoration.State> decorations) {
      return (B)(MutableStyleSetter.super.decorations(decorations));
   }

   @Contract("_, _ -> this")
   @NotNull B decoration(final @NotNull TextDecoration decoration, final TextDecoration.@NotNull State state);

   @Contract("_, _ -> this")
   @NotNull B decorationIfAbsent(final @NotNull TextDecoration decoration, final TextDecoration.@NotNull State state);

   @Contract("_ -> this")
   @NotNull B clickEvent(final @Nullable ClickEvent event);

   @Contract("_ -> this")
   @NotNull B hoverEvent(final @Nullable HoverEventSource<?> source);

   @Contract("_ -> this")
   @NotNull B insertion(final @Nullable String insertion);

   @Contract("_ -> this")
   default @NotNull B mergeStyle(final @NotNull Component that) {
      return (B)this.mergeStyle(that, Style.Merge.all());
   }

   @Contract("_, _ -> this")
   default @NotNull B mergeStyle(final @NotNull Component that, final Style.@NotNull Merge... merges) {
      return (B)this.mergeStyle(that, Style.Merge.merges(merges));
   }

   @Contract("_, _ -> this")
   @NotNull B mergeStyle(final @NotNull Component that, final @NotNull Set<Style.Merge> merges);

   @NotNull B resetStyle();

   @NotNull C build();

   @Contract("_ -> this")
   default @NotNull B applicableApply(final @NotNull ComponentBuilderApplicable applicable) {
      applicable.componentBuilderApply(this);
      return (B)this;
   }

   default void componentBuilderApply(final @NotNull ComponentBuilder<?, ?> component) {
      component.append(this);
   }

   default @NotNull Component asComponent() {
      return this.build();
   }
}
