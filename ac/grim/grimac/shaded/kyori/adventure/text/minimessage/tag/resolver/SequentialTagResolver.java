package ac.grim.grimac.shaded.kyori.adventure.text.minimessage.tag.resolver;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.kyori.adventure.text.Component;
import ac.grim.grimac.shaded.kyori.adventure.text.minimessage.Context;
import ac.grim.grimac.shaded.kyori.adventure.text.minimessage.ParsingException;
import ac.grim.grimac.shaded.kyori.adventure.text.minimessage.internal.serializer.ClaimConsumer;
import ac.grim.grimac.shaded.kyori.adventure.text.minimessage.internal.serializer.SerializableResolver;
import ac.grim.grimac.shaded.kyori.adventure.text.minimessage.tag.Tag;
import java.util.Arrays;

final class SequentialTagResolver implements TagResolver, SerializableResolver {
   final TagResolver[] resolvers;

   SequentialTagResolver(final @NotNull TagResolver @NotNull [] resolvers) {
      this.resolvers = resolvers;
   }

   @Nullable
   public Tag resolve(@NotNull final String name, @NotNull final ArgumentQueue arguments, @NotNull final Context ctx) throws ParsingException {
      ParsingException thrown = null;

      for(TagResolver resolver : this.resolvers) {
         try {
            if (resolver.has(name)) {
               Tag placeholder = resolver.resolve(name, arguments, ctx);
               if (placeholder != null) {
                  return placeholder;
               }
            }
         } catch (ParsingException ex) {
            arguments.reset();
            if (thrown == null) {
               thrown = ex;
            } else {
               thrown.addSuppressed(ex);
            }
         } catch (Exception ex) {
            arguments.reset();
            ParsingException err = ctx.newException("Exception thrown while parsing <" + name + ">", ex, arguments);
            if (thrown == null) {
               thrown = err;
            } else {
               thrown.addSuppressed(err);
            }
         }
      }

      if (thrown != null) {
         throw thrown;
      } else {
         return null;
      }
   }

   public boolean has(final @NotNull String name) {
      for(TagResolver resolver : this.resolvers) {
         if (resolver.has(name)) {
            return true;
         }
      }

      return false;
   }

   public void handle(final @NotNull Component serializable, final @NotNull ClaimConsumer consumer) {
      for(TagResolver resolver : this.resolvers) {
         if (resolver instanceof SerializableResolver) {
            ((SerializableResolver)resolver).handle(serializable, consumer);
         }
      }

   }

   public boolean equals(final @Nullable Object other) {
      if (other == this) {
         return true;
      } else if (!(other instanceof SequentialTagResolver)) {
         return false;
      } else {
         SequentialTagResolver that = (SequentialTagResolver)other;
         return Arrays.equals(this.resolvers, that.resolvers);
      }
   }

   public int hashCode() {
      return Arrays.hashCode(this.resolvers);
   }
}
