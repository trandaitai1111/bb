package ac.grim.grimac.shaded.kyori.adventure.nbt;

import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;

@ApiStatus.NonExtendable
public interface EndBinaryTag extends BinaryTag {
   static @NotNull EndBinaryTag endBinaryTag() {
      return EndBinaryTagImpl.INSTANCE;
   }

   /** @deprecated */
   @Deprecated
   @ApiStatus.ScheduledForRemoval(
      inVersion = "5.0.0"
   )
   static @NotNull EndBinaryTag get() {
      return EndBinaryTagImpl.INSTANCE;
   }

   default @NotNull BinaryTagType<EndBinaryTag> type() {
      return BinaryTagTypes.END;
   }
}
