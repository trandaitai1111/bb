package ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.nbt;

import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public class NBTEnd extends NBT {
   public static final NBTEnd INSTANCE = new NBTEnd();

   public NBTType<NBTEnd> getType() {
      return NBTType.END;
   }

   public boolean equals(@Nullable Object obj) {
      if (this == obj) {
         return true;
      } else if (obj == null) {
         return false;
      } else {
         return this.getClass() == obj.getClass();
      }
   }

   public int hashCode() {
      return 0;
   }

   public NBTEnd copy() {
      return this;
   }

   public String toString() {
      return "END";
   }
}
