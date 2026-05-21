package ac.grim.grimac.manager.config;

import ac.grim.grimac.GrimAPI;
import ac.grim.grimac.api.common.BasicReloadable;
import ac.grim.grimac.api.config.ConfigManager;
import ac.grim.grimac.manager.config.update.ConfigUpdater;
import ac.grim.grimac.manager.config.update.GrimConfigSpecs;
import ac.grim.grimac.shaded.configuralize.DynamicConfig;
import ac.grim.grimac.shaded.configuralize.Language;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.utils.anticheat.LogUtil;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

public class ConfigManagerFileImpl implements ConfigManager, BasicReloadable {
   private final DynamicConfig config = new DynamicConfig();
   private boolean initialized = false;
   static final List<String> BACKEND_IDS = List.of("sqlite", "mysql", "postgres", "mongo", "redis");

   private File getConfigFile(String path) {
      return new File(GrimAPI.INSTANCE.getGrimPlugin().getDataFolder(), path);
   }

   private void runConfigUpdates() {
      Logger logger = Logger.getLogger("grim-config");
      ConfigUpdater updater = new ConfigUpdater(GrimAPI.class, logger);
      Map<File, ConfigUpdater.Spec> batch = new LinkedHashMap();
      batch.put(this.getConfigFile("config.yml"), GrimConfigSpecs.mainConfig());
      batch.put(this.getConfigFile("discord.yml"), GrimConfigSpecs.discord());
      batch.put(this.getConfigFile("messages.yml"), GrimConfigSpecs.messages());
      batch.put(this.getConfigFile("database.yml"), GrimConfigSpecs.database());

      for(String id : BACKEND_IDS) {
         batch.put(this.getConfigFile("databases/" + id + ".yml"), GrimConfigSpecs.backend(id));
      }

      String langCode = this.config.getLanguage().getCode().toLowerCase();

      try {
         updater.updateAll(batch, langCode);
      } catch (Exception e) {
         LogUtil.warn("ConfigUpdater batch failed — loading on-disk files as-is: " + String.valueOf(e));
      }

   }

   public void reload() {
      GrimAPI.INSTANCE.getGrimPlugin().getDataFolder().mkdirs();
      if (!this.initialized) {
         this.initialized = true;
         this.config.addSource(GrimAPI.class, "config", this.getConfigFile("config.yml"));
         this.config.addSource(GrimAPI.class, "messages", this.getConfigFile("messages.yml"));
         this.config.addSource(GrimAPI.class, "discord", this.getConfigFile("discord.yml"));
         this.config.addSource(GrimAPI.class, "punishments", this.getConfigFile("punishments.yml"));
         this.config.addSource(GrimAPI.class, "database", this.getConfigFile("database.yml"));

         for(String id : BACKEND_IDS) {
            this.config.addSource(GrimAPI.class, "databases/" + id, this.getConfigFile("databases/" + id + ".yml"));
         }
      }

      String languageCode = System.getProperty("user.language").toUpperCase();

      try {
         this.config.setLanguage(Language.valueOf(languageCode));
      } catch (IllegalArgumentException var5) {
      }

      if (!this.config.isLanguageAvailable(this.config.getLanguage())) {
         String lang = languageCode.toUpperCase();
         LogUtil.info("Unknown user language " + lang + ".");
         LogUtil.info("If you fluently speak " + lang + " as well as English, see the GitHub repo to translate it!");
         this.config.setLanguage(Language.EN);
      }

      try {
         this.config.saveAllDefaults(false);
      } catch (IOException e) {
         throw new RuntimeException("Failed to save default config files", e);
      }

      this.runConfigUpdates();

      try {
         this.config.loadAll();
      } catch (Exception e) {
         throw new RuntimeException("Failed to load config", e);
      }
   }

   private void upgrade() {
      File config = new File(GrimAPI.INSTANCE.getGrimPlugin().getDataFolder(), "config.yml");
      if (config.exists()) {
         try {
            String configString = new String(Files.readAllBytes(config.toPath()));
            int configVersion = configString.indexOf("config-version: ");
            if (configVersion != -1) {
               String configStringVersion = configString.substring(configVersion + "config-version: ".length());
               configStringVersion = configStringVersion.substring(0, !configStringVersion.contains("\n") ? configStringVersion.length() : configStringVersion.indexOf("\n"));
               configStringVersion = configStringVersion.replaceAll("\\D", "");
               configVersion = Integer.parseInt(configStringVersion);
               configString = configString.replaceAll("config-version: " + configStringVersion, "config-version: 9");
               Files.write(config.toPath(), configString.getBytes(), new OpenOption[0]);
               this.upgradeModernConfig(config, configString, configVersion);
            } else {
               this.removeLegacyTwoPointOne(config);
            }
         } catch (IOException e) {
            LogUtil.error("Failed to upgrade config file", e);
         }
      }

   }

