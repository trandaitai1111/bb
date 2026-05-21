package ac.grim.grimac.shaded.kyori.adventure.text.serializer.legacy;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.kyori.adventure.text.Component;
import ac.grim.grimac.shaded.kyori.adventure.text.TextComponent;
import ac.grim.grimac.shaded.kyori.adventure.text.TextReplacementConfig;
import ac.grim.grimac.shaded.kyori.adventure.text.event.ClickEvent;
import ac.grim.grimac.shaded.kyori.adventure.text.flattener.ComponentFlattener;
import ac.grim.grimac.shaded.kyori.adventure.text.flattener.FlattenerListener;
import ac.grim.grimac.shaded.kyori.adventure.text.format.NamedTextColor;
import ac.grim.grimac.shaded.kyori.adventure.text.format.Style;
import ac.grim.grimac.shaded.kyori.adventure.text.format.TextColor;
import ac.grim.grimac.shaded.kyori.adventure.text.format.TextDecoration;
import ac.grim.grimac.shaded.kyori.adventure.text.format.TextFormat;
import ac.grim.grimac.shaded.kyori.adventure.util.Services;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.regex.Pattern;

final class LegacyComponentSerializerImpl implements LegacyComponentSerializer {
   static final Pattern DEFAULT_URL_PATTERN = Pattern.compile("(?:(https?)://)?([-\\w_.]+\\.\\w{2,})(/([A-Za-z0-9\\-._~!$&'()*+,;=:@/]|%[0-9A-Fa-f]{2})*)?");
   static final Pattern URL_SCHEME_PATTERN = Pattern.compile("^[a-z][a-z0-9+\\-.]*:");
   private static final TextDecoration[] DECORATIONS = TextDecoration.values();
   private static final char LEGACY_BUNGEE_HEX_CHAR = 'x';
   private static final Optional<LegacyComponentSerializer.Provider> SERVICE = Services.<LegacyComponentSerializer.Provider>service(LegacyComponentSerializer.Provider.class);
   static final Consumer<LegacyComponentSerializer.Builder> BUILDER;
   private final char character;
   private final char hexCharacter;
   private final @Nullable TextReplacementConfig urlReplacementConfig;
   private final boolean hexColours;
   private final boolean useTerriblyStupidHexFormat;
   private final ComponentFlattener flattener;
   private final CharacterAndFormatSet formats;

   LegacyComponentSerializerImpl(final char character, final char hexCharacter, final @Nullable TextReplacementConfig urlReplacementConfig, final boolean hexColours, final boolean useTerriblyStupidHexFormat, final ComponentFlattener flattener, final CharacterAndFormatSet formats) {
      this.character = character;
      this.hexCharacter = hexCharacter;
      this.urlReplacementConfig = urlReplacementConfig;
      this.hexColours = hexColours;
      this.useTerriblyStupidHexFormat = useTerriblyStupidHexFormat;
      this.flattener = flattener;
      this.formats = formats;
   }

   private @Nullable FormatCodeType determineFormatType(final char legacy, final String input, final int pos) {
      if (pos >= 14) {
         int expectedCharacterPosition = pos - 14;
         int expectedIndicatorPosition = pos - 13;
         if (input.charAt(expectedCharacterPosition) == this.character && input.charAt(expectedIndicatorPosition) == 'x') {
            return LegacyComponentSerializerImpl.FormatCodeType.BUNGEECORD_UNUSUAL_HEX;
         }
      }

      if (legacy == this.hexCharacter && input.length() - pos >= 6) {
         return LegacyComponentSerializerImpl.FormatCodeType.KYORI_HEX;
      } else {
         return this.formats.characters.indexOf(legacy) != -1 ? LegacyComponentSerializerImpl.FormatCodeType.MOJANG_LEGACY : null;
      }
   }

