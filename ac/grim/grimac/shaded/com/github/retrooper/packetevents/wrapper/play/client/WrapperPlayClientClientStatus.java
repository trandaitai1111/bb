package ac.grim.grimac.shaded.com.github.retrooper.packetevents.wrapper.play.client;

import ac.grim.grimac.shaded.com.github.retrooper.packetevents.event.PacketReceiveEvent;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.manager.server.ServerVersion;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.packettype.PacketType;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.packettype.PacketTypeCommon;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.wrapper.PacketWrapper;
import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;

public class WrapperPlayClientClientStatus extends PacketWrapper<WrapperPlayClientClientStatus> {
   private Action action;

   public WrapperPlayClientClientStatus(PacketReceiveEvent event) {
      super(event);
   }

   public WrapperPlayClientClientStatus(Action action) {
      super((PacketTypeCommon)PacketType.Play.Client.CLIENT_STATUS);
      this.action = action;
   }

   public void read() {
      if (this.serverVersion.isNewerThanOrEquals(ServerVersion.V_1_8)) {
         this.action = (Action)this.readEnum(WrapperPlayClientClientStatus.Action.VALUES);
      } else {
         this.action = WrapperPlayClientClientStatus.Action.VALUES[this.readByte()];
      }

   }

   public void write() {
      if (this.serverVersion.isNewerThanOrEquals(ServerVersion.V_1_8)) {
         if (this.action == WrapperPlayClientClientStatus.Action.THIRD_ENTRY && this.serverVersion.isOlderThan(ServerVersion.V_26_1) && this.serverVersion.isNewerThanOrEquals(ServerVersion.V_1_16)) {
            throw new IllegalStateException("Third entry not supported");
         }

         this.writeEnum(this.action);
      } else {
         this.writeByte(this.action.ordinal());
      }

   }

   public void copy(WrapperPlayClientClientStatus wrapper) {
      this.action = wrapper.action;
   }

   public Action getAction() {
      return this.action;
   }

   public void setAction(Action action) {
      this.action = action;
   }

   public static enum Action {
      PERFORM_RESPAWN,
      REQUEST_STATS,
      @ApiStatus.Internal
      THIRD_ENTRY;

      public static final Action OPEN_INVENTORY_ACHIEVEMENT = THIRD_ENTRY;
      public static final Action REQUEST_GAMERULE_VALUES = THIRD_ENTRY;
      private static final Action[] VALUES = values();

      public static Action getById(int index) {
         return VALUES[index];
      }

      // $FF: synthetic method
      private static Action[] $values() {
         return new Action[]{PERFORM_RESPAWN, REQUEST_STATS, THIRD_ENTRY};
      }
   }
}
