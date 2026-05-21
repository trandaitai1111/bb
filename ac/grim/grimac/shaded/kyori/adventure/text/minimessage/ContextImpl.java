package ac.grim.grimac.shaded.kyori.adventure.text.minimessage;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.kyori.adventure.pointer.Pointered;
import ac.grim.grimac.shaded.kyori.adventure.text.Component;
import ac.grim.grimac.shaded.kyori.adventure.text.minimessage.internal.parser.ParsingExceptionImpl;
import ac.grim.grimac.shaded.kyori.adventure.text.minimessage.internal.parser.Token;
import ac.grim.grimac.shaded.kyori.adventure.text.minimessage.internal.parser.node.TagPart;
import ac.grim.grimac.shaded.kyori.adventure.text.minimessage.tag.Tag;
import ac.grim.grimac.shaded.kyori.adventure.text.minimessage.tag.resolver.ArgumentQueue;
import ac.grim.grimac.shaded.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;

class ContextImpl implements Context {
   private static final Token[] EMPTY_TOKEN_ARRAY = new Token[0];
   private final boolean strict;
   private final boolean emitVirtuals;
   private final Consumer<String> debugOutput;
   private String message;
   private final MiniMessage miniMessage;
   private final @Nullable Pointered target;
   private final TagResolver tagResolver;
   private final UnaryOperator<String> preProcessor;
   private final UnaryOperator<Component> postProcessor;

   ContextImpl(final boolean strict, final boolean emitVirtuals, final Consumer<String> debugOutput, final String message, final MiniMessage miniMessage, final @Nullable Pointered target, final @Nullable TagResolver extraTags, final @Nullable UnaryOperator<String> preProcessor, final @Nullable UnaryOperator<Component> postProcessor) {
      this.strict = strict;
      this.emitVirtuals = emitVirtuals;
      this.debugOutput = debugOutput;
      this.message = message;
      this.miniMessage = miniMessage;
      this.target = target;
      this.tagResolver = extraTags == null ? TagResolver.empty() : extraTags;
      this.preProcessor = preProcessor == null ? UnaryOperator.identity() : preProcessor;
      this.postProcessor = postProcessor == null ? UnaryOperator.identity() : postProcessor;
   }

   public boolean strict() {
      return this.strict;
   }

   public boolean emitVirtuals() {
      return this.emitVirtuals;
   }

   public Consumer<String> debugOutput() {
      return this.debugOutput;
   }

   public @NotNull String message() {
      return this.message;
   }

   void message(final @NotNull String message) {
      this.message = message;
   }

   public @NotNull TagResolver extraTags() {
      return this.tagResolver;
   }

   public UnaryOperator<Component> postProcessor() {
      return this.postProcessor;
   }

   public UnaryOperator<String> preProcessor() {
      return this.preProcessor;
   }

   public @Nullable Pointered target() {
      return this.target;
   }

   public @NotNull Pointered targetOrThrow() {
      if (this.target == null) {
         throw this.newException("A target is required for this deserialization attempt");
      } else {
         return this.target;
      }
   }

   public <T extends Pointered> @NotNull T targetAsType(final @NotNull Class<T> targetClass) {
      if (((Class)Objects.requireNonNull(targetClass, "targetClass")).isInstance(this.target)) {
         return (T)(targetClass.cast(this.target));
      } else {
         throw this.newException("A target with type " + targetClass.getSimpleName() + " is required for this deserialization attempt");
      }
   }

   public @NotNull Component deserialize(final @NotNull String message) {
      return this.deserializeWithOptionalTarget((String)Objects.requireNonNull(message, "message"), this.tagResolver);
   }

   public @NotNull Component deserialize(final @NotNull String message, final @NotNull TagResolver resolver) {
      Objects.requireNonNull(message, "message");
      TagResolver combinedResolver = TagResolver.builder().resolver(this.tagResolver).resolver(resolver).build();
      return this.deserializeWithOptionalTarget(message, combinedResolver);
   }

   public @NotNull Component deserialize(final @NotNull String message, final @NotNull TagResolver... resolvers) {
      Objects.requireNonNull(message, "message");
      TagResolver combinedResolver = TagResolver.builder().resolver(this.tagResolver).resolvers(resolvers).build();
      return this.deserializeWithOptionalTarget(message, combinedResolver);
   }

   public @NotNull ParsingException newException(final @NotNull String message) {
      return new ParsingExceptionImpl(message, this.message, (Throwable)null, false, EMPTY_TOKEN_ARRAY);
   }

   public @NotNull ParsingException newException(final @NotNull String message, final @NotNull ArgumentQueue tags) {
      return new ParsingExceptionImpl(message, this.message, (Throwable)null, false, tagsToTokens(((ArgumentQueueImpl)tags).args));
   }

   public @NotNull ParsingException newException(final @NotNull String message, final @Nullable Throwable cause, final @NotNull ArgumentQueue tags) {
      return new ParsingExceptionImpl(message, this.message, cause, false, tagsToTokens(((ArgumentQueueImpl)tags).args));
   }

   private @NotNull Component deserializeWithOptionalTarget(final @NotNull String message, final @NotNull TagResolver tagResolver) {
      return this.target != null ? this.miniMessage.deserialize(message, this.target, tagResolver) : this.miniMessage.deserialize(message, tagResolver);
   }

   private static Token[] tagsToTokens(final List<? extends Tag.Argument> tags) {
      Token[] tokens = new Token[tags.size()];
      int i = 0;

      for(int length = tokens.length; i < length; ++i) {
         tokens[i] = ((TagPart)tags.get(i)).token();
      }

      return tokens;
   }
}
