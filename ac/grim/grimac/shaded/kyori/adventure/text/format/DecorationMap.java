package ac.grim.grimac.shaded.kyori.adventure.text.format;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Unmodifiable;
import ac.grim.grimac.shaded.kyori.examination.Examinable;
import ac.grim.grimac.shaded.kyori.examination.ExaminableProperty;
import java.util.AbstractCollection;
import java.util.AbstractMap;
import java.util.AbstractSet;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import java.util.Spliterators;
import java.util.stream.Stream;

@Unmodifiable
final class DecorationMap extends AbstractMap<TextDecoration, TextDecoration.State> implements Examinable {
   static final TextDecoration[] DECORATIONS = TextDecoration.values();
   private static final TextDecoration.State[] STATES = TextDecoration.State.values();
   private static final int MAP_SIZE;
   private static final TextDecoration.State[] EMPTY_STATE_ARRAY;
   static final DecorationMap EMPTY;
   private static final KeySet KEY_SET;
   private final int bitSet;
   private volatile EntrySet entrySet = null;
   private volatile Values values = null;

   static DecorationMap fromMap(final Map<TextDecoration, TextDecoration.State> decorationMap) {
      if (decorationMap instanceof DecorationMap) {
         return (DecorationMap)decorationMap;
      } else {
         int bitSet = 0;

         for(TextDecoration decoration : DECORATIONS) {
            bitSet |= ((TextDecoration.State)decorationMap.getOrDefault(decoration, TextDecoration.State.NOT_SET)).ordinal() * offset(decoration);
         }

         return withBitSet(bitSet);
      }
   }

   static DecorationMap merge(final Map<TextDecoration, TextDecoration.State> first, final Map<TextDecoration, TextDecoration.State> second) {
      int bitSet = 0;

      for(TextDecoration decoration : DECORATIONS) {
         bitSet |= ((TextDecoration.State)first.getOrDefault(decoration, (TextDecoration.State)second.getOrDefault(decoration, TextDecoration.State.NOT_SET))).ordinal() * offset(decoration);
      }

      return withBitSet(bitSet);
   }

   private static DecorationMap withBitSet(final int bitSet) {
      return bitSet == 0 ? EMPTY : new DecorationMap(bitSet);
   }

   private static int offset(final TextDecoration decoration) {
      return 1 << decoration.ordinal() * 2;
   }

   private DecorationMap(final int bitSet) {
      this.bitSet = bitSet;
   }

   public @NotNull DecorationMap with(final @NotNull TextDecoration decoration, final TextDecoration.@NotNull State state) {
      Objects.requireNonNull(state, "state");
      Objects.requireNonNull(decoration, "decoration");
      int offset = offset(decoration);
      return withBitSet(this.bitSet & ~(3 * offset) | state.ordinal() * offset);
   }

   public @NotNull Stream<? extends ExaminableProperty> examinableProperties() {
      return Arrays.stream(DECORATIONS).map((decoration) -> ExaminableProperty.of(decoration.toString(), (Object)this.get(decoration)));
   }

   public TextDecoration.State get(final Object o) {
      return o instanceof TextDecoration ? STATES[this.bitSet >> ((TextDecoration)o).ordinal() * 2 & 3] : null;
   }

   public boolean containsKey(final Object key) {
      return key instanceof TextDecoration;
   }

   public int size() {
      return MAP_SIZE;
   }

   public boolean isEmpty() {
      return false;
   }

   public @NotNull Set<Map.Entry<TextDecoration, TextDecoration.State>> entrySet() {
      if (this.entrySet == null) {
         synchronized(this) {
            if (this.entrySet == null) {
               this.entrySet = new EntrySet();
            }
         }
      }

      return this.entrySet;
   }

   public @NotNull Set<TextDecoration> keySet() {
      return KEY_SET;
   }

   public @NotNull Collection<TextDecoration.State> values() {
      if (this.values == null) {
         synchronized(this) {
            if (this.values == null) {
               this.values = new Values();
            }
         }
      }

      return this.values;
   }

