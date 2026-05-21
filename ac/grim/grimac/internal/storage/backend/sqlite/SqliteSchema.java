package ac.grim.grimac.internal.storage.backend.sqlite;

import ac.grim.grimac.api.storage.config.TableNames;
import ac.grim.grimac.internal.storage.checks.LegacyKeyRenames;
import ac.grim.grimac.internal.storage.util.UuidCodec;
import ac.grim.grimac.internal.storage.util.UuidV7;
import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Map;
import java.util.UUID;

@ApiStatus.Internal
public final class SqliteSchema {
   public static final int CURRENT_VERSION = 4;

   private SqliteSchema() {
   }

   public static void ensureInitialized(Connection c, String grimCoreVersion, TableNames t) throws SQLException {
      Statement s = c.createStatement();

      try {
         s.executeUpdate("CREATE TABLE IF NOT EXISTS " + t.meta() + " (id INTEGER PRIMARY KEY CHECK (id = 0), schema_version INTEGER NOT NULL, grim_core_version TEXT, initialized_at INTEGER NOT NULL, last_migration_at INTEGER NOT NULL)");
      } catch (Throwable var14) {
         if (s != null) {
            try {
               s.close();
            } catch (Throwable var11) {
               var14.addSuppressed(var11);
            }
         }

         throw var14;
      }

      if (s != null) {
         s.close();
      }

      int existing = readSchemaVersion(c, t);
      if (existing < 0) {
         applyCurrent(c, t);
         long now = System.currentTimeMillis();
         PreparedStatement ps = c.prepareStatement("INSERT INTO " + t.meta() + "(id, schema_version, grim_core_version, initialized_at, last_migration_at) VALUES (0, ?, ?, ?, ?)");

         try {
            ps.setInt(1, 4);
            ps.setString(2, grimCoreVersion);
            ps.setLong(3, now);
            ps.setLong(4, now);
            ps.executeUpdate();
         } catch (Throwable var13) {
            if (ps != null) {
               try {
                  ps.close();
               } catch (Throwable var10) {
                  var13.addSuppressed(var10);
               }
            }

            throw var13;
         }

         if (ps != null) {
            ps.close();
         }

      } else if (existing > 4) {
         throw new SQLException("[grim-datastore] SQLite schema is version " + existing + " but this core supports up to 4; refusing to downgrade. Roll Grim forward.");
      } else {
         if (existing < 2) {
            migrateV1ToV2(c, t);
         }

         if (existing < 3) {
            migrateV2ToV3(c, t);
         }

         if (existing < 4) {
            migrateV3ToV4(c, t);
         }

         if (existing < 4) {
            PreparedStatement ps = c.prepareStatement("UPDATE " + t.meta() + " SET schema_version = ?, last_migration_at = ? WHERE id = 0");

            try {
               ps.setInt(1, 4);
               ps.setLong(2, System.currentTimeMillis());
               ps.executeUpdate();
            } catch (Throwable var12) {
               if (ps != null) {
                  try {
                     ps.close();
                  } catch (Throwable var9) {
                     var12.addSuppressed(var9);
                  }
               }

               throw var12;
            }

            if (ps != null) {
               ps.close();
            }
         }

      }
   }

   private static void migrateV1ToV2(Connection c, TableNames t) throws SQLException {
      Statement s = c.createStatement();

      try {
         s.executeUpdate("ALTER TABLE " + t.sessions() + " ADD COLUMN closed_at INTEGER");
      } catch (Throwable var6) {
         if (s != null) {
            try {
               s.close();
            } catch (Throwable var5) {
               var6.addSuppressed(var5);
            }
         }

         throw var6;
      }

      if (s != null) {
         s.close();
      }

   }

   private static void migrateV2ToV3(Connection c, TableNames t) throws SQLException {
      PreparedStatement ps = c.prepareStatement("UPDATE " + t.checks() + " SET stable_key = ? WHERE stable_key = ?");

      try {
         for(Map.Entry<String, String> e : LegacyKeyRenames.OLD_TO_NEW.entrySet()) {
            ps.setString(1, (String)e.getValue());
            ps.setString(2, (String)e.getKey());
            ps.addBatch();
         }

         ps.executeBatch();
      } catch (Throwable var6) {
         if (ps != null) {
            try {
               ps.close();
            } catch (Throwable var5) {
               var6.addSuppressed(var5);
            }
         }

         throw var6;
      }

      if (ps != null) {
         ps.close();
      }

   }

