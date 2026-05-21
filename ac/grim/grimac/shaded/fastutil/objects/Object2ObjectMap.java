package ac.grim.grimac.shaded.fastutil.objects;

import java.util.Map;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;

public interface Object2ObjectMap<K, V> extends Object2ObjectFunction<K, V>, Map<K, V> {
   int size();

   default void clear() {
      throw new UnsupportedOperationException();
   }

   void defaultReturnValue(V var1);

   V defaultReturnValue();

   ObjectSet<Entry<K, V>> object2ObjectEntrySet();

   default ObjectSet<Map.Entry<K, V>> entrySet() {
      return this.object2ObjectEntrySet();
   }

   default V put(K key, V value) {
      return (V)Object2ObjectFunction.super.put(key, value);
   }

   default V remove(Object key) {
      return (V)Object2ObjectFunction.super.remove(key);
   }

   ObjectSet<K> keySet();

   ObjectCollection<V> values();

   boolean containsKey(Object var1);

   default void forEach(BiConsumer<? super K, ? super V> consumer) {
      ObjectSet<Entry<K, V>> entrySet = this.object2ObjectEntrySet();
      Consumer<Entry<K, V>> wrappingConsumer = (entry) -> consumer.accept(entry.getKey(), entry.getValue());
      if (entrySet instanceof FastEntrySet) {
         ((FastEntrySet)entrySet).fastForEach(wrappingConsumer);
      } else {
         entrySet.forEach(wrappingConsumer);
      }

   }

   default V getOrDefault(Object key, V defaultValue) {
      V v;
      return (V)((v = (V)this.get(key)) == this.defaultReturnValue() && !this.containsKey(key) ? defaultValue : v);
   }

   default V putIfAbsent(K key, V value) {
      V v = (V)this.get(key);
      V drv = (V)this.defaultReturnValue();
      if (v == drv && !this.containsKey(key)) {
         this.put(key, value);
         return drv;
      } else {
         return v;
      }
   }

   default boolean remove(Object key, Object value) {
      V curValue = (V)this.get(key);
      if (Objects.equals(curValue, value) && (curValue != this.defaultReturnValue() || this.containsKey(key))) {
         this.remove(key);
         return true;
      } else {
         return false;
      }
   }

   default boolean replace(K key, V oldValue, V newValue) {
      V curValue = (V)this.get(key);
      if (Objects.equals(curValue, oldValue) && (curValue != this.defaultReturnValue() || this.containsKey(key))) {
         this.put(key, newValue);
         return true;
      } else {
         return false;
      }
   }

   default V replace(K key, V value) {
      return (V)(this.containsKey(key) ? this.put(key, value) : this.defaultReturnValue());
   }

   default V computeIfAbsent(K key, Object2ObjectFunction<? super K, ? extends V> mappingFunction) {
      Objects.requireNonNull(mappingFunction);
      V v = (V)this.get(key);
      V drv = (V)this.defaultReturnValue();
      if (v == drv && !this.containsKey(key)) {
         if (!mappingFunction.containsKey(key)) {
            return drv;
         } else {
            V newValue = mappingFunction.get(key);
            this.put(key, newValue);
            return newValue;
         }
      } else {
         return v;
      }
   }

   /** @deprecated */
   @Deprecated
   default V computeObjectIfAbsentPartial(K key, Object2ObjectFunction<? super K, ? extends V> mappingFunction) {
      return (V)this.computeIfAbsent(key, mappingFunction);
   }

   default V computeIfPresent(K key, BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
      Objects.requireNonNull(remappingFunction);
      V oldValue = (V)this.get(key);
      V drv = (V)this.defaultReturnValue();
      if (oldValue == drv && !this.containsKey(key)) {
         return drv;
      } else {
         V newValue = (V)remappingFunction.apply(key, oldValue);
         if (newValue == null) {
            this.remove(key);
            return drv;
         } else {
            this.put(key, newValue);
            return newValue;
         }
      }
   }

   default V compute(K key, BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
      Objects.requireNonNull(remappingFunction);
      V oldValue = (V)this.get(key);
      V drv = (V)this.defaultReturnValue();
      boolean contained = oldValue != drv || this.containsKey(key);
      V newValue = (V)remappingFunction.apply(key, contained ? oldValue : null);
      if (newValue == null) {
         if (contained) {
            this.remove(key);
         }

         return drv;
      } else {
         this.put(key, newValue);
         return newValue;
      }
   }

   default V merge(K key, V value, BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
      Objects.requireNonNull(remappingFunction);
      Objects.requireNonNull(value);
      V oldValue = (V)this.get(key);
      V drv = (V)this.defaultReturnValue();
      V newValue;
      if (oldValue == drv && !this.containsKey(key)) {
         newValue = value;
      } else {
         V mergedValue = (V)remappingFunction.apply(oldValue, value);
         if (mergedValue == null) {
            this.remove(key);
            return drv;
         }

         newValue = mergedValue;
      }

      this.put(key, newValue);
      return newValue;
   }

   public interface FastEntrySet<K, V> extends ObjectSet<Entry<K, V>> {
      ObjectIterator<Entry<K, V>> fastIterator();

      default void fastForEach(Consumer<? super Entry<K, V>> consumer) {
         this.forEach(consumer);
      }
   }

   public interface Entry<K, V> extends Map.Entry<K, V> {
   }
}
