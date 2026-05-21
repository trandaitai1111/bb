package ac.grim.grimac.shaded.kyori.adventure.text.minimessage.internal.serializer;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.kyori.adventure.text.Component;
import ac.grim.grimac.shaded.kyori.adventure.text.minimessage.Context;
import ac.grim.grimac.shaded.kyori.adventure.text.minimessage.internal.TagInternals;
import ac.grim.grimac.shaded.kyori.adventure.text.minimessage.tag.Tag;
import ac.grim.grimac.shaded.kyori.adventure.text.minimessage.tag.resolver.ArgumentQueue;
import ac.grim.grimac.shaded.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Function;

public interface SerializableResolver {
   static @NotNull TagResolver claimingComponent(final @NotNull String name, final @NotNull BiFunction<ArgumentQueue, Context, Tag> handler, final @NotNull Function<Component, @Nullable Emitable> componentClaim) {
      return claimingComponent(Collections.singleton(name), handler, componentClaim);
   }

   static @NotNull TagResolver claimingComponent(final @NotNull Set<String> names, final @NotNull BiFunction<ArgumentQueue, Context, Tag> handler, final @NotNull Function<Component, @Nullable Emitable> componentClaim) {
      Set<String> ownNames = new HashSet(names);

      for(String name : ownNames) {
         TagInternals.assertValidTagName(name);
      }

      Objects.requireNonNull(handler, "handler");
      return new ComponentClaimingResolverImpl(ownNames, handler, componentClaim);
   }

   static @NotNull TagResolver claimingStyle(final @NotNull String name, final @NotNull BiFunction<ArgumentQueue, Context, Tag> handler, final @NotNull StyleClaim<?> styleClaim) {
      return claimingStyle(Collections.singleton(name), handler, styleClaim);
   }

   static @NotNull TagResolver claimingStyle(final @NotNull Set<String> names, final @NotNull BiFunction<ArgumentQueue, Context, Tag> handler, final @NotNull StyleClaim<?> styleClaim) {
      Set<String> ownNames = new HashSet(names);

      for(String name : ownNames) {
         TagInternals.assertValidTagName(name);
      }

      Objects.requireNonNull(handler, "handler");
      return new StyleClaimingResolverImpl(ownNames, handler, styleClaim);
   }

   void handle(final @NotNull Component serializable, final @NotNull ClaimConsumer consumer);

   public interface Single extends SerializableResolver {
      default void handle(@NotNull final Component serializable, @NotNull final ClaimConsumer consumer) {
         StyleClaim<?> style = this.claimStyle();
         if (style != null && !consumer.styleClaimed(style.claimKey())) {
            Emitable applied = style.apply(serializable.style());
            if (applied != null) {
               consumer.style(style.claimKey(), applied);
            }
         }

         if (!consumer.componentClaimed()) {
            Emitable component = this.claimComponent(serializable);
            if (component != null) {
               consumer.component(component);
            }
         }

      }

      default @Nullable StyleClaim<?> claimStyle() {
         return null;
      }

      default @Nullable Emitable claimComponent(final @NotNull Component component) {
         return null;
      }
   }
}
