package ac.grim.grimac.shaded.kyori.adventure.text.minimessage;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.kyori.adventure.pointer.Pointered;
import ac.grim.grimac.shaded.kyori.adventure.text.Component;
import ac.grim.grimac.shaded.kyori.adventure.text.minimessage.internal.serializer.SerializableResolver;
import ac.grim.grimac.shaded.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import ac.grim.grimac.shaded.kyori.adventure.text.minimessage.tree.Node;
import ac.grim.grimac.shaded.kyori.adventure.util.Services;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;

final class MiniMessageImpl implements MiniMessage {
   private static final Optional<MiniMessage.Provider> SERVICE = Services.<MiniMessage.Provider>service(MiniMessage.Provider.class);
   static final Consumer<MiniMessage.Builder> BUILDER;
   static final UnaryOperator<String> DEFAULT_NO_OP;
   static final UnaryOperator<Component> DEFAULT_COMPACTING_METHOD;
   private final boolean strict;
   private final boolean emitVirtuals;
   private final @Nullable Consumer<String> debugOutput;
   private final UnaryOperator<Component> postProcessor;
   private final UnaryOperator<String> preProcessor;
   final MiniMessageParser parser;

   MiniMessageImpl(final @NotNull TagResolver resolver, final boolean strict, final boolean emitVirtuals, final @Nullable Consumer<String> debugOutput, final @NotNull UnaryOperator<String> preProcessor, final @NotNull UnaryOperator<Component> postProcessor) {
      this.parser = new MiniMessageParser(resolver);
      this.strict = strict;
      this.emitVirtuals = emitVirtuals;
      this.debugOutput = debugOutput;
      this.preProcessor = preProcessor;
      this.postProcessor = postProcessor;
   }

   public @NotNull Component deserialize(final @NotNull String input) {
      return this.parser.parseFormat(this.newContext(input, (Pointered)null, (TagResolver)null));
   }

   public @NotNull Component deserialize(final @NotNull String input, final @NotNull Pointered target) {
      return this.parser.parseFormat(this.newContext(input, (Pointered)Objects.requireNonNull(target, "target"), (TagResolver)null));
   }

   public @NotNull Component deserialize(final @NotNull String input, final @NotNull TagResolver tagResolver) {
      return this.parser.parseFormat(this.newContext(input, (Pointered)null, (TagResolver)Objects.requireNonNull(tagResolver, "tagResolver")));
   }

   public @NotNull Component deserialize(final @NotNull String input, final @NotNull Pointered target, final @NotNull TagResolver tagResolver) {
      return this.parser.parseFormat(this.newContext(input, (Pointered)Objects.requireNonNull(target, "target"), (TagResolver)Objects.requireNonNull(tagResolver, "tagResolver")));
   }

   public Node.@NotNull Root deserializeToTree(final @NotNull String input) {
      return this.parser.parseToTree(this.newContext(input, (Pointered)null, (TagResolver)null));
   }

   public Node.@NotNull Root deserializeToTree(final @NotNull String input, final @NotNull Pointered target) {
      return this.parser.parseToTree(this.newContext(input, (Pointered)Objects.requireNonNull(target, "target"), (TagResolver)null));
   }

   public Node.@NotNull Root deserializeToTree(final @NotNull String input, final @NotNull TagResolver tagResolver) {
      return this.parser.parseToTree(this.newContext(input, (Pointered)null, (TagResolver)Objects.requireNonNull(tagResolver, "tagResolver")));
   }

   public Node.@NotNull Root deserializeToTree(final @NotNull String input, final @NotNull Pointered target, final @NotNull TagResolver tagResolver) {
      return this.parser.parseToTree(this.newContext(input, (Pointered)Objects.requireNonNull(target, "target"), (TagResolver)Objects.requireNonNull(tagResolver, "tagResolver")));
   }

   public @NotNull String serialize(final @NotNull Component component) {
      return MiniMessageSerializer.serialize(component, this.serialResolver((TagResolver)null), this.strict);
   }

   private SerializableResolver serialResolver(final @Nullable TagResolver extraResolver) {
      if (extraResolver == null) {
         if (this.parser.tagResolver instanceof SerializableResolver) {
            return (SerializableResolver)this.parser.tagResolver;
         }
      } else {
         TagResolver combined = TagResolver.resolver(this.parser.tagResolver, extraResolver);
         if (combined instanceof SerializableResolver) {
            return (SerializableResolver)combined;
         }
      }

      return (SerializableResolver)TagResolver.empty();
   }

