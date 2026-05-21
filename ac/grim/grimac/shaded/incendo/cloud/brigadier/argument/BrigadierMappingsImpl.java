package ac.grim.grimac.shaded.incendo.cloud.brigadier.argument;

import ac.grim.grimac.shaded.incendo.cloud.parser.ArgumentParser;
import java.util.HashMap;
import java.util.Map;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

final class BrigadierMappingsImpl<C, S> implements BrigadierMappings<C, S> {
   private final Map<Class<?>, BrigadierMapping<?, ?, S>> mappers = new HashMap();

   public <T, K extends ArgumentParser<C, T>> @Nullable BrigadierMapping<C, K, S> mapping(final @NonNull Class<K> parserType) {
      BrigadierMapping<?, ?, S> mapper = (BrigadierMapping)this.mappers.get(parserType);
      return mapper == null ? null : mapper;
   }

   public <K extends ArgumentParser<C, ?>> void registerMappingUnsafe(final @NonNull Class<K> parserType, final @NonNull BrigadierMapping<?, ?, S> mapping) {
      this.mappers.put(parserType, mapping);
   }
}