   private void upgradeModernConfig(File config, String configString, int configVersion) throws IOException {
      if (configVersion < 1) {
         this.addMaxPing(config, configString);
      }

      if (configVersion < 2) {
         this.addMissingPunishments();
      }

      if (configVersion < 3) {
         this.addBaritoneCheck();
      }

      if (configVersion < 4) {
         this.newOffsetNewDiscordConf(config, configString);
      }

      if (configVersion < 5) {
         this.fixBadPacketsAndAdjustPingConfig(config, configString);
      }

      if (configVersion < 6) {
         this.addSuperDebug(config, configString);
      }

      if (configVersion < 7) {
         this.removeAlertsOnJoin(config, configString);
      }

      if (configVersion < 8) {
         this.addPacketSpamThreshold(config, configString);
      }

      if (configVersion < 9) {
         this.newOffsetHandlingAntiKB(config, configString);
      }

   }

   private void removeLegacyTwoPointOne(File config) throws IOException {
      Files.move(config.toPath(), (new File(GrimAPI.INSTANCE.getGrimPlugin().getDataFolder(), "config-2.1.old.yml")).toPath());
   }

   private void addMaxPing(File config, String configString) throws IOException {
      configString = configString + "\n\n\n# How long should players have until we keep them for timing out? Default = 2 minutes\nmax-ping: 120";
      Files.write(config.toPath(), configString.getBytes(), new OpenOption[0]);
   }

   private void addMissingPunishments() {
      File config = new File(GrimAPI.INSTANCE.getGrimPlugin().getDataFolder(), "punishments.yml");
      if (config.exists()) {
         try {
            String configString = new String(Files.readAllBytes(config.toPath()));
            int commentIndex = configString.indexOf("  # As of 2.2.2 these are just placeholders, there are no Killaura/Aim/Autoclicker checks other than those that");
            if (commentIndex != -1) {
               configString = configString.substring(0, commentIndex);
               configString = configString + "  Combat:\n    remove-violations-after: 300\n    checks:\n      - \"Killaura\"\n      - \"Aim\"\n    commands:\n      - \"20:40 [alert]\"\n  # As of 2.2.10, there are no AutoClicker checks and this is a placeholder. 2.3 will include AutoClicker checks.\n  Autoclicker:\n    remove-violations-after: 300\n    checks:\n      - \"Autoclicker\"\n    commands:\n      - \"20:40 [alert]\"\n";
            }

            Files.write(config.toPath(), configString.getBytes(), new OpenOption[0]);
         } catch (IOException var4) {
         }
      }

   }

   private void fixBadPacketsAndAdjustPingConfig(File config, String configString) {
      try {
         configString = configString.replaceAll("max-ping: \\d+", "max-transaction-time: 60");
         Files.write(config.toPath(), configString.getBytes(), new OpenOption[0]);
      } catch (IOException var7) {
      }

      File punishConfig = new File(GrimAPI.INSTANCE.getGrimPlugin().getDataFolder(), "punishments.yml");
      if (punishConfig.exists()) {
         try {
            String punishConfigString = new String(Files.readAllBytes(punishConfig.toPath()));
            punishConfigString = punishConfigString.replace("commands:", "commands:");
            Files.write(punishConfig.toPath(), punishConfigString.getBytes(), new OpenOption[0]);
         } catch (IOException var6) {
         }
      }

   }

   private void addBaritoneCheck() {
      File config = new File(GrimAPI.INSTANCE.getGrimPlugin().getDataFolder(), "punishments.yml");
      if (config.exists()) {
         try {
            String configString = new String(Files.readAllBytes(config.toPath()));
            configString = configString.replace("      - \"EntityControl\"\n", "      - \"EntityControl\"\n      - \"Baritone\"\n      - \"FastBreak\"\n");
            Files.write(config.toPath(), configString.getBytes(), new OpenOption[0]);
         } catch (IOException var4) {
         }
      }

   }

   private void newOffsetNewDiscordConf(File config, String configString) throws IOException {
      configString = configString.replace("threshold: 0.0001", "threshold: 0.001");
      configString = configString.replace("threshold: 0.00001", "threshold: 0.001");
      Files.write(config.toPath(), configString.getBytes(), new OpenOption[0]);
      File discordFile = new File(GrimAPI.INSTANCE.getGrimPlugin().getDataFolder(), "discord.yml");
      if (discordFile.exists()) {
         try {
            String discordString = new String(Files.readAllBytes(discordFile.toPath()));
            discordString = discordString + "\nembed-color: \"#00FFFF\"\nviolation-content:\n  - \"**Player**: %player%\"\n  - \"**Check**: %check%\"\n  - \"**Violations**: %violations%\"\n  - \"**Client Version**: %version%\"\n  - \"**Brand**: %brand%\"\n  - \"**Ping**: %ping%\"\n  - \"**TPS**: %tps%\"\n";
            Files.write(discordFile.toPath(), discordString.getBytes(), new OpenOption[0]);
         } catch (IOException var5) {
         }
      }

   }

