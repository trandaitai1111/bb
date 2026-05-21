package ac.grim.grimac.platform.bukkit.player;

import ac.grim.grimac.platform.api.player.OfflinePlatformPlayer;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import java.util.Objects;
import java.util.UUID;
import lombok.Generated;
import org.bukkit.OfflinePlayer;

public class BukkitOfflinePlatformPlayer implements OfflinePlatformPlayer {
   private final @NotNull OfflinePlayer offlinePlayer;

   public boolean isOnline() {
      return this.offlinePlayer.isOnline();
   }

   public @NotNull String getName() {
      return (String)Objects.requireNonNull(this.offlinePlayer.getName());
   }

   public @NotNull UUID getUniqueId() {
      return this.offlinePlayer.getUniqueId();
   }

   public boolean equals(Object o) {
      boolean var10000;
      if (o instanceof OfflinePlatformPlayer player) {
         if (this.getUniqueId().equals(player.getUniqueId())) {
            var10000 = true;
            return var10000;
         }
      }

      var10000 = false;
      return var10000;
   }

   @Generated
   public BukkitOfflinePlatformPlayer(@NotNull OfflinePlayer offlinePlayer) {
      if (offlinePlayer == null) {
         throw new NullPointerException("offlinePlayer is marked non-null but is null");
      } else {
         this.offlinePlayer = offlinePlayer;
      }
   }
}
