package ac.grim.grimac.command.render;

import ac.grim.grimac.GrimAPI;
import ac.grim.grimac.api.config.ConfigManager;
import ac.grim.grimac.api.storage.history.CheckBucket;
import ac.grim.grimac.api.storage.history.CheckCount;
import ac.grim.grimac.api.storage.history.SessionDetail;
import ac.grim.grimac.api.storage.history.SessionSummary;
import ac.grim.grimac.api.storage.history.ViolationEntry;
import ac.grim.grimac.api.storage.query.Page;
import ac.grim.grimac.platform.api.sender.Sender;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.player.ClientVersion;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.kyori.adventure.text.Component;
import ac.grim.grimac.shaded.kyori.adventure.text.TextComponent;
import ac.grim.grimac.shaded.kyori.adventure.text.event.HoverEvent;
import ac.grim.grimac.shaded.kyori.adventure.text.format.NamedTextColor;
import ac.grim.grimac.shaded.kyori.adventure.text.format.TextColor;
import ac.grim.grimac.utils.anticheat.MessageUtil;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;

public final class HistoryComponentRenderer {
   private HistoryComponentRenderer() {
   }

   public static @NotNull List<Component> renderSessionList(@NotNull Sender sender, @NotNull UUID player, @NotNull String playerDisplayName, int page, int maxPages, @NotNull Page<SessionSummary> result, @Nullable UUID ongoingSessionId) {
      ConfigManager cfg = GrimAPI.INSTANCE.getConfigManager().getConfig();
      if (result.items().isEmpty()) {
         return List.of(parse(sender, cfg, "grim-history-no-sessions", "%prefix% &7No session history for &f%player%&7.", Map.of("player", playerDisplayName)));
      } else {
         List<Component> out = new ArrayList(result.items().size() + 1);
         String maxPagesStr = Integer.toString(Math.max(1, maxPages));
         out.add(parse(sender, cfg, "grim-history-header", "%prefix% &bShowing session history for &f%player% &8[&f%page%&7/&f%max_pages%&8]", Map.of("player", playerDisplayName, "page", Integer.toString(page), "max_pages", maxPagesStr, "maxPages", maxPagesStr)));

         for(SessionSummary s : result.items()) {
            boolean ongoing = ongoingSessionId != null && ongoingSessionId.equals(s.sessionId());
            out.add(renderSummaryLine(sender, cfg, s, ongoing));
         }

         return out;
      }
   }

