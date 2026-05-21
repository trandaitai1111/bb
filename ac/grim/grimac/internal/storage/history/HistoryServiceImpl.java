package ac.grim.grimac.internal.storage.history;

import ac.grim.grimac.api.storage.DataStore;
import ac.grim.grimac.api.storage.category.Categories;
import ac.grim.grimac.api.storage.history.CheckBucket;
import ac.grim.grimac.api.storage.history.CheckCount;
import ac.grim.grimac.api.storage.history.HistoryService;
import ac.grim.grimac.api.storage.history.SessionDetail;
import ac.grim.grimac.api.storage.history.SessionSummary;
import ac.grim.grimac.api.storage.history.ViolationEntry;
import ac.grim.grimac.api.storage.model.SessionRecord;
import ac.grim.grimac.api.storage.model.ViolationRecord;
import ac.grim.grimac.api.storage.query.Cursor;
import ac.grim.grimac.api.storage.query.Page;
import ac.grim.grimac.api.storage.query.Queries;
import ac.grim.grimac.internal.storage.checks.CheckRegistry;
import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;

@ApiStatus.Internal
public final class HistoryServiceImpl implements HistoryService {
   private final DataStore store;
   private final CheckRegistry checks;
   private final int defaultPageSize;
   private final long defaultGroupIntervalMs;

   public HistoryServiceImpl(@NotNull DataStore store, @NotNull CheckRegistry checks, int defaultPageSize, long defaultGroupIntervalMs) {
      this.store = store;
      this.checks = checks;
      this.defaultPageSize = defaultPageSize;
      this.defaultGroupIntervalMs = defaultGroupIntervalMs;
   }

   public @NotNull CompletionStage<@NotNull Page<SessionSummary>> listSessions(@NotNull UUID player, @Nullable Cursor cursor, int pageSize) {
      int ps = pageSize > 0 ? pageSize : this.defaultPageSize;
      return this.store.countSessionsByPlayer(player).thenCompose((total) -> this.store.query(Categories.SESSION, Queries.listSessionsByPlayer(player, ps, cursor)).thenCompose((p) -> this.toSummaryPage(p, total, 0L)));
   }

   public @NotNull CompletionStage<@NotNull Page<SessionSummary>> listSessionsPaged(@NotNull UUID player, int pageIndex1Based, int pageSize) {
      int ps = pageSize > 0 ? pageSize : this.defaultPageSize;
      int page = Math.max(1, pageIndex1Based);
      return this.store.countSessionsByPlayer(player).thenCompose((total) -> {
         long sessionsBefore = (long)(page - 1) * (long)ps;
         return sessionsBefore >= total ? CompletableFuture.completedStage(new Page(List.of(), (Cursor)null)) : this.advanceCursor(player, page, ps).thenCompose((cursor) -> this.store.query(Categories.SESSION, Queries.listSessionsByPlayer(player, ps, cursor)).thenCompose((p) -> this.toSummaryPage(p, total, sessionsBefore)));
      });
   }

   private CompletionStage<Cursor> advanceCursor(UUID player, int pageIndex1Based, int pageSize) {
      if (pageIndex1Based <= 1) {
         return CompletableFuture.completedStage((Object)null);
      } else {
         CompletionStage<Cursor> cur = CompletableFuture.completedStage((Object)null);

         for(int i = 1; i < pageIndex1Based; ++i) {
            cur = cur.thenCompose((c) -> this.store.query(Categories.SESSION, Queries.listSessionsByPlayer(player, pageSize, c)).thenApply(Page::nextCursor));
         }

         return cur;
      }
   }

   private CompletionStage<Page<SessionSummary>> toSummaryPage(Page<SessionRecord> page, long total, long sessionsBefore) {
      List<SessionRecord> sessions = page.items();
      if (sessions.isEmpty()) {
         return CompletableFuture.completedFuture(new Page(List.of(), page.nextCursor()));
      } else {
         SessionSummary[] out = new SessionSummary[sessions.size()];
         CompletionStage<Void> chain = CompletableFuture.completedStage((Object)null);

         for(int i = 0; i < sessions.size(); ++i) {
            SessionRecord s = (SessionRecord)sessions.get(i);
            int ordinal = (int)(total - sessionsBefore - (long)i);
            chain = chain.thenCompose((v) -> this.store.countViolationsInSession(s.sessionId()).thenCompose((count) -> this.store.countUniqueChecksInSession(s.sessionId()).thenAccept((unique) -> out[i] = toSummary(s, ordinal, count, unique.intValue()))));
         }

         return chain.thenApply((v) -> new Page(List.of(out), page.nextCursor()));
      }
   }

   private static SessionSummary toSummary(SessionRecord s, int ordinal, long violationCount, int uniqueCheckCount) {
      return new SessionSummary(s.sessionId(), s.playerUuid(), ordinal, s.startedEpochMs(), s.lastActivityEpochMs(), s.closedAtEpochMs(), s.grimVersion(), s.serverName(), s.clientVersion(), s.clientBrand(), violationCount, uniqueCheckCount);
   }