   static @Nullable LegacyFormat legacyFormat(final char character) {
      int index = CharacterAndFormatSet.DEFAULT.characters.indexOf(character);
      if (index != -1) {
         TextFormat format = (TextFormat)CharacterAndFormatSet.DEFAULT.formats.get(index);
         if (format instanceof NamedTextColor) {
            return new LegacyFormat((NamedTextColor)format);
         }

         if (format instanceof TextDecoration) {
            return new LegacyFormat((TextDecoration)format);
         }

         if (format instanceof Reset) {
            return LegacyFormat.RESET;
         }
      }

      return null;
   }

   @Nullable
   private DecodedFormat decodeTextFormat(final char legacy, final String input, final int pos) {
      FormatCodeType foundFormat = this.determineFormatType(legacy, input, pos);
      if (foundFormat == null) {
         return null;
      } else {
         if (foundFormat == LegacyComponentSerializerImpl.FormatCodeType.KYORI_HEX) {
            TextColor parsed = tryParseHexColor(input.substring(pos, pos + 6));
            if (parsed != null) {
               return new DecodedFormat(foundFormat, parsed);
            }
         } else {
            if (foundFormat == LegacyComponentSerializerImpl.FormatCodeType.MOJANG_LEGACY) {
               return new DecodedFormat(foundFormat, (TextFormat)this.formats.formats.get(this.formats.characters.indexOf(legacy)));
            }

            if (foundFormat == LegacyComponentSerializerImpl.FormatCodeType.BUNGEECORD_UNUSUAL_HEX) {
               StringBuilder foundHex = new StringBuilder(6);

               for(int i = pos - 1; i >= pos - 11; i -= 2) {
                  foundHex.append(input.charAt(i));
               }

               TextColor parsed = tryParseHexColor(foundHex.reverse().toString());
               if (parsed != null) {
                  return new DecodedFormat(foundFormat, parsed);
               }
            }
         }

         return null;
      }
   }

   private static @Nullable TextColor tryParseHexColor(final String hexDigits) {
      try {
         int color = Integer.parseInt(hexDigits, 16);
         return TextColor.color(color);
      } catch (NumberFormatException var2) {
         return null;
      }
   }

   private static boolean isHexTextColor(final TextFormat format) {
      return format instanceof TextColor && !(format instanceof NamedTextColor);
   }

   private @Nullable String toLegacyCode(TextFormat format) {
      if (isHexTextColor(format)) {
         TextColor color = (TextColor)format;
         if (this.hexColours) {
            String hex = String.format("%06x", color.value());
            if (!this.useTerriblyStupidHexFormat) {
               return this.hexCharacter + hex;
            }

            StringBuilder legacy = new StringBuilder(String.valueOf('x'));
            int i = 0;

            for(int length = hex.length(); i < length; ++i) {
               legacy.append(this.character).append(hex.charAt(i));
            }

            return legacy.toString();
         }

         if (!(color instanceof NamedTextColor)) {
            format = TextColor.nearestColorTo(this.formats.colors, color);
         }
      }

      int index = this.formats.formats.indexOf(format);
      return index == -1 ? null : Character.toString(this.formats.characters.charAt(index));
   }

   private TextComponent extractUrl(final TextComponent component) {
      if (this.urlReplacementConfig == null) {
         return component;
      } else {
         Component newComponent = component.replaceText(this.urlReplacementConfig);
         return newComponent instanceof TextComponent ? (TextComponent)newComponent : (TextComponent)((TextComponent.Builder)Component.text().append(newComponent)).build();
      }
   }

