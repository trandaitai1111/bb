package ac.grim.grimac.platform.api;

import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import lombok.Generated;

public enum Platform {
   FABRIC("fabric"),
   BUKKIT("bukkit"),
   FOLIA("folia");

   private final String name;

   public static @Nullable Platform getByName(String name) {
      for(Platform platform : values()) {
         if (platform.getName().equalsIgnoreCase(name)) {
            return platform;
         }
      }

      return null;
   }

   @Generated
   private Platform(final String name) {
      this.name = name;
   }

   @Generated
   public String getName() {
      return this.name;
   }

   // $FF: synthetic method
   private static Platform[] $values() {
      return new Platform[]{FABRIC, BUKKIT, FOLIA};
   }
}
