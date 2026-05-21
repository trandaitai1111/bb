package ac.grim.grimac.command.commands;

import ac.grim.grimac.GrimAPI;
import ac.grim.grimac.api.AbstractCheck;
import ac.grim.grimac.api.storage.backend.Backend;
import ac.grim.grimac.api.storage.category.Categories;
import ac.grim.grimac.api.storage.check.CheckCatalogRepairResult;
import ac.grim.grimac.api.storage.check.CheckCatalogRow;
import ac.grim.grimac.api.storage.history.HistoryService;
import ac.grim.grimac.api.storage.history.SessionDetail;
import ac.grim.grimac.api.storage.history.SessionSummary;
import ac.grim.grimac.api.storage.history.ViolationEntry;
import ac.grim.grimac.api.storage.model.PlayerIdentity;
import ac.grim.grimac.api.storage.query.Cursor;
import ac.grim.grimac.api.storage.query.Page;
import ac.grim.grimac.api.storage.query.Queries;
import ac.grim.grimac.command.BuildableCommand;
import ac.grim.grimac.command.render.HistoryComponentRenderer;
import ac.grim.grimac.internal.storage.checks.CheckRegistry;
import ac.grim.grimac.internal.storage.history.HistoryServiceImpl;
import ac.grim.grimac.manager.datastore.DataStoreLifecycle;
import ac.grim.grimac.platform.api.manager.cloud.CloudCommandAdapter;
import ac.grim.grimac.platform.api.player.OfflinePlatformPlayer;
import ac.grim.grimac.platform.api.sender.Sender;
import ac.grim.grimac.player.GrimPlayer;
import ac.grim.grimac.shaded.incendo.cloud.Command;
import ac.grim.grimac.shaded.incendo.cloud.CommandManager;
import ac.grim.grimac.shaded.incendo.cloud.context.CommandContext;
import ac.grim.grimac.shaded.incendo.cloud.description.Description;
import ac.grim.grimac.shaded.incendo.cloud.parser.standard.IntegerParser;
import ac.grim.grimac.shaded.incendo.cloud.parser.standard.StringParser;
import ac.grim.grimac.shaded.incendo.cloud.suggestion.Suggestion;
import ac.grim.grimac.shaded.incendo.cloud.suggestion.SuggestionProvider;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.kyori.adventure.text.Component;
import ac.grim.grimac.shaded.kyori.adventure.text.TextComponent;
import ac.grim.grimac.shaded.kyori.adventure.text.format.NamedTextColor;
import ac.grim.grimac.shaded.kyori.adventure.text.format.TextColor;
import ac.grim.grimac.utils.anticheat.LogUtil;
import ac.grim.grimac.utils.anticheat.MessageUtil;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

public class GrimHistory implements BuildableCommand {
   private static final AtomicBoolean REPAIR_RUNNING = new AtomicBoolean();
   private static final int MAX_SUGGESTIONS = 30;
   private static final int MAX_PLAYER_SUGGESTIONS = 25;
   private static final String LATEST_ALIAS = "latest";
   private static final Predicate<ViolationEntry> FILTER_ERROR = (v) -> false;