   public @NotNull TextComponent deserialize(final @NotNull String input) {
      int next = input.lastIndexOf(this.character, input.length() - 2);
      if (next == -1) {
         return this.extractUrl(Component.text(input));
      } else {
         List<TextComponent> parts = new ArrayList();
         TextComponent.Builder current = null;
         boolean reset = false;
         int pos = input.length();

         do {
            DecodedFormat decoded = this.decodeTextFormat(input.charAt(next + 1), input, next + 2);
            if (decoded != null) {
               int from = next + (decoded.encodedFormat == LegacyComponentSerializerImpl.FormatCodeType.KYORI_HEX ? 8 : 2);
               if (from != pos) {
                  if (current != null) {
                     if (reset) {
                        parts.add((TextComponent)current.build());
                        reset = false;
                        current = Component.text();
                     } else {
                        current = (TextComponent.Builder)Component.text().append(current.build());
                     }
                  } else {
                     current = Component.text();
                  }

                  current.content(input.substring(from, pos));
               } else if (current == null) {
                  current = Component.text();
               }

               if (!reset) {
                  reset = applyFormat(current, decoded.format);
               }

               if (decoded.encodedFormat == LegacyComponentSerializerImpl.FormatCodeType.BUNGEECORD_UNUSUAL_HEX) {
                  next -= 12;
               }

               pos = next;
            }

            next = input.lastIndexOf(this.character, next - 1);
         } while(next != -1);

         if (current != null) {
            parts.add((TextComponent)current.build());
         }

         String remaining = pos > 0 ? input.substring(0, pos) : "";
         if (parts.size() == 1 && remaining.isEmpty()) {
            return this.extractUrl((TextComponent)parts.get(0));
         } else {
            Collections.reverse(parts);
            return this.extractUrl((TextComponent)((TextComponent.Builder)Component.text().content(remaining).append(parts)).build());
         }
      }
   }

   public @NotNull String serialize(final @NotNull Component component) {
      Cereal state = new Cereal();
      this.flattener.flatten(component, state);
      return state.toString();
   }

   private static boolean applyFormat(final TextComponent.@NotNull Builder builder, final @NotNull TextFormat format) {
      if (format instanceof TextColor) {
         builder.colorIfAbsent((TextColor)format);
         return true;
      } else if (format instanceof TextDecoration) {
         builder.decoration((TextDecoration)format, TextDecoration.State.TRUE);
         return false;
      } else if (format instanceof Reset) {
         return true;
      } else {
         throw new IllegalArgumentException(String.format("unknown format '%s'", format.getClass()));
      }
   }

   public LegacyComponentSerializer.@NotNull Builder toBuilder() {
      return new BuilderImpl(this);
   }

   static {
      BUILDER = (Consumer)SERVICE.map(LegacyComponentSerializer.Provider::legacy).orElseGet(() -> (builder) -> {
         });
   }

   static final class Instances {
      static final LegacyComponentSerializer SECTION;
      static final LegacyComponentSerializer AMPERSAND;

      static {
         SECTION = (LegacyComponentSerializer)LegacyComponentSerializerImpl.SERVICE.map(LegacyComponentSerializer.Provider::legacySection).orElseGet(() -> new LegacyComponentSerializerImpl('§', '#', (TextReplacementConfig)null, false, false, ComponentFlattener.basic(), CharacterAndFormatSet.DEFAULT));
         AMPERSAND = (LegacyComponentSerializer)LegacyComponentSerializerImpl.SERVICE.map(LegacyComponentSerializer.Provider::legacyAmpersand).orElseGet(() -> new LegacyComponentSerializerImpl('&', '#', (TextReplacementConfig)null, false, false, ComponentFlattener.basic(), CharacterAndFormatSet.DEFAULT));
      }
   }

   private final class Cereal implements FlattenerListener {
      private final StringBuilder sb;
      private final StyleState style;
      private @Nullable TextFormat lastWritten;
      private StyleState[] styles;
      private int head;

      private Cereal() {
         this.sb = new StringBuilder();
         this.style = new StyleState();
         this.styles = new StyleState[8];
         this.head = -1;
      }

      public void pushStyle(final @NotNull Style pushed) {
         int idx = ++this.head;
         if (idx >= this.styles.length) {
            this.styles = (StyleState[])Arrays.copyOf(this.styles, this.styles.length * 2);
         }

         StyleState state = this.styles[idx];
         if (state == null) {
            this.styles[idx] = state = new StyleState();
         }

         if (idx > 0) {
            state.set(this.styles[idx - 1]);
         } else {
            state.clear();
         }

         state.apply(pushed);
      }

