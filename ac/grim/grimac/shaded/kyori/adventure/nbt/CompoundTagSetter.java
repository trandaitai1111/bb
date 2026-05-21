package ac.grim.grimac.shaded.kyori.adventure.nbt;

import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import java.util.Map;
import java.util.function.Consumer;

@ApiStatus.NonExtendable
public interface CompoundTagSetter<R> {
   @NotNull R put(final @NotNull String key, final @NotNull BinaryTag tag);

   @NotNull R put(final @NotNull CompoundBinaryTag tag);

   @NotNull R put(final @NotNull Map<String, ? extends BinaryTag> tags);

   default @NotNull R remove(final @NotNull String key) {
      return (R)this.remove(key, (Consumer)null);
   }

   @NotNull R remove(final @NotNull String key, final @Nullable Consumer<? super BinaryTag> removed);

   default @NotNull R putBoolean(final @NotNull String key, final boolean value) {
      return (R)this.put(key, value ? ByteBinaryTag.ONE : ByteBinaryTag.ZERO);
   }

   default @NotNull R putByte(final @NotNull String key, final byte value) {
      return (R)this.put(key, ByteBinaryTag.byteBinaryTag(value));
   }

   default @NotNull R putShort(final @NotNull String key, final short value) {
      return (R)this.put(key, ShortBinaryTag.shortBinaryTag(value));
   }

   default @NotNull R putInt(final @NotNull String key, final int value) {
      return (R)this.put(key, IntBinaryTag.intBinaryTag(value));
   }

   default @NotNull R putLong(final @NotNull String key, final long value) {
      return (R)this.put(key, LongBinaryTag.longBinaryTag(value));
   }

   default @NotNull R putFloat(final @NotNull String key, final float value) {
      return (R)this.put(key, FloatBinaryTag.floatBinaryTag(value));
   }

   default @NotNull R putDouble(final @NotNull String key, final double value) {
      return (R)this.put(key, DoubleBinaryTag.doubleBinaryTag(value));
   }

   default @NotNull R putByteArray(final @NotNull String key, final byte @NotNull [] value) {
      return (R)this.put(key, ByteArrayBinaryTag.byteArrayBinaryTag(value));
   }

   default @NotNull R putString(final @NotNull String key, final @NotNull String value) {
      return (R)this.put(key, StringBinaryTag.stringBinaryTag(value));
   }

   default @NotNull R putIntArray(final @NotNull String key, final int @NotNull [] value) {
      return (R)this.put(key, IntArrayBinaryTag.intArrayBinaryTag(value));
   }

   default @NotNull R putLongArray(final @NotNull String key, final long @NotNull [] value) {
      return (R)this.put(key, LongArrayBinaryTag.longArrayBinaryTag(value));
   }
}
