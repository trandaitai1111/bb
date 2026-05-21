package ac.grim.grimac.shaded.kyori.adventure.text.minimessage.internal.serializer;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.kyori.adventure.text.Component;

@FunctionalInterface
public interface Emitable {
   void emit(final @NotNull TokenEmitter emitter);

   default @Nullable Component substitute() {
      return null;
   }
}
