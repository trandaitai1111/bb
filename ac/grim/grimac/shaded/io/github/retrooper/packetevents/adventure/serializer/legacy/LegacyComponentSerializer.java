package ac.grim.grimac.shaded.io.github.retrooper.packetevents.adventure.serializer.legacy;

import ac.grim.grimac.shaded.io.github.retrooper.packetevents.adventure.serializer.ComponentSerializer;
import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.kyori.adventure.builder.AbstractBuilder;
import ac.grim.grimac.shaded.kyori.adventure.text.Component;
import ac.grim.grimac.shaded.kyori.adventure.text.TextComponent;
import ac.grim.grimac.shaded.kyori.adventure.text.flattener.ComponentFlattener;
import ac.grim.grimac.shaded.kyori.adventure.text.format.Style;
import ac.grim.grimac.shaded.kyori.adventure.util.Buildable;
import ac.grim.grimac.shaded.kyori.adventure.util.PlatformAPI;
import java.util.List;
import java.util.function.Consumer;
import java.util.regex.Pattern;

public interface LegacyComponentSerializer extends ComponentSerializer<Component, TextComponent, String>, Buildable<LegacyComponentSerializer, Builder> {
   char SECTION_CHAR = '§';
   char AMPERSAND_CHAR = '&';
   char HEX_CHAR = '#';

   static @NotNull LegacyComponentSerializer legacySection() {
      return LegacyComponentSerializerImpl.Instances.SECTION;
   }

   static @NotNull LegacyComponentSerializer legacyAmpersand() {
      return LegacyComponentSerializerImpl.Instances.AMPERSAND;
   }

   static @NotNull LegacyComponentSerializer legacy(final char legacyCharacter) {
      if (legacyCharacter == 167) {
         return legacySection();
      } else {
         return legacyCharacter == '&' ? legacyAmpersand() : builder().character(legacyCharacter).build();
      }
   }

   static @Nullable LegacyFormat parseChar(final char character) {
      return LegacyComponentSerializerImpl.legacyFormat(character);
   }

   static @NotNull Builder builder() {
      return new LegacyComponentSerializerImpl.BuilderImpl();
   }

   @NotNull TextComponent deserialize(final @NotNull String input);

   @NotNull String serialize(final @NotNull Component component);

   public interface Builder extends AbstractBuilder<LegacyComponentSerializer>, Buildable.Builder<LegacyComponentSerializer> {
      @NotNull Builder character(final char legacyCharacter);

      @NotNull Builder hexCharacter(final char legacyHexCharacter);

      @NotNull Builder extractUrls();

      @NotNull Builder extractUrls(final @NotNull Pattern pattern);

      @NotNull Builder extractUrls(final @Nullable Style style);

      @NotNull Builder extractUrls(final @NotNull Pattern pattern, final @Nullable Style style);

      @NotNull Builder hexColors();

      @NotNull Builder useUnusualXRepeatedCharacterHexFormat();

      @NotNull Builder flattener(final @NotNull ComponentFlattener flattener);

      @NotNull Builder formats(final @NotNull List<CharacterAndFormat> formats);

      @NotNull LegacyComponentSerializer build();
   }

   @PlatformAPI
   @ApiStatus.Internal
   public interface Provider {
      @PlatformAPI
      @ApiStatus.Internal
      @NotNull LegacyComponentSerializer legacyAmpersand();

      @PlatformAPI
      @ApiStatus.Internal
      @NotNull LegacyComponentSerializer legacySection();

      @PlatformAPI
      @ApiStatus.Internal
      @NotNull Consumer<Builder> legacy();
   }
}
