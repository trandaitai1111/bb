package ac.grim.grimac.shaded.kyori.adventure.nbt;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class BinaryTagTypes {
   public static final BinaryTagType<EndBinaryTag> END = BinaryTagType.<EndBinaryTag>register(EndBinaryTag.class, (byte)0, (input) -> EndBinaryTag.endBinaryTag(), (BinaryTagType.Writer)null);
   public static final BinaryTagType<ByteBinaryTag> BYTE = BinaryTagType.<ByteBinaryTag>registerNumeric(ByteBinaryTag.class, (byte)1, (input) -> ByteBinaryTag.byteBinaryTag(input.readByte()), (tag, output) -> output.writeByte(tag.value()));
   public static final BinaryTagType<ShortBinaryTag> SHORT = BinaryTagType.<ShortBinaryTag>registerNumeric(ShortBinaryTag.class, (byte)2, (input) -> ShortBinaryTag.shortBinaryTag(input.readShort()), (tag, output) -> output.writeShort(tag.value()));
   public static final BinaryTagType<IntBinaryTag> INT = BinaryTagType.<IntBinaryTag>registerNumeric(IntBinaryTag.class, (byte)3, (input) -> IntBinaryTag.intBinaryTag(input.readInt()), (tag, output) -> output.writeInt(tag.value()));
   public static final BinaryTagType<LongBinaryTag> LONG = BinaryTagType.<LongBinaryTag>registerNumeric(LongBinaryTag.class, (byte)4, (input) -> LongBinaryTag.longBinaryTag(input.readLong()), (tag, output) -> output.writeLong(tag.value()));
   public static final BinaryTagType<FloatBinaryTag> FLOAT = BinaryTagType.<FloatBinaryTag>registerNumeric(FloatBinaryTag.class, (byte)5, (input) -> FloatBinaryTag.floatBinaryTag(input.readFloat()), (tag, output) -> output.writeFloat(tag.value()));
   public static final BinaryTagType<DoubleBinaryTag> DOUBLE = BinaryTagType.<DoubleBinaryTag>registerNumeric(DoubleBinaryTag.class, (byte)6, (input) -> DoubleBinaryTag.doubleBinaryTag(input.readDouble()), (tag, output) -> output.writeDouble(tag.value()));
   public static final BinaryTagType<ByteArrayBinaryTag> BYTE_ARRAY = BinaryTagType.<ByteArrayBinaryTag>register(ByteArrayBinaryTag.class, (byte)7, (input) -> {
      int length = input.readInt();
      BinaryTagScope ignored = TrackingDataInput.enter(input, (long)length);

      ByteArrayBinaryTag var4;
      try {
         byte[] value = new byte[length];
         input.readFully(value);
         var4 = ByteArrayBinaryTag.byteArrayBinaryTag(value);
      } catch (Throwable var6) {
         if (ignored != null) {
            try {
               ignored.close();
            } catch (Throwable var5) {
               var6.addSuppressed(var5);
            }
         }

         throw var6;
      }

      if (ignored != null) {
         ignored.close();
      }

      return var4;
   }, (tag, output) -> {
      byte[] value = ByteArrayBinaryTagImpl.value(tag);
      output.writeInt(value.length);
      output.write(value);
   });
   public static final BinaryTagType<StringBinaryTag> STRING = BinaryTagType.<StringBinaryTag>register(StringBinaryTag.class, (byte)8, (input) -> StringBinaryTag.stringBinaryTag(input.readUTF()), (tag, output) -> output.writeUTF(tag.value()));
   public static final BinaryTagType<ListBinaryTag> LIST = BinaryTagType.<ListBinaryTag>register(ListBinaryTag.class, (byte)9, (input) -> {
      BinaryTagType<? extends BinaryTag> type = BinaryTagType.binaryTagType(input.readByte());
      int length = input.readInt();
      BinaryTagScope ignored = TrackingDataInput.enter(input, (long)length * 8L);

      ListBinaryTag var8;
      try {
         List<BinaryTag> tags = new ArrayList(length);

         for(int i = 0; i < length; ++i) {
            tags.add(type.read(input));
         }

         var8 = ListBinaryTag.listBinaryTag(type, tags);
      } catch (Throwable var7) {
         if (ignored != null) {
            try {
               ignored.close();
            } catch (Throwable var6) {
               var7.addSuppressed(var6);
            }
         }

         throw var7;
      }

      if (ignored != null) {
         ignored.close();
      }

      return var8;
   }, (rawTag, output) -> {
      ListBinaryTag tag = rawTag.wrapHeterogeneity();
      output.writeByte(tag.elementType().id());
      int size = tag.size();
      output.writeInt(size);

      for(BinaryTag item : tag) {
         BinaryTagType.writeUntyped(item.type(), item, output);
      }

   });
   public static final BinaryTagType<CompoundBinaryTag> COMPOUND = BinaryTagType.<CompoundBinaryTag>register(CompoundBinaryTag.class, (byte)10, (input) -> {
      BinaryTagScope ignored = TrackingDataInput.enter(input);

      CompoundBinaryTagImpl var8;
      try {
         Map<String, BinaryTag> tags = new HashMap();

         BinaryTagType<? extends BinaryTag> type;
         while((type = BinaryTagType.binaryTagType(input.readByte())) != END) {
            String key = input.readUTF();
            BinaryTag tag = type.read(input);
            tags.put(key, tag);
         }

         var8 = new CompoundBinaryTagImpl(tags);
      } catch (Throwable var7) {
         if (ignored != null) {
            try {
               ignored.close();
            } catch (Throwable var6) {
               var7.addSuppressed(var6);
            }
         }

         throw var7;
      }

      if (ignored != null) {
         ignored.close();
      }

      return var8;
   }, (tag, output) -> {
      for(Map.Entry<String, ? extends BinaryTag> entry : tag) {
         BinaryTag value = (BinaryTag)entry.getValue();
         if (value != null) {
            BinaryTagType<? extends BinaryTag> type = value.type();
            output.writeByte(type.id());
            if (type != END) {
               output.writeUTF((String)entry.getKey());
               BinaryTagType.writeUntyped(type, value, output);
            }
         }
      }

      output.writeByte(END.id());
   });
   public static final BinaryTagType<IntArrayBinaryTag> INT_ARRAY = BinaryTagType.<IntArrayBinaryTag>register(IntArrayBinaryTag.class, (byte)11, (input) -> {
      int length = input.readInt();
      BinaryTagScope ignored = TrackingDataInput.enter(input, (long)length * 4L);

      IntArrayBinaryTag var7;
      try {
         int[] value = new int[length];

         for(int i = 0; i < length; ++i) {
            value[i] = input.readInt();
         }

         var7 = IntArrayBinaryTag.intArrayBinaryTag(value);
      } catch (Throwable var6) {
         if (ignored != null) {
            try {
               ignored.close();
            } catch (Throwable var5) {
               var6.addSuppressed(var5);
            }
         }

         throw var6;
      }

      if (ignored != null) {
         ignored.close();
      }

      return var7;
   }, (tag, output) -> {
      int[] value = IntArrayBinaryTagImpl.value(tag);
      int length = value.length;
      output.writeInt(length);

      for(int i = 0; i < length; ++i) {
         output.writeInt(value[i]);
      }

   });
   public static final BinaryTagType<LongArrayBinaryTag> LONG_ARRAY = BinaryTagType.<LongArrayBinaryTag>register(LongArrayBinaryTag.class, (byte)12, (input) -> {
      int length = input.readInt();
      BinaryTagScope ignored = TrackingDataInput.enter(input, (long)length * 8L);

      LongArrayBinaryTag var7;
      try {
         long[] value = new long[length];

         for(int i = 0; i < length; ++i) {
            value[i] = input.readLong();
         }

         var7 = LongArrayBinaryTag.longArrayBinaryTag(value);
      } catch (Throwable var6) {
         if (ignored != null) {
            try {
               ignored.close();
            } catch (Throwable var5) {
               var6.addSuppressed(var5);
            }
         }

         throw var6;
      }

      if (ignored != null) {
         ignored.close();
      }

      return var7;
   }, (tag, output) -> {
      long[] value = LongArrayBinaryTagImpl.value(tag);
      int length = value.length;
      output.writeInt(length);

      for(int i = 0; i < length; ++i) {
         output.writeLong(value[i]);
      }

   });
   public static final BinaryTagType<BinaryTag> LIST_WILDCARD = new BinaryTagType.Impl<BinaryTag>(BinaryTag.class, (byte)127, (input) -> {
      throw new IllegalArgumentException("Unable to read values of placeholder type. This tag type exists only to indicate heterogeneous lists");
   }, (tag, output) -> {
      throw new IllegalArgumentException("Unable to write values of placeholder type. This tag type exists only to indicate heterogeneous lists");
   });

   private BinaryTagTypes() {
   }
}
