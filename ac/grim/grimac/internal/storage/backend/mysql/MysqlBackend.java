package ac.grim.grimac.internal.storage.backend.mysql;

import ac.grim.grimac.api.storage.backend.ApiVersion;
import ac.grim.grimac.api.storage.backend.Backend;
import ac.grim.grimac.api.storage.backend.BackendContext;
import ac.grim.grimac.api.storage.backend.BackendException;
import ac.grim.grimac.api.storage.backend.StorageEventHandler;
import ac.grim.grimac.api.storage.category.Capability;
import ac.grim.grimac.api.storage.category.Categories;
import ac.grim.grimac.api.storage.category.Category;
import ac.grim.grimac.api.storage.check.CheckCatalogPersistence;
import ac.grim.grimac.api.storage.check.CheckCatalogRepairResult;
import ac.grim.grimac.api.storage.config.TableNames;
import ac.grim.grimac.api.storage.event.PlayerIdentityEvent;
import ac.grim.grimac.api.storage.event.SessionEvent;
import ac.grim.grimac.api.storage.event.SettingEvent;
import ac.grim.grimac.api.storage.event.ViolationEvent;
import ac.grim.grimac.api.storage.model.PlayerIdentity;
import ac.grim.grimac.api.storage.model.SessionRecord;
import ac.grim.grimac.api.storage.model.SettingRecord;
import ac.grim.grimac.api.storage.model.SettingScope;
import ac.grim.grimac.api.storage.model.VerboseFormat;
import ac.grim.grimac.api.storage.model.ViolationRecord;
import ac.grim.grimac.api.storage.query.Cursor;
import ac.grim.grimac.api.storage.query.DeleteCriteria;
import ac.grim.grimac.api.storage.query.Deletes;
import ac.grim.grimac.api.storage.query.Page;
import ac.grim.grimac.api.storage.query.Queries;
import ac.grim.grimac.api.storage.query.Query;
import ac.grim.grimac.internal.storage.checks.JdbcCheckCatalogPersistence;
import ac.grim.grimac.internal.storage.checks.JdbcCheckCatalogRepair;
import ac.grim.grimac.internal.storage.util.UuidCodec;
import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;

@ApiStatus.Internal
public final class MysqlBackend implements Backend {
   public static final String ID = "mysql";
   private static final long CONNECTION_VALIDATE_AFTER_IDLE_MS;
   private static final int CONNECTION_VALIDATION_TIMEOUT_SECONDS = 2;
   private final MysqlBackendConfig config;
   private final Object writeMutex = new Object();
   private final List<BatchingHandler<?>> handlers = new ArrayList();
   private final String insertViolations;
   private String upsertSessions;
   private String upsertIdentities;
   private String upsertSettings;
   private MysqlDialect dialect;
   private Connection writeConn;
   private Method holderConnectMethod;

   public MysqlBackend(MysqlBackendConfig config) {
      this.config = config;
      TableNames t = config.tableNames();
      this.insertViolations = "INSERT INTO " + t.violations() + "(id, session_id, player_uuid, check_id, vl, occurred_at, verbose, verbose_format) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
   }

   public @NotNull String id() {
      return "mysql";
   }

   public @NotNull ApiVersion getApiVersion() {
      return ApiVersion.CURRENT;
   }

   public @NotNull EnumSet<Capability> capabilities() {
      return EnumSet.of(Capability.INDEXED_KV, Capability.TIMESERIES_APPEND, Capability.TRANSACTIONS, Capability.HISTORY, Capability.SETTINGS, Capability.PLAYER_IDENTITY);
   }

   public @NotNull Set<Category<?>> supportedCategories() {
      return Set.of(Categories.VIOLATION, Categories.SESSION, Categories.PLAYER_IDENTITY, Categories.SETTING);
   }

   public void init(@NotNull BackendContext ctx) throws BackendException {
      try {
         Class.forName("com.mysql.cj.jdbc.Driver");
      } catch (ClassNotFoundException cnf) {
         throw new BackendException("mysql-connector-j not on the classpath — either shade it into the plugin jar or drop it into server/plugins", cnf);
      }

      this.holderConnectMethod = this.pickHolderIfInstalled(ctx.logger());
      synchronized(this.writeMutex) {
         try {
            this.writeConn = this.openConnection();
            this.dialect = selectDialect(this.writeConn, ctx.logger());
            TableNames t = this.config.tableNames();
            this.upsertSessions = this.dialect.upsertSessions(t);
            this.upsertIdentities = this.dialect.upsertIdentities(t);
            this.upsertSettings = this.dialect.upsertSettings(t);
            MysqlSchema.ensureInitialized(this.writeConn, "phase1", t, this.dialect);
         } catch (BackendException be) {
            throw be;
         } catch (SQLException e) {
            throw new BackendException("failed to initialise MySQL backend", e);
         }

      }
   }

   public @NotNull CheckCatalogPersistence checkCatalog() {
      return new JdbcCheckCatalogPersistence(this::openConnection, this.config.tableNames().checks());
   }

   public @NotNull CheckCatalogRepairResult repairCheckCatalog(@NotNull Map<Integer, Integer> legacyToCatalogCheckIds, String introducedVersionReplacement) throws BackendException {
      try {
         TableNames t = this.config.tableNames();
         return JdbcCheckCatalogRepair.run(this::openConnection, t.checks(), t.violations(), legacyToCatalogCheckIds, introducedVersionReplacement);
      } catch (SQLException e) {
         throw new BackendException("check catalog repair failed", e);
      }
   }

