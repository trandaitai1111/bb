package ac.grim.grimac.shaded.kyori.adventure.nbt;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import java.io.BufferedOutputStream;
import java.io.DataOutput;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

final class BinaryTagWriterImpl implements BinaryTagIO.Writer {
   static final BinaryTagIO.Writer INSTANCE = new BinaryTagWriterImpl();

   public void write(final @NotNull CompoundBinaryTag tag, final @NotNull Path path, final BinaryTagIO.@NotNull Compression compression) throws IOException {
      OutputStream os = Files.newOutputStream(path);

      try {
         this.write(tag, os, compression);
      } catch (Throwable var8) {
         if (os != null) {
            try {
               os.close();
            } catch (Throwable var7) {
               var8.addSuppressed(var7);
            }
         }

         throw var8;
      }

      if (os != null) {
         os.close();
      }

   }

   public void write(final @NotNull CompoundBinaryTag tag, final @NotNull OutputStream output, final BinaryTagIO.@NotNull Compression compression) throws IOException {
      DataOutputStream dos = new DataOutputStream(new BufferedOutputStream(compression.compress(IOStreamUtil.closeShield(output))));

      try {
         this.write(tag, dos);
      } catch (Throwable var8) {
         try {
            dos.close();
         } catch (Throwable var7) {
            var8.addSuppressed(var7);
         }

         throw var8;
      }

      dos.close();
   }

   public void write(final @NotNull CompoundBinaryTag tag, final @NotNull DataOutput output) throws IOException {
      this.write(tag, output, true);
   }

   private void write(final @NotNull CompoundBinaryTag tag, final @NotNull DataOutput output, final boolean named) throws IOException {
      output.writeByte(BinaryTagTypes.COMPOUND.id());
      if (named) {
         output.writeUTF("");
      }

      BinaryTagTypes.COMPOUND.write(tag, output);
   }

   public void writeNameless(final @NotNull CompoundBinaryTag tag, final @NotNull Path path, final BinaryTagIO.@NotNull Compression compression) throws IOException {
      OutputStream os = Files.newOutputStream(path);

      try {
         this.writeNameless(tag, os, compression);
      } catch (Throwable var8) {
         if (os != null) {
            try {
               os.close();
            } catch (Throwable var7) {
               var8.addSuppressed(var7);
            }
         }

         throw var8;
      }

      if (os != null) {
         os.close();
      }

   }

   public void writeNameless(final @NotNull CompoundBinaryTag tag, final @NotNull OutputStream output, final BinaryTagIO.@NotNull Compression compression) throws IOException {
      DataOutputStream dos = new DataOutputStream(new BufferedOutputStream(compression.compress(IOStreamUtil.closeShield(output))));

      try {
         this.writeNameless(tag, dos);
      } catch (Throwable var8) {
         try {
            dos.close();
         } catch (Throwable var7) {
            var8.addSuppressed(var7);
         }

         throw var8;
      }

      dos.close();
   }

   public void writeNameless(final @NotNull CompoundBinaryTag tag, final @NotNull DataOutput output) throws IOException {
      this.write(tag, output, false);
   }

   public void writeNamed(final Map.@NotNull Entry<String, CompoundBinaryTag> tag, final @NotNull Path path, final BinaryTagIO.@NotNull Compression compression) throws IOException {
      OutputStream os = Files.newOutputStream(path);

      try {
         this.writeNamed(tag, os, compression);
      } catch (Throwable var8) {
         if (os != null) {
            try {
               os.close();
            } catch (Throwable var7) {
               var8.addSuppressed(var7);
            }
         }

         throw var8;
      }

      if (os != null) {
         os.close();
      }

   }

   public void writeNamed(final Map.@NotNull Entry<String, CompoundBinaryTag> tag, final @NotNull OutputStream output, final BinaryTagIO.@NotNull Compression compression) throws IOException {
      DataOutputStream dos = new DataOutputStream(new BufferedOutputStream(compression.compress(IOStreamUtil.closeShield(output))));

      try {
         this.writeNamed(tag, dos);
      } catch (Throwable var8) {
         try {
            dos.close();
         } catch (Throwable var7) {
            var8.addSuppressed(var7);
         }

         throw var8;
      }

      dos.close();
   }

   public void writeNamed(final Map.@NotNull Entry<String, CompoundBinaryTag> tag, final @NotNull DataOutput output) throws IOException {
      output.writeByte(BinaryTagTypes.COMPOUND.id());
      output.writeUTF((String)tag.getKey());
      BinaryTagTypes.COMPOUND.write((CompoundBinaryTag)tag.getValue(), output);
   }
}
