package ac.grim.grimac.shaded.kyori.adventure.nbt;

import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.Contract;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.jetbrains.annotations.Range;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collector;
import java.util.stream.Stream;

@ApiStatus.NonExtendable
public interface ListBinaryTag extends ListTagSetter<ListBinaryTag, BinaryTag>, BinaryTag, Iterable<BinaryTag> {
   static @NotNull ListBinaryTag empty() {
      return ListBinaryTagImpl.EMPTY;
   }

   static @NotNull ListBinaryTag from(final @NotNull Iterable<? extends BinaryTag> tags) {
      return ((Builder)builder().add(tags)).build();
   }

   static @NotNull Builder<BinaryTag> builder() {
      return new ListTagBuilder<BinaryTag>(false);
   }

   static @NotNull Builder<BinaryTag> builder(final @Range(
   from = 0L,
   to = 2147483647L
) int initialCapacity) {
      return new ListTagBuilder<BinaryTag>(false, initialCapacity);
   }

   static @NotNull Builder<BinaryTag> heterogeneousListBinaryTag() {
      return new ListTagBuilder<BinaryTag>(true);
   }

   static @NotNull Builder<BinaryTag> heterogeneousListBinaryTag(final @Range(
   from = 0L,
   to = 2147483647L
) int initialCapacity) {
      return new ListTagBuilder<BinaryTag>(true, initialCapacity);
   }

   static <T extends BinaryTag> @NotNull Builder<T> builder(final @NotNull BinaryTagType<T> type) {
      if (type == BinaryTagTypes.END) {
         throw new IllegalArgumentException("Cannot create a list of " + BinaryTagTypes.END);
      } else {
         return new ListTagBuilder<T>(false, type);
      }
   }

   static <T extends BinaryTag> @NotNull Builder<T> builder(final @NotNull BinaryTagType<T> type, final @Range(
   from = 0L,
   to = 2147483647L
) int initialCapacity) {
      if (type == BinaryTagTypes.END) {
         throw new IllegalArgumentException("Cannot create a list of " + BinaryTagTypes.END);
      } else {
         return new ListTagBuilder<T>(false, type, initialCapacity);
      }
   }

   static @NotNull ListBinaryTag listBinaryTag(final @NotNull BinaryTagType<? extends BinaryTag> type, final @NotNull List<BinaryTag> tags) {
      if (tags.isEmpty()) {
         return empty();
      } else if (type == BinaryTagTypes.END) {
         throw new IllegalArgumentException("Cannot create a list of " + BinaryTagTypes.END);
      } else {
         ListBinaryTagImpl.validateTagType(tags, type == BinaryTagTypes.LIST_WILDCARD);
         return new ListBinaryTagImpl(type, type == BinaryTagTypes.LIST_WILDCARD, new ArrayList(tags));
      }
   }

   /** @deprecated */
   @Deprecated
   @ApiStatus.ScheduledForRemoval(
      inVersion = "5.0.0"
   )
   static @NotNull ListBinaryTag of(final @NotNull BinaryTagType<? extends BinaryTag> type, final @NotNull List<BinaryTag> tags) {
      return listBinaryTag(type, tags);
   }

   static @NotNull Collector<BinaryTag, ?, ListBinaryTag> toListTag() {
      return toListTag((ListBinaryTag)null);
   }

   static @NotNull Collector<BinaryTag, ?, ListBinaryTag> toListTag(final @Nullable ListBinaryTag initial) {
      return Collector.of(initial == null ? ListBinaryTag::builder : () -> (Builder)builder().add(initial), ListTagSetter::add, (l, r) -> (Builder)l.add(r.build()), Builder::build);
   }

   default @NotNull BinaryTagType<ListBinaryTag> type() {
      return BinaryTagTypes.LIST;
   }

   /** @deprecated */
   @Deprecated
   default @NotNull BinaryTagType<? extends BinaryTag> listType() {
      return this.elementType();
   }

