package ac.grim.grimac.shaded.incendo.cloud.key;

import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import org.apiguardian.api.API;
import org.apiguardian.api.API.Status;
import org.checkerframework.checker.nullness.qual.NonNull;

@API(
   status = Status.STABLE
)
public interface CloudKeyContainer {
   <V extends @NonNull Object> @NonNull Optional<V> optional(@NonNull CloudKey<V> key);

   <V extends @NonNull Object> @NonNull Optional<V> optional(@NonNull String key);

   default <V extends @NonNull Object> @NonNull Optional<V> optional(@NonNull CloudKeyHolder<V> keyHolder) {
      return this.optional(keyHolder.key());
   }

   default <V> V getOrDefault(@NonNull CloudKey<@NonNull V> key, V defaultValue) {
      return (V)this.optional(key).orElse(defaultValue);
   }

   default <V> V getOrDefault(@NonNull String key, V defaultValue) {
      return (V)this.optional(key).orElse(defaultValue);
   }

   default <V> V getOrDefault(@NonNull CloudKeyHolder<@NonNull V> keyHolder, V defaultValue) {
      return (V)this.getOrDefault(keyHolder.key(), defaultValue);
   }

   default <V> V getOrSupplyDefault(@NonNull CloudKey<@NonNull V> key, @NonNull Supplier<V> supplier) {
      return (V)this.optional(key).orElseGet(supplier);
   }

   default <V> V getOrSupplyDefault(@NonNull String key, @NonNull Supplier<V> supplier) {
      return (V)this.optional(key).orElseGet(supplier);
   }

   default <V> V getOrSupplyDefault(@NonNull CloudKeyHolder<@NonNull V> keyHolder, @NonNull Supplier<V> supplier) {
      return (V)this.optional(keyHolder).orElseGet(supplier);
   }

   default <V extends @NonNull Object> V get(@NonNull CloudKey<V> key) {
      return (V)this.optional(key).orElseThrow(() -> new NullPointerException(String.format("There is no object in the registry identified by the key '%s'", key.name())));
   }

   default <V extends @NonNull Object> V get(@NonNull String key) {
      return (V)this.optional(key).map((value) -> value).orElseThrow(() -> new NullPointerException(String.format("There is no object in the registry identified by the key '%s'", key)));
   }

   default <V extends @NonNull Object> V get(@NonNull CloudKeyHolder<V> keyHolder) {
      return (V)this.get(keyHolder.key());
   }

   boolean contains(@NonNull CloudKey<?> key);

   default boolean contains(@NonNull String key) {
      return this.contains(CloudKey.of(key));
   }

   default boolean contains(@NonNull CloudKeyHolder<?> keyHolder) {
      return this.contains(keyHolder.key());
   }

   @NonNull Map<CloudKey<?>, ? extends @NonNull Object> all();
}
