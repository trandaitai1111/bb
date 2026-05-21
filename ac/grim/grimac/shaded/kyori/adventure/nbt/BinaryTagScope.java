package ac.grim.grimac.shaded.kyori.adventure.nbt;

import java.io.IOException;

interface BinaryTagScope extends AutoCloseable {
   void close() throws IOException;

   public static final class NoOp implements BinaryTagScope {
      static final NoOp INSTANCE = new NoOp();

      private NoOp() {
      }

      public void close() {
      }
   }
}
