package ac.grim.grimac.checks.impl.crash;

import ac.grim.grimac.checks.Check;
import ac.grim.grimac.checks.CheckData;
import ac.grim.grimac.checks.type.PacketCheck;
import ac.grim.grimac.player.GrimPlayer;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.event.PacketReceiveEvent;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.packettype.PacketType;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientSelectBundleItem;

@CheckData(
   name = "CrashI",
   stableKey = "grim.crash.invalid_bundle_slot"
)
public class CrashI extends Check implements PacketCheck {
   public CrashI(GrimPlayer player) {
      super(player);
   }

   public void onPacketReceive(PacketReceiveEvent event) {
      if (event.getPacketType() == PacketType.Play.Client.SELECT_BUNDLE_ITEM) {
         int selectedItemIndex;
         try {
            selectedItemIndex = (new WrapperPlayClientSelectBundleItem(event)).getSelectedItemIndex();
         } catch (IllegalArgumentException e) {
            if (!e.getMessage().startsWith("Invalid selectedItemIndex: ")) {
               throw e;
            }

            selectedItemIndex = Integer.parseInt(e.getMessage().substring(27));
         }

         if (selectedItemIndex < -1) {
            this.flagAndAlert("selectedItemIndex=" + selectedItemIndex);
            event.setCancelled(true);
            this.player.onPacketCancel();
         }
      }

   }
}
