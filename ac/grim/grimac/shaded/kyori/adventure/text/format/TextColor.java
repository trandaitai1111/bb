package ac.grim.grimac.shaded.kyori.adventure.text.format;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.jetbrains.annotations.Range;
import ac.grim.grimac.shaded.kyori.adventure.util.HSVLike;
import ac.grim.grimac.shaded.kyori.adventure.util.RGBLike;
import ac.grim.grimac.shaded.kyori.examination.Examinable;
import ac.grim.grimac.shaded.kyori.examination.ExaminableProperty;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Stream;

public interface TextColor extends Comparable<TextColor>, Examinable, RGBLike, StyleBuilderApplicable, TextFormat {
   char HEX_CHARACTER = '#';
   String HEX_PREFIX = "#";

   static @NotNull TextColor color(final int value) {
      int truncatedValue = value & 16777215;
      NamedTextColor named = NamedTextColor.namedColor(truncatedValue);
      return (TextColor)(named != null ? named : new TextColorImpl(truncatedValue));
   }

   static @NotNull TextColor color(final @NotNull RGBLike rgb) {
      return rgb instanceof TextColor ? (TextColor)rgb : color(rgb.red(), rgb.green(), rgb.blue());
   }

   static @NotNull TextColor color(final @NotNull HSVLike hsv) {
      float s = hsv.s();
      float v = hsv.v();
      if (s == 0.0F) {
         return color(v, v, v);
      } else {
         float h = hsv.h() * 6.0F;
         int i = (int)Math.floor((double)h);
         float f = h - (float)i;
         float p = v * (1.0F - s);
         float q = v * (1.0F - s * f);
         float t = v * (1.0F - s * (1.0F - f));
         if (i == 0) {
            return color(v, t, p);
         } else if (i == 1) {
            return color(q, v, p);
         } else if (i == 2) {
            return color(p, v, t);
         } else if (i == 3) {
            return color(p, q, v);
         } else {
            return i == 4 ? color(t, p, v) : color(v, p, q);
         }
      }
   }

   static @NotNull TextColor color(final @Range(
   from = 0L,
   to = 255L
) int r, final @Range(
   from = 0L,
   to = 255L
) int g, final @Range(
   from = 0L,
   to = 255L
) int b) {
      return color((r & 255) << 16 | (g & 255) << 8 | b & 255);
   }

   static @NotNull TextColor color(final float r, final float g, final float b) {
      return color((int)(r * 255.0F), (int)(g * 255.0F), (int)(b * 255.0F));
   }

   static @Nullable TextColor fromHexString(final @NotNull String string) {
      if (string.startsWith("#")) {
         try {
            int hex = Integer.parseInt(string.substring(1), 16);
            return color(hex);
         } catch (NumberFormatException var2) {
            return null;
         }
      } else {
         return null;
      }
   }

   static @Nullable TextColor fromCSSHexString(final @NotNull String string) {
      if (string.startsWith("#")) {
         String hexString = string.substring(1);
         if (hexString.length() != 3 && hexString.length() != 6) {
            return null;
         } else {
            int hex;
            try {
               hex = Integer.parseInt(hexString, 16);
            } catch (NumberFormatException var6) {
               return null;
            }

            if (hexString.length() == 6) {
               return color(hex);
            } else {
               int red = (hex & 3840) >> 8 | (hex & 3840) >> 4;
               int green = (hex & 240) >> 4 | hex & 240;
               int blue = (hex & 15) << 4 | hex & 15;
               return color(red, green, blue);
            }
         }
      } else {
         return null;
      }
   }

   int value();

   default @NotNull String asHexString() {
      StringBuilder result = new StringBuilder();
      result.append("#");
      String hex = Integer.toHexString(this.value());

      for(int i = 0; i < 6 - hex.length(); ++i) {
         result.append('0');
      }

      result.append(hex);
      return result.toString().toUpperCase(Locale.ROOT);
   }

   default @Range(
   from = 0L,
   to = 255L
) int red() {
      return this.value() >> 16 & 255;
   }

   default @Range(
   from = 0L,
   to = 255L
) int green() {
      return this.value() >> 8 & 255;
   }

   default @Range(
   from = 0L,
   to = 255L
) int blue() {
      return this.value() & 255;
   }

   static @NotNull TextColor lerp(final float t, final @NotNull RGBLike a, final @NotNull RGBLike b) {
      float clampedT = Math.min(1.0F, Math.max(0.0F, t));
      int ar = a.red();
      int br = b.red();
      int ag = a.green();
      int bg = b.green();
      int ab = a.blue();
      int bb = b.blue();
      return color(Math.round((float)ar + clampedT * (float)(br - ar)), Math.round((float)ag + clampedT * (float)(bg - ag)), Math.round((float)ab + clampedT * (float)(bb - ab)));
   }

   static <C extends TextColor> @NotNull C nearestColorTo(final @NotNull List<C> values, final @NotNull TextColor any) {
      Objects.requireNonNull(any, "color");
      float matchedDistance = Float.MAX_VALUE;
      C match = (C)(values.get(0));
      int i = 0;

      for(int length = values.size(); i < length; ++i) {
         C potential = (C)(values.get(i));
         float distance = TextColorImpl.distance(any.asHSV(), potential.asHSV());
         if (distance < matchedDistance) {
            match = potential;
            matchedDistance = distance;
         }

         if (distance == 0.0F) {
            break;
         }
      }

      return match;
   }

   default void styleApply(final Style.@NotNull Builder style) {
      style.color(this);
   }

   default int compareTo(final TextColor that) {
      return Integer.compare(this.value(), that.value());
   }

   default @NotNull Stream<? extends ExaminableProperty> examinableProperties() {
      return Stream.of(ExaminableProperty.of("value", this.asHexString()));
   }
}
