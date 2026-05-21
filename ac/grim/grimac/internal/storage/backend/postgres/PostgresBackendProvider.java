package ac.grim.grimac.internal.storage.backend.postgres;

import ac.grim.grimac.api.storage.backend.Backend;
import ac.grim.grimac.api.storage.backend.BackendConfig;
import ac.grim.grimac.api.storage.backend.BackendConfigSource;
import ac.grim.grimac.api.storage.backend.BackendProvider;
import ac.grim.grimac.api.storage.config.TableNames;
import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;

@ApiStatus.Internal
public final class PostgresBackendProvider implements BackendProvider {
   public @NotNull String id() {
      return "postgres";
   }

   public @NotNull Class<? extends BackendConfig> configType() {
      return PostgresBackendConfig.class;
   }

   public @NotNull BackendConfig readConfig(@NotNull BackendConfigSource src) {
      String pw = src.getString("password", "");
      return new PostgresBackendConfig(src.getString("host", "localhost"), src.getInt("port", 5432), src.getString("database", "grim"), src.getString("user", "postgres"), pw.isEmpty() ? null : pw, src.getString("extra-jdbc-params", ""), src.getInt("batch-flush-cap", 256), TableNames.readFrom(src));
   }

   public @NotNull Backend create(@NotNull BackendConfig config) {
      if (config instanceof PostgresBackendConfig c) {
         return new PostgresBackend(c);
      } else {
         String var10002 = config == null ? "null" : config.getClass().getName();
         throw new IllegalArgumentException("PostgresBackendProvider requires PostgresBackendConfig, got " + var10002);
      }
   }
}