   public void register(CommandManager<Sender> commandManager, CloudCommandAdapter adapter) {
      SuggestionProvider<Sender> listPageNumberSuggestions = listPageSuggestions();
      SuggestionProvider<Sender> sessionOrdinalSuggestions = sessionSuggestions();
      SuggestionProvider<Sender> violationPageSuggestions = violationPageSuggestions();
      SuggestionProvider<Sender> targetSuggestions = targetSuggestions(adapter);
      commandManager.command(commandManager.commandBuilder("grim", new String[]{"grimac"}).literal("history", "hist").literal("repair").literal("check-ids").permission("grim.history.repair").handler(this::handleRepairCheckIds));
      commandManager.command(applyFilterFlags(commandManager, commandManager.commandBuilder("grim", new String[]{"grimac"}).literal("history", "hist").permission("grim.history").required("target", StringParser.stringParser(), targetSuggestions)).handler(this::handleListPage1));
      commandManager.command(applyFilterFlags(commandManager, commandManager.commandBuilder("grim", new String[]{"grimac"}).literal("history", "hist").permission("grim.history").required("target", StringParser.stringParser(), targetSuggestions).literal("page").required("page_number", IntegerParser.integerParser(1), listPageNumberSuggestions)).handler(this::handleListPageN));
      commandManager.command(applyFilterFlags(commandManager, commandManager.commandBuilder("grim", new String[]{"grimac"}).literal("history", "hist").permission("grim.history").required("target", StringParser.stringParser(), targetSuggestions).literal("session").required("session", StringParser.stringParser(), sessionOrdinalSuggestions).flag(commandManager.flagBuilder("detailed").withAliases("d").withDescription(Description.of("Show each violation as its own row instead of time-bucketed groups."))).flag(commandManager.flagBuilder("verbose").withAliases("v").withDescription(Description.of("Include the raw verbose text inline on each line (also always available on hover).")))).handler(this::handleDetailDefaultPage));
      commandManager.command(applyFilterFlags(commandManager, commandManager.commandBuilder("grim", new String[]{"grimac"}).literal("history", "hist").permission("grim.history").required("target", StringParser.stringParser(), targetSuggestions).literal("session").required("session", StringParser.stringParser(), sessionOrdinalSuggestions).literal("page").required("page_number", IntegerParser.integerParser(1), violationPageSuggestions).flag(commandManager.flagBuilder("detailed").withAliases("d").withDescription(Description.of("Show each violation as its own row instead of time-bucketed groups."))).flag(commandManager.flagBuilder("verbose").withAliases("v").withDescription(Description.of("Include the raw verbose text inline on each line (also always available on hover).")))).handler(this::handleDetailPageN));
   }

   private static Command.Builder<Sender> applyFilterFlags(CommandManager<Sender> commandManager, Command.Builder<Sender> b) {
      return b.flag(commandManager.flagBuilder("name").withComponent(StringParser.stringParser()).withDescription(Description.of("Filter to violations whose check display name matches this regex."))).flag(commandManager.flagBuilder("match").withComponent(StringParser.stringParser()).withDescription(Description.of("Filter to violations whose verbose text matches this regex."))).flag(commandManager.flagBuilder("grep").withComponent(StringParser.stringParser()).withDescription(Description.of("Filter to violations whose display name OR verbose text matches this regex.")));
   }

   private void handleListPage1(CommandContext<Sender> context) {
      Sender sender = context.sender();
      String target = (String)context.get("target");
      Predicate<ViolationEntry> filter = parseFilterFromContext(sender, context);
      if (filter != FILTER_ERROR) {
         this.runWithPrelude(sender, target, (uuid, displayName, lifecycle, history) -> this.renderList(sender, lifecycle, history, uuid, displayName, 1, filter));
      }
   }

   private void handleListPageN(CommandContext<Sender> context) {
      Sender sender = context.sender();
      String target = (String)context.get("target");
      int page = (Integer)context.get("page_number");
      Predicate<ViolationEntry> filter = parseFilterFromContext(sender, context);
      if (filter != FILTER_ERROR) {
         this.runWithPrelude(sender, target, (uuid, displayName, lifecycle, history) -> this.renderList(sender, lifecycle, history, uuid, displayName, Math.max(1, page), filter));
      }
   }

   private void handleDetailDefaultPage(CommandContext<Sender> context) {
      Sender sender = context.sender();
      String target = (String)context.get("target");
      String sessionRaw = (String)context.get("session");
      boolean detailed = context.flags().hasFlag("detailed");
      boolean verbose = context.flags().hasFlag("verbose");
      Predicate<ViolationEntry> filter = parseFilterFromContext(sender, context);
      if (filter != FILTER_ERROR) {
         this.runWithPrelude(sender, target, (uuid, displayName, lifecycle, history) -> {
            Integer ordinal = resolveSessionOrdinal(sessionRaw, uuid, history);
            if (ordinal == null) {
               sender.sendMessage(this.message("grim-history-session-not-found", "%prefix% &cSession &f%ordinal%&c not found for &f%player%&c.", Map.of("player", displayName, "ordinal", sessionRaw)));
            } else {
               this.renderDetail(sender, lifecycle, history, uuid, displayName, ordinal, detailed, verbose, (Integer)null, filter);
            }
         });
      }
   }