      public void component(final @NotNull String text) {
         if (!text.isEmpty()) {
            if (this.head < 0) {
               throw new IllegalStateException("No style has been pushed!");
            }

            this.styles[this.head].applyFormat();
            this.sb.append(text);
         }

      }

      public void popStyle(final @NotNull Style style) {
         if (this.head-- < 0) {
            throw new IllegalStateException("Tried to pop beyond what was pushed!");
         }
      }

      void append(final @NotNull TextFormat format) {
         if (this.lastWritten != format) {
            String legacyCode = LegacyComponentSerializerImpl.this.toLegacyCode(format);
            if (legacyCode == null) {
               return;
            }

            this.sb.append(LegacyComponentSerializerImpl.this.character).append(legacyCode);
         }

         this.lastWritten = format;
      }

      public String toString() {
         return this.sb.toString();
      }

      private final class StyleState {
         private @Nullable TextColor color;
         private final Set<TextDecoration> decorations = EnumSet.noneOf(TextDecoration.class);
         private boolean needsReset;

         StyleState() {
         }

         void set(final StyleState that) {
            this.color = that.color;
            this.decorations.clear();
            this.decorations.addAll(that.decorations);
         }

         public void clear() {
            this.color = null;
            this.decorations.clear();
         }

         void apply(final @NotNull Style component) {
            TextColor color = component.color();
            if (color != null) {
               this.color = color;
            }

            int i = 0;

            for(int length = LegacyComponentSerializerImpl.DECORATIONS.length; i < length; ++i) {
               TextDecoration decoration = LegacyComponentSerializerImpl.DECORATIONS[i];
               switch (component.decoration(decoration)) {
                  case TRUE:
                     this.decorations.add(decoration);
                     break;
                  case FALSE:
                     if (this.decorations.remove(decoration)) {
                        this.needsReset = true;
                     }
               }
            }

         }

         void applyFormat() {
            boolean colorChanged = this.color != Cereal.this.style.color;
            if (this.needsReset) {
               if (!colorChanged) {
                  Cereal.this.append(Reset.INSTANCE);
               }

               this.needsReset = false;
            }

            if (!colorChanged && Cereal.this.lastWritten != Reset.INSTANCE) {
               if (!this.decorations.containsAll(Cereal.this.style.decorations)) {
                  this.applyFullFormat();
               } else {
                  for(TextDecoration decoration : this.decorations) {
                     if (Cereal.this.style.decorations.add(decoration)) {
                        Cereal.this.append(decoration);
                     }
                  }

               }
            } else {
               this.applyFullFormat();
            }
         }

         private void applyFullFormat() {
            if (this.color != null) {
               Cereal.this.append(this.color);
            } else {
               Cereal.this.append(Reset.INSTANCE);
            }

            Cereal.this.style.color = this.color;

            for(TextDecoration decoration : this.decorations) {
               Cereal.this.append(decoration);
            }

            Cereal.this.style.decorations.clear();
            Cereal.this.style.decorations.addAll(this.decorations);
         }
      }
   }

   static final class BuilderImpl implements LegacyComponentSerializer.Builder {
      private char character;
      private char hexCharacter;
      private TextReplacementConfig urlReplacementConfig;
      private boolean hexColours;
      private boolean useTerriblyStupidHexFormat;
      private ComponentFlattener flattener;
      private CharacterAndFormatSet formats;

      BuilderImpl() {
         this.character = 167;
         this.hexCharacter = '#';
         this.urlReplacementConfig = null;
         this.hexColours = false;
         this.useTerriblyStupidHexFormat = false;
         this.flattener = ComponentFlattener.basic();
         this.formats = CharacterAndFormatSet.DEFAULT;
         LegacyComponentSerializerImpl.BUILDER.accept(this);
      }

