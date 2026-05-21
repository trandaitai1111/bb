package ac.grim.grimac.shaded.kyori.adventure.text.minimessage.internal.parser.node;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.kyori.adventure.text.minimessage.internal.parser.Token;
import ac.grim.grimac.shaded.kyori.adventure.text.minimessage.internal.parser.TokenParser;
import ac.grim.grimac.shaded.kyori.adventure.text.minimessage.tag.Tag;

public final class TagPart implements Tag.Argument {
   private final String value;
   private final Token token;

   public TagPart(final @NotNull String sourceMessage, final @NotNull Token token, final TokenParser.@NotNull TagProvider tagResolver) {
      String v = unquoteAndEscape(sourceMessage, token.startIndex(), token.endIndex());
      v = TokenParser.resolvePreProcessTags(v, tagResolver);
      this.value = v;
      this.token = token;
   }

   public @NotNull String value() {
      return this.value;
   }

   public @NotNull Token token() {
      return this.token;
   }

   public static @NotNull String unquoteAndEscape(final @NotNull String text, final int start, final int end) {
      if (start == end) {
         return "";
      } else {
         int endIndex = end;
         char firstChar = text.charAt(start);
         char lastChar = text.charAt(end - 1);
         if (firstChar != '\'' && firstChar != '"') {
            return text.substring(start, end);
         } else {
            int startIndex = start + 1;
            if (lastChar == '\'' || lastChar == '"') {
               endIndex = end - 1;
            }

            return startIndex > endIndex ? text.substring(start, end) : TokenParser.unescape(text, startIndex, endIndex, (i) -> i == firstChar || i == 92);
         }
      }
   }

   public String toString() {
      return this.value;
   }
}
