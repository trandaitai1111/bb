package ac.grim.grimac.shaded.kyori.adventure.text;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.kyori.adventure.key.Key;
import ac.grim.grimac.shaded.kyori.adventure.text.event.ClickEvent;
import ac.grim.grimac.shaded.kyori.adventure.text.event.HoverEventSource;
import ac.grim.grimac.shaded.kyori.adventure.text.format.Style;
import ac.grim.grimac.shaded.kyori.adventure.text.format.TextColor;
import ac.grim.grimac.shaded.kyori.adventure.text.format.TextDecoration;
import ac.grim.grimac.shaded.kyori.adventure.util.ARGBLike;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.ListIterator;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;

abstract class AbstractComponentBuilder<C extends BuildableComponent<C, B>, B extends ComponentBuilder<C, B>> implements ComponentBuilder<C, B> {
   protected List<Component> children = Collections.emptyList();
   private @Nullable Style style;
   private Style.@Nullable Builder styleBuilder;

   protected AbstractComponentBuilder() {
   }

   protected AbstractComponentBuilder(final @NotNull C component) {
      List<Component> children = component.children();
      if (!children.isEmpty()) {
         this.children = new ArrayList(children);
      }

      if (component.hasStyling()) {
         this.style = component.style();
      }

   }

   public @NotNull B append(final @NotNull Component component) {
      if (component == Component.empty()) {
         return (B)this;
      } else {
         this.prepareChildren();
         this.children.add((Component)Objects.requireNonNull(component, "component"));
         return (B)this;
      }
   }

   public @NotNull B append(final @NotNull Component... components) {
      return (B)this.append(components);
   }

   public @NotNull B append(final @NotNull ComponentLike... components) {
      Objects.requireNonNull(components, "components");
      boolean prepared = false;
      int i = 0;

      for(int length = components.length; i < length; ++i) {
         Component component = ((ComponentLike)Objects.requireNonNull(components[i], "components[?]")).asComponent();
         if (component != Component.empty()) {
            if (!prepared) {
               this.prepareChildren();
               prepared = true;
            }

            this.children.add((Component)Objects.requireNonNull(component, "components[?]"));
         }
      }

      return (B)this;
   }

   public @NotNull B append(final @NotNull Iterable<? extends ComponentLike> components) {
      Objects.requireNonNull(components, "components");
      boolean prepared = false;

      for(ComponentLike like : components) {
         Component component = ((ComponentLike)Objects.requireNonNull(like, "components[?]")).asComponent();
         if (component != Component.empty()) {
            if (!prepared) {
               this.prepareChildren();
               prepared = true;
            }

            this.children.add((Component)Objects.requireNonNull(component, "components[?]"));
         }
      }

      return (B)this;
   }

   private void prepareChildren() {
      if (this.children == Collections.emptyList()) {
         this.children = new ArrayList();
      }

   }

   public @NotNull B applyDeep(final @NotNull Consumer<? super ComponentBuilder<?, ?>> consumer) {
      this.apply(consumer);
      if (this.children == Collections.emptyList()) {
         return (B)this;
      } else {
         ListIterator<Component> it = this.children.listIterator();

         while(it.hasNext()) {
            Component child = (Component)it.next();
            if (child instanceof BuildableComponent) {
               ComponentBuilder<?, ?> childBuilder = ((BuildableComponent)child).toBuilder();
               childBuilder.applyDeep(consumer);
               it.set(childBuilder.build());
            }
         }

         return (B)this;
      }
   }

   public @NotNull B mapChildren(final @NotNull Function<BuildableComponent<?, ?>, ? extends BuildableComponent<?, ?>> function) {
      if (this.children == Collections.emptyList()) {
         return (B)this;
      } else {
         ListIterator<Component> it = this.children.listIterator();

         while(it.hasNext()) {
            Component child = (Component)it.next();
            if (child instanceof BuildableComponent) {
               BuildableComponent<?, ?> mappedChild = (BuildableComponent)Objects.requireNonNull((BuildableComponent)function.apply((BuildableComponent)child), "mappedChild");
               if (child != mappedChild) {
                  it.set(mappedChild);
               }
            }
         }

         return (B)this;
      }
   }