   private void handleDetailPageN(CommandContext<Sender> context) {
      Sender sender = context.sender();
      String target = (String)context.get("target");
      String sessionRaw = (String)context.get("session");
      int page = (Integer)context.get("page_number");
      boolean detailed = context.flags().hasFlag("detailed");
      boolean verbose = context.flags().hasFlag("verbose");
      Predicate<ViolationEntry> filter = parseFilterFromContext(sender, context);
      if (filter != FILTER_ERROR) {
         this.runWithPrelude(sender, target, (uuid, displayName, lifecycle, history) -> {
            Integer ordinal = resolveSessionOrdinal(sessionRaw, uuid, history);
            if (ordinal == null) {
               sender.sendMessage(this.message("grim-history-session-not-found", "%prefix% &cSession &f%ordinal%&c not found for &f%player%&c.", Map.of("player", displayName, "ordinal", sessionRaw)));
            } else {
               this.renderDetail(sender, lifecycle, history, uuid, displayName, ordinal, detailed, verbose, Math.max(1, page), filter);
            }
         });
      }
   }

   private static @Nullable Predicate<ViolationEntry> parseFilterFromContext(Sender sender, CommandContext<Sender> ctx) {
      Pattern namePat;
      Pattern verbosePat;
      Pattern grepPat;
      try {
         namePat = compileFlag(ctx, "name");
         verbosePat = compileFlag(ctx, "match");
         grepPat = compileFlag(ctx, "grep");
      } catch (BadRegexException e) {
         sender.sendMessage(MessageUtil.miniMessage("<red>Invalid regex for --" + e.flag + ": " + e.detail));
         return FILTER_ERROR;
      }

      return namePat == null && verbosePat == null && grepPat == null ? null : (v) -> {
         if (namePat != null && !namePat.matcher(v.displayName()).find()) {
            return false;
         } else {
            if (verbosePat != null) {
               String vb = v.verbose();
               if (vb == null || !verbosePat.matcher(vb).find()) {
                  return false;
               }
            }

            if (grepPat != null && !grepPat.matcher(v.displayName()).find()) {
               String vb = v.verbose();
               if (vb == null || !grepPat.matcher(vb).find()) {
                  return false;
               }
            }

            return true;
         }
      };
   }

   private static @Nullable Pattern compileFlag(CommandContext<Sender> ctx, String flag) {
      String raw = (String)ctx.flags().get(flag);
      if (raw == null) {
         return null;
      } else {
         try {
            return Pattern.compile(raw, 2);
         } catch (PatternSyntaxException e) {
            throw new BadRegexException(flag, e.getDescription());
         }
      }
   }

   private static @Nullable Integer resolveSessionOrdinal(String raw, UUID uuid, HistoryService history) throws Exception {
      if (raw == null) {
         return null;
      } else {
         String trimmed = raw.trim().toLowerCase(Locale.ROOT);
         if (!trimmed.equals("latest") && !trimmed.equals("last") && !trimmed.equals("l")) {
            try {
               int n = Integer.parseInt(trimmed);
               return n >= 1 ? n : null;
            } catch (NumberFormatException var6) {
               return null;
            }
         } else {
            long total = (Long)history.countSessions(uuid).toCompletableFuture().get(5L, TimeUnit.SECONDS);
            return total >= 1L ? (int)Math.min(2147483647L, total) : null;
         }
      }
   }

