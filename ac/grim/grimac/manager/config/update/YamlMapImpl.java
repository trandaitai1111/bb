package ac.grim.grimac.manager.config.update;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class YamlMapImpl implements YamlMap {
   private final Map<String, Object> root;
   private final WriteLog writeLog;

   YamlMapImpl(@NotNull Map<String, Object> root, @NotNull WriteLog writeLog) {
      this.root = root;
      this.writeLog = writeLog;
   }

   public @Nullable Object get(@NotNull String dottedPath) {
      return walkRead(this.root, dottedPath);
   }

   public @Nullable String getString(@NotNull String dottedPath) {
      Object v = this.get(dottedPath);
      return v == null ? null : v.toString();
   }

   public @Nullable Integer getInt(@NotNull String dottedPath) {
      Object v = this.get(dottedPath);
      if (v instanceof Number n) {
         return n.intValue();
      } else if (v instanceof String s) {
         try {
            return Integer.parseInt(s.trim());
         } catch (NumberFormatException var5) {
            return null;
         }
      } else {
         return null;
      }
   }

   public @Nullable Long getLong(@NotNull String dottedPath) {
      Object v = this.get(dottedPath);
      if (v instanceof Number n) {
         return n.longValue();
      } else if (v instanceof String s) {
         try {
            return Long.parseLong(s.trim());
         } catch (NumberFormatException var5) {
            return null;
         }
      } else {
         return null;
      }
   }

   public @Nullable Double getDouble(@NotNull String dottedPath) {
      Object v = this.get(dottedPath);
      if (v instanceof Number n) {
         return n.doubleValue();
      } else if (v instanceof String s) {
         try {
            return Double.parseDouble(s.trim());
         } catch (NumberFormatException var5) {
            return null;
         }
      } else {
         return null;
      }
   }

   public @Nullable Boolean getBool(@NotNull String dottedPath) {
      Object v = this.get(dottedPath);
      if (v instanceof Boolean b) {
         return b;
      } else {
         if (v instanceof String s) {
            String t = s.trim();
            if (t.equalsIgnoreCase("true")) {
               return Boolean.TRUE;
            }

            if (t.equalsIgnoreCase("false")) {
               return Boolean.FALSE;
            }
         }

         return null;
      }
   }

   public @Nullable List<?> getList(@NotNull String dottedPath) {
      Object v = this.get(dottedPath);
      List var10000;
      if (v instanceof List<?> l) {
         var10000 = l;
      } else {
         var10000 = null;
      }

      return var10000;
   }

   public @Nullable Map<String, Object> getMap(@NotNull String dottedPath) {
      Object v = this.get(dottedPath);
      Map var10000;
      if (v instanceof Map<?, ?> m) {
         var10000 = m;
      } else {
         var10000 = null;
      }

      return var10000;
   }

   public boolean has(@NotNull String dottedPath) {
      return walkRead(this.root, dottedPath) != null;
   }

   public @NotNull YamlMap put(@NotNull String dottedPath, @NotNull Object value) {
      walkWrite(this.root, dottedPath, value);
      this.writeLog.recordPut(dottedPath, value);
      return this;
   }

   public @NotNull YamlMap remove(@NotNull String dottedPath) {
      walkRemove(this.root, dottedPath);
      this.writeLog.recordRemove(dottedPath);
      return this;
   }

   public @NotNull YamlMap rename(@NotNull String oldPath, @NotNull String newPath) {
      Object existing = walkRead(this.root, oldPath);
      if (existing == null) {
         return this;
      } else {
         this.put(newPath, existing);
         this.remove(oldPath);
         return this;
      }
   }

   private static @Nullable Object walkRead(Map<String, Object> root, String dottedPath) {
      if (dottedPath.isEmpty()) {
         return root;
      } else {
         String[] parts = dottedPath.split("\\.");
         Object cursor = root;

         for(String part : parts) {
            if (!(cursor instanceof Map)) {
               return null;
            }

            Map<?, ?> m = (Map)cursor;
            cursor = m.get(part);
            if (cursor == null) {
               return null;
            }
         }

         return cursor;
      }
   }

   private static void walkWrite(Map<String, Object> root, String dottedPath, Object value) {
      String[] parts = dottedPath.split("\\.");
      Map<String, Object> cursor = root;

      for(int i = 0; i < parts.length - 1; ++i) {
         String part = parts[i];
         Object next = cursor.get(part);
         if (!(next instanceof Map)) {
            next = new LinkedHashMap();
            cursor.put(part, next);
         }

         cursor = (Map)next;
      }

      cursor.put(parts[parts.length - 1], value);
   }

   private static void walkRemove(Map<String, Object> root, String dottedPath) {
      String[] parts = dottedPath.split("\\.");
      Map<String, Object> cursor = root;

      for(int i = 0; i < parts.length - 1; ++i) {
         Object next = cursor.get(parts[i]);
         if (!(next instanceof Map)) {
            return;
         }

         cursor = (Map)next;
      }

      cursor.remove(parts[parts.length - 1]);
   }
}
