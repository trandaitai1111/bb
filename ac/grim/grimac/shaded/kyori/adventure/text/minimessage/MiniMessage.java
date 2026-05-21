package ac.grim.grimac.shaded.kyori.adventure.text.minimessage;

import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.kyori.adventure.builder.AbstractBuilder;
import ac.grim.grimac.shaded.kyori.adventure.pointer.Pointered;
import ac.grim.grimac.shaded.kyori.adventure.text.Component;
import ac.grim.grimac.shaded.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import ac.grim.grimac.shaded.kyori.adventure.text.minimessage.tree.Node;
import ac.grim.grimac.shaded.kyori.adventure.text.serializer.ComponentSerializer;
import ac.grim.grimac.shaded.kyori.adventure.util.PlatformAPI;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;

public interface MiniMessage extends ComponentSerializer<Component, Component, String> {
   static @NotNull MiniMessage miniMessage() {
      return MiniMessageImpl.Instances.INSTANCE;
   }

   @NotNull String escapeTags(final @NotNull String input);

   @NotNull String escapeTags(final @NotNull String input, final @NotNull TagResolver tagResolver);

   default @NotNull String escapeTags(final @NotNull String input, final TagResolver... tagResolvers) {
      return this.escapeTags(input, TagResolver.resolver(tagResolvers));
   }

   @NotNull String stripTags(final @NotNull String input);

   @NotNull String stripTags(final @NotNull String input, final @NotNull TagResolver tagResolver);

   default @NotNull String stripTags(final @NotNull String input, final TagResolver... tagResolvers) {
      return this.stripTags(input, TagResolver.resolver(tagResolvers));
   }

   @NotNull Component deserialize(final @NotNull String input, final @NotNull Pointered target);

   @NotNull Component deserialize(final @NotNull String input, final @NotNull TagResolver tagResolver);

   @NotNull Component deserialize(final @NotNull String input, final @NotNull Pointered target, final @NotNull TagResolver tagResolver);

   default @NotNull Component deserialize(final @NotNull String input, final TagResolver... tagResolvers) {
      return this.deserialize(input, TagResolver.resolver(tagResolvers));
   }

   default @NotNull Component deserialize(final @NotNull String input, final @NotNull Pointered target, final TagResolver... tagResolvers) {
      return this.deserialize(input, target, TagResolver.resolver(tagResolvers));
   }

   Node.@NotNull Root deserializeToTree(final @NotNull String input);

   Node.@NotNull Root deserializeToTree(final @NotNull String input, final @NotNull Pointered target);

   Node.@NotNull Root deserializeToTree(final @NotNull String input, final @NotNull TagResolver tagResolver);

   Node.@NotNull Root deserializeToTree(final @NotNull String input, final @NotNull Pointered target, final @NotNull TagResolver tagResolver);

   default Node.@NotNull Root deserializeToTree(final @NotNull String input, final TagResolver... tagResolvers) {
      return this.deserializeToTree(input, TagResolver.resolver(tagResolvers));
   }

   default Node.@NotNull Root deserializeToTree(final @NotNull String input, final @NotNull Pointered target, final TagResolver... tagResolvers) {
      return this.deserializeToTree(input, target, TagResolver.resolver(tagResolvers));
   }

   boolean strict();

   @NotNull TagResolver tags();

   static Builder builder() {
      return new MiniMessageImpl.BuilderImpl();
   }

   public interface Builder extends AbstractBuilder<MiniMessage> {
      @NotNull Builder tags(final @NotNull TagResolver tags);

      @NotNull Builder editTags(final @NotNull Consumer<TagResolver.Builder> adder);

      @NotNull Builder strict(final boolean strict);

      @NotNull Builder emitVirtuals(final boolean emitVirtuals);

      @NotNull Builder debug(final @Nullable Consumer<String> debugOutput);

      @NotNull Builder postProcessor(final @NotNull UnaryOperator<Component> postProcessor);

      @NotNull Builder preProcessor(final @NotNull UnaryOperator<String> preProcessor);

      @NotNull MiniMessage build();
   }

   @PlatformAPI
   @ApiStatus.Internal
   public interface Provider {
      @PlatformAPI
      @ApiStatus.Internal
      @NotNull MiniMessage miniMessage();

      @PlatformAPI
      @ApiStatus.Internal
      @NotNull Consumer<Builder> builder();
   }
}
