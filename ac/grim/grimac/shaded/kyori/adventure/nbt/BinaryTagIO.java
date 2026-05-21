package ac.grim.grimac.shaded.kyori.adventure.nbt;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Path;
import java.util.Map;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;
import java.util.zip.InflaterInputStream;

public final class BinaryTagIO {
   private BinaryTagIO() {
   }

   public static @NotNull Reader unlimitedReader() {
      return BinaryTagReaderImpl.UNLIMITED;
   }

   public static @NotNull Reader reader() {
      return BinaryTagReaderImpl.DEFAULT_LIMIT;
   }

   public static @NotNull Reader reader(final long sizeLimitBytes) {
      if (sizeLimitBytes <= 0L) {
         throw new IllegalArgumentException("The size limit must be greater than zero");
      } else {
         return new BinaryTagReaderImpl(sizeLimitBytes);
      }
   }

   public static @NotNull Writer writer() {
      return BinaryTagWriterImpl.INSTANCE;
   }

   /** @deprecated */
   @Deprecated
   public static @NotNull CompoundBinaryTag readPath(final @NotNull Path path) throws IOException {
      return reader().read(path);
   }

   /** @deprecated */
   @Deprecated
   public static @NotNull CompoundBinaryTag readInputStream(final @NotNull InputStream input) throws IOException {
      return reader().read(input);
   }

   /** @deprecated */
   @Deprecated
   public static @NotNull CompoundBinaryTag readCompressedPath(final @NotNull Path path) throws IOException {
      return reader().read(path, BinaryTagIO.Compression.GZIP);
   }

   /** @deprecated */
   @Deprecated
   public static @NotNull CompoundBinaryTag readCompressedInputStream(final @NotNull InputStream input) throws IOException {
      return reader().read(input, BinaryTagIO.Compression.GZIP);
   }

   /** @deprecated */
   @Deprecated
   public static @NotNull CompoundBinaryTag readDataInput(final @NotNull DataInput input) throws IOException {
      return reader().read(input);
   }

   /** @deprecated */
   @Deprecated
   public static void writePath(final @NotNull CompoundBinaryTag tag, final @NotNull Path path) throws IOException {
      writer().write(tag, path);
   }

   /** @deprecated */
   @Deprecated
   public static void writeOutputStream(final @NotNull CompoundBinaryTag tag, final @NotNull OutputStream output) throws IOException {
      writer().write(tag, output);
   }

   /** @deprecated */
   @Deprecated
   public static void writeCompressedPath(final @NotNull CompoundBinaryTag tag, final @NotNull Path path) throws IOException {
      writer().write(tag, path, BinaryTagIO.Compression.GZIP);
   }

   /** @deprecated */
   @Deprecated
   public static void writeCompressedOutputStream(final @NotNull CompoundBinaryTag tag, final @NotNull OutputStream output) throws IOException {
      writer().write(tag, output, BinaryTagIO.Compression.GZIP);
   }

   /** @deprecated */
   @Deprecated
   public static void writeDataOutput(final @NotNull CompoundBinaryTag tag, final @NotNull DataOutput output) throws IOException {
      writer().write(tag, output);
   }

   static {
      BinaryTagTypes.COMPOUND.id();
   }

   public interface Reader {
      default @NotNull CompoundBinaryTag read(final @NotNull Path path) throws IOException {
         return this.read(path, BinaryTagIO.Compression.NONE);
      }

      @NotNull CompoundBinaryTag read(final @NotNull Path path, final @NotNull Compression compression) throws IOException;

      default @NotNull CompoundBinaryTag read(final @NotNull InputStream input) throws IOException {
         return this.read(input, BinaryTagIO.Compression.NONE);
      }

      @NotNull CompoundBinaryTag read(final @NotNull InputStream input, final @NotNull Compression compression) throws IOException;

      @NotNull CompoundBinaryTag read(final @NotNull DataInput input) throws IOException;

      default @NotNull CompoundBinaryTag readNameless(final @NotNull Path path) throws IOException {
         return this.readNameless(path, BinaryTagIO.Compression.NONE);
      }

      @NotNull CompoundBinaryTag readNameless(final @NotNull Path path, final @NotNull Compression compression) throws IOException;

      default @NotNull CompoundBinaryTag readNameless(final @NotNull InputStream input) throws IOException {
         return this.readNameless(input, BinaryTagIO.Compression.NONE);
      }

      @NotNull CompoundBinaryTag readNameless(final @NotNull InputStream input, final @NotNull Compression compression) throws IOException;

      @NotNull CompoundBinaryTag readNameless(final @NotNull DataInput input) throws IOException;

