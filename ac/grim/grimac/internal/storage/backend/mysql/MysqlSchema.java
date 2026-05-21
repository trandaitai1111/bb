package ac.grim.grimac.internal.storage.backend.mysql;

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
public final class MysqlSchema {
   public static final int CURRENT_VERSION = 9;

   private MysqlSchema() {
   }

   public static void ensureInitialized(Connection c, String grimCoreVersion, TableNames t, MysqlDialect dialect) throws SQLException {
      Statement s = c.createStatement();

      try {
         String var10001 = t.meta();
         s.executeUpdate("CREATE TABLE IF NOT EXISTS " + var10001 + " (id TINYINT PRIMARY KEY, schema_version INT NOT NULL, grim_core_version VARCHAR(64), initialized_at BIGINT NOT NULL, last_migration_at BIGINT NOT NULL, CONSTRAINT " + t.meta() + "_singleton CHECK (id = 0)) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
      } catch (Throwable var15) {
         if (s != null) {
            try {
               s.close();
            } catch (Throwable var12) {
               var15.addSuppressed(var12);
            }
         }

         throw var15;
      }

      if (s != null) {
         s.close();
      }

      int existing = readSchemaVersion(c, t);
      if (existing < 0) {
         applyBaseline(c, t, dialect);
         long now = System.currentTimeMillis();
         PreparedStatement ps = c.prepareStatement("INSERT INTO " + t.meta() + "(id, schema_version, grim_core_version, initialized_at, last_migration_at) VALUES (0, ?, ?, ?, ?)");

         try {
            ps.setInt(1, 9);
            ps.setString(2, grimCoreVersion);
            ps.setLong(3, now);
            ps.setLong(4, now);
            ps.executeUpdate();
         } catch (Throwable var14) {
            if (ps != null) {
               try {
                  ps.close();
               } catch (Throwable var11) {
                  var14.addSuppressed(var11);
               }
            }

            throw var14;
         }

         if (ps != null) {
            ps.close();
         }

      } else if (existing > 9) {
         throw new SQLException("[grim-datastore] MySQL schema is version " + existing + " but this core supports up to 9; refusing to downgrade. Roll Grim forward.");
      } else {
         if (existing < 6) {
            migrateV5ToV6(c, t);
         }

         if (existing < 7) {
            migrateV6ToV7(c, t);
         }

         if (existing < 8) {
            migrateV7ToV8(c, t, dialect);
         }

         if (existing < 9) {
            migrateV8ToV9(c, t);
         }

         if (existing < 9) {
            PreparedStatement ps = c.prepareStatement("UPDATE " + t.meta() + " SET schema_version = ?, last_migration_at = ? WHERE id = 0");

            try {
               ps.setInt(1, 9);
               ps.setLong(2, System.currentTimeMillis());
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
         }

      }
   }

   private static void migrateV5ToV6(Connection c, TableNames t) throws SQLException {
      Statement s = c.createStatement();

      try {
         s.executeUpdate("ALTER TABLE " + t.sessions() + " ADD COLUMN closed_at BIGINT NULL");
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

   private static void migrateV6ToV7(Connection c, TableNames t) throws SQLException {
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

   public static int readSchemaVersion(Connection c, TableNames t) throws SQLException {
      try {
         PreparedStatement ps = c.prepareStatement("SELECT schema_version FROM " + t.meta() + " WHERE id = 0");

         int var4;
         label91: {
            try {
               ResultSet rs = ps.executeQuery();

               label93: {
                  try {
                     if (!rs.next()) {
                        var4 = -1;
                        break label93;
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
                  break label91;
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
         if (!msg.contains("doesn't exist") && var10.getErrorCode() != 1146) {
            throw var10;
         } else {
            return -1;
         }
      }
   }

   private static void migrateV7ToV8(Connection c, TableNames t, MysqlDialect dialect) throws SQLException {
      Statement s = c.createStatement();

      try {
         dialect.migrateV7ToV8(s, t);
      } catch (Throwable var7) {
         if (s != null) {
            try {
               s.close();
            } catch (Throwable var6) {
               var7.addSuppressed(var6);
            }
         }

         throw var7;
      }

      if (s != null) {
         s.close();
      }

   }

   private static void applyBaseline(Connection c, TableNames t, MysqlDialect dialect) throws SQLException {
      Statement s = c.createStatement();

      try {
         dialect.applyBaseline(s, t);
      } catch (Throwable var7) {
         if (s != null) {
            try {
               s.close();
            } catch (Throwable var6) {
               var7.addSuppressed(var6);
            }
         }

         throw var7;
      }

      if (s != null) {
         s.close();
      }

   }

   private static void migrateV8ToV9(Connection c, TableNames t) throws SQLException {
      String oldTable = t.violations();
      String newTable = t.violations() + "_uuid_v7_tmp";
      String backupTable = t.violations() + "_pre_v9_backup";
      if (violationsIdIsBinary16(c, oldTable)) {
         Statement s = c.createStatement();

         try {
            s.executeUpdate("DROP TABLE IF EXISTS " + backupTable);
         } catch (Throwable var20) {
            if (s != null) {
               try {
                  s.close();
               } catch (Throwable var17) {
                  var20.addSuppressed(var17);
               }
            }

            throw var20;
         }

         if (s != null) {
            s.close();
         }

      } else {
         Statement s = c.createStatement();

         try {
            s.executeUpdate("DROP TABLE IF EXISTS " + newTable);
            s.executeUpdate("DROP TABLE IF EXISTS " + backupTable);
            s.executeUpdate("CREATE TABLE " + newTable + " (id BINARY(16) PRIMARY KEY, session_id BINARY(16) NOT NULL, player_uuid BINARY(16) NOT NULL, check_id INT NOT NULL, vl DOUBLE NOT NULL, occurred_at BIGINT NOT NULL, verbose MEDIUMTEXT, verbose_format INT NOT NULL DEFAULT 0, metadata MEDIUMTEXT, INDEX idx_" + oldTable + "_session_time (session_id, occurred_at, id), INDEX idx_" + oldTable + "_player (player_uuid)) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
         } catch (Throwable var19) {
            if (s != null) {
               try {
                  s.close();
               } catch (Throwable var16) {
                  var19.addSuppressed(var16);
               }
            }

            throw var19;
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
               } catch (Throwable var21) {
                  if (rs != null) {
                     try {
                        rs.close();
                     } catch (Throwable var15) {
                        var21.addSuppressed(var15);
                     }
                  }

                  throw var21;
               }

               if (rs != null) {
                  rs.close();
               }
            } catch (Throwable var22) {
               if (ins != null) {
                  try {
                     ins.close();
                  } catch (Throwable var14) {
                     var22.addSuppressed(var14);
                  }
               }

               throw var22;
            }

            if (ins != null) {
               ins.close();
            }
         } catch (Throwable var23) {
            if (sel != null) {
               try {
                  sel.close();
               } catch (Throwable var13) {
                  var23.addSuppressed(var13);
               }
            }

            throw var23;
         }

         if (sel != null) {
            sel.close();
         }

         Statement s = c.createStatement();

         try {
            s.executeUpdate("RENAME TABLE " + oldTable + " TO " + backupTable + ", " + newTable + " TO " + oldTable);
            s.executeUpdate("DROP TABLE IF EXISTS " + backupTable);
         } catch (Throwable var18) {
            if (s != null) {
               try {
                  s.close();
               } catch (Throwable var12) {
                  var18.addSuppressed(var12);
               }
            }

            throw var18;
         }

         if (s != null) {
            s.close();
         }

      }
   }

   private static boolean violationsIdIsBinary16(Connection c, String table) throws SQLException {
      PreparedStatement ps = c.prepareStatement("SELECT DATA_TYPE FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ? AND COLUMN_NAME = 'id'");

      boolean var4;
      label73: {
         try {
            ps.setString(1, table);
            ResultSet rs = ps.executeQuery();

            label75: {
               try {
                  if (rs.next()) {
                     var4 = "binary".equalsIgnoreCase(rs.getString(1));
                     break label75;
                  }

                  var4 = false;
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
               break label73;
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
   }
}
