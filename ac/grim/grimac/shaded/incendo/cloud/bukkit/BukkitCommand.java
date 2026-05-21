package ac.grim.grimac.shaded.incendo.cloud.bukkit;

import ac.grim.grimac.shaded.geantyref.GenericTypeReflector;
import ac.grim.grimac.shaded.incendo.cloud.Command;
import ac.grim.grimac.shaded.incendo.cloud.bukkit.internal.BukkitHelper;
import ac.grim.grimac.shaded.incendo.cloud.component.CommandComponent;
import ac.grim.grimac.shaded.incendo.cloud.internal.CommandNode;
import ac.grim.grimac.shaded.incendo.cloud.permission.Permission;
import ac.grim.grimac.shaded.incendo.cloud.suggestion.Suggestion;
import ac.grim.grimac.shaded.incendo.cloud.suggestion.Suggestions;
import ac.grim.grimac.shaded.incendo.cloud.util.StringUtils;
import java.lang.reflect.Type;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.logging.Level;
import java.util.stream.Collectors;
import org.apiguardian.api.API;
import org.apiguardian.api.API.Status;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginIdentifiableCommand;
import org.bukkit.plugin.Plugin;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

final class BukkitCommand<C> extends org.bukkit.command.Command implements PluginIdentifiableCommand {
   private final CommandComponent<C> command;
   private final BukkitCommandManager<C> manager;
   private final Command<C> cloudCommand;
   private boolean disabled;

   BukkitCommand(final @NonNull String label, final @NonNull List<@NonNull String> aliases, final @NonNull Command<C> cloudCommand, final @NonNull CommandComponent<C> command, final @NonNull BukkitCommandManager<C> manager) {
      super(label, BukkitHelper.description(cloudCommand), "", aliases);
      this.command = command;
      this.manager = manager;
      this.cloudCommand = cloudCommand;
      this.disabled = false;
   }

   public @NonNull List<@NonNull String> tabComplete(final @NonNull CommandSender sender, final @NonNull String alias, final @NonNull String @NonNull [] args) throws IllegalArgumentException {
      StringBuilder builder = new StringBuilder(this.command.name());

      for(String string : args) {
         builder.append(" ").append(string);
      }

      Suggestions<C, ?> result = this.manager.suggestionFactory().suggestImmediately(this.manager.senderMapper().map(sender), builder.toString());
      return (List)result.list().stream().map(Suggestion::suggestion).map((suggestion) -> StringUtils.trimBeforeLastSpace(suggestion, result.commandInput())).filter(Objects::nonNull).collect(Collectors.toList());
   }

   public boolean execute(final @NonNull CommandSender commandSender, final @NonNull String commandLabel, final @NonNull String @NonNull [] strings) {
      StringBuilder builder = new StringBuilder(this.command.name());

      for(String string : strings) {
         builder.append(" ").append(string);
      }

      C sender = this.manager.senderMapper().map(commandSender);
      this.manager.commandExecutor().executeCommand(sender, builder.toString());
      return true;
   }

   public @NonNull String getDescription() {
      return BukkitHelper.description(this.cloudCommand);
   }

   public @NonNull Plugin getPlugin() {
      return this.manager.owningPlugin();
   }

   public @NonNull String getUsage() {
      CommandNode<C> node = this.namedNode();
      if (node == null) {
         this.getPlugin().getLogger().log(Level.WARNING, "Node does not exist in tree for command " + this.getLabel() + ".");
         return "";
      } else {
         return this.manager.commandSyntaxFormatter().apply((Object)null, Collections.singletonList((CommandComponent)Objects.requireNonNull(node.component())), node);
      }
   }

   public boolean testPermissionSilent(final @NonNull CommandSender target) {
      CommandNode<C> node = this.namedNode();
      if (!this.disabled && node != null) {
         Map<Type, Permission> accessMap = (Map)node.nodeMeta().getOrDefault(CommandNode.META_KEY_ACCESS, Collections.emptyMap());
         C cloudSender = this.manager.senderMapper().map(target);

         for(Map.Entry<Type, Permission> entry : accessMap.entrySet()) {
            if (GenericTypeReflector.isSuperType((Type)entry.getKey(), cloudSender.getClass()) && this.manager.testPermission(cloudSender, (Permission)entry.getValue()).allowed()) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   @API(
      status = Status.INTERNAL,
      since = "1.7.0"
   )
   void disable() {
      this.disabled = true;
   }

   public boolean isRegistered() {
      return !this.disabled;
   }

   private @Nullable CommandNode<C> namedNode() {
      return this.manager.commandTree().getNamedNode(this.command.name());
   }
}
