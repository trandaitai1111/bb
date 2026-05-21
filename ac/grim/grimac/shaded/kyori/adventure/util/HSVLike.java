package ac.grim.grimac.shaded.kyori.adventure.util;

import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Range;
import ac.grim.grimac.shaded.kyori.examination.Examinable;
import ac.grim.grimac.shaded.kyori.examination.ExaminableProperty;
import java.util.stream.Stream;

public interface HSVLike extends Examinable {
   static @NotNull HSVLike hsvLike(final float h, final float s, final float v) {
      return new HSVLikeImpl(h, s, v);
   }

   /** @deprecated */
   @Deprecated
   @ApiStatus.ScheduledForRemoval(
      inVersion = "5.0.0"
   )
   static @NotNull HSVLike of(final float h, final float s, final float v) {
      return new HSVLikeImpl(h, s, v);
   }

   static @NotNull HSVLike fromRGB(final @Range(
   from = 0L,
   to = 255L
) int red, final @Range(
   from = 0L,
   to = 255L
) int green, final @Range(
   from = 0L,
   to = 255L
) int blue) {
      float r = (float)red / 255.0F;
      float g = (float)green / 255.0F;
      float b = (float)blue / 255.0F;
      float min = Math.min(r, Math.min(g, b));
      float max = Math.max(r, Math.max(g, b));
      float delta = max - min;
      float s;
      if (max != 0.0F) {
         s = delta / max;
      } else {
         s = 0.0F;
      }

      if (s == 0.0F) {
         return new HSVLikeImpl(0.0F, s, max);
      } else {
         float h;
         if (r == max) {
            h = (g - b) / delta;
         } else if (g == max) {
            h = 2.0F + (b - r) / delta;
         } else {
            h = 4.0F + (r - g) / delta;
         }

         h *= 60.0F;
         if (h < 0.0F) {
            h += 360.0F;
         }

         return new HSVLikeImpl(h / 360.0F, s, max);
      }
   }

   float h();

   float s();

   float v();

   default @NotNull Stream<? extends ExaminableProperty> examinableProperties() {
      return Stream.of(ExaminableProperty.of("h", this.h()), ExaminableProperty.of("s", this.s()), ExaminableProperty.of("v", this.v()));
   }
}
