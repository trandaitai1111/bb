package ac.grim.grimac.shaded.kyori.adventure.text.minimessage.internal.parser.match;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.kyori.adventure.text.minimessage.internal.parser.Token;
import ac.grim.grimac.shaded.kyori.adventure.text.minimessage.internal.parser.TokenType;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class TokenListProducingMatchedTokenConsumer extends MatchedTokenConsumer<List<Token>> {
   private List<Token> result = null;

   public TokenListProducingMatchedTokenConsumer(final @NotNull String input) {
      super(input);
   }

   public void accept(final int start, final int end, final @NotNull TokenType tokenType) {
      super.accept(start, end, tokenType);
      if (this.result == null) {
         this.result = new ArrayList();
      }

      this.result.add(new Token(start, end, tokenType));
   }

   public @NotNull List<Token> result() {
      return this.result == null ? Collections.emptyList() : this.result;
   }
}