   public @NotNull String escapeTags(final @NotNull String input) {
      return this.parser.escapeTokens(this.newContext(input, (Pointered)null, (TagResolver)null));
   }

   public @NotNull String escapeTags(final @NotNull String input, final @NotNull TagResolver tagResolver) {
      return this.parser.escapeTokens(this.newContext(input, (Pointered)null, tagResolver));
   }

   public @NotNull String stripTags(final @NotNull String input) {
      return this.parser.stripTokens(this.newContext(input, (Pointered)null, (TagResolver)null));
   }

   public @NotNull String stripTags(final @NotNull String input, final @NotNull TagResolver tagResolver) {
      return this.parser.stripTokens(this.newContext(input, (Pointered)null, tagResolver));
   }

   public boolean strict() {
      return this.strict;
   }

   public @NotNull TagResolver tags() {
      return this.parser.tagResolver;
   }

   private @NotNull ContextImpl newContext(final @NotNull String input, final @Nullable Pointered target, final @Nullable TagResolver resolver) {
      Objects.requireNonNull(input, "input");
      return new ContextImpl(this.strict, this.emitVirtuals, this.debugOutput, input, this, target, resolver, this.preProcessor, this.postProcessor);
   }

   static {
      BUILDER = (Consumer)SERVICE.map(MiniMessage.Provider::builder).orElseGet(() -> (builder) -> {
         });
      DEFAULT_NO_OP = UnaryOperator.identity();
      DEFAULT_COMPACTING_METHOD = Component::compact;
   }

   static final class Instances {
      static final MiniMessage INSTANCE;

      static {
         INSTANCE = (MiniMessage)MiniMessageImpl.SERVICE.map(MiniMessage.Provider::miniMessage).orElseGet(() -> new MiniMessageImpl(TagResolver.standard(), false, true, (Consumer)null, MiniMessageImpl.DEFAULT_NO_OP, MiniMessageImpl.DEFAULT_COMPACTING_METHOD));
      }
   }

   static final class BuilderImpl implements MiniMessage.Builder {
      private TagResolver tagResolver;
      private boolean strict;
      private boolean emitVirtuals;
      private Consumer<String> debug;
      private UnaryOperator<Component> postProcessor;
      private UnaryOperator<String> preProcessor;

      BuilderImpl() {
         this.tagResolver = TagResolver.standard();
         this.strict = false;
         this.emitVirtuals = true;
         this.debug = null;
         this.postProcessor = MiniMessageImpl.DEFAULT_COMPACTING_METHOD;
         this.preProcessor = MiniMessageImpl.DEFAULT_NO_OP;
         MiniMessageImpl.BUILDER.accept(this);
      }

      BuilderImpl(final MiniMessageImpl serializer) {
         this();
         this.tagResolver = serializer.parser.tagResolver;
         this.strict = serializer.strict;
         this.debug = serializer.debugOutput;
         this.postProcessor = serializer.postProcessor;
         this.preProcessor = serializer.preProcessor;
      }

      public MiniMessage.@NotNull Builder tags(final @NotNull TagResolver tags) {
         this.tagResolver = (TagResolver)Objects.requireNonNull(tags, "tags");
         return this;
      }

      public MiniMessage.@NotNull Builder editTags(final @NotNull Consumer<TagResolver.Builder> adder) {
         Objects.requireNonNull(adder, "adder");
         TagResolver.Builder builder = TagResolver.builder().resolver(this.tagResolver);
         adder.accept(builder);
         this.tagResolver = builder.build();
         return this;
      }

      public MiniMessage.@NotNull Builder strict(final boolean strict) {
         this.strict = strict;
         return this;
      }

      public MiniMessage.@NotNull Builder emitVirtuals(final boolean emitVirtuals) {
         this.emitVirtuals = emitVirtuals;
         return this;
      }

      public MiniMessage.@NotNull Builder debug(final @Nullable Consumer<String> debugOutput) {
         this.debug = debugOutput;
         return this;
      }

      public MiniMessage.@NotNull Builder postProcessor(final @NotNull UnaryOperator<Component> postProcessor) {
         this.postProcessor = (UnaryOperator)Objects.requireNonNull(postProcessor, "postProcessor");
         return this;
      }

      public MiniMessage.@NotNull Builder preProcessor(final @NotNull UnaryOperator<String> preProcessor) {
         this.preProcessor = (UnaryOperator)Objects.requireNonNull(preProcessor, "preProcessor");
         return this;
      }

      public @NotNull MiniMessage build() {
         return new MiniMessageImpl(this.tagResolver, this.strict, this.emitVirtuals, this.debug, this.preProcessor, this.postProcessor);
      }
   }
}