   private void runWithPrelude(Sender sender, String target, HistoryAction action) {
      DataStoreLifecycle lifecycle = GrimAPI.INSTANCE.getDataStoreLifecycle();
      if (!lifecycle.isEnabled()) {
         sender.sendMessage(this.message("grim-history-disabled", "%prefix% &cHistory subsystem is disabled!", Map.of()));
      } else if (!lifecycle.isLoaded()) {
         sender.sendMessage(this.message("grim-history-load-failure", "%prefix% &cHistory subsystem failed to load! Check server console for errors.", Map.of()));
      } else {
         HistoryService history = lifecycle.historyService();

         try {
            OfflinePlatformPlayer targetPlayer = GrimAPI.INSTANCE.getPlatformPlayerFactory().getOfflineFromName(target);
            if (targetPlayer == null || targetPlayer.getUniqueId() == null) {
               sender.sendMessage(this.message("grim-history-unknown-player", "%prefix% &cUnknown player: &f%player%", Map.of("player", target)));
               return;
            }

            action.run(targetPlayer.getUniqueId(), target, lifecycle, history);
         } catch (Exception e) {
            sender.sendMessage(this.message("grim-history-failed", "%prefix% &cFailed to load history: &7%error%", Map.of("error", e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage())));
         }

      }
   }

   private void renderList(Sender sender, DataStoreLifecycle lifecycle, HistoryService history, UUID uuid, String displayName, int page, @Nullable Predicate<ViolationEntry> filter) throws Exception {
      int entriesPerPage = lifecycle.config().history().entriesPerPage();
      long totalSessions = (Long)history.countSessions(uuid).toCompletableFuture().get(5L, TimeUnit.SECONDS);
      int maxPages = Math.max(1, (int)((totalSessions + (long)entriesPerPage - 1L) / (long)Math.max(1, entriesPerPage)));
      if (page > maxPages) {
         page = maxPages;
      }

      Cursor cursor = this.advanceToPage(history, uuid, entriesPerPage, page);
      Page<SessionSummary> result = (Page)history.listSessions(uuid, cursor, entriesPerPage).toCompletableFuture().get(10L, TimeUnit.SECONDS);
      if (filter != null) {
         result = filterSessionsByDetail(history, uuid, result, filter);
      }

      UUID ongoingSessionId = ongoingSessionIdFor(lifecycle, uuid);

      for(Component c : HistoryComponentRenderer.renderSessionList(sender, uuid, displayName, page, maxPages, result, ongoingSessionId)) {
         sender.sendMessage(c);
      }

   }

   private static Page<SessionSummary> filterSessionsByDetail(HistoryService history, UUID uuid, Page<SessionSummary> result, Predicate<ViolationEntry> filter) {
      List<SessionSummary> kept = new ArrayList();

      for(SessionSummary s : result.items()) {
         try {
            SessionDetail d = (SessionDetail)history.getSessionDetail(uuid, s.sessionId()).toCompletableFuture().get(2L, TimeUnit.SECONDS);
            if (d != null && d.violations().stream().anyMatch(filter)) {
               kept.add(s);
            }
         } catch (Exception var8) {
         }
      }

      return new Page<SessionSummary>(kept, result.nextCursor());
   }

   private void renderDetail(Sender sender, DataStoreLifecycle lifecycle, HistoryService history, UUID uuid, String displayName, int sessionOrdinal, boolean detailed, boolean verbose, @Nullable Integer violationPage, @Nullable Predicate<ViolationEntry> filter) throws Exception {
      SessionDetail detail = null;
      if (history instanceof HistoryServiceImpl impl) {
         detail = (SessionDetail)impl.getSessionDetailByOrdinal(uuid, sessionOrdinal).toCompletableFuture().get(10L, TimeUnit.SECONDS);
      }

      if (detail == null) {
         sender.sendMessage(this.message("grim-history-session-not-found", "%prefix% &cSession &f%ordinal%&c not found for &f%player%&c.", Map.of("player", displayName, "ordinal", Integer.toString(sessionOrdinal))));
      } else {
         if (filter != null) {
            detail = HistoryComponentRenderer.applyFilter(detail, filter);
         }

         int pageSize = lifecycle.config().history().entriesPerPage();
         UUID ongoingSessionId = ongoingSessionIdFor(lifecycle, uuid);
         boolean isOngoing = ongoingSessionId != null && ongoingSessionId.equals(detail.sessionId());

         for(Component c : HistoryComponentRenderer.renderSessionDetail(sender, displayName, detail, detailed, verbose, violationPage, pageSize, isOngoing)) {
            sender.sendMessage(c);
         }

      }
   }

