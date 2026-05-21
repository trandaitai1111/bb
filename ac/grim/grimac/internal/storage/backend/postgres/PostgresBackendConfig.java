package ac.grim.grimac.internal.storage.backend.postgres;

import ac.grim.grimac.api.storage.backend.BackendConfig;
import ac.grim.grimac.api.storage.config.TableNames;
import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;

@ApiStatus.Internal
public record PostgresBackendConfig(@NotNull String host, int port, @NotNull String database, @NotNull String user, @Nullable String password, @NotNull String extraJdbcParams, int batchFlushCap, @NotNull TableNames tableNames) implements BackendConfig {
   public PostgresBackendConfig(@NotNull String host, int port, @NotNull String database, @NotNull String user, @Nullable String password, @NotNull String extraJdbcParams, int batchFlushCap, @NotNull TableNames tableNames) {
      if (batchFlushCap <= 0) {
         batchFlushCap = 256;
      }

      if (tableNames == null) {
         tableNames = TableNames.DEFAULTS;
      }

      this.host = host;
      this.port = port;
      this.database = database;
      this.user = user;
      this.password = password;
      this.extraJdbcParams = extraJdbcParams;
      this.batchFlushCap = batchFlushCap;
      this.tableNames = tableNames;
   }

   public String jdbcUrl() {
      StringBuilder sb = (new StringBuilder("jdbc:postgresql://")).append(this.host).append(':').append(this.port).append('/').append(this.database);
      if (!this.extraJdbcParams.isEmpty()) {
         sb.append('?').append(this.extraJdbcParams);
      }

      return sb.toString();
   }
}
