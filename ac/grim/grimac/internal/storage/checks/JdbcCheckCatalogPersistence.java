package ac.grim.grimac.internal.storage.checks;

import ac.grim.grimac.api.storage.check.CheckCatalogPersistence;
import ac.grim.grimac.api.storage.check.CheckCatalogRow;
import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

@ApiStatus.Internal
public final class JdbcCheckCatalogPersistence implements CheckCatalogPersistence {
   private final ConnectionFactory connections;
   private final String checksTable;
   private final String sequenceAlignmentSql;

   public JdbcCheckCatalogPersistence(ConnectionFactory connections, String checksTable) {
      this(connections, checksTable, (String)null);
   }

   public JdbcCheckCatalogPersistence(ConnectionFactory connections, String checksTable, @Nullable String sequenceAlignmentSql) {
      this.connections = connections;
      this.checksTable = checksTable;
      this.sequenceAlignmentSql = sequenceAlignmentSql;
   }

   public Iterable<CheckCatalogRow> loadAll() {
      List<CheckCatalogRow> out = new ArrayList();

      try {
         Connection c = this.connections.open();

         try {
            PreparedStatement ps = c.prepareStatement("SELECT check_id, stable_key, display, description, introduced_version, introduced_at FROM " + this.checksTable);

            try {
               ResultSet rs = ps.executeQuery();

               long introducedAt;
               try {
                  for(; rs.next(); out.add(new CheckCatalogRow(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5), introducedAt))) {
                     introducedAt = rs.getLong(6);
                     if (rs.wasNull()) {
                        introducedAt = 0L;
                     }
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

         return out;
      } catch (SQLException e) {
         throw new RuntimeException("failed to load " + this.checksTable, e);
      }
   }

   public int insert(String stableKey, @Nullable String display, @Nullable String description, @Nullable String introducedVersion, long introducedAt) {
      try {
         Connection c = this.connections.open();

         int var10;
         try {
            PreparedStatement ps = c.prepareStatement("INSERT INTO " + this.checksTable + "(stable_key, display, description, introduced_version, introduced_at) VALUES (?, ?, ?, ?, ?)", 1);

            try {
               ps.setString(1, stableKey);
               bindNullableString(ps, 2, display);
               bindNullableString(ps, 3, description);
               bindNullableString(ps, 4, introducedVersion);
               ps.setLong(5, introducedAt);
               ps.executeUpdate();
               ResultSet keys = ps.getGeneratedKeys();

               try {
                  if (!keys.next()) {
                     throw new SQLException("no generated key for " + this.checksTable + " insert");
                  }

                  var10 = keys.getInt(1);
               } catch (Throwable var15) {
                  if (keys != null) {
                     try {
                        keys.close();
                     } catch (Throwable var14) {
                        var15.addSuppressed(var14);
                     }
                  }

                  throw var15;
               }

               if (keys != null) {
                  keys.close();
               }
            } catch (Throwable var16) {
               if (ps != null) {
                  try {
                     ps.close();
                  } catch (Throwable var13) {
                     var16.addSuppressed(var13);
                  }
               }

               throw var16;
            }

            if (ps != null) {
               ps.close();
            }
         } catch (Throwable var17) {
            if (c != null) {
               try {
                  c.close();
               } catch (Throwable var12) {
                  var17.addSuppressed(var12);
               }
            }

            throw var17;
         }

         if (c != null) {
            c.close();
         }

         return var10;
      } catch (SQLException e) {
         Integer existing = this.findExistingId(stableKey);
         if (existing != null) {
            return existing;
         } else {
            throw new RuntimeException("failed to insert " + this.checksTable + " row for " + stableKey, e);
         }
      }
   }

   public void upsert(CheckCatalogRow row) {
      this.validateNoConflict(row);

      try {
         Connection c = this.connections.open();

         try {
            try {
               PreparedStatement ps = c.prepareStatement("INSERT INTO " + this.checksTable + "(check_id, stable_key, display, description, introduced_version, introduced_at) VALUES (?, ?, ?, ?, ?, ?)");

               try {
                  this.bindRow(ps, row);
                  ps.executeUpdate();
               } catch (Throwable var10) {
                  if (ps != null) {
                     try {
                        ps.close();
                     } catch (Throwable var9) {
                        var10.addSuppressed(var9);
                     }
                  }

                  throw var10;
               }

               if (ps != null) {
                  ps.close();
               }
            } catch (SQLException var12) {
               SQLException duplicateOrConflict = var12;
               this.validateNoConflict(row);
               PreparedStatement ps = c.prepareStatement("UPDATE " + this.checksTable + " SET stable_key = ?, display = ?, description = ?, introduced_version = ?, introduced_at = ? WHERE check_id = ?");

               try {
                  ps.setString(1, row.stableKey());
                  bindNullableString(ps, 2, row.display());
                  bindNullableString(ps, 3, row.description());
                  bindNullableString(ps, 4, row.introducedVersion());
                  ps.setLong(5, row.introducedAt());
                  ps.setInt(6, row.checkId());
                  if (ps.executeUpdate() == 0) {
                     throw duplicateOrConflict;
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
            }

            this.alignSequence(c);
         } catch (Throwable var13) {
            if (c != null) {
               try {
                  c.close();
               } catch (Throwable var7) {
                  var13.addSuppressed(var7);
               }
            }

            throw var13;
         }

         if (c != null) {
            c.close();
         }

      } catch (SQLException e) {
         throw new RuntimeException("failed to upsert " + this.checksTable + " row for " + row.stableKey(), e);
      }
   }

   private void validateNoConflict(CheckCatalogRow row) {
      String stableKeyForId = this.findStableKeyById(row.checkId());
      if (stableKeyForId != null && !stableKeyForId.equals(row.stableKey())) {
         throw new IllegalStateException("check_id " + row.checkId() + " already maps to stable key " + stableKeyForId + ", cannot import " + row.stableKey());
      } else {
         Integer idForStableKey = this.findExistingId(row.stableKey());
         if (idForStableKey != null && idForStableKey != row.checkId()) {
            throw new IllegalStateException("stable key " + row.stableKey() + " already maps to check_id " + idForStableKey + ", cannot import as " + row.checkId());
         }
      }
   }

   public void updateDisplayAndDescription(int checkId, @Nullable String display, @Nullable String description) {
      try {
         Connection c = this.connections.open();

         try {
            PreparedStatement ps = c.prepareStatement("UPDATE " + this.checksTable + " SET display = ?, description = ? WHERE check_id = ?");

            try {
               bindNullableString(ps, 1, display);
               bindNullableString(ps, 2, description);
               ps.setInt(3, checkId);
               ps.executeUpdate();
            } catch (Throwable var10) {
               if (ps != null) {
                  try {
                     ps.close();
                  } catch (Throwable var9) {
                     var10.addSuppressed(var9);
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
               } catch (Throwable var8) {
                  var11.addSuppressed(var8);
               }
            }

            throw var11;
         }

         if (c != null) {
            c.close();
         }

      } catch (SQLException e) {
         throw new RuntimeException("failed to update " + this.checksTable + " display/description", e);
      }
   }

   private Integer findExistingId(String stableKey) {
      try {
         Connection c = this.connections.open();

         Integer var5;
         label110: {
            try {
               PreparedStatement ps;
               label102: {
                  ps = c.prepareStatement("SELECT check_id FROM " + this.checksTable + " WHERE stable_key = ?");

                  try {
                     ps.setString(1, stableKey);
                     ResultSet rs = ps.executeQuery();

                     label84: {
                        try {
                           if (rs.next()) {
                              var5 = rs.getInt(1);
                              break label84;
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
                        break label102;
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
                  break label110;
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

            return null;
         }

         if (c != null) {
            c.close();
         }

         return var5;
      } catch (SQLException var13) {
         return null;
      }
   }

   private String findStableKeyById(int checkId) {
      try {
         Connection c = this.connections.open();

         String var5;
         label110: {
            try {
               PreparedStatement ps;
               label102: {
                  ps = c.prepareStatement("SELECT stable_key FROM " + this.checksTable + " WHERE check_id = ?");

                  try {
                     ps.setInt(1, checkId);
                     ResultSet rs = ps.executeQuery();

                     label84: {
                        try {
                           if (rs.next()) {
                              var5 = rs.getString(1);
                              break label84;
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
                        break label102;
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
                  break label110;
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

            return null;
         }

         if (c != null) {
            c.close();
         }

         return var5;
      } catch (SQLException var13) {
         return null;
      }
   }

   private void bindRow(PreparedStatement ps, CheckCatalogRow row) throws SQLException {
      ps.setInt(1, row.checkId());
      ps.setString(2, row.stableKey());
      bindNullableString(ps, 3, row.display());
      bindNullableString(ps, 4, row.description());
      bindNullableString(ps, 5, row.introducedVersion());
      ps.setLong(6, row.introducedAt());
   }

   private void alignSequence(Connection c) throws SQLException {
      if (this.sequenceAlignmentSql != null && !this.sequenceAlignmentSql.isBlank()) {
         Statement s = c.createStatement();

         try {
            s.execute(this.sequenceAlignmentSql);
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

   private static void bindNullableString(PreparedStatement ps, int index, @Nullable String value) throws SQLException {
      if (value == null) {
         ps.setNull(index, 12);
      } else {
         ps.setString(index, value);
      }

   }

   @FunctionalInterface
   public interface ConnectionFactory {
      Connection open() throws SQLException;
   }
}
