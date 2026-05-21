package ac.grim.grimac.shaded.com.github.retrooper.packetevents.wrapper.play.client;

import ac.grim.grimac.shaded.com.github.retrooper.packetevents.event.PacketReceiveEvent;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.packettype.PacketType;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.packettype.PacketTypeCommon;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.wrapper.PacketWrapper;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class WrapperPlayClientSpectateEntity extends PacketWrapper<WrapperPlayClientSpectateEntity> {
   private int entityId;

   public WrapperPlayClientSpectateEntity(PacketReceiveEvent event) {
      super(event);
   }

   public WrapperPlayClientSpectateEntity(int entityId) {
      super((PacketTypeCommon)PacketType.Play.Client.SPECTATE_ENTITY);
      this.entityId = entityId;
   }

   public void read() {
      this.entityId = this.readVarInt();
   }

   public void write() {
      this.writeVarInt(this.entityId);
   }

   public void copy(WrapperPlayClientSpectateEntity wrapper) {
      this.entityId = wrapper.entityId;
   }

   public int getEntityId() {
      return this.entityId;
   }

   public void setEntityId(int entityId) {
      this.entityId = entityId;
   }
}
