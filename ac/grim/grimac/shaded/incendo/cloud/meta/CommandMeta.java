package ac.grim.grimac.shaded.incendo.cloud.meta;

import ac.grim.grimac.shaded.incendo.cloud.key.CloudKeyContainer;
import org.apiguardian.api.API;
import org.apiguardian.api.API.Status;
import org.checkerframework.checker.nullness.qual.NonNull;

@API(
   status = Status.STABLE
)
public abstract class CommandMeta implements CloudKeyContainer {
   public static @NonNull CommandMetaBuilder builder() {
      return new CommandMetaBuilder();
   }

   @API(
      status = Status.STABLE
   )
   public static @NonNull CommandMeta empty() {
      return builder().build();
   }

   public final @NonNull String toString() {
      return "";
   }
}
