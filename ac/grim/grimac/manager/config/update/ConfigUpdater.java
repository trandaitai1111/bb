package ac.grim.grimac.manager.config.update;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.snakeyaml.Yaml;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.CopyOption;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class ConfigUpdater {
   private final Class<?> resourceAnchor;
   private final Logger logger;

   public ConfigUpdater(@NotNull Class<?> resourceAnchor, @NotNull Logger logger) {
      this.resourceAnchor = (Class)Objects.requireNonNull(resourceAnchor, "resourceAnchor");
      this.logger = (Logger)Objects.requireNonNull(logger, "logger");
   }

   public @NotNull Result update(@NotNull File configFile, @NotNull Spec spec) throws IOException {
      Map<File, Spec> single = new LinkedHashMap();
      single.put(configFile, spec);
      Map<File, Result> results = this.updateAll(single, "en");
      return (Result)results.get(configFile);
   }

   public @NotNull Map<File, Result> updateAll(@NotNull Map<File, Spec> specs, @NotNull String langCode) throws IOException {
      Map<String, List<WriteLog.Entry>> pendingCrossFile = new LinkedHashMap();
      Map<String, Map<String, Object>> siblingReadViews = new LinkedHashMap();
      Map<File, Result> results = new LinkedHashMap();
      Map<String, File> filesByName = new LinkedHashMap();

      for(File f : specs.keySet()) {
         filesByName.put(f.getName(), f);
      }

      for(Map.Entry<File, Spec> entry : specs.entrySet()) {
         File configFile = (File)entry.getKey();
         Spec spec = (Spec)entry.getValue();
         results.put(configFile, this.updateSingle(configFile, spec, langCode, filesByName, siblingReadViews, pendingCrossFile));
      }

      for(Map.Entry<String, List<WriteLog.Entry>> q : pendingCrossFile.entrySet()) {
         File sibling = (File)filesByName.get(q.getKey());
         if (sibling != null && sibling.exists()) {
            try {
               this.applyEntries(sibling, (List)q.getValue());
            } catch (IOException e) {
               this.logger.log(Level.WARNING, "[grim-config-updater] failed to flush cross-file writes into " + sibling.getName(), e);
            }
         } else {
            Logger var10000 = this.logger;
            String var10001 = (String)q.getKey();
            var10000.warning("[grim-config-updater] queued cross-file write to '" + var10001 + "' has no resolvable file in this batch — dropping " + ((List)q.getValue()).size() + " op(s)");
         }
      }

      return results;
   }

   private @NotNull Result updateSingle(@NotNull File configFile, @NotNull Spec spec, @NotNull String langCode, @NotNull Map<String, File> filesByName, @NotNull Map<String, Map<String, Object>> siblingReadViews, @NotNull Map<String, List<WriteLog.Entry>> pendingCrossFile) throws IOException {
      if (!configFile.exists()) {
         return new Result(false, -1, spec.latestVersion, (String)null);
      } else {
         Map<String, Object> oldData = readYaml(configFile.toPath());
         if (oldData == null) {
            return new Result(false, -1, spec.latestVersion, "couldn't parse " + configFile.getName());
         } else {
            ConfigFlavor onDiskFlavor = ConfigUpdater.ConfigFlavor.parse(oldData.get("config-flavor"));
            if (onDiskFlavor != null && onDiskFlavor != spec.flavor) {
               String var27 = configFile.getName();
               String warning = var27 + " has config-flavor=" + String.valueOf(onDiskFlavor) + " but this build is " + String.valueOf(spec.flavor) + "; refusing to migrate. Move/rename the file and let the bundled default be written fresh.";
               this.logger.log(Level.SEVERE, "[grim-config-updater] " + warning);
               return new Result(false, -1, spec.latestVersion, warning);
            } else {
               int oldVersion = parseVersion(oldData.get("config-version"));
               if (oldVersion >= spec.latestVersion && onDiskFlavor != null) {
                  return new Result(false, oldVersion, spec.latestVersion, (String)null);
               } else {
                  Path var10000 = configFile.toPath();
                  String var10001 = configFile.getName();
                  Path backup = var10000.resolveSibling(var10001 + ".v" + oldVersion + ".bak");
                  if (!Files.exists(backup, new LinkOption[0])) {
                     Files.copy(configFile.toPath(), backup);
                  }

                  String resolvedResource = this.resolveBundledDefaultPath(spec, langCode);
                  InputStream defaultStream = this.openResource(resolvedResource);

                  try {
                     Files.copy(defaultStream, configFile.toPath(), new CopyOption[]{StandardCopyOption.REPLACE_EXISTING});
                  } catch (Throwable var22) {
                     if (defaultStream != null) {
                        try {
                           defaultStream.close();
                        } catch (Throwable var20) {
                           var22.addSuppressed(var20);
                        }
                     }

                     throw var22;
                  }

                  if (defaultStream != null) {
                     defaultStream.close();
                  }

                  Map<String, Object> newData = readYaml(configFile.toPath());
                  if (newData == null) {
                     String warning = "bundled default " + resolvedResource + " is unparseable; backup at " + String.valueOf(backup);
                     this.logger.log(Level.SEVERE, "[grim-config-updater] " + warning);
                     return new Result(false, oldVersion, spec.latestVersion, warning);
                  } else {
                     WriteLog ownLog = WriteLog.active();
                     YamlMap inputView = new YamlMapImpl(oldData, WriteLog.noop());
                     YamlMap outputView = new YamlMapImpl(newData, ownLog);
                     autoLift("", oldData, newData, outputView);

                     for(int v = oldVersion + 1; v <= spec.latestVersion; ++v) {
                        Migration m = (Migration)spec.migrations.get(v);
                        if (m != null) {
                           MigrationContext ctx = new ContextImpl(inputView, outputView, filesByName, siblingReadViews, pendingCrossFile, this.logger);

                           try {
                              m.apply(ctx);
                           } catch (RuntimeException e) {
                              this.logger.log(Level.WARNING, "[grim-config-updater] migration to v" + v + " failed for " + configFile.getName() + " — partial state may have been applied", e);
                           }
                        }
                     }

                     outputView.put("config-version", spec.latestVersion);
                     outputView.put("config-flavor", spec.flavor.name());
                     this.applyEntries(configFile, ownLog.finalState().entrySet().stream().map((ex) -> new WriteLog.Entry(ex.getValue() == null ? WriteLog.Op.REMOVE : WriteLog.Op.PUT, (String)ex.getKey(), ex.getValue())).toList());
                     Logger var26 = this.logger;
                     var10001 = configFile.getName();
                     var26.info("[grim-config-updater] " + var10001 + " migrated v" + oldVersion + " → v" + spec.latestVersion + " (flavor " + String.valueOf(spec.flavor) + ", backup at " + String.valueOf(backup.getFileName()) + ")");
                     return new Result(true, oldVersion, spec.latestVersion, (String)null);
                  }
               }
            }
         }
      }
   }

   private static void autoLift(String pathPrefix, Map<String, Object> oldData, Map<String, Object> newData, YamlMap output) {
      for(Map.Entry<String, Object> entry : oldData.entrySet()) {
         String key = (String)entry.getKey();
         if (newData.containsKey(key)) {
            String currentPath = pathPrefix.isEmpty() ? key : pathPrefix + "." + key;
            Object oldValue = entry.getValue();
            Object newValue = newData.get(key);
            if (oldValue instanceof Map && newValue instanceof Map) {
               autoLift(currentPath, (Map)oldValue, (Map)newValue, output);
            } else if (!Objects.equals(oldValue, newValue)) {
               output.put(currentPath, oldValue);
            }
         }
      }

   }

   private void applyEntries(File configFile, List<WriteLog.Entry> entries) throws IOException {
      if (!entries.isEmpty()) {
         ConfigPatcher patcher = new ConfigPatcher(configFile);
         List<ConfigPatcher.PendingChange> pending = new ArrayList();

         for(WriteLog.Entry e : entries) {
            if (e.op == WriteLog.Op.REMOVE) {
               String var10002 = e.path;
               this.logger.log(Level.FINE, "[grim-config-updater] REMOVE op for '" + var10002 + "' on " + configFile.getName() + " is not yet supported; expected the bundled default to drop the key");
            } else {
               ConfigPatcher.NodePosition pos = patcher.getNodePosition(e.path);
               if (pos == null) {
                  String var10 = e.path;
                  this.logger.log(Level.FINE, "[grim-config-updater] no slot for migrated path '" + var10 + "' in " + configFile.getName() + "; dropping");
               } else {
                  pending.add(new ConfigPatcher.PendingChange(pos, e.value));
               }
            }
         }

         Collections.sort(pending);

         for(ConfigPatcher.PendingChange c : pending) {
            patcher.applyChange(c);
         }

         patcher.save();
      }
   }

   private static @Nullable Map<String, Object> readYaml(Path file) {
      try {
         byte[] bytes = Files.readAllBytes(file);
         if (bytes.length == 0) {
            return null;
         } else {
            Object loaded = (new Yaml()).load(new String(bytes, StandardCharsets.UTF_8));
            return loaded instanceof Map ? (Map)loaded : null;
         }
      } catch (Exception var3) {
         return null;
      }
   }

   private InputStream openResource(String resourcePath) throws IOException {
      InputStream in = this.resourceAnchor.getResourceAsStream(resourcePath);
      if (in == null) {
         throw new IOException("bundled default not found at " + resourcePath);
      } else {
         return in;
      }
   }

   private @NotNull String resolveBundledDefaultPath(@NotNull Spec spec, @NotNull String langCode) {
      String lang = langCode.toLowerCase();
      if (!lang.isEmpty() && !lang.equals("en")) {
         String langPath = spec.resourceDirectory + lang + ".yml";
         if (this.resourceAnchor.getResource(langPath) != null) {
            return langPath;
         }
      }

      return spec.resourceDirectory + "en.yml";
   }

   private static int parseVersion(@Nullable Object raw) {
      if (raw == null) {
         return 0;
      } else if (raw instanceof Number) {
         Number n = (Number)raw;
         return n.intValue();
      } else {
         try {
            return Integer.parseInt(raw.toString().trim());
         } catch (NumberFormatException var2) {
            return 0;
         }
      }
   }

   public static enum ConfigFlavor {
      V2,
      V3;

      public static @Nullable ConfigFlavor parse(@Nullable Object raw) {
         if (raw == null) {
            return null;
         } else {
            String s = raw.toString().trim().toUpperCase();

            try {
               return valueOf(s);
            } catch (IllegalArgumentException var3) {
               return null;
            }
         }
      }

      // $FF: synthetic method
      private static ConfigFlavor[] $values() {
         return new ConfigFlavor[]{V2, V3};
      }
   }

   public static final class Spec {
      public final String resourceDirectory;
      public final int latestVersion;
      public final @NotNull ConfigFlavor flavor;
      public final @NotNull Map<Integer, Migration> migrations;

      Spec(@NotNull String resourceDirectory, int latestVersion, @NotNull ConfigFlavor flavor, @NotNull Map<Integer, Migration> migrations) {
         Objects.requireNonNull(resourceDirectory, "resourceDirectory");
         this.resourceDirectory = resourceDirectory.endsWith("/") ? resourceDirectory : resourceDirectory + "/";
         this.latestVersion = latestVersion;
         this.flavor = (ConfigFlavor)Objects.requireNonNull(flavor, "flavor");
         this.migrations = Map.copyOf(migrations);
      }

      public static @NotNull Builder builder(@NotNull String resourceDirectory, int latestVersion, @NotNull ConfigFlavor flavor) {
         return new Builder(resourceDirectory, latestVersion, flavor);
      }

      public static final class Builder {
         private final String resourceDirectory;
         private final int latestVersion;
         private final ConfigFlavor flavor;
         private final Map<Integer, Migration> migrations = new LinkedHashMap();

         private Builder(String resourceDirectory, int latestVersion, ConfigFlavor flavor) {
            this.resourceDirectory = resourceDirectory;
            this.latestVersion = latestVersion;
            this.flavor = flavor;
         }

         public @NotNull Builder migration(int toVersion, @NotNull Migration m) {
            this.migrations.put(toVersion, m);
            return this;
         }

         public @NotNull Spec build() {
            return new Spec(this.resourceDirectory, this.latestVersion, this.flavor, this.migrations);
         }
      }
   }

   public static final class Result {
      public final boolean migrated;
      public final int oldVersion;
      public final int newVersion;
      public final @Nullable String warning;

      Result(boolean migrated, int oldVersion, int newVersion, @Nullable String warning) {
         this.migrated = migrated;
         this.oldVersion = oldVersion;
         this.newVersion = newVersion;
         this.warning = warning;
      }
   }

   private static final class ContextImpl implements MigrationContext {
      private final YamlMap input;
      private final YamlMap output;
      private final Map<String, File> filesByName;
      private final Map<String, Map<String, Object>> siblingReadViews;
      private final Map<String, List<WriteLog.Entry>> pendingCrossFile;
      private final Logger logger;

      ContextImpl(YamlMap input, YamlMap output, Map<String, File> filesByName, Map<String, Map<String, Object>> siblingReadViews, Map<String, List<WriteLog.Entry>> pendingCrossFile, Logger logger) {
         this.input = input;
         this.output = output;
         this.filesByName = filesByName;
         this.siblingReadViews = siblingReadViews;
         this.pendingCrossFile = pendingCrossFile;
         this.logger = logger;
      }

      public @NotNull YamlMap input() {
         return this.input;
      }

      public @NotNull YamlMap output() {
         return this.output;
      }

      public @NotNull YamlMap otherFile(@NotNull String fileName) {
         File f = (File)this.filesByName.get(fileName);
         Map<String, Object> view = (Map)this.siblingReadViews.computeIfAbsent(fileName, (n) -> {
            if (f != null && f.exists()) {
               Map<String, Object> parsed = ConfigUpdater.readYaml(f.toPath());
               return (Map)(parsed == null ? new LinkedHashMap() : parsed);
            } else {
               return new LinkedHashMap();
            }
         });
         WriteLog log = WriteLog.sibling(fileName, this.pendingCrossFile, this.logger);
         return new YamlMapImpl(view, log);
      }
   }

   @FunctionalInterface
   public interface Migration {
      void apply(@NotNull MigrationContext var1);
   }
}
