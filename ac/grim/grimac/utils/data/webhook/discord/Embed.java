package ac.grim.grimac.utils.data.webhook.discord;

import ac.grim.grimac.shaded.jetbrains.annotations.Contract;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.utils.data.json.JsonSerializable;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.time.Instant;
import java.util.Objects;
import lombok.Generated;

public class Embed implements JsonSerializable {
   public static final int MAX_TITLE_LENGTH = 256;
   public static final int MAX_DESCRIPTION_LENGTH = 4096;
   public static final int MAX_FIELDS = 25;
   private @Nullable String title;
   private @NotNull String description;
   private @Nullable String titleURL;
   private @Nullable Instant timestamp;
   private @Nullable Integer color;
   private @Nullable EmbedFooter footer;
   private @Nullable String imageURL;
   private @Nullable String thumbnailURL;
   private @Nullable EmbedAuthor author;
   private @NotNull EmbedField @Nullable [] fields;

   public Embed(@NotNull String description) {
      this.description(description);
   }

   public Embed(@NotNull JsonElement jsonElement) {
      JsonObject json = jsonElement.getAsJsonObject();
      this.description(json.get("description").getAsString());
      JsonElement element;
      if ((element = json.get("title")) != null) {
         this.title(element.getAsString());
      }

      if ((element = json.get("url")) != null) {
         this.titleURL(element.getAsString());
      }

      if ((element = json.get("timestamp")) != null) {
         this.timestamp(Instant.parse(element.getAsString()));
      }

      if ((element = json.get("color")) != null) {
         this.color(element.getAsInt());
      }

      if ((element = json.get("footer")) != null) {
         this.footer(new EmbedFooter(element));
      }

      if ((element = json.get("image")) != null) {
         this.imageURL(element.getAsJsonObject().get("url").getAsString());
      }

      if ((element = json.get("thumbnail")) != null) {
         this.imageURL(element.getAsJsonObject().get("url").getAsString());
      }

      if ((element = json.get("author")) != null) {
         this.author(new EmbedAuthor(element));
      }

      if ((element = json.get("fields")) != null) {
         this.fields((EmbedField[])JsonSerializable.deserializeArray(element.getAsJsonArray(), (x$0) -> new EmbedField[x$0], EmbedField::new));
      }

   }

   @Contract(
      value = "_ -> this",
      mutates = "this"
   )
   public @NotNull Embed description(@NotNull String description) {
      Objects.requireNonNull(description, "Embed description cannot be null!");
      if (description.length() > 4096) {
         throw new IllegalArgumentException("Embed description too long, " + description.length() + " > 4096");
      } else {
         this.description = description;
         return this;
      }
   }

   @Contract(
      value = "_ -> this",
      mutates = "this"
   )
   public @NotNull Embed title(@Nullable String title) {
      if (title != null && title.length() > 256) {
         throw new IllegalArgumentException("Embed title too long, " + title.length() + " > 256");
      } else {
         this.title = title;
         return this;
      }
   }

   @Contract(
      value = "_ -> this",
      mutates = "this"
   )
   public @NotNull Embed fields(@NotNull EmbedField @Nullable [] fields) {
      if (fields != null) {
         if (fields.length > 25) {
            throw new IllegalArgumentException("Too many fields, " + fields.length + " > 25");
         }

         for(EmbedField field : fields) {
            Objects.requireNonNull(field);
         }
      }

      this.fields = fields;
      return this;
   }

   @Contract(
      value = "_ -> this",
      mutates = "this"
   )
   public @NotNull Embed addFields(@NotNull EmbedField... fields) {
      if (fields.length == 0) {
         return this;
      } else if (this.fields() == null) {
         return this.fields(fields);
      } else {
         EmbedField[] newFields = new EmbedField[this.fields().length + fields.length];
         System.arraycopy(this.fields(), 0, newFields, 0, this.fields().length);
         System.arraycopy(fields, this.fields().length, newFields, this.fields().length, fields.length);
         return this.fields(newFields);
      }
   }

   public @NotNull Embed footer(@Nullable EmbedFooter footer) {
      if (footer != null && (footer.icon() != null || !footer.text().isBlank())) {
         this.footer = footer;
      } else {
         this.footer = null;
      }

      return this;
   }

   public @NotNull JsonObject toJson() {
      JsonObject json = new JsonObject();
      json.addProperty("description", this.description());
      if (this.title() != null) {
         json.addProperty("title", this.title());
      }

      if (this.color() != null) {
         json.addProperty("color", this.color() & 16777215);
      }

      if (this.titleURL() != null) {
         json.addProperty("url", this.titleURL());
      }

      if (this.timestamp() != null) {
         json.addProperty("timestamp", this.timestamp().toString());
      }

      if (this.footer() != null) {
         json.add("footer", this.footer().toJson());
      }

      if (this.imageURL() != null) {
         JsonObject image = new JsonObject();
         image.addProperty("url", this.imageURL());
         json.add("image", image);
      }

      if (this.thumbnailURL() != null) {
         JsonObject thumbnail = new JsonObject();
         thumbnail.addProperty("url", this.thumbnailURL());
         json.add("thumbnail", thumbnail);
      }

      if (this.author() != null) {
         json.add("author", this.author().toJson());
      }

      if (this.fields() != null) {
         json.add("fields", JsonSerializable.serializeArray(this.fields()));
      }

      return json;
   }

   @Generated
   public @Nullable String title() {
      return this.title;
   }

   @Generated
   public @NotNull String description() {
      return this.description;
   }

   @Generated
   public @Nullable String titleURL() {
      return this.titleURL;
   }

   @Generated
   public @Nullable Instant timestamp() {
      return this.timestamp;
   }

   @Generated
   public @Nullable Integer color() {
      return this.color;
   }

   @Generated
   public @Nullable EmbedFooter footer() {
      return this.footer;
   }

   @Generated
   public @Nullable String imageURL() {
      return this.imageURL;
   }

   @Generated
   public @Nullable String thumbnailURL() {
      return this.thumbnailURL;
   }

   @Generated
   public @Nullable EmbedAuthor author() {
      return this.author;
   }

   @Generated
   public @NotNull EmbedField @Nullable [] fields() {
      return this.fields;
   }

   @Generated
   public Embed titleURL(@Nullable String titleURL) {
      this.titleURL = titleURL;
      return this;
   }

   @Generated
   public Embed timestamp(@Nullable Instant timestamp) {
      this.timestamp = timestamp;
      return this;
   }

   @Generated
   public Embed color(@Nullable Integer color) {
      this.color = color;
      return this;
   }

   @Generated
   public Embed imageURL(@Nullable String imageURL) {
      this.imageURL = imageURL;
      return this;
   }

   @Generated
   public Embed thumbnailURL(@Nullable String thumbnailURL) {
      this.thumbnailURL = thumbnailURL;
      return this;
   }

   @Generated
   public Embed author(@Nullable EmbedAuthor author) {
      this.author = author;
      return this;
   }
}
