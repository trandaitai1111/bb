package ac.grim.grimac.shaded.kyori.examination.string;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import java.util.stream.Stream;

final class Strings {
   private Strings() {
   }

   static @NotNull String withSuffix(final String string, final char suffix) {
      return string + suffix;
   }

   static @NotNull String wrapIn(final String string, final char wrap) {
      return wrap + string + wrap;
   }

   static int maxLength(final Stream<String> strings) {
      return strings.mapToInt(String::length).max().orElse(0);
   }

   static @NotNull String repeat(final @NotNull String string, final int count) {
      if (count == 0) {
         return "";
      } else if (count == 1) {
         return string;
      } else {
         StringBuilder sb = new StringBuilder(string.length() * count);

         for(int i = 0; i < count; ++i) {
            sb.append(string);
         }

         return sb.toString();
      }
   }

   static @NotNull String padEnd(final @NotNull String string, final int minLength, final char padding) {
      return string.length() >= minLength ? string : String.format("%-" + minLength + "s", padding);
   }
}
