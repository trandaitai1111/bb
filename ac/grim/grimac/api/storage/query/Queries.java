package ac.grim.grimac.api.storage.query;

import ac.grim.grimac.api.storage.model.PlayerIdentity;
import ac.grim.grimac.api.storage.model.SessionRecord;
import ac.grim.grimac.api.storage.model.SettingRecord;
import ac.grim.grimac.api.storage.model.SettingScope;
import ac.grim.grimac.api.storage.model.ViolationRecord;
import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import java.util.UUID;

@ApiStatus.Experimental
public final class Queries {
   private Queries() {
   }

   public static ListSessionsByPlayer listSessionsByPlayer(UUID player, int pageSize, @Nullable Cursor cursor) {
      return new ListSessionsByPlayer(player, pageSize, cursor);
   }

   public static GetSessionById getSessionById(UUID sessionId) {
      return new GetSessionById(sessionId);
   }

   public static ListViolationsInSession listViolationsInSession(UUID sessionId, int pageSize, @Nullable Cursor cursor) {
      return new ListViolationsInSession(sessionId, pageSize, cursor);
   }

   public static GetPlayerIdentity getPlayerIdentity(UUID uuid) {
      return new GetPlayerIdentity(uuid);
   }

   public static GetPlayerIdentityByName getPlayerIdentityByName(String name) {
      return new GetPlayerIdentityByName(name);
   }

   public static ListPlayersByNamePrefix listPlayersByNamePrefix(String lowerPrefix, int limit) {
      return new ListPlayersByNamePrefix(lowerPrefix, limit);
   }

   public static GetSetting getSetting(SettingScope scope, String scopeKey, String key) {
      return new GetSetting(scope, scopeKey, key);
   }

   public static record ListSessionsByPlayer(UUID player, int pageSize, @Nullable Cursor cursor) implements Query<SessionRecord> {
   }

   public static record GetSessionById(UUID sessionId) implements Query<SessionRecord> {
   }

   public static record ListViolationsInSession(UUID sessionId, int pageSize, @Nullable Cursor cursor) implements Query<ViolationRecord> {
   }

   public static record GetPlayerIdentity(UUID uuid) implements Query<PlayerIdentity> {
   }

   public static record GetPlayerIdentityByName(String name) implements Query<PlayerIdentity> {
   }

   public static record ListPlayersByNamePrefix(String lowerPrefix, int limit) implements Query<PlayerIdentity> {
   }

   public static record GetSetting(SettingScope scope, String scopeKey, String key) implements Query<SettingRecord> {
   }
}
