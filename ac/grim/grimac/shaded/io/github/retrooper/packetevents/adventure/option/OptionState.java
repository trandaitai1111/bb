package ac.grim.grimac.shaded.io.github.retrooper.packetevents.adventure.option;

import ac.grim.grimac.shaded.io.github.retrooper.packetevents.adventure.option.value.ValueSource;
import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import java.util.Map;
import java.util.function.Consumer;
import org.jspecify.annotations.Nullable;

@ApiStatus.NonExtendable
public interface OptionState {
   /** @deprecated */
   @Deprecated
   static OptionState emptyOptionState() {
      return OptionSchema.globalSchema().emptyState();
   }

   /** @deprecated */
   @Deprecated
   static Builder optionState() {
      return OptionSchema.globalSchema().stateBuilder();
   }

   /** @deprecated */
   @Deprecated
   static VersionedBuilder versionedOptionState() {
      return OptionSchema.globalSchema().versionedStateBuilder();
   }

   OptionSchema schema();

   boolean has(final Option<?> option);

   <V> @Nullable V value(final Option<V> option);

   @ApiStatus.NonExtendable
   public interface Builder {
      <V> Builder value(final Option<V> option, final @Nullable V value);

      Builder values(final OptionState existing);

      Builder values(final ValueSource source);

      OptionState build();
   }

   @ApiStatus.NonExtendable
   public interface Versioned extends OptionState {
      Map<Integer, OptionState> childStates();

      Versioned at(final int version);
   }

   @ApiStatus.NonExtendable
   public interface VersionedBuilder {
      VersionedBuilder version(final int version, final Consumer<Builder> versionBuilder);

      Versioned build();
   }
}
