package ac.grim.grimac.internal.storage.migrate;

import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import java.nio.ByteBuffer;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

@ApiStatus.Internal
public final class V0Reader {
   private final String jdbcUrl;
   private final @Nullable String username;
   private final @Nullable String password;

   public V0Reader(String jdbcUrl) {
      this(jdbcUrl, (String)null, (String)null);
   }

   public V0Reader(String jdbcUrl, @Nullable String username, @Nullable String password) {
      this.jdbcUrl = jdbcUrl;
      this.username = username;
      this.password = password;
   }

   private Connection open() throws SQLException {
      return this.username == null && this.password == null ? DriverManager.getConnection(this.jdbcUrl) : DriverManager.getConnection(this.jdbcUrl, this.username, this.password);
   }

   public boolean isLegacyStorePresent() {
      try {
         Connection c = this.open();

         boolean var4;
         label95: {
            try {
               DatabaseMetaData md = c.getMetaData();
               ResultSet rs = md.getTables((String)null, (String)null, "grim_history_violations", (String[])null);

               label97: {
                  try {
                     if (!rs.next()) {
                        break label97;
                     }

                     var4 = true;
                  } catch (Throwable var10) {
                     if (rs != null) {
                        try {
                           rs.close();
                        } catch (Throwable var8) {
                           var10.addSuppressed(var8);
                        }
                     }

                     throw var10;
                  }

                  if (rs != null) {
                     rs.close();
                  }
                  break label95;
               }

               if (rs != null) {
                  rs.close();
               }

               rs = md.getTables((String)null, (String)null, "GRIM_HISTORY_VIOLATIONS", (String[])null);

               try {
                  var4 = rs.next();
               } catch (Throwable var9) {
                  if (rs != null) {
                     try {
                        rs.close();
                     } catch (Throwable var7) {
                        var9.addSuppressed(var7);
                     }
                  }

                  throw var9;
               }

               if (rs != null) {
                  rs.close();
               }
            } catch (Throwable var11) {
               if (c != null) {
                  try {
                     c.close();
                  } catch (Throwable var6) {
                     var11.addSuppressed(var6);
                  }
               }

               throw var11;
            }

            if (c != null) {
               c.close();
            }

            return var4;
         }

         if (c != null) {
            c.close();
         }

         return var4;
      } catch (SQLException var12) {
         return false;
      }
   }

