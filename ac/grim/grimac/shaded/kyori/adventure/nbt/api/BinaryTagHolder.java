package ac.grim.grimac.shaded.kyori.adventure.nbt.api;

import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.kyori.adventure.text.event.DataComponentValue;
import ac.grim.grimac.shaded.kyori.adventure.util.Codec;

public interface BinaryTagHolder extends DataComponentValue.TagSerializable {
   static <T, EX extends Exception> @NotNull BinaryTagHolder encode(final @NotNull T nbt, final @NotNull Codec<? super T, String, ?, EX> codec) throws EX {
      return new BinaryTagHolderImpl(codec.encode(nbt));
   }

   static @NotNull BinaryTagHolder binaryTagHolder(final @NotNull String string) {
      return new BinaryTagHolderImpl(string);
   }

   /** @deprecated */
   @Deprecated
   @ApiStatus.ScheduledForRemoval(
      inVersion = "5.0.0"
   )
   static @NotNull BinaryTagHolder of(final @NotNull String string) {
      return new BinaryTagHolderImpl(string);
   }

   @NotNull String string();

   default @NotNull BinaryTagHolder asBinaryTag() {
      return this;
   }

   <T, DX extends Exception> @NotNull T get(final @NotNull Codec<T, String, DX, ?> codec) throws DX;
}
