package ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.world.painting;

import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.mapper.AbstractMappedEntity;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.resources.ResourceLocation;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.util.mappings.TypesBuilderData;
import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.kyori.adventure.text.Component;
import java.util.Objects;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public class StaticPaintingVariant extends AbstractMappedEntity implements PaintingVariant {
   private final int width;
   private final int height;
   private final ResourceLocation assetId;
   private final @Nullable Component title;
   private final @Nullable Component author;

   public StaticPaintingVariant(int width, int height, ResourceLocation assetId) {
      this((TypesBuilderData)null, width, height, assetId, (Component)null, (Component)null);
   }

   public StaticPaintingVariant(int width, int height, ResourceLocation assetId, @Nullable Component title, @Nullable Component author) {
      this((TypesBuilderData)null, width, height, assetId, title, author);
   }

   @ApiStatus.Internal
   public StaticPaintingVariant(@Nullable TypesBuilderData data, int width, int height, ResourceLocation assetId, @Nullable Component title, @Nullable Component author) {
      super(data);
      this.width = width;
      this.height = height;
      this.assetId = assetId;
      this.title = title;
      this.author = author;
   }

   public PaintingVariant copy(@Nullable TypesBuilderData newData) {
      return new StaticPaintingVariant(newData, this.width, this.height, this.assetId, this.title, this.author);
   }

   public int getWidth() {
      return this.width;
   }

   public int getHeight() {
      return this.height;
   }

   public ResourceLocation getAssetId() {
      return this.assetId;
   }

   public @Nullable Component getTitle() {
      return this.title;
   }

   public @Nullable Component getAuthor() {
      return this.author;
   }

   public boolean deepEquals(@Nullable Object obj) {
      if (this == obj) {
         return true;
      } else if (!(obj instanceof StaticPaintingVariant)) {
         return false;
      } else {
         StaticPaintingVariant that = (StaticPaintingVariant)obj;
         if (this.width != that.width) {
            return false;
         } else if (this.height != that.height) {
            return false;
         } else if (!this.assetId.equals(that.assetId)) {
            return false;
         } else {
            return !Objects.equals(this.title, that.title) ? false : Objects.equals(this.author, that.author);
         }
      }
   }

   public int deepHashCode() {
      return Objects.hash(new Object[]{this.width, this.height, this.assetId, this.title, this.author});
   }

   public String toString() {
      return "StaticPaintingVariant{width=" + this.width + ", height=" + this.height + ", assetId=" + this.assetId + ", title=" + this.title + ", author=" + this.author + '}';
   }
}