      default Map.@NotNull Entry<String, CompoundBinaryTag> readNamed(final @NotNull Path path) throws IOException {
         return this.readNamed(path, BinaryTagIO.Compression.NONE);
      }

      Map.@NotNull Entry<String, CompoundBinaryTag> readNamed(final @NotNull Path path, final @NotNull Compression compression) throws IOException;

      default Map.@NotNull Entry<String, CompoundBinaryTag> readNamed(final @NotNull InputStream input) throws IOException {
         return this.readNamed(input, BinaryTagIO.Compression.NONE);
      }

      Map.@NotNull Entry<String, CompoundBinaryTag> readNamed(final @NotNull InputStream input, final @NotNull Compression compression) throws IOException;

      Map.@NotNull Entry<String, CompoundBinaryTag> readNamed(final @NotNull DataInput input) throws IOException;
   }

   public interface Writer {
      default void write(final @NotNull CompoundBinaryTag tag, final @NotNull Path path) throws IOException {
         this.write(tag, path, BinaryTagIO.Compression.NONE);
      }

      void write(final @NotNull CompoundBinaryTag tag, final @NotNull Path path, final @NotNull Compression compression) throws IOException;

      default void write(final @NotNull CompoundBinaryTag tag, final @NotNull OutputStream output) throws IOException {
         this.write(tag, output, BinaryTagIO.Compression.NONE);
      }

      void write(final @NotNull CompoundBinaryTag tag, final @NotNull OutputStream output, final @NotNull Compression compression) throws IOException;

      void write(final @NotNull CompoundBinaryTag tag, final @NotNull DataOutput output) throws IOException;

      default void writeNameless(final @NotNull CompoundBinaryTag tag, final @NotNull Path path) throws IOException {
         this.writeNameless(tag, path, BinaryTagIO.Compression.NONE);
      }

      void writeNameless(final @NotNull CompoundBinaryTag tag, final @NotNull Path path, final @NotNull Compression compression) throws IOException;

      default void writeNameless(final @NotNull CompoundBinaryTag tag, final @NotNull OutputStream output) throws IOException {
         this.writeNameless(tag, output, BinaryTagIO.Compression.NONE);
      }

      void writeNameless(final @NotNull CompoundBinaryTag tag, final @NotNull OutputStream output, final @NotNull Compression compression) throws IOException;

      void writeNameless(final @NotNull CompoundBinaryTag tag, final @NotNull DataOutput output) throws IOException;

      default void writeNamed(final Map.@NotNull Entry<String, CompoundBinaryTag> tag, final @NotNull Path path) throws IOException {
         this.writeNamed(tag, path, BinaryTagIO.Compression.NONE);
      }

      void writeNamed(final Map.@NotNull Entry<String, CompoundBinaryTag> tag, final @NotNull Path path, final @NotNull Compression compression) throws IOException;

      default void writeNamed(final Map.@NotNull Entry<String, CompoundBinaryTag> tag, final @NotNull OutputStream output) throws IOException {
         this.writeNamed(tag, output, BinaryTagIO.Compression.NONE);
      }

      void writeNamed(final Map.@NotNull Entry<String, CompoundBinaryTag> tag, final @NotNull OutputStream output, final @NotNull Compression compression) throws IOException;

      void writeNamed(final Map.@NotNull Entry<String, CompoundBinaryTag> tag, final @NotNull DataOutput output) throws IOException;
   }

   public abstract static class Compression {
      public static final Compression NONE = new Compression() {
         @NotNull InputStream decompress(final @NotNull InputStream is) {
            return is;
         }

         @NotNull OutputStream compress(final @NotNull OutputStream os) {
            return os;
         }

         public String toString() {
            return "Compression.NONE";
         }
      };
      public static final Compression GZIP = new Compression() {
         @NotNull InputStream decompress(final @NotNull InputStream is) throws IOException {
            return new GZIPInputStream(is);
         }

         @NotNull OutputStream compress(final @NotNull OutputStream os) throws IOException {
            return new GZIPOutputStream(os);
         }

         public String toString() {
            return "Compression.GZIP";
         }
      };
      public static final Compression ZLIB = new Compression() {
         @NotNull InputStream decompress(final @NotNull InputStream is) {
            return new InflaterInputStream(is);
         }

         @NotNull OutputStream compress(final @NotNull OutputStream os) {
            return new DeflaterOutputStream(os);
         }

         public String toString() {
            return "Compression.ZLIB";
         }
      };

      abstract @NotNull InputStream decompress(final @NotNull InputStream is) throws IOException;

      abstract @NotNull OutputStream compress(final @NotNull OutputStream os) throws IOException;
   }
}
