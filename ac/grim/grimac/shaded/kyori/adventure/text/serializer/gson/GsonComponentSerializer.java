package ac.grim.grimac.shaded.kyori.adventure.text.serializer.gson;

import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.kyori.adventure.builder.AbstractBuilder;
import ac.grim.grimac.shaded.kyori.adventure.text.Component;
import ac.grim.grimac.shaded.kyori.adventure.text.serializer.json.JSONComponentSerializer;
import ac.grim.grimac.shaded.kyori.adventure.text.serializer.json.JSONOptions;
import ac.grim.grimac.shaded.kyori.adventure.util.Buildable;
import ac.grim.grimac.shaded.kyori.adventure.util.PlatformAPI;
import ac.grim.grimac.shaded.kyori.option.OptionState;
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

   @NotNull Component deserializeFromTree(final @NotNull JsonElement input);

   @NotNull JsonElement serializeToTree(final @NotNull Component component);

   public interface Builder extends AbstractBuilder<GsonComponentSerializer>, Buildable.Builder<GsonComponentSerializer>, JSONComponentSerializer.Builder {
      @NotNull Builder options(final @NotNull OptionState flags);

      @NotNull Builder editOptions(final @NotNull Consumer<OptionState.Builder> optionEditor);

      /** @deprecated */
      @Deprecated
      default @NotNull Builder downsampleColors() {
         return this.editOptions((features) -> features.value(JSONOptions.EMIT_RGB, false));
      }

      /** @deprecated */
      @Deprecated
      default @NotNull Builder legacyHoverEventSerializer(final @Nullable LegacyHoverEventSerializer serializer) {
         return this.legacyHoverEventSerializer((ac.grim.grimac.shaded.kyori.adventure.text.serializer.json.LegacyHoverEventSerializer)serializer);
      }

      @NotNull Builder legacyHoverEventSerializer(final ac.grim.grimac.shaded.kyori.adventure.text.serializer.json.@Nullable LegacyHoverEventSerializer serializer);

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
