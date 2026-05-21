package ac.grim.grimac.shaded.kyori.adventure.text;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.kyori.adventure.text.format.Style;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

final class VirtualComponentImpl<C> extends TextComponentImpl implements VirtualComponent {
   private final Class<C> contextType;
   private final VirtualComponentRenderer<C> renderer;

   static <C> VirtualComponent createVirtual(final @NotNull Class<C> contextType, final @NotNull VirtualComponentRenderer<C> renderer) {
      return createVirtual(contextType, renderer, Collections.emptyList(), Style.empty());
   }

   static <C> VirtualComponent createVirtual(final @NotNull Class<C> contextType, final @NotNull VirtualComponentRenderer<C> renderer, final List<? extends ComponentLike> children, final Style style) {
      List<Component> filteredChildren = ComponentLike.asComponents(children, IS_NOT_EMPTY);
      return new VirtualComponentImpl(filteredChildren, style, "", contextType, renderer);
   }

   private VirtualComponentImpl(final @NotNull List<Component> children, final @NotNull Style style, final @NotNull String content, final @NotNull Class<C> contextType, final @NotNull VirtualComponentRenderer<C> renderer) {
      super(children, style, content);
      this.contextType = contextType;
      this.renderer = renderer;
   }

   VirtualComponent create0(final @NotNull List<? extends ComponentLike> children, final @NotNull Style style, final @NotNull String content) {
      return new VirtualComponentImpl(ComponentLike.asComponents(children, IS_NOT_EMPTY), style, content, this.contextType, this.renderer);
   }

   public @NotNull Class<C> contextType() {
      return this.contextType;
   }

   public @NotNull VirtualComponentRenderer<C> renderer() {
      return this.renderer;
   }

   public @NotNull String content() {
      return this.renderer.fallbackString();
   }

   public TextComponent.@NotNull Builder toBuilder() {
      return new BuilderImpl(this);
   }

   public boolean equals(final @Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof VirtualComponentImpl)) {
         return false;
      } else if (!super.equals(other)) {
         return false;
      } else {
         VirtualComponentImpl<?> that = (VirtualComponentImpl)other;
         return Objects.equals(this.contextType, that.contextType) && Objects.equals(this.renderer, that.renderer);
      }
   }

   public int hashCode() {
      int result = super.hashCode();
      result = 31 * result + this.contextType.hashCode();
      result = 31 * result + this.renderer.hashCode();
      return result;
   }

   static final class BuilderImpl<C> extends TextComponentImpl.BuilderImpl {
      private final Class<C> contextType;
      private final VirtualComponentRenderer<C> renderer;

      BuilderImpl(final VirtualComponentImpl<C> other) {
         super(other);
         this.contextType = other.contextType();
         this.renderer = other.renderer();
      }

      public @NotNull TextComponent build() {
         return VirtualComponentImpl.createVirtual(this.contextType, this.renderer, this.children, this.buildStyle());
      }
   }
}
