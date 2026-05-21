package ac.grim.grimac.shaded.kyori.adventure.nbt;

import ac.grim.grimac.shaded.jetbrains.annotations.Debug;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.kyori.examination.ExaminableProperty;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Stream;

@Debug.Renderer(
   text = "\"CompoundBinaryTag[length=\" + this.tags.size() + \"]\"",
   childrenArray = "this.tags.entrySet().toArray()",
   hasChildren = "!this.tags.isEmpty()"
)
final class CompoundBinaryTagImpl extends AbstractBinaryTag implements CompoundBinaryTag {
   static final CompoundBinaryTag EMPTY = new CompoundBinaryTagImpl(Collections.emptyMap());
   private final Map<String, BinaryTag> tags;
   private final int hashCode;

   CompoundBinaryTagImpl(final Map<String, BinaryTag> tags) {
      this.tags = Collections.unmodifiableMap(tags);
      this.hashCode = tags.hashCode();
   }

   public boolean contains(final @NotNull String key) {
      return this.tags.containsKey(key);
   }

   public boolean contains(final @NotNull String key, final @NotNull BinaryTagType<?> type) {
      BinaryTag tag = (BinaryTag)this.tags.get(Objects.requireNonNull(key, "key"));
      return tag != null && ((BinaryTagType)Objects.requireNonNull(type, "type")).test(tag.type());
   }

   public @NotNull Set<String> keySet() {
      return Collections.unmodifiableSet(this.tags.keySet());
   }

   public @Nullable BinaryTag get(final String key) {
      return (BinaryTag)this.tags.get(key);
   }

   public int size() {
      return this.tags.size();
   }

   public boolean isEmpty() {
      return this.tags.isEmpty();
   }

   public @NotNull CompoundBinaryTag put(final @NotNull String key, final @NotNull BinaryTag tag) {
      return this.edit((map) -> map.put(key, tag));
   }

   public @NotNull CompoundBinaryTag put(final @NotNull CompoundBinaryTag tag) {
      return this.edit((map) -> {
         for(String key : tag.keySet()) {
            map.put(key, tag.get(key));
         }

      });
   }

   public @NotNull CompoundBinaryTag put(final @NotNull Map<String, ? extends BinaryTag> tags) {
      return this.edit((map) -> map.putAll(tags));
   }

   public @NotNull CompoundBinaryTag remove(final @NotNull String key, final @Nullable Consumer<? super BinaryTag> removed) {
      return (CompoundBinaryTag)(!this.tags.containsKey(key) ? this : this.edit((map) -> {
         BinaryTag tag = (BinaryTag)map.remove(key);
         if (removed != null) {
            removed.accept(tag);
         }

      }));
   }

   public byte getByte(final @NotNull String key, final byte defaultValue) {
      return this.contains(key, BinaryTagTypes.BYTE) ? ((NumberBinaryTag)this.tags.get(key)).byteValue() : defaultValue;
   }

   public short getShort(final @NotNull String key, final short defaultValue) {
      return this.contains(key, BinaryTagTypes.SHORT) ? ((NumberBinaryTag)this.tags.get(key)).shortValue() : defaultValue;
   }

   public int getInt(final @NotNull String key, final int defaultValue) {
      return this.contains(key, BinaryTagTypes.INT) ? ((NumberBinaryTag)this.tags.get(key)).intValue() : defaultValue;
   }

   public long getLong(final @NotNull String key, final long defaultValue) {
      return this.contains(key, BinaryTagTypes.LONG) ? ((NumberBinaryTag)this.tags.get(key)).longValue() : defaultValue;
   }

   public float getFloat(final @NotNull String key, final float defaultValue) {
      return this.contains(key, BinaryTagTypes.FLOAT) ? ((NumberBinaryTag)this.tags.get(key)).floatValue() : defaultValue;
   }

   public double getDouble(final @NotNull String key, final double defaultValue) {
      return this.contains(key, BinaryTagTypes.DOUBLE) ? ((NumberBinaryTag)this.tags.get(key)).doubleValue() : defaultValue;
   }