   static MysqlDialect selectDialect(Connection c, Logger log) throws SQLException, BackendException {
      Statement s = c.createStatement();

      String version;
      try {
         ResultSet rs = s.executeQuery("SELECT VERSION()");

         try {
            version = rs.next() ? rs.getString(1) : "";
         } catch (Throwable var11) {
            if (rs != null) {
               try {
                  rs.close();
               } catch (Throwable var10) {
                  var11.addSuppressed(var10);
               }
            }

            throw var11;
         }

         if (rs != null) {
            rs.close();
         }
      } catch (Throwable var12) {
         if (s != null) {
            try {
               s.close();
            } catch (Throwable var9) {
               var12.addSuppressed(var9);
            }
         }

         throw var12;
      }

      if (s != null) {
         s.close();
      }

      boolean mariaDb = version.contains("MariaDB");
      if (!mariaDb) {
         log.info("[grim-datastore] MySQL engine " + version + " — using MySQL 8 dialect");
         return new MysqlEightDialect();
      } else {
         String triplePart = version.startsWith("5.5.5-") ? version.substring("5.5.5-".length()) : version;
         int dash = triplePart.indexOf(45);
         if (dash > 0) {
            triplePart = triplePart.substring(0, dash);
         }

         int[] triple = parseTriple(triplePart);
         int major = triple[0];
         int minor = triple[1];
         if (major >= 10 && (major != 10 || minor >= 6)) {
            log.info("[grim-datastore] MariaDB engine " + version + " — using MariaDB dialect");
            return new MariaDbDialect();
         } else {
            throw new BackendException("MariaDB " + version + " is too old; minimum supported is 10.6 (STORED generated columns require 10.2.1, 10.6 is the oldest LTS still in upstream support). Upgrade MariaDB or point Grim at a different storage backend.");
         }
      }
   }

   private static int[] parseTriple(String version) {
      int[] triple = new int[]{0, 0, 0};
      int idx = 0;

      for(int i = 0; i < version.length() && idx < 3; ++i) {
         int start;
         for(start = i; i < version.length() && Character.isDigit(version.charAt(i)); ++i) {
         }

         if (i == start) {
            break;
         }

         triple[idx++] = Integer.parseInt(version.substring(start, i));
         if (i >= version.length() || version.charAt(i) != '.') {
            break;
         }
      }

      return triple;
   }

   private Method pickHolderIfInstalled(Logger log) {
      try {
         Class<?> api = Class.forName("dev.axionize.mysql_jdbc.MinecraftMysqlJdbc", true, this.getClass().getClassLoader());
         String holderVersion = (String)api.getMethod("driverVersion").invoke((Object)null);
         Method connect = api.getMethod("connect", String.class, Properties.class);
         log.info("[grim-datastore] minecraft-mysql-jdbc holder detected (driver " + holderVersion + "); routing JDBC through holder's child-first classloader");
         return connect;
      } catch (ClassNotFoundException var5) {
         return null;
      } catch (Throwable t) {
         log.warning("[grim-datastore] mysql holder probe failed (" + String.valueOf(t) + "); using bundled driver");
         return null;
      }
   }

   private Connection openConnection() throws SQLException {
      Properties props = new Properties();
      props.setProperty("user", this.config.user());
      props.setProperty("password", this.config.password() == null ? "" : this.config.password());
      if (this.holderConnectMethod != null) {
         try {
            return (Connection)this.holderConnectMethod.invoke((Object)null, this.config.jdbcUrl(), props);
         } catch (InvocationTargetException ite) {
            Throwable cause = ite.getCause();
            if (cause instanceof SQLException) {
               throw (SQLException)cause;
            } else {
               throw new SQLException("mysql holder connect failed", (Throwable)(cause != null ? cause : ite));
            }
         } catch (Exception e) {
            throw new SQLException("mysql holder connect failed", e);
         }
      } else {
         return DriverManager.getConnection(this.config.jdbcUrl(), this.config.user(), this.config.password() == null ? "" : this.config.password());
      }
   }

   private Connection ensureWriteConnectionLocked() throws SQLException {
      if (isConnectionUsable(this.writeConn, 0L)) {
         return this.writeConn;
      } else {
         closeQuietly(this.writeConn);
         this.writeConn = this.openConnection();
         return this.writeConn;
      }
   }

   private static boolean isConnectionUsable(Connection connection, long lastUseMs) {
      if (connection == null) {
         return false;
      } else {
         try {
            if (connection.isClosed()) {
               return false;
            } else {
               long now = System.currentTimeMillis();
               return lastUseMs > 0L && now - lastUseMs < CONNECTION_VALIDATE_AFTER_IDLE_MS ? true : connection.isValid(2);
            }
         } catch (SQLException var5) {
            return false;
         }
      }
   }

   private static boolean isConnectionFailure(SQLException e) {
      for(Throwable t = e; t != null; t = t.getCause()) {
         if (t instanceof SQLException sql) {
            String state = sql.getSQLState();
            if (state != null && state.startsWith("08")) {
               return true;
            }
         }

         String className = t.getClass().getName();
         if (className.contains("ConnectionIsClosed") || className.contains("CJCommunicationsException")) {
            return true;
         }
      }

      return false;
   }

   private static void closeQuietly(AutoCloseable closeable) {
      if (closeable != null) {
         try {
            closeable.close();
         } catch (Exception var2) {
         }

      }
   }

   public void flush() {
   }

   public void close() throws BackendException {
      synchronized(this.handlers) {
         for(BatchingHandler<?> h : this.handlers) {
            h.shutDown();
         }

         this.handlers.clear();
      }

      synchronized(this.writeMutex) {
         try {
            if (this.writeConn != null) {
               this.writeConn.close();
            }
         } catch (SQLException e) {
            throw new BackendException("close failed", e);
         } finally {
            this.writeConn = null;
         }

      }
   }

