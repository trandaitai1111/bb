package ac.grim.grimac.platform.bukkit.manager;

import ac.grim.grimac.platform.api.command.PlayerSelector;
import ac.grim.grimac.platform.api.manager.cloud.CloudCommandAdapter;
import ac.grim.grimac.platform.api.sender.Sender;
import ac.grim.grimac.platform.bukkit.command.BukkitPlayerSelectorParser;
import ac.grim.grimac.shaded.incendo.cloud.bukkit.BukkitCommandContextKeys;
import ac.grim.grimac.shaded.incendo.cloud.parser.ParserDescriptor;
import ac.grim.grimac.shaded.incendo.cloud.suggestion.Suggestion;
import ac.grim.grimac.shaded.incendo.cloud.suggestion.SuggestionProvider;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class BukkitParserDescriptorFactory implements CloudCommandAdapter {
   private final BukkitPlayerSelectorParser<Sender> bukkitPlayerSelectorParser = new BukkitPlayerSelectorParser<Sender>();

   public ParserDescriptor<Sender, PlayerSelector> singlePlayerSelectorParser() {
      return this.bukkitPlayerSelectorParser.descriptor();
   }

   public SuggestionProvider<Sender> onlinePlayerSuggestions() {
      return (context, input) -> {
         List<Suggestion> suggestions = new ArrayList();
         Object patt0$temp = context.get(BukkitCommandContextKeys.BUKKIT_COMMAND_SENDER);
         Player var10000;
         if (patt0$temp instanceof Player player) {
            var10000 = player;
         } else {
            var10000 = null;
         }

         Player sender = var10000;

         for(Player player : Bukkit.getOnlinePlayers()) {
            if (sender == null || sender.canSee(player)) {
               suggestions.add(Suggestion.suggestion(player.getName()));
            }
         }

         return CompletableFuture.completedFuture(suggestions);
      };
   }
}
