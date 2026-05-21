package ac.grim.grimac.shaded.kyori.adventure.text;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.kyori.adventure.internal.Internals;
import ac.grim.grimac.shaded.kyori.adventure.text.format.Style;
import ac.grim.grimac.shaded.kyori.adventure.text.object.ObjectContents;
import java.util.List;
import java.util.Objects;

final class ObjectComponentImpl extends AbstractComponent implements ObjectComponent {
   private final ObjectContents contents;

   private ObjectComponentImpl(final @NotNull List<Component> children, final @NotNull Style style, final @NotNull ObjectContents contents) {
      super(children, style);
      this.contents = contents;
   }

   public @NotNull ObjectContents contents() {
      return this.contents;
   }

   public @NotNull ObjectComponent contents(final @NotNull ObjectContents contents) {
      return create(this.children, this.style, contents);
   }

   public boolean equals(final @Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ObjectComponent)) {
         return false;
      } else if (!super.equals(other)) {
         return false;
      } else {
         ObjectComponentImpl that = (ObjectComponentImpl)other;
         return Objects.equals(this.contents, that.contents());
      }
   }

   public int hashCode() {
      int result = super.hashCode();
      result = 31 * result + this.contents.hashCode();
      return result;
   }

   public String toString() {
      return Internals.toString(this);
   }

   public ObjectComponent.@NotNull Builder toBuilder() {
      return new BuilderImpl(this);
   }

   static @NotNull ObjectComponentImpl create(final @NotNull List<? extends ComponentLike> children, final @NotNull Style style, final @NotNull ObjectContents objectContents) {
      return new ObjectComponentImpl(ComponentLike.asComponents(children, IS_NOT_EMPTY), (Style)Objects.requireNonNull(style, "style"), (ObjectContents)Objects.requireNonNull(objectContents, "contents"));
   }

   public @NotNull ObjectComponent children(final @NotNull List<? extends ComponentLike> children) {
      return create(children, this.style, this.contents);
   }

   public @NotNull ObjectComponent style(final @NotNull Style style) {
      return create(this.children, style, this.contents);
   }

   static final class BuilderImpl extends AbstractComponentBuilder<ObjectComponent, ObjectComponent.Builder> implements ObjectComponent.Builder {
      private ObjectContents objectContents;

      BuilderImpl() {
      }

      BuilderImpl(final @NotNull ObjectComponent component) {
         super(component);
         this.objectContents = component.contents();
      }

      public ObjectComponent.@NotNull Builder contents(final @NotNull ObjectContents objectContents) {
         this.objectContents = (ObjectContents)Objects.requireNonNull(objectContents, "contents");
         return this;
      }

      public @NotNull ObjectComponent build() {
         if (this.objectContents == null) {
            throw new IllegalStateException("contents must be set");
         } else {
            return ObjectComponentImpl.create(this.children, this.buildStyle(), this.objectContents);
         }
      }
   }
}