      BuilderImpl(final @NotNull LegacyComponentSerializerImpl serializer) {
         this();
         this.character = serializer.character;
         this.hexCharacter = serializer.hexCharacter;
         this.urlReplacementConfig = serializer.urlReplacementConfig;
         this.hexColours = serializer.hexColours;
         this.useTerriblyStupidHexFormat = serializer.useTerriblyStupidHexFormat;
         this.flattener = serializer.flattener;
         this.formats = serializer.formats;
      }

      public LegacyComponentSerializer.@NotNull Builder character(final char legacyCharacter) {
         this.character = legacyCharacter;
         return this;
      }

      public LegacyComponentSerializer.@NotNull Builder hexCharacter(final char legacyHexCharacter) {
         this.hexCharacter = legacyHexCharacter;
         return this;
      }

      public LegacyComponentSerializer.@NotNull Builder extractUrls() {
         return this.extractUrls(LegacyComponentSerializerImpl.DEFAULT_URL_PATTERN, (Style)null);
      }

      public LegacyComponentSerializer.@NotNull Builder extractUrls(final @NotNull Pattern pattern) {
         return this.extractUrls(pattern, (Style)null);
      }

      public LegacyComponentSerializer.@NotNull Builder extractUrls(final @Nullable Style style) {
         return this.extractUrls(LegacyComponentSerializerImpl.DEFAULT_URL_PATTERN, style);
      }

      public LegacyComponentSerializer.@NotNull Builder extractUrls(final @NotNull Pattern pattern, final @Nullable Style style) {
         Objects.requireNonNull(pattern, "pattern");
         this.urlReplacementConfig = (TextReplacementConfig)TextReplacementConfig.builder().match(pattern).replacement((Function)((url) -> {
            String clickUrl = url.content();
            if (!LegacyComponentSerializerImpl.URL_SCHEME_PATTERN.matcher(clickUrl).find()) {
               clickUrl = "http://" + clickUrl;
            }

            try {
               new URI(clickUrl);
               return (style == null ? url : (TextComponent.Builder)url.style(style)).clickEvent(ClickEvent.openUrl(clickUrl));
            } catch (URISyntaxException var4) {
               return url;
            }
         })).build();
         return this;
      }

      public LegacyComponentSerializer.@NotNull Builder hexColors() {
         this.hexColours = true;
         return this;
      }

      public LegacyComponentSerializer.@NotNull Builder useUnusualXRepeatedCharacterHexFormat() {
         this.useTerriblyStupidHexFormat = true;
         return this;
      }

      public LegacyComponentSerializer.@NotNull Builder flattener(final @NotNull ComponentFlattener flattener) {
         this.flattener = (ComponentFlattener)Objects.requireNonNull(flattener, "flattener");
         return this;
      }

      public LegacyComponentSerializer.@NotNull Builder formats(final @NotNull List<CharacterAndFormat> formats) {
         this.formats = CharacterAndFormatSet.of(formats);
         return this;
      }

      public @NotNull LegacyComponentSerializer build() {
         return new LegacyComponentSerializerImpl(this.character, this.hexCharacter, this.urlReplacementConfig, this.hexColours, this.useTerriblyStupidHexFormat, this.flattener, this.formats);
      }
   }

   static enum FormatCodeType {
      MOJANG_LEGACY,
      KYORI_HEX,
      BUNGEECORD_UNUSUAL_HEX;

      // $FF: synthetic method
      private static FormatCodeType[] $values() {
         return new FormatCodeType[]{MOJANG_LEGACY, KYORI_HEX, BUNGEECORD_UNUSUAL_HEX};
      }
   }

   static final class DecodedFormat {
      final FormatCodeType encodedFormat;
      final TextFormat format;

      private DecodedFormat(final FormatCodeType encodedFormat, final TextFormat format) {
         if (format == null) {
            throw new IllegalStateException("No format found");
         } else {
            this.encodedFormat = encodedFormat;
            this.format = format;
         }
      }
   }
}
