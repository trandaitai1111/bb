package ac.grim.grimac.manager.datastore;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import java.util.UUID;

public interface SessionTracker {
   SessionTracker NOOP = new SessionTracker() {
      public @NotNull UUID observeActivity(@NotNull UUID p, long n, @NotNull ClientMeta m) {
         return UUID.randomUUID();
      }

      public void pollHeartbeat(@NotNull UUID p, long n) {
      }

      public void close(@NotNull UUID p, long n, @NotNull ClientMeta m) {
      }

      public @Nullable UUID currentSessionId(@NotNull UUID p) {
         return null;
      }
   };

   @NotNull UUID observeActivity(@NotNull UUID var1, long var2, @NotNull ClientMeta var4);

   void pollHeartbeat(@NotNull UUID var1, long var2);

   void close(@NotNull UUID var1, long var2, @NotNull ClientMeta var4);

   @Nullable UUID currentSessionId(@NotNull UUID var1);

   public static record ClientMeta(String grimVersion, String clientBrand, int clientVersion, String serverVersion) {
      public static ClientMeta empty() {
         return new ClientMeta((String)null, (String)null, -1, (String)null);
      }
   }
}
