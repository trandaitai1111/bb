package ac.grim.grimac.shaded.kyori.adventure.text.renderer;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.kyori.adventure.text.BlockNBTComponent;
import ac.grim.grimac.shaded.kyori.adventure.text.Component;
import ac.grim.grimac.shaded.kyori.adventure.text.EntityNBTComponent;
import ac.grim.grimac.shaded.kyori.adventure.text.KeybindComponent;
import ac.grim.grimac.shaded.kyori.adventure.text.NBTComponent;
import ac.grim.grimac.shaded.kyori.adventure.text.ScoreComponent;
import ac.grim.grimac.shaded.kyori.adventure.text.SelectorComponent;
import ac.grim.grimac.shaded.kyori.adventure.text.StorageNBTComponent;
import ac.grim.grimac.shaded.kyori.adventure.text.TextComponent;
import ac.grim.grimac.shaded.kyori.adventure.text.TranslatableComponent;
import ac.grim.grimac.shaded.kyori.adventure.text.VirtualComponent;

public abstract class AbstractComponentRenderer<C> implements ComponentRenderer<C> {
   public @NotNull Component render(@NotNull Component component, final @NotNull C context) {
      if (component instanceof VirtualComponent) {
         component = this.renderVirtual((VirtualComponent)component, context);
      }

      if (component instanceof TextComponent) {
         return this.renderText((TextComponent)component, context);
      } else if (component instanceof TranslatableComponent) {
         return this.renderTranslatable((TranslatableComponent)component, context);
      } else if (component instanceof KeybindComponent) {
         return this.renderKeybind((KeybindComponent)component, context);
      } else if (component instanceof ScoreComponent) {
         return this.renderScore((ScoreComponent)component, context);
      } else if (component instanceof SelectorComponent) {
         return this.renderSelector((SelectorComponent)component, context);
      } else {
         if (component instanceof NBTComponent) {
            if (component instanceof BlockNBTComponent) {
               return this.renderBlockNbt((BlockNBTComponent)component, context);
            }

            if (component instanceof EntityNBTComponent) {
               return this.renderEntityNbt((EntityNBTComponent)component, context);
            }

            if (component instanceof StorageNBTComponent) {
               return this.renderStorageNbt((StorageNBTComponent)component, context);
            }
         }

         return component;
      }
   }

   protected abstract @NotNull Component renderBlockNbt(final @NotNull BlockNBTComponent component, final @NotNull C context);

   protected abstract @NotNull Component renderEntityNbt(final @NotNull EntityNBTComponent component, final @NotNull C context);

   protected abstract @NotNull Component renderStorageNbt(final @NotNull StorageNBTComponent component, final @NotNull C context);

   protected abstract @NotNull Component renderKeybind(final @NotNull KeybindComponent component, final @NotNull C context);

   protected abstract @NotNull Component renderScore(final @NotNull ScoreComponent component, final @NotNull C context);

   protected abstract @NotNull Component renderSelector(final @NotNull SelectorComponent component, final @NotNull C context);

   protected abstract @NotNull Component renderText(final @NotNull TextComponent component, final @NotNull C context);

   protected @NotNull Component renderVirtual(final @NotNull VirtualComponent component, final @NotNull C context) {
      return component;
   }

   protected abstract @NotNull Component renderTranslatable(final @NotNull TranslatableComponent component, final @NotNull C context);
}
