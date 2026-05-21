package ac.grim.grimac.shaded.incendo.cloud;

import org.apiguardian.api.API;
import org.apiguardian.api.API.Status;
import org.checkerframework.checker.nullness.qual.NonNull;

@API(
   status = Status.STABLE
)
public interface CloudCapability {
   @NonNull String toString();

   @API(
      status = Status.STABLE
   )
   public static enum StandardCapabilities implements CloudCapability {
      ROOT_COMMAND_DELETION;

      public @NonNull String toString() {
         return this.name();
      }

      // $FF: synthetic method
      private static StandardCapabilities[] $values() {
         return new StandardCapabilities[]{ROOT_COMMAND_DELETION};
      }
   }

   @API(
      status = Status.STABLE
   )
   public static final class CloudCapabilityMissingException extends RuntimeException {
      public CloudCapabilityMissingException(final @NonNull CloudCapability capability) {
         super(String.format("Missing capability '%s'", capability));
      }
   }
}
