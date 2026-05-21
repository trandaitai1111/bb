package ac.grim.grimac.checks.impl.badpackets;

import ac.grim.grimac.checks.Check;
import ac.grim.grimac.checks.CheckData;
import ac.grim.grimac.player.GrimPlayer;

@CheckData(
   name = "BadPacketsN",
   stableKey = "grim.badpackets.invalid_teleport",
   setback = (double)0.0F
)
public class BadPacketsN extends Check {
   public BadPacketsN(GrimPlayer player) {
      super(player);
   }
}
