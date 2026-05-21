package ac.grim.grimac.shaded.kyori.adventure.text.minimessage.tag;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.kyori.examination.ExaminableProperty;
import java.util.Objects;
import java.util.stream.Stream;

final class PreProcessTagImpl extends AbstractTag implements PreProcess {
   private final String value;

   PreProcessTagImpl(final String value) {
      this.value = value;
   }

   public @NotNull String value() {
      return this.value;
   }

   public int hashCode() {
      return Objects.hash(new Object[]{this.value});
   }

   public boolean equals(final @Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof PreProcessTagImpl)) {
         return false;
      } else {
         PreProcessTagImpl that = (PreProcessTagImpl)other;
         return Objects.equals(this.value, that.value);
      }
   }

   public @NotNull Stream<? extends ExaminableProperty> examinableProperties() {
      return Stream.of(ExaminableProperty.of("value", this.value));
   }
}
