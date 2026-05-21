package ac.grim.grimac.checks.impl.sprint;

import ac.grim.grimac.checks.Check;
import ac.grim.grimac.checks.CheckData;
import ac.grim.grimac.checks.type.PacketCheck;
import ac.grim.grimac.player.GrimPlayer;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.event.PacketReceiveEvent;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.entity.type.EntityTypes;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerFlying;

@CheckData(
   name = "SprintA",
   stableKey = "grim.sprint.hunger",
   description = "Sprinting with too low hunger",
   setback = (double)0.0F
)
public class SprintA extends Check implements PacketCheck {
   public SprintA(GrimPlayer player) {
      super(player);
   }

   public void onPacketReceive(PacketReceiveEvent event) {
      if (WrapperPlayClientPlayerFlying.isFlying(event.getPacketType()) && !this.player.packetStateData.lastPacketWasOnePointSeventeenDuplicate && !this.player.packetStateData.lastPacketWasTeleport) {
         if (!this.player.canFly && !EntityTypes.isTypeInstanceOf(this.player.getVehicleType(), EntityTypes.CAMEL)) {
            if ((float)this.player.food <= 6.0F) {
               if (this.player.isSprinting) {
                  if (this.flagAndAlert("hunger=" + this.player.food)) {
                     if (this.shouldModifyPackets()) {
                        event.setCancelled(true);
                        this.player.onPacketCancel();
                     }

                     this.setbackIfAboveSetbackVL();
                  }
               } else {
                  this.reward();
               }
            }

         }
      }
   }
}
