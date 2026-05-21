package ac.grim.grimac.shaded.kyori.adventure.text.object;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.kyori.adventure.internal.Internals;
import ac.grim.grimac.shaded.kyori.adventure.key.Key;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

final class PlayerHeadObjectContentsImpl implements PlayerHeadObjectContents {
   private final @Nullable String name;
   private final @Nullable UUID id;
   private final List<PlayerHeadObjectContents.ProfileProperty> properties;
   private final boolean hat;
   private final @Nullable Key texture;

   PlayerHeadObjectContentsImpl(final @Nullable String name, final @Nullable UUID id, final @NotNull List<PlayerHeadObjectContents.ProfileProperty> properties, final boolean hat, final @Nullable Key texture) {
      this.name = name;
      this.id = id;
      if (properties.isEmpty()) {
         this.properties = Collections.emptyList();
      } else {
         this.properties = Collections.unmodifiableList(new ArrayList((Collection)Objects.requireNonNull(properties, "properties")));
      }

      this.hat = hat;
      this.texture = texture;
   }

   public @Nullable String name() {
      return this.name;
   }

   public @Nullable UUID id() {
      return this.id;
   }

   public @NotNull List<PlayerHeadObjectContents.ProfileProperty> profileProperties() {
      return this.properties;
   }

   public boolean hat() {
      return this.hat;
   }

   public @Nullable Key texture() {
      return this.texture;
   }

   public PlayerHeadObjectContents.@NotNull Builder toBuilder() {
      return new BuilderImpl(this);
   }

   public boolean equals(final @Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof PlayerHeadObjectContents)) {
         return false;
      } else {
         PlayerHeadObjectContentsImpl that = (PlayerHeadObjectContentsImpl)other;
         return Objects.equals(this.name, that.name) && Objects.equals(this.id, that.id) && Objects.equals(this.properties, that.properties) && this.hat == that.hat && Objects.equals(this.texture, that.texture);
      }
   }

   public int hashCode() {
      return Objects.hash(new Object[]{this.name, this.id, this.properties, this.hat, this.texture});
   }

   public String toString() {
      return Internals.toString(this);
   }

   static final class ProfilePropertyImpl implements PlayerHeadObjectContents.ProfileProperty {
      private final String name;
      private final String value;
      private final @Nullable String signature;

      ProfilePropertyImpl(final @NotNull String name, final @NotNull String value, final @Nullable String signature) {
         this.name = name;
         this.value = value;
         this.signature = signature;
      }

      public @NotNull String name() {
         return this.name;
      }

      public @NotNull String value() {
         return this.value;
      }

      public @Nullable String signature() {
         return this.signature;
      }

      public boolean equals(final @Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof ProfilePropertyImpl)) {
            return false;
         } else {
            ProfilePropertyImpl that = (ProfilePropertyImpl)other;
            return Objects.equals(this.name, that.name) && Objects.equals(this.value, that.value) && Objects.equals(this.signature, that.signature);
         }
      }

      public int hashCode() {
         return Objects.hash(new Object[]{this.name, this.value, this.signature});
      }

      public String toString() {
         return Internals.toString(this);
      }
   }

   static final class BuilderImpl implements PlayerHeadObjectContents.Builder {
      private @Nullable String name;
      private @Nullable UUID id;
      private final List<PlayerHeadObjectContents.ProfileProperty> properties = new ArrayList();
      private boolean hat = true;
      private @Nullable Key texture;

      BuilderImpl() {
      }

      BuilderImpl(final @NotNull PlayerHeadObjectContentsImpl playerHeadObjectContents) {
         this.name = playerHeadObjectContents.name;
         this.id = playerHeadObjectContents.id;
         this.properties.addAll(playerHeadObjectContents.properties);
         this.hat = playerHeadObjectContents.hat;
         this.texture = playerHeadObjectContents.texture;
      }

      public PlayerHeadObjectContents.@NotNull Builder name(final @Nullable String name) {
         this.name = name;
         return this;
      }

      public PlayerHeadObjectContents.@NotNull Builder id(final @Nullable UUID id) {
         this.id = id;
         return this;
      }

      public PlayerHeadObjectContents.@NotNull Builder profileProperty(final PlayerHeadObjectContents.@NotNull ProfileProperty property) {
         this.properties.add((PlayerHeadObjectContents.ProfileProperty)Objects.requireNonNull(property, "property"));
         return this;
      }

      public PlayerHeadObjectContents.@NotNull Builder profileProperties(final @NotNull Collection<PlayerHeadObjectContents.ProfileProperty> properties) {
         for(PlayerHeadObjectContents.ProfileProperty property : (Collection)Objects.requireNonNull(properties, "properties")) {
            this.profileProperty(property);
         }

         return this;
      }

      private void clearProfile() {
         this.name = null;
         this.id = null;
         this.properties.clear();
         this.texture = null;
      }

      public PlayerHeadObjectContents.@NotNull Builder skin(final PlayerHeadObjectContents.@NotNull SkinSource skinSource) {
         this.clearProfile();
         ((PlayerHeadObjectContents.SkinSource)Objects.requireNonNull(skinSource, "skinSource")).applySkinToPlayerHeadContents(this);
         return this;
      }

      public PlayerHeadObjectContents.@NotNull Builder hat(final boolean hat) {
         this.hat = hat;
         return this;
      }

      public PlayerHeadObjectContents.@NotNull Builder texture(final @Nullable Key texture) {
         this.texture = texture;
         return this;
      }

      public @NotNull PlayerHeadObjectContents build() {
         return new PlayerHeadObjectContentsImpl(this.name, this.id, this.properties, this.hat, this.texture);
      }
   }
}
