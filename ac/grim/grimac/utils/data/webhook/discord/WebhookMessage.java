package ac.grim.grimac.utils.data.webhook.discord;

import ac.grim.grimac.shaded.jetbrains.annotations.Contract;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.utils.data.json.JsonSerializable;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Objects;
import lombok.Generated;

public class WebhookMessage implements JsonSerializable {
   public static final int MAX_CONTENT_LENGTH = 2000;
   public static final int MAX_EMBEDS = 10;
   private @Nullable String content;
   private @Nullable String username;
   private @Nullable String avatar;
   private @Nullable Boolean tts;
   private @NotNull Embed @Nullable [] embeds;

   public WebhookMessage() {
   }

   public WebhookMessage(@NotNull JsonObject json) {
      JsonElement element;
      if ((element = json.get("content")) != null) {
         this.content(element.getAsString());
      }

      if ((element = json.get("username")) != null) {
         this.username(element.getAsString());
      }

      if ((element = json.get("avatar_url")) != null) {
         this.avatar(element.getAsString());
      }

      if ((element = json.get("tts")) != null) {
         this.tts(element.getAsBoolean());
      }

      if ((element = json.get("embeds")) != null) {
         this.embeds((Embed[])JsonSerializable.deserializeArray(element.getAsJsonArray(), (x$0) -> new Embed[x$0], Embed::new));
      }

   }

   @Contract(
      value = "_ -> this",
      mutates = "this"
   )
   public @NotNull WebhookMessage content(@Nullable String content) {
      if (content != null && content.length() > 2000) {
         throw new IllegalArgumentException("Webhook content too long, " + content.length() + " > 2000");
      } else {
         this.content = content;
         return this;
      }
   }

   @Contract(
      value = "_ -> this",
      mutates = "this"
   )
   public @NotNull WebhookMessage embeds(@NotNull Embed @Nullable [] embeds) {
      if (embeds != null) {
         if (embeds.length > 10) {
            throw new IllegalArgumentException("Too many embeds, " + embeds.length + " > 10");
         }

         for(Embed embed : embeds) {
            Objects.requireNonNull(embed);
         }
      }

      this.embeds = embeds;
      return this;
   }

   @Contract(
      value = "_ -> this",
      mutates = "this"
   )
   public @NotNull WebhookMessage addEmbeds(@NotNull Embed... embeds) {
      if (embeds.length == 0) {
         return this;
      } else if (this.embeds() == null) {
         return this.embeds(embeds);
      } else {
         Embed[] newEmbeds = new Embed[this.embeds().length + embeds.length];
         System.arraycopy(this.embeds(), 0, newEmbeds, 0, this.embeds().length);
         System.arraycopy(embeds, this.embeds().length, newEmbeds, this.embeds().length, embeds.length);
         return this.embeds(newEmbeds);
      }
   }

   public @NotNull JsonObject toJson() {
      JsonObject json = new JsonObject();
      if (this.content() != null) {
         json.addProperty("content", this.content());
      }

      if (this.username() != null) {
         json.addProperty("username", this.username());
      }

      if (this.avatar() != null) {
         json.addProperty("avatar_url", this.avatar());
      }

      if (this.tts() != null) {
         json.addProperty("tts", this.tts());
      }

      if (this.embeds() != null) {
         json.add("embeds", JsonSerializable.serializeArray(this.embeds()));
      }

      return json;
   }

   @Generated
   public @Nullable String content() {
      return this.content;
   }

   @Generated
   public @Nullable String username() {
      return this.username;
   }

   @Generated
   public @Nullable String avatar() {
      return this.avatar;
   }

   @Generated
   public @Nullable Boolean tts() {
      return this.tts;
   }

   @Generated
   public @NotNull Embed @Nullable [] embeds() {
      return this.embeds;
   }

   @Generated
   public WebhookMessage username(@Nullable String username) {
      this.username = username;
      return this;
   }

   @Generated
   public WebhookMessage avatar(@Nullable String avatar) {
      this.avatar = avatar;
      return this;
   }

   @Generated
   public WebhookMessage tts(@Nullable Boolean tts) {
      this.tts = tts;
      return this;
   }
}
