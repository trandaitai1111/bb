package ac.grim.grimac.checks.impl.breaking;

import ac.grim.grimac.checks.Check;
import ac.grim.grimac.checks.CheckData;
import ac.grim.grimac.checks.type.BlockBreakCheck;
import ac.grim.grimac.player.GrimPlayer;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.PacketEvents;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.manager.server.ServerVersion;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.player.ClientVersion;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.player.DiggingAction;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.world.states.WrappedBlockState;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.util.Vector3i;
import ac.grim.grimac.utils.anticheat.MessageUtil;
import ac.grim.grimac.utils.anticheat.update.BlockBreak;
import ac.grim.grimac.utils.nmsutil.BlockBreakSpeed;

@CheckData(
   name = "WrongBreak",
   stableKey = "grim.breaking.wrong_break"
)
public class WrongBreak extends Check implements BlockBreakCheck {
   private final int exemptedY;
   private boolean lastBlockWasInstantBreak;
   private Vector3i lastBlock;
   private Vector3i lastCancelledBlock;
   private Vector3i lastLastBlock;

   public WrongBreak(GrimPlayer player) {
      super(player);
      this.exemptedY = this.player.getClientVersion().isOlderThan(ClientVersion.V_1_8) ? 255 : (PacketEvents.getAPI().getServerManager().getVersion().isNewerThanOrEquals(ServerVersion.V_1_14) ? -1 : 4095);
      this.lastBlockWasInstantBreak = false;
      this.lastLastBlock = null;
   }

   private boolean shouldExempt(WrappedBlockState block, int yPos) {
      if (this.lastLastBlock == null && this.lastBlock != null) {
         if (this.player.getClientVersion().isOlderThan(ClientVersion.V_1_14_4) && yPos != this.exemptedY) {
            return false;
         } else {
            return this.player.getClientVersion().isOlderThan(ClientVersion.V_1_14_4) || BlockBreakSpeed.getBlockDamage(this.player, block) < (double)1.0F;
         }
      } else {
         return false;
      }
   }

   public void onBlockBreak(BlockBreak blockBreak) {
      if (blockBreak.action == DiggingAction.START_DIGGING) {
         Vector3i pos = blockBreak.position;
         this.lastBlockWasInstantBreak = BlockBreakSpeed.getBlockDamage(this.player, blockBreak.block) >= (double)1.0F;
         this.lastCancelledBlock = null;
         this.lastLastBlock = this.lastBlock;
         this.lastBlock = pos;
      }

      if (blockBreak.action == DiggingAction.CANCELLED_DIGGING) {
         Vector3i pos = blockBreak.position;
         if (!this.shouldExempt(blockBreak.block, pos.y) && !pos.equals(this.lastBlock) && (this.player.getClientVersion().isOlderThan(ClientVersion.V_1_14_4) || !this.lastBlockWasInstantBreak && pos.equals(this.lastCancelledBlock))) {
            String var5 = MessageUtil.toUnlabledString(this.lastBlock);
            if (this.flagAndAlert("action=CANCELLED_DIGGING, last=" + var5 + ", pos=" + MessageUtil.toUnlabledString(pos)) && this.shouldModifyPackets()) {
               blockBreak.cancel();
            }
         }

         this.lastCancelledBlock = pos;
         this.lastLastBlock = null;
         this.lastBlock = null;
      } else {
         if (blockBreak.action == DiggingAction.FINISHED_DIGGING) {
            Vector3i pos = blockBreak.position;
            if (!pos.equals(this.lastCancelledBlock) && (!this.lastBlockWasInstantBreak || this.player.getClientVersion().isOlderThan(ClientVersion.V_1_14_4)) && !pos.equals(this.lastBlock)) {
               String var10001 = MessageUtil.toUnlabledString(this.lastBlock);
               if (this.flagAndAlert("action=FINISHED_DIGGING, last=" + var10001 + ", pos=" + MessageUtil.toUnlabledString(pos)) && this.shouldModifyPackets()) {
                  blockBreak.cancel();
               }
            }

            if (this.player.getClientVersion().isOlderThan(ClientVersion.V_1_14_4)) {
               this.lastCancelledBlock = null;
               this.lastLastBlock = null;
               this.lastBlock = null;
            }
         }

      }
   }
}