   private static Component renderSummaryLine(Sender sender, ConfigManager cfg, SessionSummary s, boolean ongoing) {
      long elapsedNow = Math.max(0L, System.currentTimeMillis() - s.startedEpochMs());
      String durationText = ongoing ? "current" : formatDuration(s.durationMs());
      String crashedMarker = !ongoing && s.endedUnexpectedly() ? cfg.getStringElse("grim-history-crashed-marker", " &8(&ccrashed&8)") : "";
      Component line = parse(sender, cfg, "grim-history-session", "%prefix% &8[&b%grim_version%&8] &8[&b%server_name%&8] &8[&b%client_version%&8] &bSession &f%ordinal%&b duration &f%duration%&b with &c%violations%&b violations &8[&c%unique_checks%&8]%crashed_marker% &8(&7%timeago% ago&8)", Map.ofEntries(Map.entry("grim_version", nullToUnknown(s.grimVersion())), Map.entry("server_name", nullToUnknown(s.serverName())), Map.entry("client_version", clientVersionDisplay(s.clientVersion())), Map.entry("client_brand", nullToUnknown(s.clientBrand())), Map.entry("ordinal", Integer.toString(s.sessionOrdinal())), Map.entry("duration", durationText), Map.entry("violations", Long.toString(s.violationCount())), Map.entry("unique_checks", Integer.toString(s.uniqueCheckCount())), Map.entry("crashed_marker", crashedMarker), Map.entry("timeago", formatDuration(elapsedNow))));
      Component tooltip = ((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)Component.text().append(Component.text("Session ", (TextColor)NamedTextColor.AQUA))).append(Component.text(s.sessionId().toString(), (TextColor)NamedTextColor.GRAY))).append(Component.newline())).append(Component.text("Click (when supported) or run ", (TextColor)NamedTextColor.GRAY))).append(Component.text("/grim history " + shortName(s.playerUuid()) + " session " + s.sessionOrdinal(), (TextColor)NamedTextColor.YELLOW))).append(Component.newline())).append(Component.text("to view session details.", (TextColor)NamedTextColor.GRAY))).build();
      return line.hoverEvent(HoverEvent.showText(tooltip));
   }

   public static @NotNull List<Component> renderSessionDetail(@NotNull Sender sender, @NotNull String playerDisplayName, @NotNull SessionDetail d, boolean detailed, boolean verbose, @Nullable Integer pageArg, int pageSize, boolean isOngoing) {
      ConfigManager cfg = GrimAPI.INSTANCE.getConfigManager().getConfig();
      List<Component> out = new ArrayList();
      int perPage = Math.max(1, pageSize);
      long elapsedNow = Math.max(0L, System.currentTimeMillis() - d.startedEpochMs());
      String durationText = isOngoing ? "current" : formatDuration(d.durationMs());
      int totalRows = detailed ? d.violations().size() : d.buckets().size();
      int maxPages = Math.max(1, (totalRows + perPage - 1) / perPage);
      int page = pageArg == null ? maxPages : Math.max(1, Math.min(pageArg, maxPages));
      Map<String, String> metaVars = Map.ofEntries(Map.entry("player", playerDisplayName), Map.entry("ordinal", Integer.toString(d.sessionOrdinal())), Map.entry("grim_version", nullToUnknown(d.grimVersion())), Map.entry("server_name", nullToUnknown(d.serverName())), Map.entry("client_version", clientVersionDisplay(d.clientVersion())), Map.entry("client_brand", nullToUnknown(d.clientBrand())), Map.entry("duration", durationText), Map.entry("timeago", formatDuration(elapsedNow)), Map.entry("violations", Integer.toString(d.violations().size())), Map.entry("unique_checks", Integer.toString(d.uniqueCheckCount())), Map.entry("bucket_size", formatDuration(d.bucketSizeMs())), Map.entry("page", Integer.toString(page)), Map.entry("max_pages", Integer.toString(maxPages)));
      out.add(parse(sender, cfg, "grim-history-detail-header", "%prefix% &bShowing &f%player%&b's session &f%ordinal%&b details:", metaVars));
      out.add(parse(sender, cfg, "grim-history-detail-meta1", "%prefix% &bGrim: &f%grim_version%&b, Server: &f%server_name%&b, Duration: &f%duration%&b, Date: &7%timeago% ago", metaVars));
      out.add(parse(sender, cfg, "grim-history-detail-meta2", "%prefix% &bClient: &f%client_version%&b, Brand: &f%client_brand%", metaVars));
      out.add(parse(sender, cfg, "grim-history-detail-violations-header", "%prefix% &bViolations: &8(%violations% total, %unique_checks% unique) &8[&f%page%&7/&f%max_pages%&8]", metaVars));
      if (d.violations().isEmpty()) {
         out.add(parse(sender, cfg, "grim-history-detail-empty", "%prefix% &7- (none)", Map.of()));
         return out;
      } else {
         int from = (page - 1) * perPage;
         int to = Math.min(from + perPage, totalRows);
         if (detailed) {
            for(int i = from; i < to; ++i) {
               out.add(renderViolationLine(sender, cfg, (ViolationEntry)d.violations().get(i), verbose));
            }
         } else {
            for(int i = from; i < to; ++i) {
               out.add(renderBucketLine(sender, cfg, (CheckBucket)d.buckets().get(i), d, verbose));
            }
         }

         return out;
      }
   }

   private static Component renderBucketLine(Sender sender, ConfigManager cfg, CheckBucket bucket, SessionDetail d, boolean verbose) {
      StringBuilder checksList = new StringBuilder();
      boolean first = true;

      for(CheckCount c : bucket.checks()) {
         if (!first) {
            checksList.append("&7, ");
         }

         first = false;
         checksList.append(cfg.getStringElse("grim-history-check-count", "&f%check_name%&7 x&c%count%").replace("%check_name%", c.displayName()).replace("%count%", Integer.toString(c.count())));
      }

      Component line = parse(sender, cfg, "grim-history-detail-group", "%prefix% &7- %checks_list% &8(&b%offset%&8)", Map.of("checks_list", checksList.toString(), "offset", formatDuration(bucket.bucketStartOffsetMs())));
      Component tooltip = buildBucketHover(d, bucket, verbose);
      return line.hoverEvent(HoverEvent.showText(tooltip));
   }

   private static Component buildBucketHover(SessionDetail d, CheckBucket bucket, boolean verbose) {
      long bucketStart = bucket.bucketStartOffsetMs();
      long bucketEnd = bucketStart + d.bucketSizeMs();
      Component header = ((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)Component.text().append(Component.text("Violations in ", (TextColor)NamedTextColor.AQUA))).append(Component.text(formatDuration(bucketStart) + "–" + formatDuration(bucketEnd), (TextColor)NamedTextColor.WHITE))).append(Component.text(":", (TextColor)NamedTextColor.AQUA))).build();
      Component body = Component.empty();

      for(ViolationEntry v : d.violations()) {
         if (v.offsetFromSessionStartMs() >= bucketStart && v.offsetFromSessionStartMs() < bucketEnd) {
            Component line = ((TextComponent)Component.newline().append(Component.text("  " + formatDuration(v.offsetFromSessionStartMs()) + " ", (TextColor)NamedTextColor.DARK_GRAY))).append(Component.text(v.displayName(), (TextColor)NamedTextColor.AQUA));
            if (!v.description().isBlank()) {
               line = line.append((Component)Component.text(" — " + v.description(), (TextColor)NamedTextColor.WHITE));
            }

            if (verbose && v.verbose() != null && !v.verbose().isBlank()) {
               line = line.append((Component)Component.text(" — " + v.verbose(), (TextColor)NamedTextColor.GRAY));
            }

            body = body.append(line);
         }
      }

      return header.append(body);
   }

   private static Component renderViolationLine(Sender sender, ConfigManager cfg, ViolationEntry v, boolean verbose) {
      String verboseText = v.verbose() == null ? "" : v.verbose();
      Component line = parse(sender, cfg, "grim-history-detail-entry", "%prefix% &7- &f%check% &8(&b%offset%&8)&7 %verbose%", Map.of("check", v.displayName(), "description", v.description(), "offset", formatDuration(v.offsetFromSessionStartMs()), "vl", Double.toString(v.vl()), "verbose", verbose ? verboseText : ""));
      boolean hasDescription = !v.description().isBlank();
      if (!verboseText.isBlank() || hasDescription) {
         TextComponent.Builder tooltip = (TextComponent.Builder)Component.text().append(Component.text(v.displayName(), (TextColor)NamedTextColor.AQUA));
         if (hasDescription) {
            tooltip.append(Component.text(" — " + v.description(), (TextColor)NamedTextColor.WHITE));
         }

         ((TextComponent.Builder)tooltip.append(Component.newline())).append(Component.text("@ " + formatDuration(v.offsetFromSessionStartMs()) + " — vl " + v.vl(), (TextColor)NamedTextColor.DARK_GRAY));
         if (!verboseText.isBlank()) {
            ((TextComponent.Builder)tooltip.append(Component.newline())).append(Component.text(verboseText, (TextColor)NamedTextColor.GRAY));
         }

         line = line.hoverEvent(HoverEvent.showText((Component)tooltip.build()));
      }

      return line;
   }

   public static @NotNull SessionDetail applyFilter(@NotNull SessionDetail d, @NotNull Predicate<ViolationEntry> filter) {
      List<ViolationEntry> survivors = new ArrayList();

      for(ViolationEntry v : d.violations()) {
         if (filter.test(v)) {
            survivors.add(v);
         }
      }

      TreeMap<Long, Map<String, int[]>> agg = new TreeMap();
      Map<String, ViolationEntry> checkMeta = new LinkedHashMap();
      long bucketSize = Math.max(1L, d.bucketSizeMs());

      for(ViolationEntry v : survivors) {
         long bucketStart = v.offsetFromSessionStartMs() / bucketSize * bucketSize;
         int var10002 = ((int[])((Map)agg.computeIfAbsent(bucketStart, (k) -> new LinkedHashMap())).computeIfAbsent(v.displayName(), (k) -> new int[]{0}))[0]++;
         checkMeta.putIfAbsent(v.displayName(), v);
      }

      List<CheckBucket> newBuckets = new ArrayList(agg.size());

      for(Map.Entry<Long, Map<String, int[]>> e : agg.entrySet()) {
         List<CheckCount> ccs = new ArrayList(((Map)e.getValue()).size());

         for(Map.Entry<String, int[]> ce : ((Map)e.getValue()).entrySet()) {
            ViolationEntry meta = (ViolationEntry)checkMeta.get(ce.getKey());
            ccs.add(new CheckCount(meta.checkId(), meta.stableKey(), meta.displayName(), meta.description(), ((int[])ce.getValue())[0]));
         }

         newBuckets.add(new CheckBucket((Long)e.getKey(), ccs));
      }

      int uniqueChecks = checkMeta.size();
      return new SessionDetail(d.sessionId(), d.playerUuid(), d.sessionOrdinal(), d.startedEpochMs(), d.lastActivityEpochMs(), d.grimVersion(), d.serverName(), d.clientVersion(), d.clientBrand(), d.bucketSizeMs(), uniqueChecks, newBuckets, survivors);
   }

   private static Component parse(Sender sender, ConfigManager cfg, String key, String fallback, Map<String, String> vars) {
      String raw = cfg.getStringElse(key, fallback);

      for(Map.Entry<String, String> e : vars.entrySet()) {
         raw = raw.replace("%" + (String)e.getKey() + "%", (CharSequence)e.getValue());
      }

      raw = MessageUtil.replacePlaceholders(sender, raw);
      return MessageUtil.miniMessage(raw);
   }

   public static @NotNull String formatDuration(long ms) {
      if (ms < 0L) {
         ms = 0L;
      }

      long days = TimeUnit.MILLISECONDS.toDays(ms);
      ms -= TimeUnit.DAYS.toMillis(days);
      long hours = TimeUnit.MILLISECONDS.toHours(ms);
      ms -= TimeUnit.HOURS.toMillis(hours);
      long minutes = TimeUnit.MILLISECONDS.toMinutes(ms);
      ms -= TimeUnit.MINUTES.toMillis(minutes);
      long seconds = TimeUnit.MILLISECONDS.toSeconds(ms);
      StringBuilder sb = new StringBuilder();
      if (days > 0L) {
         sb.append(days).append("d ");
      }

      if (hours > 0L) {
         sb.append(hours).append("h ");
      }

      if (minutes > 0L) {
         sb.append(minutes).append("m ");
      }

      if (seconds > 0L || sb.length() == 0) {
         sb.append(seconds).append("s");
      }

      return sb.toString().trim();
   }

   public static @NotNull String formatAbsolute(long epochMs) {
      return (new Date(epochMs)).toString();
   }

   private static @NotNull String nullToUnknown(@Nullable String s) {
      return s == null ? "unknown" : s;
   }

   static @NotNull String clientVersionDisplay(int pvn) {
      if (pvn <= 0) {
         return "unknown";
      } else {
         try {
            ClientVersion cv = ClientVersion.getById(pvn);
            if (cv != null && cv != ClientVersion.UNKNOWN) {
               String name = cv.getReleaseName();
               return name == null ? "pvn:" + pvn : name;
            } else {
               return "unknown";
            }
         } catch (RuntimeException var3) {
            return "pvn:" + pvn;
         }
      }
   }

   private static String shortName(UUID u) {
      return u.toString().substring(0, 8);
   }
}
