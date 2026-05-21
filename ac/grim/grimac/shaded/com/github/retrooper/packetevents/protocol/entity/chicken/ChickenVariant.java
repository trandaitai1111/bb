package ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.entity.chicken;

import ac.grim.grimac.shaded.com.github.retrooper.packetevents.manager.server.ServerVersion;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.mapper.CopyableEntity;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.mapper.DeepComparableEntity;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.mapper.MappedEntity;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.nbt.NBT;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.nbt.NBTCompound;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.player.ClientVersion;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.util.CodecNameable;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.util.NbtCodec;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.util.NbtCodecException;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.util.NbtCodecs;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.util.NbtMapCodec;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.resources.ResourceLocation;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.util.adventure.AdventureIndexUtil;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.util.mappings.TypesBuilderData;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.wrapper.PacketWrapper;
import ac.grim.grimac.shaded.kyori.adventure.util.Index;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public interface ChickenVariant extends MappedEntity, CopyableEntity<ChickenVariant>, DeepComparableEntity {
   NbtCodec<ChickenVariant> CODEC = (new NbtMapCodec<ChickenVariant>() {
      public ChickenVariant decode(NBTCompound tag, PacketWrapper<?> wrapper) throws NbtCodecException {
         ModelType modelType = (ModelType)tag.getOr("model", ChickenVariant.ModelType.CODEC, ChickenVariant.ModelType.NORMAL, wrapper);
         ResourceLocation assetId = (ResourceLocation)tag.getOrThrow("asset_id", ResourceLocation.CODEC, wrapper);
         ResourceLocation babyAssetId = wrapper.getServerVersion().isOlderThan(ServerVersion.V_26_1) ? assetId : (ResourceLocation)tag.getOrThrow("baby_asset_id", ResourceLocation.CODEC, wrapper);
         return new StaticChickenVariant(modelType, assetId, babyAssetId);
      }

      public void encode(NBTCompound tag, PacketWrapper<?> wrapper, ChickenVariant value) throws NbtCodecException {
         tag.set("model", value.getModelType(), ChickenVariant.ModelType.CODEC, wrapper);
         tag.set("asset_id", value.getAssetId(), ResourceLocation.CODEC, wrapper);
         if (wrapper.getServerVersion().isNewerThan(ServerVersion.V_26_1)) {
            tag.set("baby_asset_id", value.getBabyAssetId(), ResourceLocation.CODEC, wrapper);
         }

      }
   }).codec();

   ModelType getModelType();

   ResourceLocation getAssetId();

   ResourceLocation getBabyAssetId();

   static ChickenVariant read(PacketWrapper<?> wrapper) {
      return (ChickenVariant)wrapper.readMappedEntity(ChickenVariants.getRegistry());
   }

   static void write(PacketWrapper<?> wrapper, ChickenVariant variant) {
      wrapper.writeMappedEntity(variant);
   }

   /** @deprecated */
   @Deprecated
   static ChickenVariant decode(NBT tag, ClientVersion version, @Nullable TypesBuilderData data) {
      return (ChickenVariant)((ChickenVariant)CODEC.decode(tag, PacketWrapper.createDummyWrapper(version))).copy(data);
   }

   /** @deprecated */
   @Deprecated
   static NBT encode(ChickenVariant variant, ClientVersion version) {
      return CODEC.encode(PacketWrapper.createDummyWrapper(version), variant);
   }

   public static enum ModelType implements CodecNameable {
      NORMAL("normal"),
      COLD("cold");

      private static final Index<String, ModelType> NAME_INDEX = Index.create(ModelType.class, ModelType::getName);
      public static final NbtCodec<ModelType> CODEC = NbtCodecs.<ModelType>forEnum(values());
      private final String name;

      private ModelType(String name) {
         this.name = name;
      }

      public static ModelType getByName(String name) {
         return (ModelType)AdventureIndexUtil.indexValueOrThrow(NAME_INDEX, name);
      }

      public String getName() {
         return this.name;
      }

      public String getCodecName() {
         return this.name;
      }

      // $FF: synthetic method
      private static ModelType[] $values() {
         return new ModelType[]{NORMAL, COLD};
      }
   }
}
