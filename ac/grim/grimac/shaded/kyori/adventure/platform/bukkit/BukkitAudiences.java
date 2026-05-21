package ac.grim.grimac.shaded.kyori.adventure.platform.bukkit;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.kyori.adventure.audience.Audience;
import ac.grim.grimac.shaded.kyori.adventure.platform.AudienceProvider;
import ac.grim.grimac.shaded.kyori.adventure.sound.Sound;
import java.util.function.Predicate;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

public interface BukkitAudiences extends AudienceProvider {
   static @NotNull BukkitAudiences create(final @NotNull Plugin plugin) {
      return BukkitAudiencesImpl.instanceFor(plugin);
   }

   static @NotNull Builder builder(final @NotNull Plugin plugin) {
      return BukkitAudiencesImpl.builder(plugin);
   }

   static Sound.@NotNull Emitter asEmitter(final @NotNull Entity entity) {
      return new BukkitEmitter(entity);
   }

   @NotNull Audience sender(final @NotNull CommandSender sender);

   @NotNull Audience player(final @NotNull Player player);

   @NotNull Audience filter(final @NotNull Predicate<CommandSender> filter);

   public interface Builder extends AudienceProvider.Builder<BukkitAudiences, Builder> {
   }
}
