package ac.grim.grimac.checks.impl.prediction;

import ac.grim.grimac.GrimAPI;
import ac.grim.grimac.api.config.ConfigManager;
import ac.grim.grimac.api.event.events.CompletePredictionEvent;
import ac.grim.grimac.checks.Check;
import ac.grim.grimac.checks.CheckData;
import ac.grim.grimac.checks.type.PostPredictionCheck;
import ac.grim.grimac.player.GrimPlayer;
import ac.grim.grimac.utils.anticheat.update.PredictionComplete;
import java.util.concurrent.atomic.AtomicInteger;

@CheckData(
   name = "Simulation",
   stableKey = "grim.prediction.simulation",
   decay = 0.02
)
public class OffsetHandler extends Check implements PostPredictionCheck {
   private static final AtomicInteger flags = new AtomicInteger(0);
   private double setbackDecayMultiplier;
   private double threshold;
   private double immediateSetbackThreshold;
   private double maxAdvantage;
   private double maxCeiling;
   private double setbackViolationThreshold;
   private double advantageGained = (double)0.0F;
   private static final CompletePredictionEvent.Channel COMPLETE_CHANNEL;

   public OffsetHandler(GrimPlayer player) {
      super(player);
   }

   public void onPredictionComplete(PredictionComplete predictionComplete) {
      if (predictionComplete.isChecked()) {
         double offset = predictionComplete.getOffset();
         if (!COMPLETE_CHANNEL.fire(this.player, this, offset)) {
            if (!(offset >= this.threshold) && !(offset >= this.immediateSetbackThreshold)) {
               this.advantageGained *= this.setbackDecayMultiplier;
            } else {
               this.advantageGained += offset;
               this.giveOffsetLenienceNextTick(offset);
               synchronized(flags) {
                  int flagId = (flags.get() & 255) + 1;
                  String humanFormattedOffset;
                  if (offset < 0.001) {
                     humanFormattedOffset = String.format("%.4E", offset);
                     humanFormattedOffset = humanFormattedOffset.replace("E-0", "E-");
                  } else {
                     humanFormattedOffset = String.format("%6f", offset);
                     humanFormattedOffset = humanFormattedOffset.replace("0.", ".");
                  }

                  String verbose = humanFormattedOffset + " /gl " + flagId;
                  if (this.flag(verbose)) {
                     if (this.alert(verbose)) {
                        flags.incrementAndGet();
                        predictionComplete.setIdentifier(flagId);
                     }

                     if ((this.advantageGained >= this.maxAdvantage || offset >= this.immediateSetbackThreshold) && !this.isNoSetbackPermission() && this.violations >= this.setbackViolationThreshold) {
                        this.player.getSetbackTeleportUtil().executeViolationSetback();
                     }
                  }
               }

               this.advantageGained = Math.min(this.advantageGained, this.maxCeiling);
            }

            this.removeOffsetLenience();
         }
      }
   }

   private void giveOffsetLenienceNextTick(double offset) {
      double minimizedOffset = Math.min(offset, (double)1.0F);
      this.player.uncertaintyHandler.lastHorizontalOffset = minimizedOffset;
      this.player.uncertaintyHandler.lastVerticalOffset = minimizedOffset;
   }

   private void removeOffsetLenience() {
      this.player.uncertaintyHandler.lastHorizontalOffset = (double)0.0F;
      this.player.uncertaintyHandler.lastVerticalOffset = (double)0.0F;
   }

   public void onReload(ConfigManager config) {
      this.setbackDecayMultiplier = config.getDoubleElse("Simulation.setback-decay-multiplier", 0.999);
      this.threshold = config.getDoubleElse("Simulation.threshold", 0.001);
      this.immediateSetbackThreshold = config.getDoubleElse("Simulation.immediate-setback-threshold", 0.1);
      this.maxAdvantage = config.getDoubleElse("Simulation.max-advantage", (double)1.0F);
      this.maxCeiling = config.getDoubleElse("Simulation.max-ceiling", (double)4.0F);
      this.setbackViolationThreshold = config.getDoubleElse("Simulation.setback-violation-threshold", (double)1.0F);
      if (this.maxAdvantage == (double)-1.0F) {
         this.maxAdvantage = Double.MAX_VALUE;
      }

      if (this.immediateSetbackThreshold == (double)-1.0F) {
         this.immediateSetbackThreshold = Double.MAX_VALUE;
      }

   }

   public boolean doesOffsetFlag(double offset) {
      return offset >= this.threshold;
   }

   static {
      COMPLETE_CHANNEL = (CompletePredictionEvent.Channel)GrimAPI.INSTANCE.getEventBus().get(CompletePredictionEvent.class);
   }
}
