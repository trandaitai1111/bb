package ac.grim.grimac.shaded.kyori.adventure.text.minimessage.tag.standard;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.kyori.adventure.text.format.TextDecoration;
import ac.grim.grimac.shaded.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public final class StandardTags {
   private static final TagResolver ALL;

   private StandardTags() {
   }

   public static @NotNull TagResolver decorations(final @NotNull TextDecoration decoration) {
      return (TagResolver)Objects.requireNonNull((TagResolver)DecorationTag.RESOLVERS.get(decoration), "No resolver found for decoration (this should not be possible?)");
   }

   public static @NotNull TagResolver decorations() {
      return DecorationTag.RESOLVER;
   }

   public static @NotNull TagResolver color() {
      return ColorTagResolver.INSTANCE;
   }

   public static @NotNull TagResolver hoverEvent() {
      return HoverTag.RESOLVER;
   }

   public static @NotNull TagResolver clickEvent() {
      return ClickTag.RESOLVER;
   }

   public static @NotNull TagResolver keybind() {
      return KeybindTag.RESOLVER;
   }

   public static @NotNull TagResolver sequentialHead() {
      return SequentialHeadTag.RESOLVER;
   }

   public static @NotNull TagResolver translatable() {
      return TranslatableTag.RESOLVER;
   }

   public static @NotNull TagResolver translatableFallback() {
      return TranslatableFallbackTag.RESOLVER;
   }

   public static @NotNull TagResolver insertion() {
      return InsertionTag.RESOLVER;
   }

   public static @NotNull TagResolver font() {
      return FontTag.RESOLVER;
   }

   public static @NotNull TagResolver gradient() {
      return GradientTag.RESOLVER;
   }

   public static @NotNull TagResolver rainbow() {
      return RainbowTag.RESOLVER;
   }

   public static TagResolver transition() {
      return TransitionTag.RESOLVER;
   }

   public static @NotNull TagResolver reset() {
      return ResetTag.RESOLVER;
   }

   public static @NotNull TagResolver newline() {
      return NewlineTag.RESOLVER;
   }

   public static @NotNull TagResolver selector() {
      return SelectorTag.RESOLVER;
   }

   public static @NotNull TagResolver score() {
      return ScoreTag.RESOLVER;
   }

   public static @NotNull TagResolver nbt() {
      return NbtTag.RESOLVER;
   }

   public static @NotNull TagResolver pride() {
      return PrideTag.RESOLVER;
   }

   public static @NotNull TagResolver shadowColor() {
      return ShadowColorTag.RESOLVER;
   }

   public static @NotNull TagResolver sprite() {
      return SpriteTag.RESOLVER;
   }

   public static @NotNull TagResolver defaults() {
      return ALL;
   }

   static Set<String> names(final String... names) {
      return new HashSet(Arrays.asList(names));
   }

   static {
      ALL = TagResolver.builder().resolvers(HoverTag.RESOLVER, ClickTag.RESOLVER, ColorTagResolver.INSTANCE, KeybindTag.RESOLVER, TranslatableTag.RESOLVER, TranslatableFallbackTag.RESOLVER, InsertionTag.RESOLVER, FontTag.RESOLVER, DecorationTag.RESOLVER, GradientTag.RESOLVER, RainbowTag.RESOLVER, ResetTag.RESOLVER, NewlineTag.RESOLVER, TransitionTag.RESOLVER, SelectorTag.RESOLVER, ScoreTag.RESOLVER, NbtTag.RESOLVER, PrideTag.RESOLVER, ShadowColorTag.RESOLVER, SpriteTag.RESOLVER, SequentialHeadTag.RESOLVER).build();
   }
}