   public <E> @NotNull StorageEventHandler<E> eventHandlerFor(@NotNull Category<E> cat) throws BackendException {
      BatchingHandler<?> h;
      if (cat == Categories.VIOLATION) {
         h = new ViolationHandler();
      } else if (cat == Categories.SESSION) {
         h = new SessionHandler();
      } else if (cat == Categories.PLAYER_IDENTITY) {
         h = new IdentityHandler();
      } else {
         if (cat != Categories.SETTING) {
            throw new IllegalArgumentException("unsupported category: " + cat.id());
         }

         h = new SettingHandler();
      }

      h.start();
      synchronized(this.handlers) {
         this.handlers.add(h);
         return h;
      }
   }

   private static String serializeSessionBlobsShim() {
      throw new UnsupportedOperationException("session-blob serialisation isn't implemented by this backend; sessions with non-empty sessionBlobs cannot be stored");
   }

   public <R> void bulkImport(@NotNull Category<?> cat, @NotNull List<R> records) throws BackendException {
      if (!records.isEmpty()) {
         synchronized(this.writeMutex) {
            try {
               this.ensureWriteConnectionLocked();
               this.writeConn.setAutoCommit(false);
               if (cat == Categories.VIOLATION) {
                  this.writeViolationRecords(records);
               } else if (cat == Categories.SESSION) {
                  this.writeSessionRecords(records);
               } else if (cat == Categories.PLAYER_IDENTITY) {
                  this.writeIdentityRecords(records);
               } else {
                  if (cat != Categories.SETTING) {
                     throw new BackendException("unsupported category: " + cat.id());
                  }

                  this.writeSettingRecords(records);
               }

               this.writeConn.commit();
            } catch (SQLException e) {
               try {
                  if (this.writeConn != null) {
                     this.writeConn.rollback();
                  }
               } catch (SQLException var16) {
               }

               if (isConnectionFailure(e)) {
                  closeQuietly(this.writeConn);
                  this.writeConn = null;
               }

               throw new BackendException("bulkImport failed for " + cat.id(), e);
            } finally {
               try {
                  if (this.writeConn != null) {
                     this.writeConn.setAutoCommit(true);
                  }
               } catch (SQLException var15) {
               }

            }

         }
      }
   }

