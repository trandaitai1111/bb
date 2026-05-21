package ac.grim.grimac.shaded.kyori.adventure.text;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import java.util.Objects;

abstract class AbstractNBTComponentBuilder<C extends NBTComponent<C, B>, B extends NBTComponentBuilder<C, B>> extends AbstractComponentBuilder<C, B> implements NBTComponentBuilder<C, B> {
   protected @Nullable String nbtPath;
   protected boolean interpret = false;
   protected @Nullable Component separator;

   AbstractNBTComponentBuilder() {
   }

   AbstractNBTComponentBuilder(final @NotNull C component) {
      super(component);
      this.nbtPath = component.nbtPath();
      this.interpret = component.interpret();
      this.separator = component.separator();
   }

   public @NotNull B nbtPath(final @NotNull String nbtPath) {
      this.nbtPath = (String)Objects.requireNonNull(nbtPath, "nbtPath");
      return (B)this;
   }

   public @NotNull B interpret(final boolean interpret) {
      this.interpret = interpret;
      return (B)this;
   }

   public @NotNull B separator(final @Nullable ComponentLike separator) {
      this.separator = ComponentLike.unbox(separator);
      return (B)this;
   }
}
