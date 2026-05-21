package ac.grim.grimac.shaded.kyori.adventure.text.minimessage.tag.standard;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.kyori.adventure.text.format.TextDecoration;
import ac.grim.grimac.shaded.kyori.adventure.text.minimessage.Context;
import ac.grim.grimac.shaded.kyori.adventure.text.minimessage.internal.serializer.SerializableResolver;
import ac.grim.grimac.shaded.kyori.adventure.text.minimessage.internal.serializer.StyleClaim;
import ac.grim.grimac.shaded.kyori.adventure.text.minimessage.internal.serializer.TokenEmitter;
import ac.grim.grimac.shaded.kyori.adventure.text.minimessage.tag.Tag;
import ac.grim.grimac.shaded.kyori.adventure.text.minimessage.tag.resolver.ArgumentQueue;
import ac.grim.grimac.shaded.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import java.util.AbstractMap;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;

final class DecorationTag {
   private static final String B = "b";
   private static final String I = "i";
   private static final String EM = "em";
   private static final String OBF = "obf";
   private static final String ST = "st";
   private static final String U = "u";
   public static final String REVERT = "!";
   static final Map<TextDecoration, TagResolver> RESOLVERS;
   static final TagResolver RESOLVER;

   static Map.Entry<TextDecoration, Stream<TagResolver>> resolvers(final TextDecoration decoration, final @Nullable String shortName, final @NotNull String... secondaryAliases) {
      String canonicalName = TextDecoration.NAMES.key(decoration);
      Set<String> names = new HashSet();
      names.add(canonicalName);
      if (shortName != null) {
         names.add(shortName);
      }

      Collections.addAll(names, secondaryAliases);
      return new AbstractMap.SimpleImmutableEntry(decoration, Stream.concat(Stream.of(SerializableResolver.claimingStyle((Set)names, (args, ctx) -> create(decoration, args, ctx), claim(decoration, (state, emitter) -> emit(canonicalName, shortName == null ? canonicalName : shortName, state, emitter)))), names.stream().map((name) -> TagResolver.resolver("!" + name, createNegated(decoration)))));
   }

   private DecorationTag() {
   }

   static Tag create(final TextDecoration toApply, final ArgumentQueue args, final Context ctx) {
      boolean flag = !args.hasNext() || !args.pop().isFalse();
      return Tag.styling(toApply.withState(flag));
   }

   static Tag createNegated(final TextDecoration toApply) {
      return Tag.styling(toApply.withState(false));
   }

   static @NotNull StyleClaim<TextDecoration.State> claim(final @NotNull TextDecoration decoration, final @NotNull BiConsumer<TextDecoration.State, TokenEmitter> emitable) {
      Objects.requireNonNull(decoration, "decoration");
      return StyleClaim.<TextDecoration.State>claim("decoration_" + (String)TextDecoration.NAMES.key(decoration), (style) -> style.decoration(decoration), (state) -> state != TextDecoration.State.NOT_SET, emitable);
   }

   static void emit(final @NotNull String longName, final @NotNull String shortName, final TextDecoration.@NotNull State state, final @NotNull TokenEmitter emitter) {
      if (state == TextDecoration.State.FALSE) {
         emitter.tag("!" + longName);
      } else {
         emitter.tag(longName);
      }

   }

   static {
      RESOLVERS = (Map)Stream.of(resolvers(TextDecoration.OBFUSCATED, "obf"), resolvers(TextDecoration.BOLD, "b"), resolvers(TextDecoration.STRIKETHROUGH, "st"), resolvers(TextDecoration.UNDERLINED, "u"), resolvers(TextDecoration.ITALIC, "em", "i")).collect(Collectors.toMap(Map.Entry::getKey, (ent) -> (TagResolver)((Stream)ent.getValue()).collect(TagResolver.toTagResolver()), (l, r) -> TagResolver.builder().resolver(l).resolver(r).build(), LinkedHashMap::new));
      RESOLVER = TagResolver.resolver((Iterable)RESOLVERS.values());
   }
}
