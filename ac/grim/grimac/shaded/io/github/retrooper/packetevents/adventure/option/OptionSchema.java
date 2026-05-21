package ac.grim.grimac.shaded.io.github.retrooper.packetevents.adventure.option;

import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import java.util.Objects;
import java.util.Set;
import org.jspecify.annotations.Nullable;

@ApiStatus.NonExtendable
public interface OptionSchema {
   static Mutable globalSchema() {
      return OptionSchemaImpl.Instances.GLOBAL;
   }

   static Mutable childSchema(final OptionSchema schema) {
      OptionSchemaImpl impl;
      if (schema instanceof OptionSchemaImpl.MutableImpl) {
         impl = (OptionSchemaImpl)((Mutable)schema).frozenView();
      } else {
         impl = (OptionSchemaImpl)schema;
      }

      return new OptionSchemaImpl((OptionSchemaImpl)Objects.requireNonNull(impl, "impl")).new MutableImpl();
   }

   static Mutable emptySchema() {
      return new OptionSchemaImpl((OptionSchemaImpl)null).new MutableImpl();
   }

   Set<Option<?>> knownOptions();

   boolean has(final Option<?> option);

   OptionState.Builder stateBuilder();

   OptionState.VersionedBuilder versionedStateBuilder();

   OptionState emptyState();

   @ApiStatus.NonExtendable
   public interface Mutable extends OptionSchema {
      Option<String> stringOption(final String id, final @Nullable String defaultValue);

      Option<Boolean> booleanOption(final String id, final boolean defaultValue);

      Option<Integer> intOption(final String id, final int defaultValue);

      Option<Double> doubleOption(final String id, final double defaultValue);

      <E extends Enum<E>> Option<E> enumOption(final String id, final Class<E> enumClazz, final @Nullable E defaultValue);

      OptionSchema frozenView();
   }
}
