package ac.grim.grimac.internal.storage.backend.mongo;

import ac.grim.grimac.api.storage.backend.Backend;
import ac.grim.grimac.api.storage.backend.BackendConfig;
import ac.grim.grimac.api.storage.backend.BackendConfigSource;
import ac.grim.grimac.api.storage.backend.BackendProvider;
import ac.grim.grimac.api.storage.config.TableNames;
import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;

@ApiStatus.Internal
public final class MongoBackendProvider implements BackendProvider {
   public @NotNull String id() {
      return "mongo";
   }

   public @NotNull Class<? extends BackendConfig> configType() {
      return MongoBackendConfig.class;
   }

   public @NotNull BackendConfig readConfig(@NotNull BackendConfigSource src) {
      return new MongoBackendConfig(src.getString("connection-string", "mongodb://localhost:27017"), src.getString("database", "grim"), src.getInt("batch-flush-cap", 256), TableNames.readFrom(src));
   }

   public @NotNull Backend create(@NotNull BackendConfig config) {
      if (config instanceof MongoBackendConfig c) {
         return new MongoBackend(c);
      } else {
         String var10002 = config == null ? "null" : config.getClass().getName();
         throw new IllegalArgumentException("MongoBackendProvider requires MongoBackendConfig, got " + var10002);
      }
   }
}