   public @NotNull CompletionStage<@Nullable SessionDetail> getSessionDetail(@NotNull UUID player, @NotNull UUID sessionId) {
      return this.store.query(Categories.SESSION, Queries.getSessionById(sessionId)).thenCompose((sessionPage) -> {
         if (sessionPage.items().isEmpty()) {
            return CompletableFuture.completedStage((Object)null);
         } else {
            SessionRecord s = (SessionRecord)sessionPage.items().get(0);
            return !s.playerUuid().equals(player) ? CompletableFuture.completedStage((Object)null) : this.store.query(Categories.VIOLATION, Queries.listViolationsInSession(sessionId, 10000, (Cursor)null)).thenApply((vPage) -> this.toDetail(s, vPage.items(), 0));
         }
      });
   }

   public @NotNull CompletionStage<@Nullable SessionDetail> getSessionDetailByOrdinal(@NotNull UUID player, int sessionOrdinal) {
      return sessionOrdinal < 1 ? CompletableFuture.completedStage((Object)null) : this.store.countSessionsByPlayer(player).thenCompose((total) -> {
         if ((long)sessionOrdinal > total) {
            return CompletableFuture.completedStage((Object)null);
         } else {
            long descIndex = total - (long)sessionOrdinal;
            int pageSize = Math.max(1, this.defaultPageSize);
            int pageIndex = (int)(descIndex / (long)pageSize) + 1;
            int inPage = (int)(descIndex % (long)pageSize);
            return this.advanceCursor(player, pageIndex, pageSize).thenCompose((cursor) -> this.store.query(Categories.SESSION, Queries.listSessionsByPlayer(player, pageSize, cursor)).thenCompose((p) -> {
                  if (inPage >= p.items().size()) {
                     return CompletableFuture.completedStage((Object)null);
                  } else {
                     SessionRecord s = (SessionRecord)p.items().get(inPage);
                     return this.store.query(Categories.VIOLATION, Queries.listViolationsInSession(s.sessionId(), 10000, (Cursor)null)).thenApply((vPage) -> this.toDetail(s, vPage.items(), sessionOrdinal));
                  }
               }));
         }
      });
   }

   public @NotNull CompletionStage<@NotNull Long> countSessions(@NotNull UUID player) {
      return this.store.countSessionsByPlayer(player);
   }

   private SessionDetail toDetail(SessionRecord s, List<ViolationRecord> violations, int sessionOrdinal) {
      long bucketSize = Math.max(1L, this.defaultGroupIntervalMs);
      long start = s.startedEpochMs();
      List<ViolationEntry> entries = new ArrayList(violations.size());
      Map<Long, Map<Integer, Integer>> bucketCounts = new LinkedHashMap();
      Set<Integer> uniqueChecks = new LinkedHashSet();

      for(ViolationRecord v : violations) {
         long offset = v.occurredEpochMs() - start;
         String display = (String)this.checks.displayFor(v.checkId()).orElseGet(() -> (String)this.checks.stableKeyFor(v.checkId()).orElse("check#" + v.checkId()));
         String stable = (String)this.checks.stableKeyFor(v.checkId()).orElse("check#" + v.checkId());
         String description = (String)this.checks.descriptionFor(v.checkId()).orElse("");
         entries.add(new ViolationEntry(v.checkId(), stable, display, description, offset, v.vl(), v.verbose(), v.verboseFormat()));
         long bucket = offset / bucketSize;
         ((Map)bucketCounts.computeIfAbsent(bucket, (k) -> new LinkedHashMap())).merge(v.checkId(), 1, Integer::sum);
         uniqueChecks.add(v.checkId());
      }

      List<CheckBucket> buckets = new ArrayList(bucketCounts.size());

      for(Map.Entry<Long, Map<Integer, Integer>> e : bucketCounts.entrySet()) {
         long bucketStart = (Long)e.getKey() * bucketSize;
         List<CheckCount> counts = new ArrayList(((Map)e.getValue()).size());

         for(Map.Entry<Integer, Integer> cc : ((Map)e.getValue()).entrySet()) {
            String display = (String)this.checks.displayFor((Integer)cc.getKey()).orElseGet(() -> (String)this.checks.stableKeyFor((Integer)cc.getKey()).orElse("check#" + String.valueOf(cc.getKey())));
            String stable = (String)this.checks.stableKeyFor((Integer)cc.getKey()).orElse("check#" + String.valueOf(cc.getKey()));
            String description = (String)this.checks.descriptionFor((Integer)cc.getKey()).orElse("");
            counts.add(new CheckCount((Integer)cc.getKey(), stable, display, description, (Integer)cc.getValue()));
         }

         buckets.add(new CheckBucket(bucketStart, counts));
      }

      return new SessionDetail(s.sessionId(), s.playerUuid(), sessionOrdinal, s.startedEpochMs(), s.lastActivityEpochMs(), s.grimVersion(), s.serverName(), s.clientVersion(), s.clientBrand(), bucketSize, uniqueChecks.size(), buckets, entries);
   }
}
