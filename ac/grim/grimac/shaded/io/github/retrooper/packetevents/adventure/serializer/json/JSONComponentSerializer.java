package ac.grim.grimac.shaded.io.github.retrooper.packetevents.adventure.serializer.json;

import ac.grim.grimac.shaded.io.github.retrooper.packetevents.adventure.option.OptionState;
import ac.grim.grimac.shaded.io.github.retrooper.packetevents.adventure.serializer.ComponentSerializer;
import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.kyori.adventure.text.Component;
import ac.grim.grimac.shaded.kyori.adventure.util.PlatformAPI;
import java.util.function.Consumer;
import java.util.function.Supplier;

public interface JSONComponentSerializer extends ComponentSerializer<Component, Component, String> {
   static @NotNull JSONComponentSerializer json() {
      return JSONComponentSerializerAccessor.Instances.INSTANCE;
   }

   static @NotNull Builder builder() {
      return (Builder)JSONComponentSerializerAccessor.Instances.BUILDER_SUPPLIER.get();
   }

   public interface Builder {
      @NotNull Builder options(final @NotNull OptionState flags);

      @NotNull Builder editOptions(final @NotNull Consumer<OptionState.Builder> optionEditor);

      /** @deprecated */
      @Deprecated
      @NotNull Builder downsampleColors();

      @NotNull Builder legacyHoverEventSerializer(final @Nullable LegacyHoverEventSerializer serializer);

      /** @deprecated */
      @Deprecated
      @NotNull Builder emitLegacyHoverEvent();

      @NotNull JSONComponentSerializer build();
   }

   @PlatformAPI
   @ApiStatus.Internal
   public interface Provider {
      @PlatformAPI
      @ApiStatus.Internal
      @NotNull JSONComponentSerializer instance();

      @PlatformAPI
      @ApiStatus.Internal
      @NotNull Supplier<@NotNull Builder> builder();
   }
}
