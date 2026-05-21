package ac.grim.grimac.api.storage.model;

import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;

@ApiStatus.Experimental
public enum SettingScope {
   PLAYER,
   SERVER,
   EXTENSION;

   // $FF: synthetic method
   private static SettingScope[] $values() {
      return new SettingScope[]{PLAYER, SERVER, EXTENSION};
   }
}
