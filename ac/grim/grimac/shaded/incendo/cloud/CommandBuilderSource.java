package ac.grim.grimac.shaded.incendo.cloud;

import ac.grim.grimac.shaded.incendo.cloud.description.Description;
import ac.grim.grimac.shaded.incendo.cloud.meta.CommandMeta;
import java.util.Collection;
import org.apiguardian.api.API;
import org.apiguardian.api.API.Status;
import org.checkerframework.checker.nullness.qual.NonNull;

@API(
   status = Status.STABLE
)
public interface CommandBuilderSource<C> {
   default Command.@NonNull Builder<C> commandBuilder(final @NonNull String name, final @NonNull Collection<String> aliases, final @NonNull Description description, final @NonNull CommandMeta meta) {
      return this.decorateBuilder(Command.newBuilder(name, meta, description, (String[])aliases.toArray(new String[0])));
   }

   default Command.@NonNull Builder<C> commandBuilder(final @NonNull String name, final @NonNull Collection<String> aliases, final @NonNull CommandMeta meta) {
      return this.decorateBuilder(Command.newBuilder(name, meta, Description.empty(), (String[])aliases.toArray(new String[0])));
   }

   default Command.@NonNull Builder<C> commandBuilder(final @NonNull String name, final @NonNull CommandMeta meta, final @NonNull Description description, final String... aliases) {
      return this.decorateBuilder(Command.newBuilder(name, meta, description, aliases));
   }

   default Command.@NonNull Builder<C> commandBuilder(final @NonNull String name, final @NonNull CommandMeta meta, final String... aliases) {
      return this.decorateBuilder(Command.newBuilder(name, meta, Description.empty(), aliases));
   }

   default Command.@NonNull Builder<C> commandBuilder(final @NonNull String name, final @NonNull Description description, final String... aliases) {
      return this.decorateBuilder(Command.newBuilder(name, this.createDefaultCommandMeta(), description, aliases));
   }

   default Command.@NonNull Builder<C> commandBuilder(final @NonNull String name, final String... aliases) {
      return this.decorateBuilder(Command.newBuilder(name, this.createDefaultCommandMeta(), Description.empty(), aliases));
   }

   @NonNull CommandMeta createDefaultCommandMeta();

   @API(
      status = Status.INTERNAL
   )
   Command.@NonNull Builder<C> decorateBuilder(Command.@NonNull Builder<C> builder);
}
