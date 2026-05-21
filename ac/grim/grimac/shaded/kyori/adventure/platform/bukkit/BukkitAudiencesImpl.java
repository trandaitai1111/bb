package ac.grim.grimac.shaded.kyori.adventure.platform.bukkit;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.kyori.adventure.audience.Audience;
import ac.grim.grimac.shaded.kyori.adventure.identity.Identity;
import ac.grim.grimac.shaded.kyori.adventure.platform.facet.FacetAudienceProvider;
import ac.grim.grimac.shaded.kyori.adventure.platform.facet.Knob;
import ac.grim.grimac.shaded.kyori.adventure.pointer.Pointered;
import ac.grim.grimac.shaded.kyori.adventure.text.flattener.ComponentFlattener;
import ac.grim.grimac.shaded.kyori.adventure.text.renderer.ComponentRenderer;
import ac.grim.grimac.shaded.kyori.adventure.translation.GlobalTranslator;
import com.google.common.collect.ImmutableList;
import com.google.common.graph.MutableGraph;
import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.logging.Level;
import org.bukkit.Bukkit;
import org.bukkit.block.Block;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.command.ProxiedCommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginDescriptionFile;
import org.bukkit.plugin.PluginManager;

final class BukkitAudiencesImpl extends FacetAudienceProvider<CommandSender, BukkitAudience> implements BukkitAudiences, Listener {
   private static final Map<String, BukkitAudiences> INSTANCES;
   private final Plugin plugin;

   static Builder builder(final @NotNull Plugin plugin) {
      return new Builder(plugin);
   }

   static BukkitAudiences instanceFor(final @NotNull Plugin plugin) {
      return builder(plugin).build();
   }

   BukkitAudiencesImpl(final @NotNull Plugin plugin, final @NotNull ComponentRenderer<Pointered> componentRenderer) {
      super(componentRenderer);
      this.plugin = (Plugin)Objects.requireNonNull(plugin, "plugin");
      CommandSender console = this.plugin.getServer().getConsoleSender();
      this.addViewer(console);

      for(Player player : this.plugin.getServer().getOnlinePlayers()) {
         this.addViewer(player);
      }

      this.registerEvent(PlayerJoinEvent.class, EventPriority.LOWEST, (event) -> this.addViewer(event.getPlayer()));
      this.registerEvent(PlayerQuitEvent.class, EventPriority.MONITOR, (event) -> this.removeViewer(event.getPlayer()));
   }

   public @NotNull Audience sender(final @NotNull CommandSender sender) {
      if (sender instanceof Player) {
         return this.player((Player)sender);
      } else if (sender instanceof ConsoleCommandSender) {
         return this.console();
      } else if (sender instanceof ProxiedCommandSender) {
         return this.sender(((ProxiedCommandSender)sender).getCallee());
      } else {
         return (Audience)(!(sender instanceof Entity) && !(sender instanceof Block) ? this.createAudience(Collections.singletonList(sender)) : Audience.empty());
      }
   }

   public @NotNull Audience player(final @NotNull Player player) {
      return super.player(player.getUniqueId());
   }

   protected @NotNull BukkitAudience createAudience(final @NotNull Collection<CommandSender> viewers) {
      return new BukkitAudience(this.plugin, this, viewers);
   }

   public void close() {
      INSTANCES.remove(this.plugin.getName());
      super.close();
   }

   public @NotNull ComponentFlattener flattener() {
      return BukkitComponentSerializer.FLATTENER;
   }

   private <T extends Event> void registerEvent(final @NotNull Class<T> type, final @NotNull EventPriority priority, final @NotNull Consumer<T> callback) {
      Objects.requireNonNull(callback, "callback");
      this.plugin.getServer().getPluginManager().registerEvent(type, this, priority, (listener, event) -> callback.accept(event), this.plugin, true);
   }

   static {
      Knob.OUT = (message) -> Bukkit.getLogger().log(Level.INFO, message);
      Knob.ERR = (message, error) -> Bukkit.getLogger().log(Level.WARNING, message, error);
      INSTANCES = Collections.synchronizedMap(new HashMap(4));
   }

   static final class Builder implements BukkitAudiences.Builder {
      private final @NotNull Plugin plugin;
      private ComponentRenderer<Pointered> componentRenderer;

      Builder(final @NotNull Plugin plugin) {
         this.plugin = (Plugin)Objects.requireNonNull(plugin, "plugin");
         this.componentRenderer((ptr) -> (Locale)ptr.getOrDefault(Identity.LOCALE, BukkitAudiencesImpl.DEFAULT_LOCALE), GlobalTranslator.renderer());
      }

      public @NotNull Builder componentRenderer(final @NotNull ComponentRenderer<Pointered> componentRenderer) {
         this.componentRenderer = (ComponentRenderer)Objects.requireNonNull(componentRenderer, "component renderer");
         return this;
      }

      public BukkitAudiences.@NotNull Builder partition(final @NotNull Function<Pointered, ?> partitionFunction) {
         Objects.requireNonNull(partitionFunction, "partitionFunction");
         return this;
      }

      public @NotNull BukkitAudiences build() {
         return (BukkitAudiences)BukkitAudiencesImpl.INSTANCES.computeIfAbsent(this.plugin.getName(), (name) -> {
            this.softDepend("ViaVersion");
            return new BukkitAudiencesImpl(this.plugin, this.componentRenderer);
         });
      }

      private void softDepend(final @NotNull String pluginName) {
         PluginDescriptionFile file = this.plugin.getDescription();
         if (!file.getName().equals(pluginName)) {
            try {
               Field softDepend = MinecraftReflection.needField(file.getClass(), "softDepend");
               List<String> dependencies = (List)softDepend.get(file);
               if (!dependencies.contains(pluginName)) {
                  List<String> newList = ImmutableList.builder().addAll(dependencies).add(pluginName).build();
                  softDepend.set(file, newList);
               }
            } catch (Throwable error) {
               Knob.logError(error, "Failed to inject softDepend in plugin.yml: %s %s", this.plugin, pluginName);
            }

            try {
               PluginManager manager = this.plugin.getServer().getPluginManager();
               Field dependencyGraphField = MinecraftReflection.needField(manager.getClass(), "dependencyGraph");
               MutableGraph<String> graph = (MutableGraph)dependencyGraphField.get(manager);
               graph.putEdge(file.getName(), pluginName);
            } catch (Throwable var6) {
            }

         }
      }
   }
}
