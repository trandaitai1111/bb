package ac.grim.grimac.shaded.kyori.adventure.text.minimessage.internal.parser.node;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.kyori.adventure.text.minimessage.internal.parser.Token;
import ac.grim.grimac.shaded.kyori.adventure.text.minimessage.tree.Node;

public final class RootNode extends ElementNode implements Node.Root {
   private final String beforePreprocessing;

   public RootNode(final @NotNull String sourceMessage, final @NotNull String beforePreprocessing) {
      super((ElementNode)null, (Token)null, sourceMessage);
      this.beforePreprocessing = beforePreprocessing;
   }

   public @NotNull String input() {
      return this.beforePreprocessing;
   }
}
