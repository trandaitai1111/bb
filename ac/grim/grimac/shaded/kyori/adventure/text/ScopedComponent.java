package ac.grim.grimac.shaded.kyori.adventure.text;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.kyori.adventure.key.Key;
import ac.grim.grimac.shaded.kyori.adventure.text.event.ClickEvent;
import ac.grim.grimac.shaded.kyori.adventure.text.event.HoverEventSource;
import ac.grim.grimac.shaded.kyori.adventure.text.format.Style;
import ac.grim.grimac.shaded.kyori.adventure.text.format.StyleBuilderApplicable;
import ac.grim.grimac.shaded.kyori.adventure.text.format.TextColor;
import ac.grim.grimac.shaded.kyori.adventure.text.format.TextDecoration;
import ac.grim.grimac.shaded.kyori.adventure.util.ARGBLike;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

public interface ScopedComponent<C extends Component> extends Component {
   default @NotNull C asComponent() {
      return (C)Component.super.asComponent();
   }

   @NotNull C children(final @NotNull List<? extends ComponentLike> children);

   @NotNull C style(final @NotNull Style style);

   default @NotNull C style(final @NotNull Consumer<Style.Builder> style) {
      return (C)Component.super.style(style);
   }

   default @NotNull C style(final Style.@NotNull Builder style) {
      return (C)Component.super.style(style);
   }

   default @NotNull C style(final @NotNull Consumer<Style.Builder> consumer, final Style.Merge.@NotNull Strategy strategy) {
      return (C)Component.super.style(consumer, strategy);
   }

   default @NotNull C mergeStyle(final @NotNull Component that) {
      return (C)Component.super.mergeStyle(that);
   }

   default @NotNull C mergeStyle(final @NotNull Component that, final Style.@NotNull Merge... merges) {
      return (C)Component.super.mergeStyle(that, merges);
   }

   default @NotNull C append(final @NotNull Component component) {
      return (C)Component.super.append(component);
   }

   default @NotNull C append(final @NotNull ComponentLike like) {
      return (C)Component.super.append(like);
   }

   default @NotNull C append(final @NotNull ComponentBuilder<?, ?> builder) {
      return (C)Component.super.append(builder);
   }

   default @NotNull C append(final @NotNull List<? extends ComponentLike> components) {
      return (C)Component.super.append(components);
   }

   default @NotNull C append(final @NotNull ComponentLike... components) {
      return (C)Component.super.append(components);
   }

   default @NotNull C appendNewline() {
      return (C)Component.super.appendNewline();
   }

   default @NotNull C appendSpace() {
      return (C)Component.super.appendSpace();
   }

   default @NotNull C applyFallbackStyle(final @NotNull StyleBuilderApplicable... style) {
      return (C)Component.super.applyFallbackStyle(style);
   }

   default @NotNull C applyFallbackStyle(final @NotNull Style style) {
      return (C)Component.super.applyFallbackStyle(style);
   }

   default @NotNull C mergeStyle(final @NotNull Component that, final @NotNull Set<Style.Merge> merges) {
      return (C)Component.super.mergeStyle(that, merges);
   }

   default @NotNull C color(final @Nullable TextColor color) {
      return (C)Component.super.color(color);
   }

   default @NotNull C colorIfAbsent(final @Nullable TextColor color) {
      return (C)Component.super.colorIfAbsent(color);
   }

   default @NotNull C shadowColor(final @Nullable ARGBLike argb) {
      return (C)Component.super.shadowColor(argb);
   }

   default @NotNull C shadowColorIfAbsent(final @Nullable ARGBLike argb) {
      return (C)Component.super.shadowColorIfAbsent(argb);
   }

   default @NotNull C decorate(final @NotNull TextDecoration decoration) {
      return (C)Component.super.decorate(decoration);
   }

   default @NotNull C decoration(final @NotNull TextDecoration decoration, final boolean flag) {
      return (C)Component.super.decoration(decoration, flag);
   }

   default @NotNull C decoration(final @NotNull TextDecoration decoration, final TextDecoration.@NotNull State state) {
      return (C)Component.super.decoration(decoration, state);
   }

   default @NotNull C decorationIfAbsent(final @NotNull TextDecoration decoration, final TextDecoration.@NotNull State state) {
      return (C)Component.super.decorationIfAbsent(decoration, state);
   }

   default @NotNull C decorations(final @NotNull Map<TextDecoration, TextDecoration.State> decorations) {
      return (C)Component.super.decorations(decorations);
   }

   default @NotNull C clickEvent(final @Nullable ClickEvent event) {
      return (C)Component.super.clickEvent(event);
   }

   default @NotNull C hoverEvent(final @Nullable HoverEventSource<?> event) {
      return (C)Component.super.hoverEvent(event);
   }

   default @NotNull C insertion(final @Nullable String insertion) {
      return (C)Component.super.insertion(insertion);
   }

   default @NotNull C font(final @Nullable Key key) {
      return (C)Component.super.font(key);
   }
}
