package ac.grim.grimac.shaded.io.github.retrooper.packetevents.adventure.serializer.gson;

import ac.grim.grimac.shaded.io.github.retrooper.packetevents.adventure.option.OptionState;
import ac.grim.grimac.shaded.io.github.retrooper.packetevents.adventure.serializer.json.JSONComponentSerializer;
import ac.grim.grimac.shaded.io.github.retrooper.packetevents.adventure.serializer.json.JSONOptions;
import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.kyori.adventure.builder.AbstractBuilder;
import ac.grim.grimac.shaded.kyori.adventure.text.Component;
import ac.grim.grimac.shaded.kyori.adventure.util.Buildable;
import ac.grim.grimac.shaded.kyori.adventure.util.PlatformAPI;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;

public interface GsonComponentSerializer extends JSONComponentSerializer, Buildable<GsonComponentSerializer, Builder> {
   static @NotNull GsonComponentSerializer gson() {
      return GsonComponentSerializerImpl.Instances.INSTANCE;
   }

   static @NotNull GsonComponentSerializer colorDownsamplingGson() {
      return GsonComponentSerializerImpl.Instances.LEGACY_INSTANCE;
   }

   static Builder builder() {
      return new GsonComponentSerializerImpl.BuilderImpl();
   }

   @NotNull Gson serializer();

   @NotNull UnaryOperator<GsonBuilder> populator();

   @NotNull Component deserializeFromTree(@NotNull JsonElement var1);

   @NotNull JsonElement serializeToTree(@NotNull Component var1);

   public interface Builder extends AbstractBuilder<GsonComponentSerializer>, Buildable.Builder<GsonComponentSerializer>, JSONComponentSerializer.Builder {
      @NotNull Builder options(@NotNull OptionState var1);

      @NotNull Builder editOptions(@NotNull Consumer<OptionState.Builder> var1);

      default @NotNull Builder downsampleColors() {
         return this.editOptions((features) -> features.value(JSONOptions.EMIT_RGB, false));
      }

      /** @deprecated */
      @Deprecated
      default @NotNull Builder legacyHoverEventSerializer(@Nullable LegacyHoverEventSerializer serializer) {
         return this.legacyHoverEventSerializer((ac.grim.grimac.shaded.io.github.retrooper.packetevents.adventure.serializer.json.LegacyHoverEventSerializer)serializer);
      }

      @NotNull Builder legacyHoverEventSerializer(ac.grim.grimac.shaded.io.github.retrooper.packetevents.adventure.serializer.json.@Nullable LegacyHoverEventSerializer var1);

      @NotNull Builder showAchievementToComponent(BackwardCompatUtil.@Nullable ShowAchievementToComponent var1);

      /** @deprecated */
      @Deprecated
      default @NotNull Builder emitLegacyHoverEvent() {
         return this.editOptions((b) -> b.value(JSONOptions.EMIT_HOVER_EVENT_TYPE, JSONOptions.HoverEventValueMode.ALL));
      }

      @NotNull GsonComponentSerializer build();
   }

   @PlatformAPI
   @ApiStatus.Internal
   public interface Provider {
      @PlatformAPI
      @ApiStatus.Internal
      @NotNull GsonComponentSerializer gson();

      @PlatformAPI
      @ApiStatus.Internal
      @NotNull GsonComponentSerializer gsonLegacy();

      @PlatformAPI
      @ApiStatus.Internal
      @NotNull Consumer<Builder> builder();
   }
}
