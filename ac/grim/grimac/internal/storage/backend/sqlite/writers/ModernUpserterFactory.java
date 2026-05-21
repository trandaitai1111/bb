package ac.grim.grimac.internal.storage.backend.sqlite.writers;

import ac.grim.grimac.api.storage.config.TableNames;
import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import java.sql.Connection;
import java.sql.SQLException;

@ApiStatus.Internal
final class ModernUpserterFactory implements UpserterFactory {
   public SessionUpserter newSessionUpserter(Connection c, TableNames t) throws SQLException {
      return new ModernSessionUpserter(c, t);
   }

   public IdentityUpserter newIdentityUpserter(Connection c, TableNames t) throws SQLException {
      return new ModernIdentityUpserter(c, t);
   }

   public SettingsUpserter newSettingsUpserter(Connection c, TableNames t) throws SQLException {
      return new ModernSettingsUpserter(c, t);
   }
}