   private void writeViolationRecords(List<ViolationRecord> rows) throws SQLException {
      PreparedStatement ps = this.writeConn.prepareStatement(this.insertViolations);

      try {
         for(ViolationRecord v : rows) {
            ps.setBytes(1, UuidCodec.toBytes(v.id()));
            ps.setBytes(2, UuidCodec.toBytes(v.sessionId()));
            ps.setBytes(3, UuidCodec.toBytes(v.playerUuid()));
            ps.setInt(4, v.checkId());
            ps.setDouble(5, v.vl());
            ps.setLong(6, v.occurredEpochMs());
            ps.setString(7, v.verbose());
            ps.setInt(8, v.verboseFormat().code());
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

   private void writeSessionRecords(List<SessionRecord> rows) throws SQLException {
      PreparedStatement ps = this.writeConn.prepareStatement(this.upsertSessions);

      try {
         for(SessionRecord s : rows) {
            ps.setBytes(1, UuidCodec.toBytes(s.sessionId()));
            ps.setBytes(2, UuidCodec.toBytes(s.playerUuid()));
            ps.setString(3, s.serverName());
            ps.setLong(4, s.startedEpochMs());
            ps.setLong(5, s.lastActivityEpochMs());
            if (s.closedAtEpochMs() == null) {
               ps.setNull(6, -5);
            } else {
               ps.setLong(6, s.closedAtEpochMs());
            }

            ps.setString(7, s.grimVersion());
            ps.setString(8, s.clientBrand());
            ps.setInt(9, s.clientVersion());
            ps.setString(10, s.serverVersionString());
            ps.setString(11, s.sessionBlobs().isEmpty() ? "[]" : serializeSessionBlobsShim());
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

   private void writeIdentityRecords(List<PlayerIdentity> rows) throws SQLException {
      PreparedStatement ps = this.writeConn.prepareStatement(this.upsertIdentities);

      try {
         for(PlayerIdentity id : rows) {
            ps.setBytes(1, UuidCodec.toBytes(id.uuid()));
            ps.setString(2, id.currentName());
            ps.setLong(3, id.firstSeenEpochMs());
            ps.setLong(4, id.lastSeenEpochMs());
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

   private void writeSettingRecords(List<SettingRecord> rows) throws SQLException {
      PreparedStatement ps = this.writeConn.prepareStatement(this.upsertSettings);

      try {
         for(SettingRecord s : rows) {
            ps.setString(1, s.scope().name());
            ps.setString(2, s.scopeKey());
            ps.setString(3, s.key());
            ps.setBytes(4, s.value());
            ps.setLong(5, s.updatedEpochMs());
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

   public <R> @NotNull Page<R> read(@NotNull Category<?> cat, @NotNull Query<R> query) throws BackendException {
      try {
         Connection c = this.openConnection();

         Page var20;
         label118: {
            label119: {
               label120: {
                  label121: {
                     label122: {
                        label123: {
                           try {
                              if (query instanceof Queries.ListSessionsByPlayer q) {
                                 var20 = this.listSessionsByPlayer(c, q);
                                 break label118;
                              }

                              if (query instanceof Queries.GetSessionById q) {
                                 var20 = this.getSessionById(c, q);
                                 break label119;
                              }

                              if (query instanceof Queries.ListViolationsInSession q) {
                                 var20 = this.listViolationsInSession(c, q);
                                 break label120;
                              }

                              if (query instanceof Queries.GetPlayerIdentity q) {
                                 var20 = this.getPlayerIdentity(c, q);
                                 break label121;
                              }

                              if (query instanceof Queries.GetPlayerIdentityByName q) {
                                 var20 = this.getPlayerIdentityByName(c, q);
                                 break label122;
                              }

                              if (query instanceof Queries.ListPlayersByNamePrefix q) {
                                 var20 = this.listPlayersByNamePrefix(c, q);
                                 break label123;
                              }

                              if (!(query instanceof Queries.GetSetting)) {
                                 throw new BackendException("unsupported query: " + query.getClass().getSimpleName());
                              }

                              Queries.GetSetting q = (Queries.GetSetting)query;
                              var20 = this.getSetting(c, q);
                           } catch (Throwable var7) {
                              if (c != null) {
                                 try {
                                    c.close();
                                 } catch (Throwable var6) {
                                    var7.addSuppressed(var6);
                                 }
                              }

                              throw var7;
                           }

                           if (c != null) {
                              c.close();
                           }

                           return var20;
                        }

                        if (c != null) {
                           c.close();
                        }

                        return var20;
                     }

                     if (c != null) {
                        c.close();
                     }

                     return var20;
                  }

                  if (c != null) {
                     c.close();
                  }

                  return var20;
               }

               if (c != null) {
                  c.close();
               }

               return var20;
            }

            if (c != null) {
               c.close();
            }

            return var20;
         }

         if (c != null) {
            c.close();
         }

         return var20;
      } catch (SQLException e) {
         throw new BackendException("read failed", e);
      }
   }

   private Page<SessionRecord> listSessionsByPlayer(Connection c, Queries.ListSessionsByPlayer q) throws SQLException {
      long cursorStarted = decodeStartedCursor(q.cursor(), Long.MAX_VALUE);
      byte[] cursorSessionId = decodeSessionIdCursor(q.cursor());
      PreparedStatement ps = c.prepareStatement("SELECT session_id, player_uuid, server_name, started_at, last_activity, closed_at, grim_version, client_brand, client_version_pvn, server_version, replay_clips_json FROM " + this.config.tableNames().sessions() + " WHERE player_uuid = ? AND (started_at < ? OR (started_at = ? AND session_id < ?)) ORDER BY started_at DESC, session_id DESC LIMIT ?");

      Page var16;
      try {
         ps.setBytes(1, UuidCodec.toBytes(q.player()));
         ps.setLong(2, cursorStarted);
         ps.setLong(3, cursorStarted);
         ps.setBytes(4, cursorSessionId);
         ps.setInt(5, q.pageSize() + 1);
         ResultSet rs = ps.executeQuery();

         try {
            List<SessionRecord> out = new ArrayList();
            boolean hasMore = false;

            while(rs.next()) {
               if (out.size() >= q.pageSize()) {
                  hasMore = true;
                  break;
               }

               out.add(mapSession(rs));
            }

            Cursor next = null;
            if (hasMore && !out.isEmpty()) {
               SessionRecord last = (SessionRecord)out.get(out.size() - 1);
               next = encodeStartedCursor(last.startedEpochMs(), last.sessionId());
            }

            var16 = new Page(out, next);
         } catch (Throwable var14) {
            if (rs != null) {
               try {
                  rs.close();
               } catch (Throwable var13) {
                  var14.addSuppressed(var13);
               }
            }

            throw var14;
         }

         if (rs != null) {
            rs.close();
         }
      } catch (Throwable var15) {
         if (ps != null) {
            try {
               ps.close();
            } catch (Throwable var12) {
               var15.addSuppressed(var12);
            }
         }

         throw var15;
      }

      if (ps != null) {
         ps.close();
      }

      return var16;
   }

   private Page<SessionRecord> getSessionById(Connection c, Queries.GetSessionById q) throws SQLException {
      PreparedStatement ps = c.prepareStatement("SELECT session_id, player_uuid, server_name, started_at, last_activity, closed_at, grim_version, client_brand, client_version_pvn, server_version, replay_clips_json FROM " + this.config.tableNames().sessions() + " WHERE session_id = ?");

      Page var5;
      label73: {
         try {
            ps.setBytes(1, UuidCodec.toBytes(q.sessionId()));
            ResultSet rs = ps.executeQuery();

            label75: {
               try {
                  if (!rs.next()) {
                     var5 = Page.empty();
                     break label75;
                  }

                  var5 = new Page(List.of(mapSession(rs)), (Cursor)null);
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
               break label73;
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

         return var5;
      }

      if (ps != null) {
         ps.close();
      }

      return var5;
   }

   private Page<ViolationRecord> listViolationsInSession(Connection c, Queries.ListViolationsInSession q) throws SQLException {
      long lastOccurred = decodeViolationOccurredCursor(q.cursor(), Long.MIN_VALUE);
      byte[] lastId = decodeViolationIdCursor(q.cursor());
      PreparedStatement ps = c.prepareStatement("SELECT id, session_id, player_uuid, check_id, vl, occurred_at, verbose, verbose_format FROM " + this.config.tableNames().violations() + " WHERE session_id = ? AND (occurred_at > ? OR (occurred_at = ? AND id > ?)) ORDER BY occurred_at ASC, id ASC LIMIT ?");

      Page var16;
      try {
         ps.setBytes(1, UuidCodec.toBytes(q.sessionId()));
         ps.setLong(2, lastOccurred);
         ps.setLong(3, lastOccurred);
         ps.setBytes(4, lastId);
         ps.setInt(5, q.pageSize() + 1);
         ResultSet rs = ps.executeQuery();

         try {
            List<ViolationRecord> out = new ArrayList();
            boolean hasMore = false;

            while(rs.next()) {
               if (out.size() >= q.pageSize()) {
                  hasMore = true;
                  break;
               }

               out.add(mapViolation(rs));
            }

            Cursor next = null;
            if (hasMore && !out.isEmpty()) {
               ViolationRecord last = (ViolationRecord)out.get(out.size() - 1);
               next = encodeViolationCursor(last.occurredEpochMs(), last.id());
            }

            var16 = new Page(out, next);
         } catch (Throwable var14) {
            if (rs != null) {
               try {
                  rs.close();
               } catch (Throwable var13) {
                  var14.addSuppressed(var13);
               }
            }

            throw var14;
         }

         if (rs != null) {
            rs.close();
         }
      } catch (Throwable var15) {
         if (ps != null) {
            try {
               ps.close();
            } catch (Throwable var12) {
               var15.addSuppressed(var12);
            }
         }

         throw var15;
      }

      if (ps != null) {
         ps.close();
      }

      return var16;
   }

   private Page<PlayerIdentity> getPlayerIdentity(Connection c, Queries.GetPlayerIdentity q) throws SQLException {
      PreparedStatement ps = c.prepareStatement("SELECT uuid, current_name, first_seen, last_seen FROM " + this.config.tableNames().players() + " WHERE uuid = ?");

      Page var5;
      label73: {
         try {
            ps.setBytes(1, UuidCodec.toBytes(q.uuid()));
            ResultSet rs = ps.executeQuery();

            label75: {
               try {
                  if (!rs.next()) {
                     var5 = Page.empty();
                     break label75;
                  }

                  var5 = new Page(List.of(mapIdentity(rs)), (Cursor)null);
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
               break label73;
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

         return var5;
      }

      if (ps != null) {
         ps.close();
      }

      return var5;
   }

   private Page<PlayerIdentity> getPlayerIdentityByName(Connection c, Queries.GetPlayerIdentityByName q) throws SQLException {
      PreparedStatement ps = c.prepareStatement(this.dialect.selectIdentityByName(this.config.tableNames()));

      Page var5;
      label73: {
         try {
            ps.setString(1, q.name().toLowerCase(Locale.ROOT));
            ResultSet rs = ps.executeQuery();

            label75: {
               try {
                  if (!rs.next()) {
                     var5 = Page.empty();
                     break label75;
                  }

                  var5 = new Page(List.of(mapIdentity(rs)), (Cursor)null);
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
               break label73;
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

         return var5;
      }

      if (ps != null) {
         ps.close();
      }

      return var5;
   }

   private Page<PlayerIdentity> listPlayersByNamePrefix(Connection c, Queries.ListPlayersByNamePrefix q) throws SQLException {
      String prefix = q.lowerPrefix();
      if (prefix != null && !prefix.isEmpty() && q.limit() > 0) {
         String escaped = escapeLike(prefix);
         PreparedStatement ps = c.prepareStatement(this.dialect.selectIdentitiesByNamePrefix(this.config.tableNames()));

         Page var8;
         try {
            ps.setString(1, escaped + "%");
            ps.setInt(2, q.limit());
            ResultSet rs = ps.executeQuery();

            try {
               List<PlayerIdentity> out = new ArrayList();

               while(rs.next()) {
                  out.add(mapIdentity(rs));
               }

               var8 = new Page(out, (Cursor)null);
            } catch (Throwable var11) {
               if (rs != null) {
                  try {
                     rs.close();
                  } catch (Throwable var10) {
                     var11.addSuppressed(var10);
                  }
               }

               throw var11;
            }

            if (rs != null) {
               rs.close();
            }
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

         return var8;
      } else {
         return Page.<PlayerIdentity>empty();
      }
   }

   private static String escapeLike(String s) {
      StringBuilder out = new StringBuilder(s.length());

      for(int i = 0; i < s.length(); ++i) {
         char c = s.charAt(i);
         if (c == '\\' || c == '%' || c == '_') {
            out.append('\\');
         }

         out.append(c);
      }

      return out.toString();
   }

   private Page<SettingRecord> getSetting(Connection c, Queries.GetSetting q) throws SQLException {
      PreparedStatement ps = c.prepareStatement("SELECT scope, scope_key, `key`, value, updated_at FROM " + this.config.tableNames().settings() + " WHERE scope = ? AND scope_key = ? AND `key` = ?");

      Page var5;
      label73: {
         try {
            ps.setString(1, q.scope().name());
            ps.setString(2, q.scopeKey());
            ps.setString(3, q.key());
            ResultSet rs = ps.executeQuery();

            label75: {
               try {
                  if (!rs.next()) {
                     var5 = Page.empty();
                     break label75;
                  }

                  var5 = new Page(List.of(mapSetting(rs)), (Cursor)null);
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
               break label73;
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

         return var5;
      }

      if (ps != null) {
         ps.close();
      }

      return var5;
   }

   private static SessionRecord mapSession(ResultSet rs) throws SQLException {
      long closedAt = rs.getLong("closed_at");
      return new SessionRecord(UuidCodec.fromBytes(rs.getBytes("session_id")), UuidCodec.fromBytes(rs.getBytes("player_uuid")), rs.getString("server_name"), rs.getLong("started_at"), rs.getLong("last_activity"), rs.wasNull() ? null : closedAt, rs.getString("grim_version"), rs.getString("client_brand"), rs.getInt("client_version_pvn"), rs.getString("server_version"), List.of());
   }

   private static ViolationRecord mapViolation(ResultSet rs) throws SQLException {
      return new ViolationRecord(UuidCodec.fromBytes(rs.getBytes("id")), UuidCodec.fromBytes(rs.getBytes("session_id")), UuidCodec.fromBytes(rs.getBytes("player_uuid")), rs.getInt("check_id"), rs.getDouble("vl"), rs.getLong("occurred_at"), rs.getString("verbose"), VerboseFormat.fromCode(rs.getInt("verbose_format")));
   }

   private static PlayerIdentity mapIdentity(ResultSet rs) throws SQLException {
      return new PlayerIdentity(UuidCodec.fromBytes(rs.getBytes("uuid")), rs.getString("current_name"), rs.getLong("first_seen"), rs.getLong("last_seen"));
   }

   private static SettingRecord mapSetting(ResultSet rs) throws SQLException {
      return new SettingRecord(SettingScope.valueOf(rs.getString("scope")), rs.getString("scope_key"), rs.getString("key"), rs.getBytes("value"), rs.getLong("updated_at"));
   }

   public <E> void delete(@NotNull Category<E> cat, @NotNull DeleteCriteria criteria) throws BackendException {
      synchronized(this.writeMutex) {
         try {
            this.ensureWriteConnectionLocked();
            this.writeConn.setAutoCommit(false);
            TableNames t = this.config.tableNames();
            if (criteria instanceof Deletes.ByPlayer d) {
               byte[] uuid = UuidCodec.toBytes(d.uuid());
               if (cat == Categories.VIOLATION) {
                  this.execDelete("DELETE FROM " + t.violations() + " WHERE player_uuid = ?", uuid);
               } else if (cat == Categories.SESSION) {
                  this.execDelete("DELETE FROM " + t.violations() + " WHERE player_uuid = ?", uuid);
                  this.execDelete("DELETE FROM " + t.sessions() + " WHERE player_uuid = ?", uuid);
               } else if (cat == Categories.PLAYER_IDENTITY) {
                  this.execDelete("DELETE FROM " + t.players() + " WHERE uuid = ?", uuid);
               } else {
                  if (cat != Categories.SETTING) {
                     throw new BackendException("unsupported category for delete: " + cat.id());
                  }

                  PreparedStatement ps = this.writeConn.prepareStatement("DELETE FROM " + t.settings() + " WHERE scope = 'PLAYER' AND scope_key = ?");

                  try {
                     ps.setString(1, d.uuid().toString());
                     ps.executeUpdate();
                  } catch (Throwable var38) {
                     if (ps != null) {
                        try {
                           ps.close();
                        } catch (Throwable var34) {
                           var38.addSuppressed(var34);
                        }
                     }

                     throw var38;
                  }

                  if (ps != null) {
                     ps.close();
                  }
               }
            } else {
               if (!(criteria instanceof Deletes.OlderThan)) {
                  throw new BackendException("unknown DeleteCriteria: " + criteria.getClass().getSimpleName());
               }

               Deletes.OlderThan d = (Deletes.OlderThan)criteria;
               long cutoff = System.currentTimeMillis() - d.maxAgeMs();
               if (cat == Categories.SESSION) {
                  Connection var10000 = this.writeConn;
                  String var10001 = t.violations();
                  PreparedStatement ps = var10000.prepareStatement("DELETE v FROM " + var10001 + " v JOIN " + t.sessions() + " s ON s.session_id = v.session_id WHERE s.started_at < ?");

                  try {
                     ps.setLong(1, cutoff);
                     ps.executeUpdate();
                  } catch (Throwable var37) {
                     if (ps != null) {
                        try {
                           ps.close();
                        } catch (Throwable var33) {
                           var37.addSuppressed(var33);
                        }
                     }

                     throw var37;
                  }

                  if (ps != null) {
                     ps.close();
                  }

                  ps = this.writeConn.prepareStatement("DELETE FROM " + t.sessions() + " WHERE started_at < ?");

                  try {
                     ps.setLong(1, cutoff);
                     ps.executeUpdate();
                  } catch (Throwable var36) {
                     if (ps != null) {
                        try {
                           ps.close();
                        } catch (Throwable var32) {
                           var36.addSuppressed(var32);
                        }
                     }

                     throw var36;
                  }

                  if (ps != null) {
                     ps.close();
                  }
               } else {
                  if (cat != Categories.VIOLATION) {
                     throw new BackendException("unsupported category for retention: " + cat.id());
                  }

                  PreparedStatement ps = this.writeConn.prepareStatement("DELETE FROM " + t.violations() + " WHERE occurred_at < ?");

                  try {
                     ps.setLong(1, cutoff);
                     ps.executeUpdate();
                  } catch (Throwable var35) {
                     if (ps != null) {
                        try {
                           ps.close();
                        } catch (Throwable var31) {
                           var35.addSuppressed(var31);
                        }
                     }

                     throw var35;
                  }

                  if (ps != null) {
                     ps.close();
                  }
               }
            }

            this.writeConn.commit();
         } catch (SQLException e) {
            try {
               if (this.writeConn != null) {
                  this.writeConn.rollback();
               }
            } catch (SQLException var30) {
            }

            if (isConnectionFailure(e)) {
               closeQuietly(this.writeConn);
               this.writeConn = null;
            }

            throw new BackendException("delete failed", e);
         } finally {
            try {
               if (this.writeConn != null) {
                  this.writeConn.setAutoCommit(true);
               }
            } catch (SQLException var29) {
            }

         }

      }
   }

   private void execDelete(String sql, byte[] uuid) throws SQLException {
      PreparedStatement ps = this.writeConn.prepareStatement(sql);

      try {
         ps.setBytes(1, uuid);
         ps.executeUpdate();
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

   }

   public long countViolationsInSession(@NotNull UUID sessionId) throws BackendException {
      return this.scalarLong("SELECT COUNT(*) FROM " + this.config.tableNames().violations() + " WHERE session_id = ?", UuidCodec.toBytes(sessionId), "countViolationsInSession");
   }

   public long countUniqueChecksInSession(@NotNull UUID sessionId) throws BackendException {
      return this.scalarLong("SELECT COUNT(DISTINCT check_id) FROM " + this.config.tableNames().violations() + " WHERE session_id = ?", UuidCodec.toBytes(sessionId), "countUniqueChecksInSession");
   }

   public long countSessionsByPlayer(@NotNull UUID player) throws BackendException {
      return this.scalarLong("SELECT COUNT(*) FROM " + this.config.tableNames().sessions() + " WHERE player_uuid = ?", UuidCodec.toBytes(player), "countSessionsByPlayer");
   }

   public long markCrashedSessions() throws BackendException {
      try {
         Connection c = this.openConnection();

         long var3;
         try {
            PreparedStatement ps = c.prepareStatement("UPDATE " + this.config.tableNames().sessions() + " SET closed_at = last_activity WHERE closed_at IS NULL");

            try {
               var3 = (long)ps.executeUpdate();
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
         } catch (Throwable var8) {
            if (c != null) {
               try {
                  c.close();
               } catch (Throwable var5) {
                  var8.addSuppressed(var5);
               }
            }

            throw var8;
         }

         if (c != null) {
            c.close();
         }

         return var3;
      } catch (SQLException e) {
         throw new BackendException("markCrashedSessions failed", e);
      }
   }

   private long scalarLong(String sql, byte[] bind, String op) throws BackendException {
      try {
         Connection c = this.openConnection();

         long var7;
         try {
            PreparedStatement ps = c.prepareStatement(sql);

            try {
               ps.setBytes(1, bind);
               ResultSet rs = ps.executeQuery();

               try {
                  var7 = rs.next() ? rs.getLong(1) : 0L;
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

         return var7;
      } catch (SQLException e) {
         throw new BackendException(op + " failed", e);
      }
   }

   private static Cursor encodeStartedCursor(long started, UUID sessionId) {
      return new Cursor(started + ":" + sessionId.toString().replace("-", ""));
   }

   private static long decodeStartedCursor(Cursor c, long defaultVal) {
      if (c == null) {
         return defaultVal;
      } else {
         String t = c.token();
         int colon = t.indexOf(58);
         if (colon <= 0) {
            return defaultVal;
         } else {
            try {
               return Long.parseLong(t.substring(0, colon));
            } catch (NumberFormatException var6) {
               return defaultVal;
            }
         }
      }
   }

   private static byte[] decodeSessionIdCursor(Cursor c) {
      if (c == null) {
         return new byte[16];
      } else {
         String t = c.token();
         int colon = t.indexOf(58);
         if (colon > 0 && colon != t.length() - 1) {
            String hex = t.substring(colon + 1);
            if (hex.length() != 32) {
               return new byte[16];
            } else {
               byte[] out = new byte[16];

               for(int i = 0; i < 16; ++i) {
                  out[i] = (byte)Integer.parseInt(hex.substring(i * 2, i * 2 + 2), 16);
               }

               return out;
            }
         } else {
            return new byte[16];
         }
      }
   }

   private static Cursor encodeViolationCursor(long occurredAt, UUID id) {
      return new Cursor("v:" + occurredAt + ":" + String.valueOf(id));
   }

   private static long decodeViolationOccurredCursor(Cursor c, long defaultVal) {
      if (c == null) {
         return defaultVal;
      } else {
         String[] parts = c.token().split(":", 3);
         if (parts.length >= 3 && "v".equals(parts[0])) {
            try {
               return Long.parseLong(parts[1]);
            } catch (NumberFormatException var5) {
               return defaultVal;
            }
         } else {
            return defaultVal;
         }
      }
   }

   private static byte[] decodeViolationIdCursor(Cursor c) {
      if (c == null) {
         return new byte[16];
      } else {
         String[] parts = c.token().split(":", 3);
         if (parts.length >= 3 && "v".equals(parts[0])) {
            try {
               return UuidCodec.toBytes(UUID.fromString(parts[2]));
            } catch (IllegalArgumentException var3) {
               return new byte[16];
            }
         } else {
            return new byte[16];
         }
      }
   }

   @ApiStatus.Internal
   public TableNames tableNames() {
      return this.config.tableNames();
   }

   @ApiStatus.Internal
   MysqlDialect dialectForTest() {
      return this.dialect;
   }

   static {
      CONNECTION_VALIDATE_AFTER_IDLE_MS = TimeUnit.SECONDS.toMillis(30L);
   }

   private abstract class BatchingHandler<E> implements StorageEventHandler<E> {
      private Connection conn;
      private PreparedStatement stmt;
      private final List<PendingWrite> pending = new ArrayList();
      private long lastConnectionUseMs;

      void start() throws BackendException {
         try {
            this.reconnectLocked();
         } catch (SQLException e) {
            throw new BackendException("init failed for " + this.categoryId(), e);
         }
      }

      public synchronized void onEvent(E event, long sequence, boolean endOfBatch) throws BackendException {
         try {
            this.pending.add(this.snapshot(event));
            if (endOfBatch || this.pending.size() >= MysqlBackend.this.config.batchFlushCap()) {
               this.flushLocked();
            }

         } catch (SQLException e) {
            this.pending.clear();
            throw new BackendException(this.categoryId() + " write failed", e);
         }
      }

      private void flushLocked() throws SQLException {
         if (!this.pending.isEmpty()) {
            try {
               this.executePendingLocked();
               this.pending.clear();
            } catch (SQLException first) {
               this.abortLocked(first);
               if (!MysqlBackend.isConnectionFailure(first)) {
                  this.pending.clear();
                  throw first;
               }

               this.reconnectLocked();

               try {
                  this.executePendingLocked();
                  this.pending.clear();
               } catch (SQLException second) {
                  this.abortLocked(second);
                  this.pending.clear();
                  throw second;
               }
            }

         }
      }

      private void executePendingLocked() throws SQLException {
         this.ensureConnectionLocked();
         if (this.stmt == null) {
            this.stmt = this.conn.prepareStatement(this.sql());
         }

         for(PendingWrite write : this.pending) {
            write.bind(this.stmt);
            this.stmt.addBatch();
         }

         this.stmt.executeBatch();
         this.conn.commit();
         this.lastConnectionUseMs = System.currentTimeMillis();
      }

      private void abortLocked(SQLException cause) {
         try {
            if (this.conn != null) {
               this.conn.rollback();
            }
         } catch (SQLException var3) {
         }

         MysqlBackend.closeQuietly(this.stmt);
         this.stmt = null;
         if (MysqlBackend.isConnectionFailure(cause)) {
            MysqlBackend.closeQuietly(this.conn);
            this.conn = null;
            this.lastConnectionUseMs = 0L;
         }

      }

      private void ensureConnectionLocked() throws SQLException {
         if (!MysqlBackend.isConnectionUsable(this.conn, this.lastConnectionUseMs)) {
            this.reconnectLocked();
         }
      }

      private void reconnectLocked() throws SQLException {
         MysqlBackend.closeQuietly(this.stmt);
         MysqlBackend.closeQuietly(this.conn);
         this.stmt = null;
         this.conn = MysqlBackend.this.openConnection();
         this.conn.setAutoCommit(false);
         this.lastConnectionUseMs = System.currentTimeMillis();
      }

      synchronized void shutDown() {
         try {
            this.flushLocked();
         } catch (SQLException var2) {
         }

         MysqlBackend.closeQuietly(this.stmt);
         MysqlBackend.closeQuietly(this.conn);
         this.stmt = null;
         this.conn = null;
         this.pending.clear();
         this.lastConnectionUseMs = 0L;
      }

      protected abstract String sql();

      protected abstract String categoryId();

      protected abstract PendingWrite snapshot(E var1);
   }

   private final class ViolationHandler extends BatchingHandler<ViolationEvent> {
      protected String sql() {
         return MysqlBackend.this.insertViolations;
      }

      protected String categoryId() {
         return "violation";
      }

      protected PendingWrite snapshot(ViolationEvent v) {
         UUID id = v.id();
         UUID sessionId = v.sessionId();
         UUID playerUuid = v.playerUuid();
         int checkId = v.checkId();
         double vl = v.vl();
         long occurredEpochMs = v.occurredEpochMs();
         String verbose = v.verbose();
         int verboseFormat = v.verboseFormat().code();
         return (ps) -> {
            ps.setBytes(1, UuidCodec.toBytes(id));
            ps.setBytes(2, UuidCodec.toBytes(sessionId));
            ps.setBytes(3, UuidCodec.toBytes(playerUuid));
            ps.setInt(4, checkId);
            ps.setDouble(5, vl);
            ps.setLong(6, occurredEpochMs);
            ps.setString(7, verbose);
            ps.setInt(8, verboseFormat);
         };
      }
   }

   private final class SessionHandler extends BatchingHandler<SessionEvent> {
      protected String sql() {
         return MysqlBackend.this.upsertSessions;
      }

      protected String categoryId() {
         return "session";
      }

      protected PendingWrite snapshot(SessionEvent s) {
         UUID sessionId = s.sessionId();
         UUID playerUuid = s.playerUuid();
         String serverName = s.serverName();
         long startedEpochMs = s.startedEpochMs();
         long lastActivityEpochMs = s.lastActivityEpochMs();
         Long closedAtEpochMs = s.closedAtEpochMs();
         String grimVersion = s.grimVersion();
         String clientBrand = s.clientBrand();
         int clientVersion = s.clientVersion();
         String serverVersionString = s.serverVersionString();
         boolean hasSessionBlobs = !s.sessionBlobs().isEmpty();
         return (ps) -> {
            ps.setBytes(1, UuidCodec.toBytes(sessionId));
            ps.setBytes(2, UuidCodec.toBytes(playerUuid));
            ps.setString(3, serverName);
            ps.setLong(4, startedEpochMs);
            ps.setLong(5, lastActivityEpochMs);
            if (closedAtEpochMs == null) {
               ps.setNull(6, -5);
            } else {
               ps.setLong(6, closedAtEpochMs);
            }

            ps.setString(7, grimVersion);
            ps.setString(8, clientBrand);
            ps.setInt(9, clientVersion);
            ps.setString(10, serverVersionString);
            ps.setString(11, hasSessionBlobs ? MysqlBackend.serializeSessionBlobsShim() : "[]");
         };
      }
   }

   private final class IdentityHandler extends BatchingHandler<PlayerIdentityEvent> {
      protected String sql() {
         return MysqlBackend.this.upsertIdentities;
      }

      protected String categoryId() {
         return "player-identity";
      }

      protected PendingWrite snapshot(PlayerIdentityEvent e) {
         UUID uuid = e.uuid();
         String currentName = e.currentName();
         long firstSeenEpochMs = e.firstSeenEpochMs();
         long lastSeenEpochMs = e.lastSeenEpochMs();
         return (ps) -> {
            ps.setBytes(1, UuidCodec.toBytes(uuid));
            ps.setString(2, currentName);
            ps.setLong(3, firstSeenEpochMs);
            ps.setLong(4, lastSeenEpochMs);
         };
      }
   }

   private final class SettingHandler extends BatchingHandler<SettingEvent> {
      protected String sql() {
         return MysqlBackend.this.upsertSettings;
      }

      protected String categoryId() {
         return "setting";
      }

      protected PendingWrite snapshot(SettingEvent s) {
         String scope = s.scope().name();
         String scopeKey = s.scopeKey();
         String key = s.key();
         byte[] value = (byte[])s.value().clone();
         long updatedEpochMs = s.updatedEpochMs();
         return (ps) -> {
            ps.setString(1, scope);
            ps.setString(2, scopeKey);
            ps.setString(3, key);
            ps.setBytes(4, value);
            ps.setLong(5, updatedEpochMs);
         };
      }
   }

   @FunctionalInterface
   private interface PendingWrite {
      void bind(PreparedStatement var1) throws SQLException;
   }
}
