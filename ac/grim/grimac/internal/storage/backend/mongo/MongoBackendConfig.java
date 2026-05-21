package ac.grim.grimac.internal.storage.backend.mongo;

import ac.grim.grimac.api.storage.backend.BackendConfig;
import ac.grim.grimac.api.storage.config.TableNames;
import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;

@ApiStatus.Internal
public record MongoBackendConfig(@NotNull String connectionString, @NotNull String database, int batchFlushCap, @NotNull TableNames tableNames) implements BackendConfig {
   public MongoBackendConfig(@NotNull String connectionString, @NotNull String database, int batchFlushCap, @NotNull TableNames tableNames) {
      if (batchFlushCap <= 0) {
         batchFlushCap = 256;
      }

      if (tableNames == null) {
         tableNames = TableNames.DEFAULTS;
      }

      this.connectionString = connectionString;
      this.database = database;
      this.batchFlushCap = batchFlushCap;
      this.tableNames = tableNames;
   }
}