   public Map<Integer, String> loadLookup(String table, String stringColumn) throws SQLException {
      Map<Integer, String> out = new LinkedHashMap();
      Connection c = this.open();

      try {
         PreparedStatement ps = c.prepareStatement("SELECT id, " + stringColumn + " FROM " + table);

         try {
            ResultSet rs = ps.executeQuery();

            try {
               while(rs.next()) {
                  out.put(rs.getInt(1), rs.getString(2));
               }
            } catch (Throwable var12) {
               if (rs != null) {
                  try {
                     rs.close();
                  } catch (Throwable var11) {
                     var12.addSuppressed(var11);
                  }
               }

               throw var12;
            }

            if (rs != null) {
               rs.close();
            }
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
      } catch (Throwable var14) {
         if (c != null) {
            try {
               c.close();
            } catch (Throwable var9) {
               var14.addSuppressed(var9);
            }
         }

         throw var14;
      }

      if (c != null) {
         c.close();
      }

      return out;
   }

   public long maxViolationId() throws SQLException {
      Connection c = this.open();

      long var4;
      try {
         PreparedStatement ps = c.prepareStatement("SELECT COALESCE(MAX(id), 0) FROM grim_history_violations");

         try {
            ResultSet rs = ps.executeQuery();

            try {
               var4 = rs.next() ? rs.getLong(1) : 0L;
            } catch (Throwable var9) {
               if (rs != null) {
                  try {
                     rs.close();
                  } catch (Throwable var8) {
                     var9.addSuppressed(var8);
                  }
               }

               throw var9;
            }

            if (rs != null) {
               rs.close();
            }
         } catch (Throwable var10) {
            if (ps != null) {
               try {
                  ps.close();
               } catch (Throwable var7) {
                  var10.addSuppressed(var7);
               }
            }

            throw var10;
         }

         if (ps != null) {
            ps.close();
         }
      } catch (Throwable var11) {
         if (c != null) {
            try {
               c.close();
            } catch (Throwable var6) {
               var11.addSuppressed(var6);
            }
         }

         throw var11;
      }

      if (c != null) {
         c.close();
      }

      return var4;
   }

   public List<V0Violation> readChunk(long afterId, int limit) throws SQLException {
      List<V0Violation> out = new ArrayList(limit);
      Connection c = this.open();

      try {
         PreparedStatement ps = c.prepareStatement("SELECT id, server_id, uuid, check_name_id, verbose, vl, created_at, grim_version_id, client_brand_id, client_version_id, server_version_id FROM grim_history_violations WHERE id > ? ORDER BY uuid ASC, created_at ASC, id ASC LIMIT ?");

         try {
            ps.setLong(1, afterId);
            ps.setInt(2, limit);
            ResultSet rs = ps.executeQuery();

            try {
               while(rs.next()) {
                  out.add(mapRow(rs));
               }
            } catch (Throwable var13) {
               if (rs != null) {
                  try {
                     rs.close();
                  } catch (Throwable var12) {
                     var13.addSuppressed(var12);
                  }
               }

               throw var13;
            }

            if (rs != null) {
               rs.close();
            }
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
      } catch (Throwable var15) {
         if (c != null) {
            try {
               c.close();
            } catch (Throwable var10) {
               var15.addSuppressed(var10);
            }
         }

         throw var15;
      }

      if (c != null) {
         c.close();
      }

      return out;
   }

   public void streamAll(Consumer<V0Violation> consumer) throws SQLException {
      Connection c = this.open();

      try {
         PreparedStatement ps = c.prepareStatement("SELECT id, server_id, uuid, check_name_id, verbose, vl, created_at, grim_version_id, client_brand_id, client_version_id, server_version_id FROM grim_history_violations ORDER BY uuid ASC, created_at ASC, id ASC");

         try {
            ps.setFetchSize(1000);
            ResultSet rs = ps.executeQuery();

            try {
               while(rs.next()) {
                  consumer.accept(mapRow(rs));
               }
            } catch (Throwable var10) {
               if (rs != null) {
                  try {
                     rs.close();
                  } catch (Throwable var9) {
                     var10.addSuppressed(var9);
                  }
               }

               throw var10;
            }

            if (rs != null) {
               rs.close();
            }
         } catch (Throwable var11) {
            if (ps != null) {
               try {
                  ps.close();
               } catch (Throwable var8) {
                  var11.addSuppressed(var8);
               }
            }

            throw var11;
         }

         if (ps != null) {
            ps.close();
         }
      } catch (Throwable var12) {
         if (c != null) {
            try {
               c.close();
            } catch (Throwable var7) {
               var12.addSuppressed(var7);
            }
         }

         throw var12;
      }

      if (c != null) {
         c.close();
      }

   }

   private static V0Violation mapRow(ResultSet rs) throws SQLException {
      long id = rs.getLong(1);
      int serverId = rs.getInt(2);
      UUID player = parseLegacyUuid(rs.getBytes(3));
      int checkId = rs.getInt(4);
      String verbose = rs.getString(5);
      double vl = rs.getDouble(6);
      long createdAt = rs.getLong(7);
      int grimV = rs.getInt(8);
      int brandId = rs.getInt(9);
      int clientV = rs.getInt(10);
      int serverV = rs.getInt(11);
      return new V0Violation(id, player, serverId, checkId, grimV, brandId, clientV, serverV, vl, createdAt, verbose);
   }

   private static UUID parseLegacyUuid(byte[] bytes) {
      if (bytes != null && bytes.length == 16) {
         ByteBuffer bb = ByteBuffer.wrap(bytes);
         return new UUID(bb.getLong(), bb.getLong());
      } else {
         throw new IllegalStateException("v0 uuid bytes must be 16, got " + (bytes == null ? -1 : bytes.length));
      }
   }

   public static record V0Violation(long legacyId, UUID playerUuid, int serverId, int checkNameId, int grimVersionId, int clientBrandId, int clientVersionId, int serverVersionId, double vl, long createdAtEpochMs, String verbose) {
   }
}