   private static void migrateV3ToV4(Connection c, TableNames t) throws SQLException {
      String oldTable = t.violations();
      String newTable = t.violations() + "_uuid_v7_tmp";
      boolean priorAutoCommit = c.getAutoCommit();
      c.setAutoCommit(false);

      try {
         Statement s = c.createStatement();

         try {
            s.executeUpdate("DROP TABLE IF EXISTS " + newTable);
            s.executeUpdate("CREATE TABLE " + newTable + " (id BLOB PRIMARY KEY, session_id BLOB NOT NULL, player_uuid BLOB NOT NULL, check_id INTEGER NOT NULL, vl REAL NOT NULL, occurred_at INTEGER NOT NULL, verbose TEXT, verbose_format INTEGER NOT NULL DEFAULT 0, metadata TEXT)");
         } catch (Throwable var33) {
            if (s != null) {
               try {
                  s.close();
               } catch (Throwable var31) {
                  var33.addSuppressed(var31);
               }
            }

            throw var33;
         }

         if (s != null) {
            s.close();
         }

         PreparedStatement sel = c.prepareStatement("SELECT id, session_id, player_uuid, check_id, vl, occurred_at, verbose, verbose_format, metadata FROM " + oldTable);

         try {
            PreparedStatement ins = c.prepareStatement("INSERT INTO " + newTable + "(id, session_id, player_uuid, check_id, vl, occurred_at, verbose, verbose_format, metadata) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)");

            try {
               ResultSet rs = sel.executeQuery();

               try {
                  int batched = 0;

                  while(rs.next()) {
                     long occurred = rs.getLong("occurred_at");
                     UUID newId = UuidV7.fromTimestampMs(occurred, rs.getLong("id"));
                     ins.setBytes(1, UuidCodec.toBytes(newId));
                     ins.setBytes(2, rs.getBytes("session_id"));
                     ins.setBytes(3, rs.getBytes("player_uuid"));
                     ins.setInt(4, rs.getInt("check_id"));
                     ins.setDouble(5, rs.getDouble("vl"));
                     ins.setLong(6, occurred);
                     ins.setString(7, rs.getString("verbose"));
                     ins.setInt(8, rs.getInt("verbose_format"));
                     ins.setString(9, rs.getString("metadata"));
                     ins.addBatch();
                     ++batched;
                     if (batched % 1024 == 0) {
                        ins.executeBatch();
                     }
                  }

                  ins.executeBatch();
               } catch (Throwable var34) {
                  if (rs != null) {
                     try {
                        rs.close();
                     } catch (Throwable var30) {
                        var34.addSuppressed(var30);
                     }
                  }

                  throw var34;
               }

               if (rs != null) {
                  rs.close();
               }
            } catch (Throwable var35) {
               if (ins != null) {
                  try {
                     ins.close();
                  } catch (Throwable var29) {
                     var35.addSuppressed(var29);
                  }
               }

               throw var35;
            }

            if (ins != null) {
               ins.close();
            }
         } catch (Throwable var36) {
            if (sel != null) {
               try {
                  sel.close();
               } catch (Throwable var28) {
                  var36.addSuppressed(var28);
               }
            }

            throw var36;
         }

         if (sel != null) {
            sel.close();
         }

         Statement s = c.createStatement();

         try {
            s.executeUpdate("DROP TABLE " + oldTable);
            s.executeUpdate("ALTER TABLE " + newTable + " RENAME TO " + oldTable);
            s.executeUpdate("CREATE INDEX idx_" + oldTable + "_session_time ON " + oldTable + "(session_id, occurred_at, id)");
            s.executeUpdate("CREATE INDEX idx_" + oldTable + "_player ON " + oldTable + "(player_uuid)");
         } catch (Throwable var32) {
            if (s != null) {
               try {
                  s.close();
               } catch (Throwable var27) {
                  var32.addSuppressed(var27);
               }
            }

            throw var32;
         }

         if (s != null) {
            s.close();
         }

         c.commit();
      } catch (SQLException e) {
         try {
            c.rollback();
         } catch (SQLException var26) {
         }

         throw e;
      } finally {
         c.setAutoCommit(priorAutoCommit);
      }

   }

