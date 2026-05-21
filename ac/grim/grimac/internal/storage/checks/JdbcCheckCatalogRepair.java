package ac.grim.grimac.internal.storage.checks;

import ac.grim.grimac.api.storage.check.CheckCatalogRepairResult;
import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Map;

@ApiStatus.Internal
public final class JdbcCheckCatalogRepair {
   public static final String STUB_VERSION = "0.0.0-stub";

   private JdbcCheckCatalogRepair() {
   }

   public static @NotNull CheckCatalogRepairResult run(JdbcCheckCatalogPersistence.@NotNull ConnectionFactory connections, @NotNull String checksTable, @NotNull String violationsTable, @NotNull Map<Integer, Integer> legacyToCatalogCheckIds, @Nullable String introducedVersionReplacement) throws SQLException {
      Connection c = connections.open();

      CheckCatalogRepairResult var11;
      try {
         boolean autoCommit = c.getAutoCommit();
         c.setAutoCommit(false);

         try {
            long violationsUpdated = rewriteViolationIds(c, violationsTable, legacyToCatalogCheckIds);
            long versionsUpdated = repairStubVersions(c, checksTable, introducedVersionReplacement);
            c.commit();
            var11 = new CheckCatalogRepairResult(legacyToCatalogCheckIds.size(), violationsUpdated, versionsUpdated);
         } catch (RuntimeException | SQLException e) {
            try {
               c.rollback();
            } catch (SQLException var24) {
            }

            throw e;
         } finally {
            try {
               c.setAutoCommit(autoCommit);
            } catch (SQLException var23) {
            }

         }
      } catch (Throwable var27) {
         if (c != null) {
            try {
               c.close();
            } catch (Throwable var22) {
               var27.addSuppressed(var22);
            }
         }

         throw var27;
      }

      if (c != null) {
         c.close();
      }

      return var11;
   }

   private static long rewriteViolationIds(Connection c, String violationsTable, Map<Integer, Integer> legacyToCatalogCheckIds) throws SQLException {
      if (legacyToCatalogCheckIds.isEmpty()) {
         return 0L;
      } else {
         long updated = 0L;
         PreparedStatement ps = c.prepareStatement("UPDATE " + violationsTable + " SET check_id = ? WHERE check_id = ?");

         try {
            for(Map.Entry<Integer, Integer> e : legacyToCatalogCheckIds.entrySet()) {
               int legacyId = (Integer)e.getKey();
               int catalogId = (Integer)e.getValue();
               if (legacyId != catalogId) {
                  ps.setInt(1, catalogId);
                  ps.setInt(2, legacyId);
                  updated += (long)ps.executeUpdate();
               }
            }
         } catch (Throwable var11) {
            if (ps != null) {
               try {
                  ps.close();
               } catch (Throwable var10) {
                  var11.addSuppressed(var10);
               }
            }

            throw var11;
         }

         if (ps != null) {
            ps.close();
         }

         return updated;
      }
   }

   private static long repairStubVersions(Connection c, String checksTable, @Nullable String introducedVersionReplacement) throws SQLException {
      if (introducedVersionReplacement != null && !introducedVersionReplacement.isBlank()) {
         PreparedStatement ps = c.prepareStatement("UPDATE " + checksTable + " SET introduced_version = ? WHERE introduced_version = ?");

         long var4;
         try {
            ps.setString(1, introducedVersionReplacement);
            ps.setString(2, "0.0.0-stub");
            var4 = (long)ps.executeUpdate();
         } catch (Throwable var7) {
            if (ps != null) {
               try {
                  ps.close();
               } catch (Throwable var6) {
                  var7.addSuppressed(var6);
               }
            }

            throw var7;
         }

         if (ps != null) {
            ps.close();
         }

         return var4;
      } else {
         return 0L;
      }
   }
}
