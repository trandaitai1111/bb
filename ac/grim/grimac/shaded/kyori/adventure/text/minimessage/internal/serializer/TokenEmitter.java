package ac.grim.grimac.shaded.kyori.adventure.text.minimessage.internal.serializer;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.kyori.adventure.text.Component;

public interface TokenEmitter {
   @NotNull TokenEmitter tag(final @NotNull String token);

   @NotNull TokenEmitter selfClosingTag(final @NotNull String token);

   default @NotNull TokenEmitter arguments(final String... args) {
      for(String arg : args) {
         this.argument(arg);
      }

      return this;
   }

   @NotNull TokenEmitter argument(final @NotNull String arg);

   @NotNull TokenEmitter argument(final @NotNull String arg, final @NotNull QuotingOverride quotingPreference);

   @NotNull TokenEmitter argument(final @NotNull Component arg);

   @NotNull TokenEmitter text(final @NotNull String text);

   @NotNull TokenEmitter pop();
}
