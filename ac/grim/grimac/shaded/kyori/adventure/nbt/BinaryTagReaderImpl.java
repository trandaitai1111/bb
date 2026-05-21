package ac.grim.grimac.shaded.kyori.adventure.nbt;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import java.io.BufferedInputStream;
import java.io.DataInput;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.AbstractMap;
import java.util.Map;

final class BinaryTagReaderImpl implements BinaryTagIO.Reader {
   private final long maxBytes;
   static final BinaryTagIO.Reader UNLIMITED = new BinaryTagReaderImpl(-1L);
   static final BinaryTagIO.Reader DEFAULT_LIMIT = new BinaryTagReaderImpl(131082L);

   BinaryTagReaderImpl(final long maxBytes) {
      this.maxBytes = maxBytes;
   }

   public @NotNull CompoundBinaryTag read(final @NotNull Path path, final BinaryTagIO.@NotNull Compression compression) throws IOException {
      InputStream is = Files.newInputStream(path);

      CompoundBinaryTag var4;
      try {
         var4 = this.read(is, compression);
      } catch (Throwable var7) {
         if (is != null) {
            try {
               is.close();
            } catch (Throwable var6) {
               var7.addSuppressed(var6);
            }
         }

         throw var7;
      }

      if (is != null) {
         is.close();
      }

      return var4;
   }

   public @NotNull CompoundBinaryTag read(final @NotNull InputStream input, final BinaryTagIO.@NotNull Compression compression) throws IOException {
      DataInputStream dis = new DataInputStream(new BufferedInputStream(compression.decompress(IOStreamUtil.closeShield(input))));

      CompoundBinaryTag var4;
      try {
         var4 = this.read(dis);
      } catch (Throwable var7) {
         try {
            dis.close();
         } catch (Throwable var6) {
            var7.addSuppressed(var6);
         }

         throw var7;
      }

      dis.close();
      return var4;
   }

   public @NotNull CompoundBinaryTag read(final @NotNull DataInput input) throws IOException {
      return this.read(input, true);
   }

   private @NotNull CompoundBinaryTag read(@NotNull DataInput input, final boolean named) throws IOException {
      if (!(input instanceof TrackingDataInput)) {
         input = new TrackingDataInput(input, this.maxBytes);
      }

      BinaryTagType<? extends BinaryTag> type = BinaryTagType.binaryTagType(input.readByte());
      requireCompound(type);
      if (named) {
         input.skipBytes(input.readUnsignedShort());
      }

      return BinaryTagTypes.COMPOUND.read(input);
   }

   public @NotNull CompoundBinaryTag readNameless(final @NotNull Path path, final BinaryTagIO.@NotNull Compression compression) throws IOException {
      InputStream is = Files.newInputStream(path);

      CompoundBinaryTag var4;
      try {
         var4 = this.readNameless(is, compression);
      } catch (Throwable var7) {
         if (is != null) {
            try {
               is.close();
            } catch (Throwable var6) {
               var7.addSuppressed(var6);
            }
         }

         throw var7;
      }

      if (is != null) {
         is.close();
      }

      return var4;
   }

   public @NotNull CompoundBinaryTag readNameless(final @NotNull InputStream input, final BinaryTagIO.@NotNull Compression compression) throws IOException {
      DataInputStream dis = new DataInputStream(new BufferedInputStream(compression.decompress(IOStreamUtil.closeShield(input))));

      CompoundBinaryTag var4;
      try {
         var4 = this.readNameless(dis);
      } catch (Throwable var7) {
         try {
            dis.close();
         } catch (Throwable var6) {
            var7.addSuppressed(var6);
         }

         throw var7;
      }

      dis.close();
      return var4;
   }

   public @NotNull CompoundBinaryTag readNameless(final @NotNull DataInput input) throws IOException {
      return this.read(input, false);
   }

   public Map.@NotNull Entry<String, CompoundBinaryTag> readNamed(final @NotNull Path path, final BinaryTagIO.@NotNull Compression compression) throws IOException {
      InputStream is = Files.newInputStream(path);

      Map.Entry var4;
      try {
         var4 = this.readNamed(is, compression);
      } catch (Throwable var7) {
         if (is != null) {
            try {
               is.close();
            } catch (Throwable var6) {
               var7.addSuppressed(var6);
            }
         }

         throw var7;
      }

      if (is != null) {
         is.close();
      }

      return var4;
   }

   public Map.@NotNull Entry<String, CompoundBinaryTag> readNamed(final @NotNull InputStream input, final BinaryTagIO.@NotNull Compression compression) throws IOException {
      DataInputStream dis = new DataInputStream(new BufferedInputStream(compression.decompress(IOStreamUtil.closeShield(input))));

      Map.Entry var4;
      try {
         var4 = this.readNamed(dis);
      } catch (Throwable var7) {
         try {
            dis.close();
         } catch (Throwable var6) {
            var7.addSuppressed(var6);
         }

         throw var7;
      }

      dis.close();
      return var4;
   }

   public Map.@NotNull Entry<String, CompoundBinaryTag> readNamed(final @NotNull DataInput input) throws IOException {
      BinaryTagType<? extends BinaryTag> type = BinaryTagType.binaryTagType(input.readByte());
      requireCompound(type);
      String name = input.readUTF();
      return new AbstractMap.SimpleImmutableEntry(name, BinaryTagTypes.COMPOUND.read(input));
   }

   private static void requireCompound(final BinaryTagType<? extends BinaryTag> type) throws IOException {
      if (type != BinaryTagTypes.COMPOUND) {
         throw new IOException(String.format("Expected root tag to be a %s, was %s", BinaryTagTypes.COMPOUND, type));
      }
   }
}