   private void handleRepairCheckIds(CommandContext<Sender> context) {
      Sender sender = context.sender();
      DataStoreLifecycle lifecycle = GrimAPI.INSTANCE.getDataStoreLifecycle();
      if (lifecycle != null && lifecycle.isLoaded() && lifecycle.config() != null) {
         String backendId = (String)lifecycle.config().routing().get(Categories.VIOLATION);
         if (backendId != null && !backendId.equalsIgnoreCase("none")) {
            Backend backend = (Backend)lifecycle.allBackendsForCommands().get(backendId);
            if (backend == null) {
               sender.sendMessage((Component)Component.text("Violation backend '" + backendId + "' is not active.", (TextColor)NamedTextColor.RED));
            } else if (!REPAIR_RUNNING.compareAndSet(false, true)) {
               sender.sendMessage((Component)Component.text("A history check-id repair is already running.", (TextColor)NamedTextColor.YELLOW));
            } else {
               List<CheckDefinition> liveChecks = snapshotLiveCheckDefinitions();
               logBoth(sender, Component.text("Repairing history check ids on backend '" + backendId + "' in the background...", (TextColor)NamedTextColor.AQUA));
               GrimAPI.INSTANCE.getScheduler().getAsyncScheduler().runNow(GrimAPI.INSTANCE.getGrimPlugin(), () -> runRepairAsync(sender, lifecycle, backend, liveChecks));
            }
         } else {
            sender.sendMessage((Component)Component.text("No violation backend is routed; nothing to repair.", (TextColor)NamedTextColor.YELLOW));
         }
      } else {
         sender.sendMessage((Component)Component.text("History storage is disabled (see database.yml).", (TextColor)NamedTextColor.RED));
      }
   }

   private static void runRepairAsync(Sender sender, DataStoreLifecycle lifecycle, Backend backend, List<CheckDefinition> liveChecks) {
      try {
         int prewarmed = prewarmCatalog(lifecycle, liveChecks);
         RepairPlan plan = buildRepairPlan(backend);
         CheckCatalogRepairResult result = backend.repairCheckCatalog(plan.legacyToCatalogIds(), currentGrimVersion());
         runOnGlobalThread(() -> reportRepairComplete(sender, prewarmed, plan, result));
      } catch (Exception e) {
         runOnGlobalThread(() -> logBoth(sender, Component.text("Repair failed: " + e.getMessage(), (TextColor)NamedTextColor.RED)));
         LogUtil.error("v1 check-id repair failed via /grim history repair check-ids", e);
      } finally {
         REPAIR_RUNNING.set(false);
      }

   }