   public byte @NotNull [] getByteArray(final @NotNull String key) {
      return this.contains(key, BinaryTagTypes.BYTE_ARRAY) ? ((ByteArrayBinaryTag)this.tags.get(key)).value() : new byte[0];
   }

   public byte @NotNull [] getByteArray(final @NotNull String key, final byte @NotNull [] defaultValue) {
      return this.contains(key, BinaryTagTypes.BYTE_ARRAY) ? ((ByteArrayBinaryTag)this.tags.get(key)).value() : defaultValue;
   }

   public @NotNull String getString(final @NotNull String key, final @NotNull String defaultValue) {
      return this.contains(key, BinaryTagTypes.STRING) ? ((StringBinaryTag)this.tags.get(key)).value() : defaultValue;
   }

   public @NotNull ListBinaryTag getList(final @NotNull String key, final @NotNull ListBinaryTag defaultValue) {
      return this.contains(key, BinaryTagTypes.LIST) ? (ListBinaryTag)this.tags.get(key) : defaultValue;
   }

   public @NotNull ListBinaryTag getList(final @NotNull String key, final @NotNull BinaryTagType<? extends BinaryTag> expectedType, final @NotNull ListBinaryTag defaultValue) {
      if (this.contains(key, BinaryTagTypes.LIST)) {
         ListBinaryTag tag = (ListBinaryTag)this.tags.get(key);
         if (expectedType.test(tag.elementType())) {
            return tag;
         }
      }

      return defaultValue;
   }

   public @NotNull CompoundBinaryTag getCompound(final @NotNull String key, final @NotNull CompoundBinaryTag defaultValue) {
      return this.contains(key, BinaryTagTypes.COMPOUND) ? (CompoundBinaryTag)this.tags.get(key) : defaultValue;
   }

   public int @NotNull [] getIntArray(final @NotNull String key) {
      return this.contains(key, BinaryTagTypes.INT_ARRAY) ? ((IntArrayBinaryTag)this.tags.get(key)).value() : new int[0];
   }

   public int @NotNull [] getIntArray(final @NotNull String key, final int @NotNull [] defaultValue) {
      return this.contains(key, BinaryTagTypes.INT_ARRAY) ? ((IntArrayBinaryTag)this.tags.get(key)).value() : defaultValue;
   }

   public long @NotNull [] getLongArray(final @NotNull String key) {
      return this.contains(key, BinaryTagTypes.LONG_ARRAY) ? ((LongArrayBinaryTag)this.tags.get(key)).value() : new long[0];
   }

   public long @NotNull [] getLongArray(final @NotNull String key, final long @NotNull [] defaultValue) {
      return this.contains(key, BinaryTagTypes.LONG_ARRAY) ? ((LongArrayBinaryTag)this.tags.get(key)).value() : defaultValue;
   }

   public Stream<Map.Entry<String, ? extends BinaryTag>> stream() {
      return this.tags.entrySet().stream();
   }

   private CompoundBinaryTag edit(final Consumer<Map<String, BinaryTag>> consumer) {
      Map<String, BinaryTag> tags = new HashMap(this.tags);
      consumer.accept(tags);
      return new CompoundBinaryTagImpl(new HashMap(tags));
   }

   public boolean equals(final Object that) {
      return this == that || that instanceof CompoundBinaryTagImpl && this.tags.equals(((CompoundBinaryTagImpl)that).tags);
   }

   public int hashCode() {
      return this.hashCode;
   }

   public @NotNull Stream<? extends ExaminableProperty> examinableProperties() {
      return Stream.of(ExaminableProperty.of("tags", (Object)this.tags));
   }

   public @NotNull Iterator<Map.Entry<String, ? extends BinaryTag>> iterator() {
      return this.tags.entrySet().iterator();
   }

   public void forEach(final @NotNull Consumer<? super Map.Entry<String, ? extends BinaryTag>> action) {
      this.tags.entrySet().forEach((Consumer)Objects.requireNonNull(action, "action"));
   }
}
