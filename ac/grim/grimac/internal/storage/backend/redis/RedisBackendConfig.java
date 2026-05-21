package ac.grim.grimac.internal.storage.backend.redis;

import ac.grim.grimac.api.storage.backend.BackendConfig;
import ac.grim.grimac.api.storage.config.TableNames;
import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;

@ApiStatus.Internal
public record RedisBackendConfig(@NotNull String host, int port, int database, @Nullable String user, @Nullable String password, @NotNull String keyPrefix, int timeoutMs, int batchFlushCap, boolean warnOnHistory, @NotNull TableNames tableNames) implements BackendConfig {
   public RedisBackendConfig(@NotNull String host, int port, int database, @Nullable String user, @Nullable String password, @NotNull String keyPrefix, int timeoutMs, int batchFlushCap, boolean warnOnHistory, @NotNull TableNames tableNames) {
      if (batchFlushCap <= 0) {
         batchFlushCap = 256;
      }

      if (timeoutMs <= 0) {
         timeoutMs = 2000;
      }

      if (tableNames == null) {
         tableNames = TableNames.DEFAULTS;
      }

      if (keyPrefix == null) {
         keyPrefix = "";
      }

      this.host = host;
      this.port = port;
      this.database = database;
      this.user = user;
      this.password = password;
      this.keyPrefix = keyPrefix;
      this.timeoutMs = timeoutMs;
      this.batchFlushCap = batchFlushCap;
      this.warnOnHistory = warnOnHistory;
      this.tableNames = tableNames;
   }
}
