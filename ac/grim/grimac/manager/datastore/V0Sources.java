package ac.grim.grimac.manager.datastore;

import ac.grim.grimac.api.config.ConfigManager;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Locale;

public final class V0Sources {
   private V0Sources() {
   }

   public static @Nullable V0Source detect(@NotNull Path dataFolder, @NotNull ConfigManager cfg) {
      V0Source var10000;
      switch (cfg.getStringElse("history.database.type", "SQLITE").toUpperCase(Locale.ROOT)) {
         case "MYSQL" -> var10000 = mysqlSource(cfg);
         case "POSTGRESQL" -> var10000 = postgresqlSource(cfg);
         case "NOOP" -> var10000 = null;
         default -> var10000 = sqliteSource(dataFolder);
      }

      return var10000;
   }

   public static @Nullable V0Source sqliteSource(@NotNull Path dataFolder) {
      Path legacy = dataFolder.resolve("violations.sqlite");
      if (!Files.isRegularFile(legacy, new LinkOption[0])) {
         Path fallback = dataFolder.resolve("data").resolve("violations.sqlite");
         if (!Files.isRegularFile(fallback, new LinkOption[0])) {
            return null;
         }

         legacy = fallback;
      }

      return new V0Source("sqlite", "jdbc:sqlite:" + String.valueOf(legacy.toAbsolutePath()), (String)null, (String)null, "sqlite file " + String.valueOf(legacy.getFileName()));
   }

   private static V0Source mysqlSource(@NotNull ConfigManager cfg) {
      String host = cfg.getStringElse("history.database.host", "localhost");
      int port = cfg.getIntElse("history.database.port", 3306);
      String database = cfg.getStringElse("history.database.database", "grimac");
      String username = cfg.getStringElse("history.database.username", "root");
      String password = cfg.getStringElse("history.database.password", "");
      String url = "jdbc:mysql://" + host + ":" + port + "/" + database;
      return new V0Source("mysql", url, username, password, "mysql " + host + ":" + port + "/" + database + " as " + username);
   }

   private static V0Source postgresqlSource(@NotNull ConfigManager cfg) {
      String host = cfg.getStringElse("history.database.host", "localhost");
      int port = cfg.getIntElse("history.database.port", 5432);
      String database = cfg.getStringElse("history.database.database", "grimac");
      String username = cfg.getStringElse("history.database.username", "postgres");
      String password = cfg.getStringElse("history.database.password", "");
      String url = "jdbc:postgresql://" + host + ":" + port + "/" + database;
      return new V0Source("postgresql", url, username, password, "postgresql " + host + ":" + port + "/" + database + " as " + username);
   }

   public static record V0Source(String type, String jdbcUrl, @Nullable String username, @Nullable String password, String summary) {
   }
}
