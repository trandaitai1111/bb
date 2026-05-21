package ac.grim.grimac.checks.impl.multiactions;

import ac.grim.grimac.checks.Check;
import ac.grim.grimac.checks.CheckData;
import ac.grim.grimac.checks.type.PacketCheck;
import ac.grim.grimac.player.GrimPlayer;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.event.PacketReceiveEvent;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.packettype.PacketType;

@CheckData(
   name = "MultiActionsD",
   stableKey = "grim.multiactions.inventory_close_while_moving",
   description = "Closed inventory while moving"
)
public class MultiActionsD extends Check implements PacketCheck {
   public MultiActionsD(GrimPlayer player) {
      super(player);
   }

   public void onPacketReceive(PacketReceiveEvent event) {
      if (event.getPacketType() == PacketType.Play.Client.CLOSE_WINDOW) {
         if (!this.player.serverOpenedInventoryThisTick) {
            String verbose = MultiActionsC.getVerbose(this.player);
            if (!verbose.isEmpty()) {
               this.flagAndAlert(verbose);
            }
         }
      }
   }
}
