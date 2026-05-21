package ac.grim.grimac.shaded.incendo.cloud.internal;

import ac.grim.grimac.shaded.incendo.cloud.Command;
import ac.grim.grimac.shaded.incendo.cloud.component.CommandComponent;
import org.apiguardian.api.API;
import org.apiguardian.api.API.Status;
import org.checkerframework.checker.nullness.qual.NonNull;

@FunctionalInterface
@API(
   status = Status.STABLE
)
public interface CommandRegistrationHandler<C> {
   static <C> @NonNull CommandRegistrationHandler<C> nullCommandRegistrationHandler() {
      return new NullCommandRegistrationHandler<C>();
   }

   boolean registerCommand(@NonNull Command<C> command);

   @API(
      status = Status.STABLE
   )
   default void unregisterRootCommand(final @NonNull CommandComponent<C> rootCommand) {
   }

   @API(
      status = Status.INTERNAL,
      consumers = {"ac.grim.grimac.shaded.incendo.cloud.*"}
   )
   public static final class NullCommandRegistrationHandler<C> implements CommandRegistrationHandler<C> {
      private NullCommandRegistrationHandler() {
      }

      public boolean registerCommand(final @NonNull Command<C> command) {
         return true;
      }

      public void unregisterRootCommand(final @NonNull CommandComponent<C> rootCommand) {
      }
   }
}