   public boolean equals(final Object other) {
      if (other == this) {
         return true;
      } else if (other != null && other.getClass() == DecorationMap.class) {
         return this.bitSet == ((DecorationMap)other).bitSet;
      } else {
         return false;
      }
   }

   public int hashCode() {
      return this.bitSet;
   }

   static {
      MAP_SIZE = DECORATIONS.length;
      EMPTY_STATE_ARRAY = new TextDecoration.State[0];
      EMPTY = new DecorationMap(0);
      KEY_SET = new KeySet();
   }

   final class EntrySet extends AbstractSet<Map.Entry<TextDecoration, TextDecoration.State>> {
      public @NotNull Iterator<Map.Entry<TextDecoration, TextDecoration.State>> iterator() {
         return new Iterator<Map.Entry<TextDecoration, TextDecoration.State>>() {
            private final Iterator<TextDecoration> decorations;
            private final Iterator<TextDecoration.State> states;

            {
               this.decorations = DecorationMap.KEY_SET.iterator();
               this.states = DecorationMap.this.values().iterator();
            }

            public boolean hasNext() {
               return this.decorations.hasNext() && this.states.hasNext();
            }

            public Map.Entry<TextDecoration, TextDecoration.State> next() {
               if (this.hasNext()) {
                  return new AbstractMap.SimpleImmutableEntry((TextDecoration)this.decorations.next(), (TextDecoration.State)this.states.next());
               } else {
                  throw new NoSuchElementException();
               }
            }
         };
      }

      public int size() {
         return DecorationMap.MAP_SIZE;
      }
   }

   final class Values extends AbstractCollection<TextDecoration.State> {
      public @NotNull Iterator<TextDecoration.State> iterator() {
         return Spliterators.iterator(Arrays.spliterator((TextDecoration.State[])this.toArray(DecorationMap.EMPTY_STATE_ARRAY)));
      }

      public boolean isEmpty() {
         return false;
      }

      public Object @NotNull [] toArray() {
         Object[] states = new Object[DecorationMap.MAP_SIZE];

         for(int i = 0; i < DecorationMap.MAP_SIZE; ++i) {
            states[i] = DecorationMap.this.get(DecorationMap.DECORATIONS[i]);
         }

         return states;
      }

      public <T> T @NotNull [] toArray(final T @NotNull [] dest) {
         if (dest.length < DecorationMap.MAP_SIZE) {
            return (T[])Arrays.copyOf(this.toArray(), DecorationMap.MAP_SIZE, dest.getClass());
         } else {
            System.arraycopy(this.toArray(), 0, dest, 0, DecorationMap.MAP_SIZE);
            if (dest.length > DecorationMap.MAP_SIZE) {
               dest[DecorationMap.MAP_SIZE] = null;
            }

            return dest;
         }
      }

      public boolean contains(final Object o) {
         return o instanceof TextDecoration.State && super.contains(o);
      }

      public int size() {
         return DecorationMap.MAP_SIZE;
      }
   }

   static final class KeySet extends AbstractSet<TextDecoration> {
      public boolean contains(final Object o) {
         return o instanceof TextDecoration;
      }

      public boolean isEmpty() {
         return false;
      }

      public Object @NotNull [] toArray() {
         return Arrays.copyOf(DecorationMap.DECORATIONS, DecorationMap.MAP_SIZE, Object[].class);
      }

      public <T> T @NotNull [] toArray(final T @NotNull [] dest) {
         if (dest.length < DecorationMap.MAP_SIZE) {
            return (T[])Arrays.copyOf(DecorationMap.DECORATIONS, DecorationMap.MAP_SIZE, dest.getClass());
         } else {
            System.arraycopy(DecorationMap.DECORATIONS, 0, dest, 0, DecorationMap.MAP_SIZE);
            if (dest.length > DecorationMap.MAP_SIZE) {
               dest[DecorationMap.MAP_SIZE] = null;
            }

            return dest;
         }
      }

      public @NotNull Iterator<TextDecoration> iterator() {
         return Spliterators.iterator(Arrays.spliterator(DecorationMap.DECORATIONS));
      }

      public int size() {
         return DecorationMap.MAP_SIZE;
      }
   }
}
