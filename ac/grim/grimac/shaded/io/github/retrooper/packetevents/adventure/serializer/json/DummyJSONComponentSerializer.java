package ac.grim.grimac.shaded.io.github.retrooper.packetevents.adventure.serializer.json;

import ac.grim.grimac.shaded.io.github.retrooper.packetevents.adventure.option.OptionState;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.kyori.adventure.text.Component;
import java.util.function.Consumer;

final class DummyJSONComponentSerializer implements JSONComponentSerializer {
   static final JSONComponentSerializer INSTANCE = new DummyJSONComponentSerializer();
   private static final String UNSUPPORTED_MESSAGE = "No JsonComponentSerializer implementation found\n\nAre you missing an implementation artifact like adventure-text-serializer-gson?\nIs your environment configured in a way that causes ServiceLoader to malfunction?";

   public @NotNull Component deserialize(final @NotNull String input) {
      throw new UnsupportedOperationException("No JsonComponentSerializer implementation found\n\nAre you missing an implementation artifact like adventure-text-serializer-gson?\nIs your environment configured in a way that causes ServiceLoader to malfunction?");
   }

   public @NotNull String serialize(final @NotNull Component component) {
      throw new UnsupportedOperationException("No JsonComponentSerializer implementation found\n\nAre you missing an implementation artifact like adventure-text-serializer-gson?\nIs your environment configured in a way that causes ServiceLoader to malfunction?");
   }

   static final class BuilderImpl implements JSONComponentSerializer.Builder {
      public JSONComponentSerializer.@NotNull Builder options(final @NotNull OptionState flags) {
         return this;
      }

      public JSONComponentSerializer.@NotNull Builder editOptions(final @NotNull Consumer<OptionState.Builder> optionEditor) {
         return this;
      }

      /** @deprecated */
      @Deprecated
      public JSONComponentSerializer.@NotNull Builder downsampleColors() {
         return this;
      }

      public JSONComponentSerializer.@NotNull Builder legacyHoverEventSerializer(final @Nullable LegacyHoverEventSerializer serializer) {
         return this;
      }

      /** @deprecated */
      @Deprecated
      public JSONComponentSerializer.@NotNull Builder emitLegacyHoverEvent() {
         return this;
      }

      public @NotNull JSONComponentSerializer build() {
         return DummyJSONComponentSerializer.INSTANCE;
      }
   }
}