   private static void reportRepairComplete(Sender sender, int prewarmed, RepairPlan plan, CheckCatalogRepairResult result) {
      logBoth(sender, ((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)Component.text().append(Component.text("Repair complete: ", (TextColor)NamedTextColor.GREEN))).append(Component.text(prewarmed + " live check definitions prewarmed, "))).append(Component.text(result.mappingsApplied() + " id mapping(s), "))).append(Component.text(result.violationsUpdated() + " violation row(s) rewritten, "))).append(Component.text(result.catalogVersionsUpdated() + " stub version row(s) fixed"))).build());
      if (plan.ambiguousHashes() > 0 || plan.catalogIdCollisions() > 0) {
         logBoth(sender, ((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)Component.text().append(Component.text("Skipped ", (TextColor)NamedTextColor.YELLOW))).append(Component.text(plan.ambiguousHashes() + " ambiguous hash mapping(s), "))).append(Component.text(plan.catalogIdCollisions() + " catalog-id collision(s)."))).build());
      }

   }

   private static List<CheckDefinition> snapshotLiveCheckDefinitions() {
      List<CheckDefinition> definitions = new ArrayList();
      Set<String> seenStableKeys = new HashSet();

      for(GrimPlayer player : GrimAPI.INSTANCE.getPlayerDataManager().getEntries()) {
         for(AbstractCheck check : player.checkManager.allChecks.values()) {
            String stableKey = check.getStableKey();
            if (stableKey != null && !stableKey.isBlank() && seenStableKeys.add(stableKey)) {
               definitions.add(new CheckDefinition(stableKey, check.getCheckName(), check.getDescription()));
            }
         }
      }

      return definitions;
   }

   private static int prewarmCatalog(DataStoreLifecycle lifecycle, List<CheckDefinition> definitions) {
      CheckRegistry registry = lifecycle.checkRegistryForCommands();
      if (registry == null) {
         return 0;
      } else {
         int prewarmed = 0;
         String version = currentGrimVersion();

         for(CheckDefinition definition : definitions) {
            registry.intern(definition.stableKey(), definition.display(), definition.description(), version);
            ++prewarmed;
         }

         return prewarmed;
      }
   }

   private static RepairPlan buildRepairPlan(Backend backend) {
      Set<Integer> catalogIds = new HashSet();
      Map<Integer, List<CheckCatalogRow>> byLegacyHash = new LinkedHashMap();

      for(CheckCatalogRow row : backend.checkCatalog().loadAll()) {
         catalogIds.add(row.checkId());
         ((List)byLegacyHash.computeIfAbsent(row.stableKey().hashCode(), (k) -> new ArrayList())).add(row);
      }

      Map<Integer, Integer> repairIds = new LinkedHashMap();
      int ambiguousHashes = 0;
      int catalogIdCollisions = 0;

      for(Map.Entry<Integer, List<CheckCatalogRow>> entry : byLegacyHash.entrySet()) {
         int legacyId = (Integer)entry.getKey();
         List<CheckCatalogRow> owners = (List)entry.getValue();
         if (owners.size() != 1) {
            ambiguousHashes += owners.size();
         } else {
            CheckCatalogRow row = (CheckCatalogRow)owners.get(0);
            if (legacyId != row.checkId()) {
               if (catalogIds.contains(legacyId)) {
                  ++catalogIdCollisions;
               } else {
                  repairIds.put(legacyId, row.checkId());
               }
            }
         }
      }

      return new RepairPlan(repairIds, ambiguousHashes, catalogIdCollisions);
   }

   private static String currentGrimVersion() {
      return GrimAPI.INSTANCE.getExternalAPI().getGrimVersion();
   }

   private static void runOnGlobalThread(Runnable task) {
      GrimAPI.INSTANCE.getScheduler().getGlobalRegionScheduler().run(GrimAPI.INSTANCE.getGrimPlugin(), task);
   }

   private static void logBoth(Sender sender, Component msg) {
      sender.sendMessage(msg);
      LogUtil.info(plain(msg));
   }

   private static String plain(Component c) {
      StringBuilder sb = new StringBuilder();
      flatten(c, sb);
      return sb.toString();
   }

   private static void flatten(Component c, StringBuilder sb) {
      if (c instanceof TextComponent tc) {
         sb.append(tc.content());
      }

      for(Component child : c.children()) {
         flatten(child, sb);
      }

   }

   private Cursor advanceToPage(HistoryService history, UUID uuid, int pageSize, int page) throws Exception {
      if (page <= 1) {
         return null;
      } else {
         Cursor cursor = null;

         for(int i = 1; i < page; ++i) {
            Page<SessionSummary> r = (Page)history.listSessions(uuid, cursor, pageSize).toCompletableFuture().get(5L, TimeUnit.SECONDS);
            cursor = r.nextCursor();
            if (cursor == null) {
               break;
            }
         }

         return cursor;
      }
   }

   private static @Nullable UUID ongoingSessionIdFor(DataStoreLifecycle lifecycle, UUID player) {
      return lifecycle.sessionTracker().currentSessionId(player);
   }

   private static SuggestionProvider<Sender> targetSuggestions(CloudCommandAdapter adapter) {
      SuggestionProvider<Sender> onlineProvider = adapter.onlinePlayerSuggestions();
      return SuggestionProvider.<Sender>blocking((ctx, in) -> {
         String partial = in.remainingInput();
         String partialLower = partial == null ? "" : partial.toLowerCase(Locale.ROOT);

         List<Suggestion> onlineSuggestions;
         try {
            Iterable<? extends Suggestion> onlineIt = (Iterable)onlineProvider.suggestionsFuture(ctx, in).toCompletableFuture().get(500L, TimeUnit.MILLISECONDS);
            onlineSuggestions = new ArrayList();
            Objects.requireNonNull(onlineSuggestions);
            onlineIt.forEach(onlineSuggestions::add);
         } catch (Exception var12) {
            onlineSuggestions = List.of();
         }

         if (partialLower.isEmpty()) {
            return onlineSuggestions;
         } else {
            Set<String> seen = new HashSet();
            List<Suggestion> out = new ArrayList();

            for(Suggestion s : onlineSuggestions) {
               if (seen.add(s.suggestion().toLowerCase(Locale.ROOT))) {
                  out.add(s);
                  if (out.size() >= 25) {
                     return out;
                  }
               }
            }

            DataStoreLifecycle dsl = GrimAPI.INSTANCE.getDataStoreLifecycle();
            if (dsl != null && dsl.isLoaded() && dsl.dataStore() != null) {
               try {
                  Page<PlayerIdentity> page = (Page)dsl.dataStore().query(Categories.PLAYER_IDENTITY, Queries.listPlayersByNamePrefix(partialLower, 25)).toCompletableFuture().get(1L, TimeUnit.SECONDS);

                  for(PlayerIdentity id : page.items()) {
                     if (id.currentName() != null && seen.add(id.currentName().toLowerCase(Locale.ROOT))) {
                        out.add(Suggestion.suggestion(id.currentName()));
                        if (out.size() >= 25) {
                           return out;
                        }
                     }
                  }
               } catch (Exception var13) {
               }

               return out;
            } else {
               return out;
            }
         }
      });
   }

   private static SuggestionProvider<Sender> listPageSuggestions() {
      return SuggestionProvider.<Sender>blocking((ctx, in) -> {
         UUID uuid = resolveTargetUuid(ctx);
         if (uuid == null) {
            return List.of();
         } else {
            DataStoreLifecycle dsl = GrimAPI.INSTANCE.getDataStoreLifecycle();
            if (dsl != null && dsl.isLoaded() && dsl.historyService() != null) {
               try {
                  long total = (Long)dsl.historyService().countSessions(uuid).toCompletableFuture().get(1L, TimeUnit.SECONDS);
                  int entriesPerPage = dsl.config().history().entriesPerPage();
                  int maxPages = Math.max(1, (int)((total + (long)entriesPerPage - 1L) / (long)Math.max(1, entriesPerPage)));
                  return rangeSuggestions(1, Math.min(maxPages, 30));
               } catch (Exception var8) {
                  return List.of();
               }
            } else {
               return List.of();
            }
         }
      });
   }

   private static SuggestionProvider<Sender> sessionSuggestions() {
      return SuggestionProvider.<Sender>blocking((ctx, in) -> {
         UUID uuid = resolveTargetUuid(ctx);
         if (uuid == null) {
            return List.of(Suggestion.suggestion("latest"));
         } else {
            DataStoreLifecycle dsl = GrimAPI.INSTANCE.getDataStoreLifecycle();
            if (dsl != null && dsl.isLoaded() && dsl.historyService() != null) {
               try {
                  long total = (Long)dsl.historyService().countSessions(uuid).toCompletableFuture().get(1L, TimeUnit.SECONDS);
                  int max = (int)Math.min(total, 30L);
                  List<Suggestion> out = new ArrayList(max + 1);
                  out.add(Suggestion.suggestion("latest"));

                  for(int i = 1; i <= max; ++i) {
                     out.add(Suggestion.suggestion(Integer.toString(i)));
                  }

                  return out;
               } catch (Exception var9) {
                  return List.of(Suggestion.suggestion("latest"));
               }
            } else {
               return List.of(Suggestion.suggestion("latest"));
            }
         }
      });
   }

   private static SuggestionProvider<Sender> violationPageSuggestions() {
      return SuggestionProvider.<Sender>blocking((ctx, in) -> {
         UUID uuid = resolveTargetUuid(ctx);
         if (uuid == null) {
            return List.of();
         } else {
            DataStoreLifecycle dsl = GrimAPI.INSTANCE.getDataStoreLifecycle();
            if (dsl != null && dsl.isLoaded() && dsl.historyService() != null) {
               String sessionRaw = (String)ctx.getOrDefault("session", (Object)null);
               if (sessionRaw == null) {
                  return List.of();
               } else {
                  try {
                     Integer ordinal = resolveSessionOrdinal(sessionRaw, uuid, dsl.historyService());
                     if (ordinal == null) {
                        return List.of();
                     } else {
                        HistoryService patt0$temp = dsl.historyService();
                        if (patt0$temp instanceof HistoryServiceImpl) {
                           HistoryServiceImpl impl = (HistoryServiceImpl)patt0$temp;
                           SessionDetail detail = (SessionDetail)impl.getSessionDetailByOrdinal(uuid, ordinal).toCompletableFuture().get(1L, TimeUnit.SECONDS);
                           if (detail == null) {
                              return List.of();
                           } else {
                              int entriesPerPage = dsl.config().history().entriesPerPage();
                              int rows = Math.max(detail.violations().size(), detail.buckets().size());
                              int maxPages = Math.max(1, (rows + entriesPerPage - 1) / Math.max(1, entriesPerPage));
                              return rangeSuggestions(1, Math.min(maxPages, 30));
                           }
                        } else {
                           return List.of();
                        }
                     }
                  } catch (Exception var11) {
                     return List.of();
                  }
               }
            } else {
               return List.of();
            }
         }
      });
   }

   private static @Nullable UUID resolveTargetUuid(CommandContext<Sender> ctx) {
      String target = (String)ctx.getOrDefault("target", (Object)null);
      if (target == null) {
         return null;
      } else {
         OfflinePlatformPlayer p = GrimAPI.INSTANCE.getPlatformPlayerFactory().getOfflineFromName(target);
         return p == null ? null : p.getUniqueId();
      }
   }

   private static List<Suggestion> rangeSuggestions(int fromInclusive, int toInclusive) {
      if (toInclusive < fromInclusive) {
         return List.of();
      } else {
         List<Suggestion> out = new ArrayList(toInclusive - fromInclusive + 1);

         for(int i = fromInclusive; i <= toInclusive; ++i) {
            out.add(Suggestion.suggestion(Integer.toString(i)));
         }

         return out;
      }
   }

   private Component message(String key, String fallback, Map<String, String> vars) {
      String raw = GrimAPI.INSTANCE.getConfigManager().getConfig().getStringElse(key, fallback);

      for(Map.Entry<String, String> e : vars.entrySet()) {
         raw = raw.replace("%" + (String)e.getKey() + "%", (CharSequence)e.getValue());
      }

      return MessageUtil.miniMessage(raw);
   }

   private static final class BadRegexException extends RuntimeException {
      final String flag;
      final String detail;

      BadRegexException(String flag, String detail) {
         super(detail);
         this.flag = flag;
         this.detail = detail;
      }
   }

   private static record RepairPlan(Map<Integer, Integer> legacyToCatalogIds, int ambiguousHashes, int catalogIdCollisions) {
   }

   private static record CheckDefinition(String stableKey, String display, String description) {
   }

   @FunctionalInterface
   private interface HistoryAction {
      void run(UUID var1, String var2, DataStoreLifecycle var3, HistoryService var4) throws Exception;
   }
}
