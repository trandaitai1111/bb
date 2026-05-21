package ac.grim.grimac.internal.storage.checks;

import ac.grim.grimac.api.storage.check.CheckCatalogPersistence;
import ac.grim.grimac.api.storage.check.CheckCatalogRow;
import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import java.util.ArrayList;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@ApiStatus.Internal
public final class InMemoryCheckCatalogPersistence implements CheckCatalogPersistence {
   private final Map<Integer, CheckCatalogRow> rows = new ConcurrentHashMap();
   private final Map<String, Integer> byStableKey = new ConcurrentHashMap();
   private final AtomicInteger nextId = new AtomicInteger(1);

   public Iterable<CheckCatalogRow> loadAll() {
      return new ArrayList(this.rows.values());
   }

   public synchronized int insert(String stableKey, @Nullable String display, @Nullable String description, @Nullable String introducedVersion, long introducedAt) {
      Integer existing = (Integer)this.byStableKey.get(stableKey);
      if (existing != null) {
         return existing;
      } else {
         int id = this.nextId.getAndIncrement();
         this.rows.put(id, new CheckCatalogRow(id, stableKey, display, description, introducedVersion, introducedAt));
         this.byStableKey.put(stableKey, id);
         return id;
      }
   }

   public synchronized void upsert(CheckCatalogRow row) {
      Integer existingId = (Integer)this.byStableKey.get(row.stableKey());
      if (existingId != null && existingId != row.checkId()) {
         throw new IllegalStateException("stable key " + row.stableKey() + " already maps to check_id " + existingId + ", cannot import as " + row.checkId());
      } else {
         CheckCatalogRow existingRow = (CheckCatalogRow)this.rows.get(row.checkId());
         if (existingRow != null && !existingRow.stableKey().equals(row.stableKey())) {
            int var10002 = row.checkId();
            throw new IllegalStateException("check_id " + var10002 + " already maps to stable key " + existingRow.stableKey() + ", cannot import " + row.stableKey());
         } else {
            this.rows.put(row.checkId(), row);
            this.byStableKey.put(row.stableKey(), row.checkId());
            this.nextId.updateAndGet((current) -> Math.max(current, row.checkId() + 1));
         }
      }
   }

   public synchronized void updateDisplayAndDescription(int checkId, @Nullable String display, @Nullable String description) {
      CheckCatalogRow row = (CheckCatalogRow)this.rows.get(checkId);
      if (row != null) {
         this.rows.put(checkId, new CheckCatalogRow(row.checkId(), row.stableKey(), display, description, row.introducedVersion(), row.introducedAt()));
      }
   }
}
