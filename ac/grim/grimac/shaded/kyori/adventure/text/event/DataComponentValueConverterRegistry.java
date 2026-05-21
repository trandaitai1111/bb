package ac.grim.grimac.shaded.kyori.adventure.text.event;

import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.Contract;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.kyori.adventure.key.Key;
import ac.grim.grimac.shaded.kyori.adventure.util.Services;
import ac.grim.grimac.shaded.kyori.examination.Examinable;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Collections;
import java.util.Deque;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.BiFunction;
import java.util.stream.Collectors;

public final class DataComponentValueConverterRegistry {
   private static final Set<Provider> PROVIDERS = Services.<Provider>services(Provider.class);

   private DataComponentValueConverterRegistry() {
   }

   public static Set<Key> knownProviders() {
      return Collections.unmodifiableSet((Set)PROVIDERS.stream().map(Provider::id).collect(Collectors.toSet()));
   }

   @NotNull
   public static <O extends DataComponentValue> O convert(@NotNull final Class<O> target, @NotNull final Key key, @NotNull final DataComponentValue in) {
      if (target.isInstance(in)) {
         return (O)(target.cast(in));
      } else {
         RegisteredConversion converter = DataComponentValueConverterRegistry.ConversionCache.converter(in.getClass(), target);
         if (converter == null) {
            throw new IllegalArgumentException("There is no data holder converter registered to convert from a " + in.getClass() + " instance to a " + target + " (on field " + key + ")");
         } else {
            try {
               return (O)(converter.conversion.convert(key, in));
            } catch (Exception ex) {
               throw new IllegalStateException("Failed to convert data component value of type " + in.getClass() + " to type " + target + " due to an error in a converter provided by " + converter.provider.asString() + "!", ex);
            }
         }
      }
   }

   @ApiStatus.NonExtendable
   public interface Conversion<I, O> extends Examinable {
      static <I1, O1> @NotNull Conversion<I1, O1> convert(final @NotNull Class<I1> src, final @NotNull Class<O1> dst, final @NotNull BiFunction<Key, I1, O1> op) {
         return new DataComponentValueConversionImpl<I1, O1>((Class)Objects.requireNonNull(src, "src"), (Class)Objects.requireNonNull(dst, "dst"), (BiFunction)Objects.requireNonNull(op, "op"));
      }

      @Contract(
         pure = true
      )
      @NotNull Class<I> source();

      @Contract(
         pure = true
      )
      @NotNull Class<O> destination();

      @NotNull O convert(final @NotNull Key key, final @NotNull I input);
   }

   static final class ConversionCache {
      private static final ConcurrentMap<Class<?>, ConcurrentMap<Class<?>, RegisteredConversion>> CACHE = new ConcurrentHashMap();
      private static final Map<Class<?>, Set<RegisteredConversion>> CONVERSIONS = collectConversions();

      private static Map<Class<?>, Set<RegisteredConversion>> collectConversions() {
         Map<Class<?>, Set<RegisteredConversion>> collected = new ConcurrentHashMap();

         for(Provider provider : DataComponentValueConverterRegistry.PROVIDERS) {
            Key id = (Key)Objects.requireNonNull(provider.id(), () -> "ID of provider " + provider + " is null");

            for(Conversion<?, ?> conv : provider.conversions()) {
               ((Set)collected.computeIfAbsent(conv.source(), ($) -> ConcurrentHashMap.newKeySet())).add(new RegisteredConversion(id, conv));
            }
         }

         for(Map.Entry<Class<?>, Set<RegisteredConversion>> entry : collected.entrySet()) {
            entry.setValue(Collections.unmodifiableSet((Set)entry.getValue()));
         }

         return new ConcurrentHashMap(collected);
      }

      static RegisteredConversion compute(final Class<?> src, final Class<?> dst) {
         Deque<Class<?>> sourceTypes = new ArrayDeque();
         sourceTypes.add(src);

         Class<?> sourcePtr;
         for(; (sourcePtr = (Class)sourceTypes.poll()) != null; addSupertypes(sourcePtr, sourceTypes)) {
            Set<RegisteredConversion> conversions = (Set)CONVERSIONS.get(sourcePtr);
            if (conversions != null) {
               RegisteredConversion nearest = null;

               for(RegisteredConversion potential : conversions) {
                  Class<?> potentialDst = potential.conversion.destination();
                  if (dst.equals(potentialDst)) {
                     return potential;
                  }

                  if (dst.isAssignableFrom(potentialDst) && (nearest == null || potentialDst.isAssignableFrom(nearest.conversion.destination()))) {
                     nearest = potential;
                  }
               }

               if (nearest != null) {
                  return nearest;
               }
            }
         }

         return DataComponentValueConverterRegistry.RegisteredConversion.NONE;
      }

      private static void addSupertypes(final Class<?> clazz, final Deque<Class<?>> queue) {
         if (clazz.getSuperclass() != null) {
            queue.add(clazz.getSuperclass());
         }

         queue.addAll(Arrays.asList(clazz.getInterfaces()));
      }

      static @Nullable RegisteredConversion converter(final Class<? extends DataComponentValue> src, final Class<? extends DataComponentValue> dst) {
         RegisteredConversion result = (RegisteredConversion)((ConcurrentMap)CACHE.computeIfAbsent(src, ($) -> new ConcurrentHashMap())).computeIfAbsent(dst, ($$) -> compute(src, dst));
         return result == DataComponentValueConverterRegistry.RegisteredConversion.NONE ? null : result;
      }
   }

   static final class RegisteredConversion {
      static final RegisteredConversion NONE = new RegisteredConversion((Key)null, (Conversion)null);
      final Key provider;
      final Conversion<?, ?> conversion;

      RegisteredConversion(final Key provider, final Conversion<?, ?> conversion) {
         this.provider = provider;
         this.conversion = conversion;
      }
   }

   public interface Provider {
      @NotNull Key id();

      @NotNull Iterable<Conversion<?, ?>> conversions();
   }
}
