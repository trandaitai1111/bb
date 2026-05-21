package ac.grim.grimac.checks.impl.timer;

import ac.grim.grimac.api.config.ConfigManager;
import ac.grim.grimac.checks.CheckData;
import ac.grim.grimac.checks.type.PostPredictionCheck;
import ac.grim.grimac.player.GrimPlayer;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.event.PacketReceiveEvent;
import ac.grim.grimac.utils.anticheat.update.PredictionComplete;

@CheckData(
   name = "NegativeTimer",
   stableKey = "grim.timer.negative",
   setback = (double)-1.0F,
   experimental = true
)
public class NegativeTimer extends Timer implements PostPredictionCheck {
   public NegativeTimer(GrimPlayer player) {
      super(player);
      this.timerBalanceRealTime = System.nanoTime() + this.clockDrift;
   }

   public void onPredictionComplete(PredictionComplete predictionComplete) {
      if (this.player.uncertaintyHandler.lastPointThree.hasOccurredSince(2) || !predictionComplete.isChecked()) {
         this.timerBalanceRealTime = System.nanoTime() + this.clockDrift;
      }

      if (this.timerBalanceRealTime < this.lastMovementPlayerClock - this.clockDrift) {
         int lostMS = (int)((double)(System.nanoTime() - this.timerBalanceRealTime) / (double)1000000.0F);
         this.flagAndAlertWithSetback("-" + lostMS);
         this.timerBalanceRealTime = (long)((double)this.timerBalanceRealTime + (double)5.0E7F);
      }

   }

   public void doCheck(PacketReceiveEvent event) {
   }

   public void onReload(ConfigManager config) {
      this.clockDrift = (long)(config.getDoubleElse(this.getConfigName() + ".drift", (double)1200.0F) * (double)1000000.0F);
   }
}
