package ac.grim.grimac.shaded.incendo.cloud.parser.aggregate;

import ac.grim.grimac.shaded.incendo.cloud.component.CommandComponent;
import ac.grim.grimac.shaded.incendo.cloud.key.CloudKey;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.checkerframework.checker.nullness.qual.NonNull;

final class AggregateParsingContextImpl<C> implements AggregateParsingContext<C> {
   private final Map<CloudKey<?>, Object> storage = new HashMap();
   private final Collection<@NonNull String> validKeys;

   AggregateParsingContextImpl(final @NonNull AggregateParser<C, ?> parser) {
      this.validKeys = (Collection)parser.components().stream().map(CommandComponent::name).collect(Collectors.toList());
   }

   public <V> void store(final @NonNull CloudKey<V> key, final @NonNull V value) {
      this.storage.put(key, value);
   }

   public <V> void store(final @NonNull String key, final @NonNull V value) {
      this.storage.put(CloudKey.of(key), value);
   }

   public void remove(final @NonNull CloudKey<?> key) {
      this.storage.remove(key);
   }

   public <V> V computeIfAbsent(final @NonNull CloudKey<V> key, final @NonNull Function<@NonNull CloudKey<V>, V> defaultFunction) {
      return (V)this.storage.computeIfAbsent(key, (k) -> defaultFunction.apply(k));
   }

   public <V> @NonNull Optional<V> optional(final @NonNull CloudKey<V> key) {
      Object value = this.storage.get(key);
      return value != null ? Optional.of(value) : Optional.empty();
   }

   public <V> @NonNull Optional<V> optional(final @NonNull String key) {
      Object value = this.storage.get(CloudKey.of(key));
      return value != null ? Optional.of(value) : Optional.empty();
   }

   public <V> @NonNull V get(final @NonNull CloudKey<V> key) {
      if (!this.validKeys.contains(key.name())) {
         throw new NullPointerException("No value with the given key has been stored in the context");
      } else {
         Object value = Objects.requireNonNull(this.storage.get(key));
         return (V)value;
      }
   }

   public <V> @NonNull V get(final @NonNull String key) {
      if (!this.validKeys.contains(key)) {
         throw new NullPointerException("No value with the given key has been stored in the context");
      } else {
         Object value = Objects.requireNonNull(this.storage.get(CloudKey.of(key)));
         return (V)value;
      }
   }

   public boolean contains(final @NonNull CloudKey<?> key) {
      return this.storage.containsKey(key);
   }

   public boolean contains(final @NonNull String key) {
      return this.storage.containsKey(CloudKey.of(key));
   }

   public @NonNull Map<CloudKey<?>, ? extends @NonNull Object> all() {
      return this.storage;
   }
}