   public @NotNull B mapChildrenDeep(final @NotNull Function<BuildableComponent<?, ?>, ? extends BuildableComponent<?, ?>> function) {
      if (this.children == Collections.emptyList()) {
         return (B)this;
      } else {
         ListIterator<Component> it = this.children.listIterator();

         while(it.hasNext()) {
            Component child = (Component)it.next();
            if (child instanceof BuildableComponent) {
               BuildableComponent<?, ?> mappedChild = (BuildableComponent)Objects.requireNonNull((BuildableComponent)function.apply((BuildableComponent)child), "mappedChild");
               if (mappedChild.children().isEmpty()) {
                  if (child != mappedChild) {
                     it.set(mappedChild);
                  }
               } else {
                  ComponentBuilder<?, ?> builder = mappedChild.toBuilder();
                  builder.mapChildrenDeep(function);
                  it.set(builder.build());
               }
            }
         }

         return (B)this;
      }
   }

   public @NotNull List<Component> children() {
      return Collections.unmodifiableList(this.children);
   }

   public @NotNull B style(final @NotNull Style style) {
      this.style = style;
      this.styleBuilder = null;
      return (B)this;
   }

   public @NotNull B style(final @NotNull Consumer<Style.Builder> consumer) {
      consumer.accept(this.styleBuilder());
      return (B)this;
   }

   public @NotNull B font(final @Nullable Key font) {
      this.styleBuilder().font(font);
      return (B)this;
   }

   public @NotNull B color(final @Nullable TextColor color) {
      this.styleBuilder().color(color);
      return (B)this;
   }

   public @NotNull B colorIfAbsent(final @Nullable TextColor color) {
      this.styleBuilder().colorIfAbsent(color);
      return (B)this;
   }

   public @NotNull B shadowColor(final @Nullable ARGBLike argb) {
      this.styleBuilder().shadowColor(argb);
      return (B)this;
   }

   public @NotNull B shadowColorIfAbsent(final @Nullable ARGBLike argb) {
      this.styleBuilder().shadowColorIfAbsent(argb);
      return (B)this;
   }

   public @NotNull B decoration(final @NotNull TextDecoration decoration, final TextDecoration.@NotNull State state) {
      this.styleBuilder().decoration(decoration, state);
      return (B)this;
   }

   public @NotNull B decorationIfAbsent(final @NotNull TextDecoration decoration, final TextDecoration.@NotNull State state) {
      this.styleBuilder().decorationIfAbsent(decoration, state);
      return (B)this;
   }

   public @NotNull B clickEvent(final @Nullable ClickEvent event) {
      this.styleBuilder().clickEvent(event);
      return (B)this;
   }

   public @NotNull B hoverEvent(final @Nullable HoverEventSource<?> source) {
      this.styleBuilder().hoverEvent(source);
      return (B)this;
   }

   public @NotNull B insertion(final @Nullable String insertion) {
      this.styleBuilder().insertion(insertion);
      return (B)this;
   }

   public @NotNull B mergeStyle(final @NotNull Component that, final @NotNull Set<Style.Merge> merges) {
      Style thatStyle = ((Component)Objects.requireNonNull(that, "that")).style();
      if (thatStyle.isEmpty() && merges.isEmpty()) {
         return (B)this;
      } else {
         this.styleBuilder().merge(thatStyle, merges);
         return (B)this;
      }
   }

   public @NotNull B resetStyle() {
      this.style = null;
      this.styleBuilder = null;
      return (B)this;
   }

   private Style.@NotNull Builder styleBuilder() {
      if (this.styleBuilder == null) {
         if (this.style != null) {
            this.styleBuilder = this.style.toBuilder();
            this.style = null;
         } else {
            this.styleBuilder = Style.style();
         }
      }

      return this.styleBuilder;
   }

   protected final boolean hasStyle() {
      return this.styleBuilder != null || this.style != null;
   }

   protected @NotNull Style buildStyle() {
      if (this.styleBuilder != null) {
         return this.styleBuilder.build();
      } else {
         return this.style != null ? this.style : Style.empty();
      }
   }
}
