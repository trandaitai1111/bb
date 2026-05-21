package ac.grim.grimac.shaded.kyori.adventure.text.minimessage.internal.parser.node;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.kyori.adventure.text.minimessage.internal.parser.ParsingExceptionImpl;
import ac.grim.grimac.shaded.kyori.adventure.text.minimessage.internal.parser.Token;
import ac.grim.grimac.shaded.kyori.adventure.text.minimessage.internal.parser.TokenParser;
import ac.grim.grimac.shaded.kyori.adventure.text.minimessage.tag.Tag;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class TagNode extends ElementNode {
   private final List<TagPart> parts;
   private @Nullable Tag tag = null;

   public TagNode(final @NotNull ElementNode parent, final @NotNull Token token, final @NotNull String sourceMessage, final TokenParser.@NotNull TagProvider tagProvider) {
      super(parent, token, sourceMessage);
      this.parts = genParts(token, sourceMessage, tagProvider);
      if (this.parts.isEmpty()) {
         throw new ParsingExceptionImpl("Tag has no parts? " + this, this.sourceMessage(), new Token[]{this.token()});
      }
   }

   private static @NotNull List<TagPart> genParts(final @NotNull Token token, final @NotNull String sourceMessage, final TokenParser.@NotNull TagProvider tagProvider) {
      ArrayList<TagPart> parts = new ArrayList();
      if (token.childTokens() != null) {
         for(Token childToken : token.childTokens()) {
            parts.add(new TagPart(sourceMessage, childToken, tagProvider));
         }
      }

      return parts;
   }

   public @NotNull List<TagPart> parts() {
      return this.parts;
   }

   public @NotNull String name() {
      return ((TagPart)this.parts.get(0)).value();
   }

   public @NotNull Token token() {
      return (Token)Objects.requireNonNull(super.token(), "token is not set");
   }

   public @NotNull Tag tag() {
      return (Tag)Objects.requireNonNull(this.tag, "no tag set");
   }

   public void tag(final @NotNull Tag tag) {
      this.tag = tag;
   }

   public @NotNull StringBuilder buildToString(final @NotNull StringBuilder sb, final int indent) {
      char[] in = this.ident(indent);
      sb.append(in).append("TagNode(");
      int size = this.parts.size();

      for(int i = 0; i < size; ++i) {
         TagPart part = (TagPart)this.parts.get(i);
         sb.append('\'').append(part.value()).append('\'');
         if (i != size - 1) {
            sb.append(", ");
         }
      }

      sb.append(") {\n");

      for(ElementNode child : this.children()) {
         child.buildToString(sb, indent + 1);
      }

      sb.append(in).append("}\n");
      return sb;
   }
}
