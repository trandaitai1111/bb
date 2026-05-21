package ac.grim.grimac.manager.config.update;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import java.util.Locale;

public final class GrimConfigSpecs {
   private GrimConfigSpecs() {
   }

   public static ConfigUpdater.@NotNull Spec mainConfig() {
      return ConfigUpdater.Spec.builder("/config/", 10, ConfigUpdater.ConfigFlavor.V2).migration(10, (ctx) -> {
         String typeRaw = ctx.input().getString("history.database.type");
         String type = typeRaw == null ? null : typeRaw.trim().toUpperCase(Locale.ROOT);
         String backendId = backendIdFor(type);
         if (backendId != null) {
            for(String cat : new String[]{"violation", "session", "player-identity", "setting"}) {
               ctx.otherFile("database.yml").put("database.routing." + cat, backendId);
            }
         }

         Integer entriesPerPage = ctx.input().getInt("history.entries-per-page");
         if (entriesPerPage != null) {
            ctx.otherFile("database.yml").put("database.history.entries-per-page", entriesPerPage);
         }

         String serverName = ctx.input().getString("history.server-name");
         if (serverName != null) {
            ctx.otherFile("database.yml").put("database.server-name", serverName);
         }

         if (backendId != null && !backendId.equals("sqlite")) {
            String target = "databases/" + backendId + ".yml";
            Object host = ctx.input().get("history.database.host");
            Object port = ctx.input().get("history.database.port");
            Object db = ctx.input().get("history.database.database");
            Object user = ctx.input().get("history.database.username");
            Object pass = ctx.input().get("history.database.password");
            if (host != null) {
               ctx.otherFile(target).put(backendId + ".host", host);
            }

            if (port != null) {
               ctx.otherFile(target).put(backendId + ".port", port);
            }

            if (db != null) {
               ctx.otherFile(target).put(backendId + ".database", db);
            }

            if (user != null) {
               ctx.otherFile(target).put(backendId + ".user", user);
            }

            if (pass != null) {
               ctx.otherFile(target).put(backendId + ".password", pass);
            }
         }

      }).build();
   }

   private static @Nullable String backendIdFor(@Nullable String legacyType) {
      if (legacyType == null) {
         return null;
      } else {
         String var10000;
         switch (legacyType) {
            case "SQLITE":
               var10000 = "sqlite";
               break;
            case "MYSQL":
               var10000 = "mysql";
               break;
            case "POSTGRESQL":
            case "POSTGRES":
               var10000 = "postgres";
               break;
            case "NOOP":
            case "NONE":
            case "DISABLED":
               var10000 = null;
               break;
            default:
               var10000 = null;
         }

         return var10000;
      }
   }

   public static ConfigUpdater.@NotNull Spec discord() {
      return ConfigUpdater.Spec.builder("/discord/", 1, ConfigUpdater.ConfigFlavor.V2).build();
   }

   public static ConfigUpdater.@NotNull Spec messages() {
      return ConfigUpdater.Spec.builder("/messages/", 1, ConfigUpdater.ConfigFlavor.V2).build();
   }

   public static ConfigUpdater.@NotNull Spec database() {
      return ConfigUpdater.Spec.builder("/database/", 1, ConfigUpdater.ConfigFlavor.V2).build();
   }

   public static ConfigUpdater.@NotNull Spec backend(@NotNull String backendId) {
      return ConfigUpdater.Spec.builder("/databases/" + backendId + "/", 1, ConfigUpdater.ConfigFlavor.V2).build();
   }
}
