package ac.grim.grimac.shaded.kyori.adventure.util;

import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;

public interface Codec<D, E, DX extends Throwable, EX extends Throwable> {
   static <D, E, DX extends Throwable, EX extends Throwable> @NotNull Codec<D, E, DX, EX> codec(final @NotNull Decoder<D, E, DX> decoder, final @NotNull Encoder<D, E, EX> encoder) {
      return new Codec<D, E, DX, EX>() {
         public @NotNull D decode(final @NotNull E encoded) throws DX {
            return decoder.decode(encoded);
         }

         public @NotNull E encode(final @NotNull D decoded) throws EX {
            return encoder.encode(decoded);
         }
      };
   }

   /** @deprecated */
   @Deprecated
   @ApiStatus.ScheduledForRemoval(
      inVersion = "5.0.0"
   )
   static <D, E, DX extends Throwable, EX extends Throwable> @NotNull Codec<D, E, DX, EX> of(final @NotNull Decoder<D, E, DX> decoder, final @NotNull Encoder<D, E, EX> encoder) {
      return new Codec<D, E, DX, EX>() {
         public @NotNull D decode(final @NotNull E encoded) throws DX {
            return decoder.decode(encoded);
         }

         public @NotNull E encode(final @NotNull D decoded) throws EX {
            return encoder.encode(decoded);
         }
      };
   }

   @NotNull D decode(final @NotNull E encoded) throws DX;

   @NotNull E encode(final @NotNull D decoded) throws EX;

   public interface Decoder<D, E, X extends Throwable> {
      @NotNull D decode(final @NotNull E encoded) throws X;
   }

   public interface Encoder<D, E, X extends Throwable> {
      @NotNull E encode(final @NotNull D decoded) throws X;
   }
}
