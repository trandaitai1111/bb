package ac.grim.grimac.shaded.kyori.adventure.internal.properties;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.jetbrains.annotations.VisibleForTesting;
import ac.grim.grimac.shaded.kyori.adventure.util.Services;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;
import java.util.Properties;
import java.util.function.Function;

final class AdventurePropertiesImpl {
   private static final String FILESYSTEM_DIRECTORY_NAME = "config";
   private static final String FILESYSTEM_FILE_NAME = "adventure.properties";
   private static final Properties PROPERTIES = new Properties();

   private static void print(final Throwable ex) {
      ex.printStackTrace();
   }

   private AdventurePropertiesImpl() {
   }

   @VisibleForTesting
   static @NotNull String systemPropertyName(final String name) {
      return String.join(".", "net", "kyori", "adventure", name);
   }

   static <T> AdventureProperties.@NotNull Property<T> property(final @NotNull String name, final @NotNull Function<String, T> parser, final @Nullable T defaultValue, final boolean allowProviderDefaultOverride) {
      return new PropertyImpl<T>(name, parser, defaultValue, allowProviderDefaultOverride);
   }

   static {
      Path path = (Path)Optional.ofNullable(System.getProperty(systemPropertyName("config"))).map((x$0) -> Paths.get(x$0)).orElseGet(() -> Paths.get("config", "adventure.properties"));
      if (Files.isRegularFile(path, new LinkOption[0])) {
         try {
            InputStream is = Files.newInputStream(path);

            try {
               PROPERTIES.load(is);
            } catch (Throwable var5) {
               if (is != null) {
                  try {
                     is.close();
                  } catch (Throwable var4) {
                     var5.addSuppressed(var4);
                  }
               }

               throw var5;
            }

            if (is != null) {
               is.close();
            }
         } catch (IOException e) {
            print(e);
         }
      }

   }

   static final class Providers {
      static final @NotNull Optional<AdventureProperties.DefaultOverrideProvider> DEFAULT_PROVIDER = Services.<AdventureProperties.DefaultOverrideProvider>service(AdventureProperties.DefaultOverrideProvider.class);
   }

   private static final class PropertyImpl<T> implements AdventureProperties.Property<T> {
      private final String name;
      private final Function<String, T> parser;
      private final @Nullable T defaultValue;
      private final boolean allowProviderDefaultOverride;
      private boolean valueCalculated;
      private @Nullable T value;

      PropertyImpl(final @NotNull String name, final @NotNull Function<String, T> parser, final @Nullable T defaultValue, final boolean allowProviderDefaultOverride) {
         this.name = name;
         this.parser = parser;
         this.defaultValue = defaultValue;
         this.allowProviderDefaultOverride = allowProviderDefaultOverride;
      }

      public @Nullable T value() {
         if (!this.valueCalculated) {
            String property = AdventurePropertiesImpl.systemPropertyName(this.name);
            String value = System.getProperty(property, AdventurePropertiesImpl.PROPERTIES.getProperty(this.name));
            if (value != null) {
               this.value = (T)this.parser.apply(value);
            }

            if (this.value == null) {
               if (this.allowProviderDefaultOverride) {
                  this.value = (T)AdventurePropertiesImpl.Providers.DEFAULT_PROVIDER.map((provider) -> provider.overrideDefault(this, this.defaultValue)).orElse(this.defaultValue);
               } else {
                  this.value = this.defaultValue;
               }
            }

            this.valueCalculated = true;
         }

         return this.value;
      }

      public boolean equals(final @Nullable Object that) {
         return this == that;
      }

      public int hashCode() {
         return this.name.hashCode();
      }
   }
}
