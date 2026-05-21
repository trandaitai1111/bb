package ac.grim.grimac.manager.config.update;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

abstract class WriteLog {
   abstract void recordPut(@NotNull String var1, @NotNull Object var2);

   abstract void recordRemove(@NotNull String var1);

   abstract @NotNull Map<String, Object> finalState();

   static @NotNull WriteLog active() {
      return new ActiveLog();
   }

   static @NotNull WriteLog noop() {
      return WriteLog.NoopLog.INSTANCE;
   }

   static @NotNull WriteLog sibling(@NotNull String siblingName, @NotNull Map<String, List<Entry>> sharedQueue, @NotNull Logger logger) {
      return new SiblingLog(siblingName, sharedQueue, logger);
   }

   static enum Op {
      PUT,
      REMOVE;

      // $FF: synthetic method
      private static Op[] $values() {
         return new Op[]{PUT, REMOVE};
      }
   }

   static final class Entry {
      final Op op;
      final String path;
      final Object value;

      Entry(Op op, String path, Object value) {
         this.op = op;
         this.path = path;
         this.value = value;
      }
   }

   private static final class ActiveLog extends WriteLog {
      private final List<Entry> entries = new ArrayList();

      void recordPut(@NotNull String path, @NotNull Object value) {
         this.entries.add(new Entry(WriteLog.Op.PUT, path, value));
      }

      void recordRemove(@NotNull String path) {
         this.entries.add(new Entry(WriteLog.Op.REMOVE, path, (Object)null));
      }

      @NotNull Map<String, Object> finalState() {
         Map<String, Object> out = new LinkedHashMap();

         for(Entry e : this.entries) {
            out.put(e.path, e.op == WriteLog.Op.PUT ? e.value : null);
         }

         return out;
      }
   }

   private static final class NoopLog extends WriteLog {
      static final NoopLog INSTANCE = new NoopLog();

      void recordPut(@NotNull String path, @NotNull Object value) {
      }

      void recordRemove(@NotNull String path) {
      }

      @NotNull Map<String, Object> finalState() {
         return Map.of();
      }
   }

   private static final class SiblingLog extends WriteLog {
      private final String siblingName;
      private final Map<String, List<Entry>> sharedQueue;
      private final Logger logger;

      SiblingLog(String siblingName, Map<String, List<Entry>> sharedQueue, Logger logger) {
         this.siblingName = siblingName;
         this.sharedQueue = sharedQueue;
         this.logger = logger;
      }

      void recordPut(@NotNull String path, @NotNull Object value) {
         ((List)this.sharedQueue.computeIfAbsent(this.siblingName, (k) -> new ArrayList())).add(new Entry(WriteLog.Op.PUT, path, value));
      }

      void recordRemove(@NotNull String path) {
         this.logger.log(Level.FINE, "[grim-config-updater] cross-file REMOVE op for '" + path + "' on " + this.siblingName + " is not yet supported; expected the bundled default to drop the key");
      }

      @NotNull Map<String, Object> finalState() {
         return Map.of();
      }
   }
}
