package ac.grim.grimac.shaded.com.github.retrooper.packetevents.wrapper.common.client;

import ac.grim.grimac.shaded.com.github.retrooper.packetevents.event.PacketReceiveEvent;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.event.PacketSendEvent;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.packettype.PacketTypeCommon;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.resources.ResourceLocation;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.wrapper.PacketWrapper;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;

public abstract class WrapperCommonCookieResponse<T extends WrapperCommonCookieResponse<T>> extends PacketWrapper<T> {
   public static final int MAX_PAYLOAD_SIZE = 5120;
   private ResourceLocation key;
   private byte @Nullable [] payload;

   /** @deprecated */
   @Deprecated
   public WrapperCommonCookieResponse(PacketSendEvent event) {
      super(event);
   }

   public WrapperCommonCookieResponse(PacketReceiveEvent event) {
      super(event);
   }

   protected WrapperCommonCookieResponse(PacketTypeCommon packetType, ResourceLocation key, byte @Nullable [] payload) {
      super(packetType);
      this.key = key;
      this.payload = payload;
   }

   public void read() {
      this.key = this.readIdentifier();
      this.payload = (byte[])this.readOptional((wrapper) -> wrapper.readByteArray(5120));
   }

   public void write() {
      this.writeIdentifier(this.key);
      this.writeOptional(this.payload, PacketWrapper::writeByteArray);
   }

   public void copy(T wrapper) {
      this.key = wrapper.getKey();
      this.payload = wrapper.getPayload();
   }

   public ResourceLocation getKey() {
      return this.key;
   }

   public void setKey(ResourceLocation key) {
      this.key = key;
   }

   public byte @Nullable [] getPayload() {
      return this.payload;
   }

   public void setPayload(byte @Nullable [] payload) {
      this.payload = payload;
   }
}
