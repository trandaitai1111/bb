package ac.grim.grimac.shaded.kyori.adventure.text.minimessage.tag.resolver;

import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.kyori.adventure.text.minimessage.Context;
import ac.grim.grimac.shaded.kyori.adventure.text.minimessage.ParsingException;
import ac.grim.grimac.shaded.kyori.adventure.text.minimessage.internal.TagInternals;
import ac.grim.grimac.shaded.kyori.adventure.text.minimessage.tag.Tag;
import ac.grim.grimac.shaded.kyori.adventure.text.minimessage.tag.TagPattern;
import ac.grim.grimac.shaded.kyori.adventure.text.minimessage.tag.standard.StandardTags;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.stream.Collector;

public interface TagResolver {
   static @NotNull Builder builder() {
      return new TagResolverBuilderImpl();
   }

   static @NotNull TagResolver standard() {
      return StandardTags.defaults();
   }

   static @NotNull TagResolver empty() {
      return EmptyTagResolver.INSTANCE;
   }

   static @NotNull Single resolver(@TagPattern final @NotNull String name, final @NotNull Tag tag) {
      TagInternals.assertValidTagName(name);
      return new SingleResolver(name, (Tag)Objects.requireNonNull(tag, "tag"));
   }

   static @NotNull TagResolver resolver(@TagPattern final @NotNull String name, final @NotNull BiFunction<ArgumentQueue, Context, Tag> handler) {
      return resolver(Collections.singleton(name), handler);
   }

   static @NotNull TagResolver resolver(final @NotNull Set<String> names, final @NotNull BiFunction<ArgumentQueue, Context, Tag> handler) {
      for(String name : new HashSet(names)) {
         TagInternals.assertValidTagName(name);
      }

      Objects.requireNonNull(handler, "handler");
      return new TagResolver() {
         public @Nullable Tag resolve(final @NotNull String name, final @NotNull ArgumentQueue arguments, final @NotNull Context ctx) throws ParsingException {
            return !names.contains(name) ? null : (Tag)handler.apply(arguments, ctx);
         }

         public boolean has(final @NotNull String name) {
            return names.contains(name);
         }
      };
   }

   static @NotNull TagResolver resolver(final @NotNull TagResolver... resolvers) {
      return ((TagResolver[])Objects.requireNonNull(resolvers, "resolvers")).length == 1 ? (TagResolver)Objects.requireNonNull(resolvers[0], "resolvers must not contain null elements") : builder().resolvers(resolvers).build();
   }

   static @NotNull TagResolver resolver(final @NotNull Iterable<? extends TagResolver> resolvers) {
      if (resolvers instanceof Collection) {
         int size = ((Collection)resolvers).size();
         if (size == 0) {
            return empty();
         }

         if (size == 1) {
            return (TagResolver)Objects.requireNonNull((TagResolver)resolvers.iterator().next(), "resolvers must not contain null elements");
         }
      }

      return builder().resolvers(resolvers).build();
   }

   static @NotNull TagResolver caching(final @NotNull WithoutArguments resolver) {
      return (TagResolver)(resolver instanceof CachingTagResolver ? resolver : new CachingTagResolver((WithoutArguments)Objects.requireNonNull(resolver, "resolver")));
   }

   static @NotNull Collector<TagResolver, ?, TagResolver> toTagResolver() {
      return TagResolverBuilderImpl.COLLECTOR;
   }

   @Nullable Tag resolve(@TagPattern final @NotNull String name, final @NotNull ArgumentQueue arguments, final @NotNull Context ctx) throws ParsingException;

   boolean has(final @NotNull String name);

   @ApiStatus.NonExtendable
   public interface Single extends WithoutArguments {
      @NotNull String key();

      @NotNull Tag tag();

      default @Nullable Tag resolve(@TagPattern final @NotNull String name) {
         return this.has(name) ? this.tag() : null;
      }

      default boolean has(final @NotNull String name) {
         return name.equalsIgnoreCase(this.key());
      }
   }

   @FunctionalInterface
   public interface WithoutArguments extends TagResolver {
      @Nullable Tag resolve(@TagPattern final @NotNull String name);

      default boolean has(final @NotNull String name) {
         return this.resolve(name) != null;
      }

      default @Nullable Tag resolve(@TagPattern final @NotNull String name, final @NotNull ArgumentQueue arguments, final @NotNull Context ctx) throws ParsingException {
         Tag resolved = this.resolve(name);
         if (resolved != null && arguments.hasNext()) {
            throw ctx.newException("Tag '<" + name + ">' does not accept any arguments");
         } else {
            return resolved;
         }
      }
   }

   public interface Builder {
      @NotNull Builder tag(@TagPattern final @NotNull String name, final @NotNull Tag tag);

      default @NotNull Builder tag(@TagPattern final @NotNull String name, final @NotNull BiFunction<ArgumentQueue, Context, Tag> handler) {
         return this.tag(Collections.singleton(name), handler);
      }

      default @NotNull Builder tag(final @NotNull Set<String> names, final @NotNull BiFunction<ArgumentQueue, Context, Tag> handler) {
         return this.resolver(TagResolver.resolver(names, handler));
      }

      @NotNull Builder resolver(final @NotNull TagResolver resolver);

      @NotNull Builder resolvers(final @NotNull TagResolver... resolvers);

      @NotNull Builder resolvers(final @NotNull Iterable<? extends TagResolver> resolvers);

      default @NotNull Builder caching(final @NotNull WithoutArguments dynamic) {
         return this.resolver(TagResolver.caching(dynamic));
      }

      @NotNull TagResolver build();
   }
}
