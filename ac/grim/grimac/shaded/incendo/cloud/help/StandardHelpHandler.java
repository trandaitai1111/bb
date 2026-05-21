package ac.grim.grimac.shaded.incendo.cloud.help;

import ac.grim.grimac.shaded.geantyref.GenericTypeReflector;
import ac.grim.grimac.shaded.geantyref.TypeToken;
import ac.grim.grimac.shaded.incendo.cloud.Command;
import ac.grim.grimac.shaded.incendo.cloud.CommandManager;
import ac.grim.grimac.shaded.incendo.cloud.component.CommandComponent;
import ac.grim.grimac.shaded.incendo.cloud.help.result.CommandEntry;
import ac.grim.grimac.shaded.incendo.cloud.help.result.HelpQueryResult;
import ac.grim.grimac.shaded.incendo.cloud.help.result.IndexCommandResult;
import ac.grim.grimac.shaded.incendo.cloud.help.result.MultipleCommandResult;
import ac.grim.grimac.shaded.incendo.cloud.help.result.VerboseCommandResult;
import ac.grim.grimac.shaded.incendo.cloud.internal.CommandInputTokenizer;
import ac.grim.grimac.shaded.incendo.cloud.internal.CommandNode;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import org.apiguardian.api.API;
import org.apiguardian.api.API.Status;
import org.checkerframework.checker.nullness.qual.NonNull;

@API(
   status = Status.STABLE
)
public class StandardHelpHandler<C> implements HelpHandler<C> {
   private final CommandManager<C> commandManager;
   private final CommandPredicate<C> commandFilter;

   public StandardHelpHandler(final @NonNull CommandManager<C> commandManager, final @NonNull CommandPredicate<C> commandPredicate) {
      this.commandManager = commandManager;
      this.commandFilter = commandPredicate;
   }

   public @NonNull HelpQueryResult<C> query(final @NonNull HelpQuery<C> query) {
      List<CommandEntry<C>> commands = this.commands(query.sender());
      if (query.query().replace(" ", "").isEmpty()) {
         return IndexCommandResult.<C>of(query, commands);
      } else {
         List<String> queryFragments = (new CommandInputTokenizer(query.query())).tokenize();
         String rootFragment = (String)queryFragments.get(0);
         List<Command<C>> availableCommands = new LinkedList();
         Set<String> availableCommandLabels = new HashSet();
         boolean exactMatch = false;

         for(CommandEntry<C> entry : commands) {
            Command<C> command = entry.command();
            CommandComponent<C> component = command.rootComponent();

            for(String alias : component.aliases()) {
               if (alias.toLowerCase(Locale.ENGLISH).startsWith(rootFragment.toLowerCase(Locale.ENGLISH))) {
                  availableCommands.add(command);
                  availableCommandLabels.add(component.name());
                  break;
               }
            }

            for(String alias : component.aliases()) {
               if (alias.equalsIgnoreCase(rootFragment)) {
                  exactMatch = true;
                  break;
               }
            }

            if (rootFragment.equalsIgnoreCase(component.name())) {
               availableCommandLabels.clear();
               availableCommands.clear();
               availableCommandLabels.add(component.name());
               availableCommands.add(command);
               break;
            }
         }

         if (availableCommands.isEmpty()) {
            return IndexCommandResult.<C>of(query, Collections.emptyList());
         } else if (exactMatch && availableCommandLabels.size() <= 1) {
            CommandNode<C> node = this.commandManager.commandTree().getNamedNode((String)availableCommandLabels.iterator().next());
            List<CommandComponent<C>> traversedNodes = new LinkedList();
            CommandNode<C> head = node;
            int index = 0;

            label112:
            while(true) {
               if (head != null && this.isNodeVisible(head)) {
                  ++index;
                  traversedNodes.add(head.component());
                  if (head.component() != null && head.command() != null && (head.isLeaf() || index == queryFragments.size()) && this.isAllowed(query.sender(), head.command())) {
                     return VerboseCommandResult.<C>of(query, CommandEntry.of(head.command(), this.commandManager.commandSyntaxFormatter().apply(query.sender(), head.command().components(), (CommandNode)null)));
                  }

                  if (head.children().size() == 1) {
                     head = (CommandNode)head.children().get(0);
                     continue;
                  }

                  if (index < queryFragments.size()) {
                     CommandNode<C> potentialVariable = null;

                     for(CommandNode<C> child : head.children()) {
                        if (child.component() != null && child.component().type() == CommandComponent.ComponentType.LITERAL) {
                           for(String childAlias : child.component().aliases()) {
                              if (childAlias.equalsIgnoreCase((String)queryFragments.get(index))) {
                                 head = child;
                                 continue label112;
                              }
                           }
                        } else if (child.component() != null) {
                           potentialVariable = child;
                        }
                     }

                     if (potentialVariable != null) {
                        head = potentialVariable;
                        continue;
                     }
                  }

                  String currentDescription = this.commandManager.commandSyntaxFormatter().apply(query.sender(), traversedNodes, (CommandNode)null);
                  List<String> childSuggestions = new LinkedList();

                  for(CommandNode<C> child : head.children()) {
                     if (this.isNodeVisible(child)) {
                        List<CommandComponent<C>> traversedNodesSub = new LinkedList(traversedNodes);
                        if (child.component() == null || child.command() == null || this.isAllowed(query.sender(), child.command())) {
                           traversedNodesSub.add(child.component());
                           childSuggestions.add(this.commandManager.commandSyntaxFormatter().apply(query.sender(), traversedNodesSub, child));
                        }
                     }
                  }

                  return MultipleCommandResult.<C>of(query, currentDescription, childSuggestions);
               }

               return IndexCommandResult.<C>of(query, Collections.emptyList());
            }
         } else {
            return IndexCommandResult.<C>of(query, (List)availableCommands.stream().map((commandx) -> CommandEntry.of(commandx, this.commandManager.commandSyntaxFormatter().apply(query.sender(), commandx.components(), (CommandNode)null))).sorted().filter((entryx) -> this.isAllowed(query.sender(), entryx.command())).collect(Collectors.toList()));
         }
      }
   }

   protected @NonNull List<@NonNull CommandEntry<C>> commands(final @NonNull C sender) {
      return (List)this.commandManager.commands().stream().filter(this.commandFilter).filter((command) -> this.isAllowed(sender, command)).map((command) -> CommandEntry.of(command, this.commandManager.commandSyntaxFormatter().apply(sender, command.components(), (CommandNode)null))).sorted().collect(Collectors.toList());
   }

   private boolean isAllowed(final C sender, final Command<C> command) {
      return command.senderType().isPresent() && !GenericTypeReflector.isSuperType(((TypeToken)command.senderType().get()).getType(), sender.getClass()) ? false : this.commandManager.testPermission(sender, command.commandPermission()).allowed();
   }

   protected boolean isNodeVisible(final @NonNull CommandNode<C> node) {
      CommandComponent<C> component = node.component();
      if (component != null) {
         Command<C> owningCommand = node.command();
         if (owningCommand != null && this.commandFilter.test(owningCommand)) {
            return true;
         }
      }

      for(CommandNode<C> childNode : node.children()) {
         if (this.isNodeVisible(childNode)) {
            return true;
         }
      }

      return false;
   }
}