   private void addSuperDebug(File config, String configString) throws IOException {
      configString = configString.replace("threshold: 0.0001", "threshold: 0.001");
      if (!configString.contains("experimental-checks")) {
         configString = configString + "\n\n# Enables experimental checks\nexperimental-checks: false\n\n";
      }

      configString = configString + "\nverbose:\n  print-to-console: false\n";
      Files.write(config.toPath(), configString.getBytes(), new OpenOption[0]);
      File messageFile = new File(GrimAPI.INSTANCE.getGrimPlugin().getDataFolder(), "messages.yml");
      if (messageFile.exists()) {
         try {
            String messagesString = new String(Files.readAllBytes(messageFile.toPath()));
            messagesString = messagesString + "\n\nupload-log: \"%prefix% &fUploaded debug to: %url%\"\nupload-log-start: \"%prefix% &fUploading log... please wait\"\nupload-log-not-found: \"%prefix% &cUnable to find that log\"\nupload-log-upload-failure: \"%prefix% &cSomething went wrong while uploading this log, see console for more info\"\n";
            Files.write(messageFile.toPath(), messagesString.getBytes(), new OpenOption[0]);
         } catch (IOException var5) {
         }
      }

   }

   private void removeAlertsOnJoin(File config, String configString) throws IOException {
      configString = configString.replaceAll("  # Should players with grim\\.alerts permission automatically enable alerts on join\\?\r?\n  enable-on-join: (?:true|false)\r?\n", "");
      configString = configString.replaceAll("  # 管理员进入时是否自动开启警告？\r?\n  enable-on-join: (?:true|false)\r?\n", "");
      Files.write(config.toPath(), configString.getBytes(), new OpenOption[0]);
   }

   private void addPacketSpamThreshold(File config, String configString) throws IOException {
      configString = configString + "\n# Grim sometimes cancels illegal packets such as with timer, after X packets in a second cancelled, when should\n# we simply kick the player? This is required as some packet limiters don't count packets cancelled by grim.\npacket-spam-threshold: 150\n";
      Files.write(config.toPath(), configString.getBytes(), new OpenOption[0]);
   }

   private void newOffsetHandlingAntiKB(File config, String configString) throws IOException {
      configString = configString.replaceAll("  # How much of an offset is \"cheating\"\r?\n  # By default this is 1e-5, which is safe and sane\r?\n  # Measured in blocks from the correct movement\r?\n  threshold: 0.001\r?\n  setbackvl: 3", "  # How much should we multiply total advantage by when the player is legit\n  setback-decay-multiplier: 0.999\n  # How large of an offset from the player's velocity should we create a violation for?\n  # Measured in blocks from the possible velocity\n  threshold: 0.001\n  # How large of a violation in a tick before the player gets immediately setback?\n  # -1 to disable\n  immediate-setback-threshold: 0.1\n  # How large of an advantage over all ticks before we start to setback?\n  # -1 to disable\n  max-advantage: 1\n  # This is to stop the player from gathering too many violations and never being able to clear them all\n  max-ceiling: 4");
      Files.write(config.toPath(), configString.getBytes(), new OpenOption[0]);
   }

   public String getStringElse(String key, String otherwise) {
      return this.config.getStringElse(key, otherwise);
   }

   public @Nullable String getString(String key) {
      return this.config.getString(key);
   }

   public List<String> getStringList(String key) {
      return this.config.getStringList(key);
   }

   public List<String> getStringListElse(String key, List<String> otherwise) {
      return this.config.getStringListElse(key, otherwise);
   }

   public int getIntElse(String key, int other) {
      return this.config.getIntElse(key, other);
   }

   public long getLongElse(String key, long otherwise) {
      return this.config.getLongElse(key, otherwise);
   }

   public double getDoubleElse(String key, double otherwise) {
      return this.config.getDoubleElse(key, otherwise);
   }

   public boolean getBooleanElse(String key, boolean otherwise) {
      return this.config.getBooleanElse(key, otherwise);
   }

   public <T> T get(String key) {
      return (T)this.config.get(key);
   }

   public <T> @Nullable T getElse(String key, T otherwise) {
      return (T)this.config.getElse(key, otherwise);
   }

   public <K, V> Map<K, V> getMap(String key) {
      return this.config.<K, V>getMap(key);
   }

   public <K, V> @Nullable Map<K, V> getMapElse(String s, Map<K, V> map) {
      return this.config.<K, V>getMapElse(s, map);
   }

   public <T> @Nullable List<T> getList(String path) {
      return this.config.<T>getList(path);
   }

   public <T> @Nullable List<T> getListElse(String path, List<T> otherwise) {
      return this.config.<T>getListElse(path, otherwise);
   }

   public boolean hasLoaded() {
      return this.initialized;
   }
}
