package ac.grim.grimac.shaded.kyori.examination;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import java.util.AbstractMap;
import java.util.Arrays;
import java.util.Collection;
import java.util.Map;
import java.util.function.IntFunction;
import java.util.stream.BaseStream;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.Stream;

public abstract class AbstractExaminer<R> implements Examiner<R> {
   public @NotNull R examine(final @Nullable Object value) {
      if (value == null) {
         return (R)this.nil();
      } else if (value instanceof String) {
         return (R)this.examine((String)((String)value));
      } else if (value instanceof Examinable) {
         return (R)this.examine((Examinable)((Examinable)value));
      } else if (value instanceof Collection) {
         return (R)this.collection((Collection)value);
      } else if (value instanceof Map) {
         return (R)this.map((Map)value);
      } else if (value.getClass().isArray()) {
         Class<?> type = value.getClass().getComponentType();
         if (type.isPrimitive()) {
            if (type == Boolean.TYPE) {
               return (R)this.examine((boolean[])value);
            }

            if (type == Byte.TYPE) {
               return (R)this.examine((byte[])value);
            }

            if (type == Character.TYPE) {
               return (R)this.examine((char[])value);
            }

            if (type == Double.TYPE) {
               return (R)this.examine((double[])value);
            }

            if (type == Float.TYPE) {
               return (R)this.examine((float[])value);
            }

            if (type == Integer.TYPE) {
               return (R)this.examine((int[])value);
            }

            if (type == Long.TYPE) {
               return (R)this.examine((long[])value);
            }

            if (type == Short.TYPE) {
               return (R)this.examine((short[])value);
            }
         }

         return (R)this.array(value);
      } else if (value instanceof Boolean) {
         return (R)this.examine((Boolean)value);
      } else if (value instanceof Character) {
         return (R)this.examine((Character)value);
      } else {
         if (value instanceof Number) {
            if (value instanceof Byte) {
               return (R)this.examine((Byte)value);
            }

            if (value instanceof Double) {
               return (R)this.examine((Double)value);
            }

            if (value instanceof Float) {
               return (R)this.examine((Float)value);
            }

            if (value instanceof Integer) {
               return (R)this.examine((Integer)value);
            }

            if (value instanceof Long) {
               return (R)this.examine((Long)value);
            }

            if (value instanceof Short) {
               return (R)this.examine((Short)value);
            }
         } else if (value instanceof BaseStream) {
            if (value instanceof Stream) {
               return (R)this.stream((Stream)value);
            }

            if (value instanceof DoubleStream) {
               return (R)this.stream((DoubleStream)value);
            }

            if (value instanceof IntStream) {
               return (R)this.stream((IntStream)value);
            }

            if (value instanceof LongStream) {
               return (R)this.stream((LongStream)value);
            }
         }

         return (R)this.scalar(value);
      }
   }

   private <E> @NotNull R array(final E @NotNull [] array) {
      return (R)this.array(array, Arrays.stream(array).map(this::examine));
   }

   protected abstract <E> @NotNull R array(final E @NotNull [] array, final @NotNull Stream<R> elements);

   private <E> @NotNull R collection(final @NotNull Collection<E> collection) {
      return (R)this.collection(collection, collection.stream().map(this::examine));
   }

   protected abstract <E> @NotNull R collection(final @NotNull Collection<E> collection, final @NotNull Stream<R> elements);

   public @NotNull R examine(final @NotNull String name, final @NotNull Stream<? extends ExaminableProperty> properties) {
      return (R)this.examinable(name, properties.map((property) -> new AbstractMap.SimpleImmutableEntry(property.name(), property.examine(this))));
   }

   protected abstract @NotNull R examinable(final @NotNull String name, final @NotNull Stream<Map.Entry<String, R>> properties);

   private <K, V> @NotNull R map(final @NotNull Map<K, V> map) {
      return (R)this.map(map, map.entrySet().stream().map((entry) -> new AbstractMap.SimpleImmutableEntry(this.examine(entry.getKey()), this.examine(entry.getValue()))));
   }

   protected abstract <K, V> @NotNull R map(final @NotNull Map<K, V> map, final @NotNull Stream<Map.Entry<R, R>> entries);

   protected abstract @NotNull R nil();

   protected abstract @NotNull R scalar(final @NotNull Object value);

   protected abstract <T> @NotNull R stream(final @NotNull Stream<T> stream);

   protected abstract @NotNull R stream(final @NotNull DoubleStream stream);

   protected abstract @NotNull R stream(final @NotNull IntStream stream);

   protected abstract @NotNull R stream(final @NotNull LongStream stream);

   public @NotNull R examine(final boolean @Nullable [] values) {
      return (R)(values == null ? this.nil() : this.array(values.length, (index) -> this.examine(values[index])));
   }

   public @NotNull R examine(final byte @Nullable [] values) {
      return (R)(values == null ? this.nil() : this.array(values.length, (index) -> this.examine(values[index])));
   }

   public @NotNull R examine(final char @Nullable [] values) {
      return (R)(values == null ? this.nil() : this.array(values.length, (index) -> this.examine(values[index])));
   }

   public @NotNull R examine(final double @Nullable [] values) {
      return (R)(values == null ? this.nil() : this.array(values.length, (index) -> this.examine(values[index])));
   }

   public @NotNull R examine(final float @Nullable [] values) {
      return (R)(values == null ? this.nil() : this.array(values.length, (index) -> this.examine(values[index])));
   }

   public @NotNull R examine(final int @Nullable [] values) {
      return (R)(values == null ? this.nil() : this.array(values.length, (index) -> this.examine(values[index])));
   }

   public @NotNull R examine(final long @Nullable [] values) {
      return (R)(values == null ? this.nil() : this.array(values.length, (index) -> this.examine(values[index])));
   }

   public @NotNull R examine(final short @Nullable [] values) {
      return (R)(values == null ? this.nil() : this.array(values.length, (index) -> this.examine(values[index])));
   }

   protected abstract @NotNull R array(final int length, final IntFunction<R> value);
}