   @NotNull BinaryTagType<? extends BinaryTag> elementType();

   int size();

   boolean isEmpty();

   @NotNull BinaryTag get(final @Range(
   from = 0L,
   to = 2147483647L
) int index);

   @NotNull ListBinaryTag set(final int index, final @NotNull BinaryTag tag, final @Nullable Consumer<? super BinaryTag> removed);

   @NotNull ListBinaryTag remove(final int index, final @Nullable Consumer<? super BinaryTag> removed);

   default byte getByte(final @Range(
   from = 0L,
   to = 2147483647L
) int index) {
      return this.getByte(index, (byte)0);
   }

   default byte getByte(final @Range(
   from = 0L,
   to = 2147483647L
) int index, final byte defaultValue) {
      BinaryTag tag = this.get(index);
      return tag.type().numeric() ? ((NumberBinaryTag)tag).byteValue() : defaultValue;
   }

   default short getShort(final @Range(
   from = 0L,
   to = 2147483647L
) int index) {
      return this.getShort(index, (short)0);
   }

   default short getShort(final @Range(
   from = 0L,
   to = 2147483647L
) int index, final short defaultValue) {
      BinaryTag tag = this.get(index);
      return tag.type().numeric() ? ((NumberBinaryTag)tag).shortValue() : defaultValue;
   }

   default int getInt(final @Range(
   from = 0L,
   to = 2147483647L
) int index) {
      return this.getInt(index, 0);
   }

   default int getInt(final @Range(
   from = 0L,
   to = 2147483647L
) int index, final int defaultValue) {
      BinaryTag tag = this.get(index);
      return tag.type().numeric() ? ((NumberBinaryTag)tag).intValue() : defaultValue;
   }

   default long getLong(final @Range(
   from = 0L,
   to = 2147483647L
) int index) {
      return this.getLong(index, 0L);
   }

   default long getLong(final @Range(
   from = 0L,
   to = 2147483647L
) int index, final long defaultValue) {
      BinaryTag tag = this.get(index);
      return tag.type().numeric() ? ((NumberBinaryTag)tag).longValue() : defaultValue;
   }

   default float getFloat(final @Range(
   from = 0L,
   to = 2147483647L
) int index) {
      return this.getFloat(index, 0.0F);
   }

   default float getFloat(final @Range(
   from = 0L,
   to = 2147483647L
) int index, final float defaultValue) {
      BinaryTag tag = this.get(index);
      return tag.type().numeric() ? ((NumberBinaryTag)tag).floatValue() : defaultValue;
   }

   default double getDouble(final @Range(
   from = 0L,
   to = 2147483647L
) int index) {
      return this.getDouble(index, (double)0.0F);
   }

   default double getDouble(final @Range(
   from = 0L,
   to = 2147483647L
) int index, final double defaultValue) {
      BinaryTag tag = this.get(index);
      return tag.type().numeric() ? ((NumberBinaryTag)tag).doubleValue() : defaultValue;
   }

   default byte @NotNull [] getByteArray(final @Range(
   from = 0L,
   to = 2147483647L
) int index) {
      BinaryTag tag = this.get(index);
      return tag.type() == BinaryTagTypes.BYTE_ARRAY ? ((ByteArrayBinaryTag)tag).value() : new byte[0];
   }

   @Contract("_, !null -> !null")
   default byte @Nullable [] getByteArray(final @Range(
   from = 0L,
   to = 2147483647L
) int index, final byte @Nullable [] defaultValue) {
      BinaryTag tag = this.get(index);
      return tag.type() == BinaryTagTypes.BYTE_ARRAY ? ((ByteArrayBinaryTag)tag).value() : defaultValue;
   }

   default @NotNull String getString(final @Range(
   from = 0L,
   to = 2147483647L
) int index) {
      return this.getString(index, "");
   }

