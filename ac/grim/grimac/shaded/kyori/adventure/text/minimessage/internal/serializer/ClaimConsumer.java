package ac.grim.grimac.shaded.kyori.adventure.text.minimessage.internal.serializer;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;

public interface ClaimConsumer {
   void style(final @NotNull String claimKey, final @NotNull Emitable styleClaim);

   boolean component(final @NotNull Emitable componentClaim);

   boolean styleClaimed(final @NotNull String claimId);

   boolean componentClaimed();
}
