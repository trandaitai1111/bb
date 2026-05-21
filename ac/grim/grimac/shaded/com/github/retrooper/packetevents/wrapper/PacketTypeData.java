package ac.grim.grimac.shaded.com.github.retrooper.packetevents.wrapper;

import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.packettype.PacketTypeCommon;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;

public class PacketTypeData {
   private @Nullable PacketTypeCommon packetType;
   private int nativePacketId;

   public PacketTypeData(@Nullable PacketTypeCommon packetType, int nativePacketId) {
      this.packetType = packetType;
      this.nativePacketId = nativePacketId;
   }

   public @Nullable PacketTypeCommon getPacketType() {
      return this.packetType;
   }

   public int getNativePacketId() {
      return this.nativePacketId;
   }

   public void setPacketType(@Nullable PacketTypeCommon packetType) {
      this.packetType = packetType;
   }

   public void setNativePacketId(int nativePacketId) {
      this.nativePacketId = nativePacketId;
   }
}