   @Contract("_, !null -> !null")
   default @Nullable String getString(final @Range(
   from = 0L,
   to = 2147483647L
) int index, final @Nullable String defaultValue) {
      BinaryTag tag = this.get(index);
      return tag.type() == BinaryTagTypes.STRING ? ((StringBinaryTag)tag).value() : defaultValue;
   }

   default @NotNull ListBinaryTag getList(final @Range(
   from = 0L,
   to = 2147483647L
) int index) {
      return this.getList(index, (BinaryTagType)null, empty());
   }

   default @NotNull ListBinaryTag getList(final @Range(
   from = 0L,
   to = 2147483647L
) int index, final @Nullable BinaryTagType<?> elementType) {
      return this.getList(index, elementType, empty());
   }

   @Contract("_, !null -> !null")
   default @Nullable ListBinaryTag getList(final @Range(
   from = 0L,
   to = 2147483647L
) int index, final @Nullable ListBinaryTag defaultValue) {
      return this.getList(index, (BinaryTagType)null, defaultValue);
   }

   @Contract("_, _, !null -> !null")
   default @Nullable ListBinaryTag getList(final @Range(
   from = 0L,
   to = 2147483647L
) int index, final @Nullable BinaryTagType<?> elementType, final @Nullable ListBinaryTag defaultValue) {
      BinaryTag tag = this.get(index);
      if (tag.type() == BinaryTagTypes.LIST) {
         ListBinaryTag list = (ListBinaryTag)tag;
         if (elementType == null || list.elementType() == elementType) {
            return list;
         }
      }

      return defaultValue;
   }

   default @NotNull CompoundBinaryTag getCompound(final @Range(
   from = 0L,
   to = 2147483647L
) int index) {
      return this.getCompound(index, CompoundBinaryTag.empty());
   }

   @Contract("_, !null -> !null")
   default @Nullable CompoundBinaryTag getCompound(final @Range(
   from = 0L,
   to = 2147483647L
) int index, final @Nullable CompoundBinaryTag defaultValue) {
      BinaryTag tag = this.get(index);
      return tag.type() == BinaryTagTypes.COMPOUND ? (CompoundBinaryTag)tag : defaultValue;
   }

   default int @NotNull [] getIntArray(final @Range(
   from = 0L,
   to = 2147483647L
) int index) {
      BinaryTag tag = this.get(index);
      return tag.type() == BinaryTagTypes.INT_ARRAY ? ((IntArrayBinaryTag)tag).value() : new int[0];
   }

   @Contract("_, !null -> !null")
   default int @Nullable [] getIntArray(final @Range(
   from = 0L,
   to = 2147483647L
) int index, final int @Nullable [] defaultValue) {
      BinaryTag tag = this.get(index);
      return tag.type() == BinaryTagTypes.INT_ARRAY ? ((IntArrayBinaryTag)tag).value() : defaultValue;
   }

   default long @NotNull [] getLongArray(final @Range(
   from = 0L,
   to = 2147483647L
) int index) {
      BinaryTag tag = this.get(index);
      return tag.type() == BinaryTagTypes.LONG_ARRAY ? ((LongArrayBinaryTag)tag).value() : new long[0];
   }

   @Contract("_, !null -> !null")
   default long @Nullable [] getLongArray(final @Range(
   from = 0L,
   to = 2147483647L
) int index, final long @Nullable [] defaultValue) {
      BinaryTag tag = this.get(index);
      return tag.type() == BinaryTagTypes.LONG_ARRAY ? ((LongArrayBinaryTag)tag).value() : defaultValue;
   }

   @NotNull Stream<BinaryTag> stream();

   @NotNull ListBinaryTag unwrapHeterogeneity();

   @NotNull ListBinaryTag wrapHeterogeneity();

   @ApiStatus.NonExtendable
   public interface Builder<T extends BinaryTag> extends ListTagSetter<Builder<T>, T> {
      @NotNull ListBinaryTag build();
   }
}