   public static int readSchemaVersion(Connection c, TableNames t) throws SQLException {
      try {
         PreparedStatement ps = c.prepareStatement("SELECT schema_version FROM " + t.meta() + " WHERE id = 0");

         int var4;
         label89: {
            try {
               ResultSet rs = ps.executeQuery();

               label91: {
                  try {
                     if (!rs.next()) {
                        var4 = -1;
                        break label91;
                     }

                     var4 = rs.getInt(1);
                  } catch (Throwable var8) {
                     if (rs != null) {
                        try {
                           rs.close();
                        } catch (Throwable var7) {
                           var8.addSuppressed(var7);
                        }
                     }

                     throw var8;
                  }

                  if (rs != null) {
                     rs.close();
                  }
                  break label89;
               }

               if (rs != null) {
                  rs.close();
               }
            } catch (Throwable var9) {
               if (ps != null) {
                  try {
                     ps.close();
                  } catch (Throwable var6) {
                     var9.addSuppressed(var6);
                  }
               }

               throw var9;
            }

            if (ps != null) {
               ps.close();
            }

            return var4;
         }

         if (ps != null) {
            ps.close();
         }

         return var4;
      } catch (SQLException var10) {
         String msg = var10.getMessage() == null ? "" : var10.getMessage();
         if (msg.contains("no such table")) {
            return -1;
         } else {
            throw var10;
         }
      }
   }

   private static void applyCurrent(Connection c, TableNames t) throws SQLException {
      Statement s = c.createStatement();

      try {
         s.executeUpdate("CREATE TABLE " + t.checks() + " (check_id INTEGER PRIMARY KEY AUTOINCREMENT, stable_key TEXT NOT NULL UNIQUE, display TEXT, description TEXT, introduced_version TEXT, introduced_at INTEGER, removed_version TEXT)");
         s.executeUpdate("CREATE TABLE " + t.players() + " (uuid BLOB PRIMARY KEY, current_name TEXT, current_name_lower TEXT, first_seen INTEGER NOT NULL, last_seen INTEGER NOT NULL)");
         String var10001 = t.players();
         s.executeUpdate("CREATE INDEX idx_" + var10001 + "_name_lower ON " + t.players() + "(current_name_lower)");
         s.executeUpdate("CREATE TABLE " + t.sessions() + " (session_id BLOB PRIMARY KEY, player_uuid BLOB NOT NULL, server_name TEXT, started_at INTEGER NOT NULL, last_activity INTEGER NOT NULL, closed_at INTEGER, grim_version TEXT, client_brand TEXT, client_version_pvn INTEGER NOT NULL DEFAULT -1, server_version TEXT, replay_clips_json TEXT)");
         var10001 = t.sessions();
         s.executeUpdate("CREATE INDEX idx_" + var10001 + "_player_started ON " + t.sessions() + "(player_uuid, started_at DESC)");
         s.executeUpdate("CREATE TABLE " + t.violations() + " (id BLOB PRIMARY KEY, session_id BLOB NOT NULL, player_uuid BLOB NOT NULL, check_id INTEGER NOT NULL, vl REAL NOT NULL, occurred_at INTEGER NOT NULL, verbose TEXT, verbose_format INTEGER NOT NULL DEFAULT 0, metadata TEXT)");
         var10001 = t.violations();
         s.executeUpdate("CREATE INDEX idx_" + var10001 + "_session_time ON " + t.violations() + "(session_id, occurred_at, id)");
         var10001 = t.violations();
         s.executeUpdate("CREATE INDEX idx_" + var10001 + "_player ON " + t.violations() + "(player_uuid)");
         s.executeUpdate("CREATE TABLE " + t.settings() + " (scope TEXT NOT NULL, scope_key TEXT NOT NULL, key TEXT NOT NULL, value BLOB NOT NULL, updated_at INTEGER NOT NULL, PRIMARY KEY (scope, scope_key, key))");
      } catch (Throwable var6) {
         if (s != null) {
            try {
               s.close();
            } catch (Throwable var5) {
               var6.addSuppressed(var5);
            }
         }

         throw var6;
      }

      if (s != null) {
         s.close();
      }

   }
}
