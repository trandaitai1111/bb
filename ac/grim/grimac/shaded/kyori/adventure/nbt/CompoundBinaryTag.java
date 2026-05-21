package ac.grim.grimac.shaded.kyori.adventure.nbt;

import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.Contract;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.jetbrains.annotations.Range;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collector;
import java.util.stream.Stream;
import java.util.stream.Collector.Characteristics;

@ApiStatus.NonExtendable
public interface CompoundBinaryTag extends BinaryTag, CompoundTagSetter<CompoundBinaryTag>, Iterable<Map.Entry<String, ? extends BinaryTag>> {
   static @NotNull CompoundBinaryTag empty() {
      return CompoundBinaryTagImpl.EMPTY;
   }

   static @NotNull CompoundBinaryTag from(final @NotNull Map<String, ? extends BinaryTag> tags) {
      return (CompoundBinaryTag)(tags.isEmpty() ? empty() : new CompoundBinaryTagImpl(new HashMap(tags)));
   }

   static @NotNull Collector<Map.Entry<String, ? extends BinaryTag>, ?, CompoundBinaryTag> toCompoundTag() {
      return toCompoundTag(Map.Entry::getKey, Map.Entry::getValue);
   }

   static <T> @NotNull Collector<T, ?, CompoundBinaryTag> toCompoundTag(final @NotNull Function<T, String> keyLens, final @NotNull Function<T, ? extends BinaryTag> valueLens) {
      Objects.requireNonNull(keyLens, "keyLens");
      Objects.requireNonNull(valueLens, "valueLens");
      return Collector.of(CompoundBinaryTag::builder, (b, ent) -> b.put((String)keyLens.apply(ent), (BinaryTag)valueLens.apply(ent)), (l, r) -> (Builder)l.put(r.build()), Builder::build, Characteristics.UNORDERED);
   }

   static @NotNull Collector<Map.Entry<String, ? extends BinaryTag>, ?, CompoundBinaryTag> toCompoundTag(final @NotNull CompoundBinaryTag initial) {
      return toCompoundTag(initial, Map.Entry::getKey, Map.Entry::getValue);
   }

   static <T> @NotNull Collector<T, ?, CompoundBinaryTag> toCompoundTag(final @NotNull CompoundBinaryTag initial, final @NotNull Function<T, String> keyLens, final @NotNull Function<T, ? extends BinaryTag> valueLens) {
      Objects.requireNonNull(initial, "initial");
      Objects.requireNonNull(keyLens, "keyLens");
      Objects.requireNonNull(valueLens, "valueLens");
      return Collector.of(() -> (Builder)builder().put(initial), (b, ent) -> b.put((String)keyLens.apply(ent), (BinaryTag)valueLens.apply(ent)), (l, r) -> (Builder)l.put(r.build()), Builder::build, Characteristics.UNORDERED);
   }

   static @NotNull Builder builder() {
      return new CompoundTagBuilder();
   }

   static @NotNull Builder builder(final @Range(
   from = 0L,
   to = 2147483647L
) int initialCapacity) {
      return new CompoundTagBuilder(initialCapacity);
   }

   default @NotNull BinaryTagType<CompoundBinaryTag> type() {
      return BinaryTagTypes.COMPOUND;
   }

   boolean contains(final @NotNull String key);

   boolean contains(final @NotNull String key, final @NotNull BinaryTagType<?> type);

   @NotNull Set<String> keySet();

   @Nullable BinaryTag get(final String key);

   int size();

   boolean isEmpty();

   default boolean getBoolean(final @NotNull String key) {
      return this.getBoolean(key, false);
   }

   default boolean getBoolean(final @NotNull String key, final boolean defaultValue) {
      BinaryTag tag = this.get(key);
      if (tag instanceof ByteBinaryTag) {
         return ((ByteBinaryTag)tag).value() != 0;
      } else {
         return defaultValue;
      }
   }

   default byte getByte(final @NotNull String key) {
      return this.getByte(key, (byte)0);
   }

   byte getByte(final @NotNull String key, final byte defaultValue);

   default short getShort(final @NotNull String key) {
      return this.getShort(key, (short)0);
   }

   short getShort(final @NotNull String key, final short defaultValue);

   default int getInt(final @NotNull String key) {
      return this.getInt(key, 0);
   }

   int getInt(final @NotNull String key, final int defaultValue);

   default long getLong(final @NotNull String key) {
      return this.getLong(key, 0L);
   }

   long getLong(final @NotNull String key, final long defaultValue);

   default float getFloat(final @NotNull String key) {
      return this.getFloat(key, 0.0F);
   }

   float getFloat(final @NotNull String key, final float defaultValue);

   default double getDouble(final @NotNull String key) {
      return this.getDouble(key, (double)0.0F);
   }

   double getDouble(final @NotNull String key, final double defaultValue);

   byte @NotNull [] getByteArray(final @NotNull String key);

   @Contract("_, !null -> !null")
   byte @Nullable [] getByteArray(final @NotNull String key, final byte @Nullable [] defaultValue);

   default @NotNull String getString(final @NotNull String key) {
      return this.getString(key, "");
   }

   @Contract("_, !null -> !null")
   @Nullable String getString(final @NotNull String key, final @Nullable String defaultValue);

   default @NotNull ListBinaryTag getList(final @NotNull String key) {
      return this.getList(key, ListBinaryTag.empty());
   }

   @Contract("_, !null -> !null")
   @Nullable ListBinaryTag getList(final @NotNull String key, final @Nullable ListBinaryTag defaultValue);

   default @NotNull ListBinaryTag getList(final @NotNull String key, final @NotNull BinaryTagType<? extends BinaryTag> expectedType) {
      return this.getList(key, expectedType, ListBinaryTag.empty());
   }

   @Contract("_, _, !null -> !null")
   @Nullable ListBinaryTag getList(final @NotNull String key, final @NotNull BinaryTagType<? extends BinaryTag> expectedType, final @Nullable ListBinaryTag defaultValue);

   default @NotNull CompoundBinaryTag getCompound(final @NotNull String key) {
      return this.getCompound(key, empty());
   }

   @Contract("_, !null -> !null")
   @Nullable CompoundBinaryTag getCompound(final @NotNull String key, final @Nullable CompoundBinaryTag defaultValue);

   int @NotNull [] getIntArray(final @NotNull String key);

   @Contract("_, !null -> !null")
   int @Nullable [] getIntArray(final @NotNull String key, final int @Nullable [] defaultValue);

   long @NotNull [] getLongArray(final @NotNull String key);

   @Contract("_, !null -> !null")
   long @Nullable [] getLongArray(final @NotNull String key, final long @Nullable [] defaultValue);

   Stream<Map.Entry<String, ? extends BinaryTag>> stream();

   public interface Builder extends CompoundTagSetter<Builder> {
      @NotNull CompoundBinaryTag build();
   }
}
