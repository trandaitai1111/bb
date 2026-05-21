package ac.grim.grimac.shaded.fastutil.objects;

import ac.grim.grimac.shaded.fastutil.SafeMath;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.lang.reflect.Array;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.RandomAccess;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Collector;

public class ObjectArrayList<K> extends AbstractObjectList<K> implements RandomAccess, Cloneable, Serializable {
   private static final long serialVersionUID = -7046029254386353131L;
   public static final int DEFAULT_INITIAL_CAPACITY = 10;
   protected final boolean wrapped;
   protected transient K[] a;
   protected int size;
   private static final Collector<Object, ?, ObjectArrayList<Object>> TO_LIST_COLLECTOR = Collector.of(ObjectArrayList::new, ObjectArrayList::add, ObjectArrayList::combine);

   private static final <K> K[] copyArraySafe(K[] a, int length) {
      return (K[])(length == 0 ? ObjectArrays.EMPTY_ARRAY : Arrays.copyOf(a, length, Object[].class));
   }

   private static final <K> K[] copyArrayFromSafe(ObjectArrayList<K> l) {
      return (K[])copyArraySafe(l.a, l.size);
   }

   protected ObjectArrayList(K[] a, boolean wrapped) {
      this.a = a;
      this.wrapped = wrapped;
   }

   private void initArrayFromCapacity(int capacity) {
      if (capacity < 0) {
         throw new IllegalArgumentException("Initial capacity (" + capacity + ") is negative");
      } else {
         if (capacity == 0) {
            this.a = (K[])ObjectArrays.EMPTY_ARRAY;
         } else {
            this.a = (K[])(new Object[capacity]);
         }

      }
   }

   public ObjectArrayList(int capacity) {
      this.initArrayFromCapacity(capacity);
      this.wrapped = false;
   }

   public ObjectArrayList() {
      this.a = (K[])ObjectArrays.DEFAULT_EMPTY_ARRAY;
      this.wrapped = false;
   }

   public ObjectArrayList(Collection<? extends K> c) {
      if (c instanceof ObjectArrayList) {
         this.a = (K[])copyArrayFromSafe((ObjectArrayList)c);
         this.size = this.a.length;
      } else {
         this.initArrayFromCapacity(c.size());
         if (c instanceof ObjectList) {
            ((ObjectList)c).getElements(0, this.a, 0, this.size = c.size());
         } else {
            this.size = ObjectIterators.unwrap(c.iterator(), this.a);
         }
      }

      this.wrapped = false;
   }

   public ObjectArrayList(ObjectCollection<? extends K> c) {
      if (c instanceof ObjectArrayList) {
         this.a = (K[])copyArrayFromSafe((ObjectArrayList)c);
         this.size = this.a.length;
      } else {
         this.initArrayFromCapacity(c.size());
         if (c instanceof ObjectList) {
            ((ObjectList)c).getElements(0, this.a, 0, this.size = c.size());
         } else {
            this.size = ObjectIterators.unwrap(c.iterator(), this.a);
         }
      }

      this.wrapped = false;
   }

   public ObjectArrayList(ObjectList<? extends K> l) {
      if (l instanceof ObjectArrayList) {
         this.a = (K[])copyArrayFromSafe((ObjectArrayList)l);
         this.size = this.a.length;
      } else {
         this.initArrayFromCapacity(l.size());
         l.getElements(0, this.a, 0, this.size = l.size());
      }

      this.wrapped = false;
   }

   public ObjectArrayList(K[] a) {
      this(a, 0, a.length);
   }

   public ObjectArrayList(K[] a, int offset, int length) {
      this(length);
      System.arraycopy(a, offset, this.a, 0, length);
      this.size = length;
   }

   public ObjectArrayList(Iterator<? extends K> i) {
      this();

      while(i.hasNext()) {
         this.add(i.next());
      }

   }

   public ObjectArrayList(ObjectIterator<? extends K> i) {
      this();

      while(i.hasNext()) {
         this.add(i.next());
      }

   }

   public K[] elements() {
      return this.a;
   }

   public static <K> ObjectArrayList<K> wrap(K[] a, int length) {
      if (length > a.length) {
         throw new IllegalArgumentException("The specified length (" + length + ") is greater than the array size (" + a.length + ")");
      } else {
         ObjectArrayList<K> l = new ObjectArrayList<K>(a, true);
         l.size = length;
         return l;
      }
   }

   public static <K> ObjectArrayList<K> wrap(K[] a) {
      return wrap(a, a.length);
   }

   public static <K> ObjectArrayList<K> of() {
      return new ObjectArrayList<K>();
   }

   @SafeVarargs
   public static <K> ObjectArrayList<K> of(K... init) {
      return wrap(init);
   }

   ObjectArrayList<K> combine(ObjectArrayList<? extends K> toAddFrom) {
      this.addAll(toAddFrom);
      return this;
   }

   public static <K> Collector<K, ?, ObjectArrayList<K>> toList() {
      return TO_LIST_COLLECTOR;
   }

   public static <K> Collector<K, ?, ObjectArrayList<K>> toListWithExpectedSize(int expectedSize) {
      return expectedSize <= 10 ? toList() : Collector.of(new ObjectCollections.SizeDecreasingSupplier(expectedSize, (size) -> size <= 10 ? new ObjectArrayList() : new ObjectArrayList(size)), ObjectArrayList::add, ObjectArrayList::combine);
   }

   public void ensureCapacity(int capacity) {
      if (capacity > this.a.length && (this.a != ObjectArrays.DEFAULT_EMPTY_ARRAY || capacity > 10)) {
         if (this.wrapped) {
            this.a = (K[])ObjectArrays.ensureCapacity(this.a, capacity, this.size);
         } else if (capacity > this.a.length) {
            Object[] t = new Object[capacity];
            System.arraycopy(this.a, 0, t, 0, this.size);
            this.a = (K[])t;
         }

         assert this.size <= this.a.length;

      }
   }

   private void grow(int capacity) {
      if (capacity > this.a.length) {
         if (this.a != ObjectArrays.DEFAULT_EMPTY_ARRAY) {
            capacity = (int)Math.max(Math.min((long)this.a.length + (long)(this.a.length >> 1), 2147483639L), (long)capacity);
         } else if (capacity < 10) {
            capacity = 10;
         }

         if (this.wrapped) {
            this.a = (K[])ObjectArrays.forceCapacity(this.a, capacity, this.size);
         } else {
            Object[] t = new Object[capacity];
            System.arraycopy(this.a, 0, t, 0, this.size);
            this.a = (K[])t;
         }

         assert this.size <= this.a.length;

      }
   }

   public void add(int index, K k) {
      this.ensureIndex(index);
      this.grow(this.size + 1);
      if (index != this.size) {
         System.arraycopy(this.a, index, this.a, index + 1, this.size - index);
      }

      this.a[index] = k;
      ++this.size;

      assert this.size <= this.a.length;

   }

   public boolean add(K k) {
      this.grow(this.size + 1);
      this.a[this.size++] = k;

      assert this.size <= this.a.length;

      return true;
   }

   public K get(int index) {
      if (index >= this.size) {
         throw new IndexOutOfBoundsException("Index (" + index + ") is greater than or equal to list size (" + this.size + ")");
      } else {
         return (K)this.a[index];
      }
   }

   public int indexOf(Object k) {
      Object[] a = this.a;

      for(int i = 0; i < this.size; ++i) {
         if (Objects.equals(k, a[i])) {
            return i;
         }
      }

      return -1;
   }

   public int lastIndexOf(Object k) {
      Object[] a = this.a;
      int i = this.size;

      while(i-- != 0) {
         if (Objects.equals(k, a[i])) {
            return i;
         }
      }

      return -1;
   }

   public K remove(int index) {
      if (index >= this.size) {
         throw new IndexOutOfBoundsException("Index (" + index + ") is greater than or equal to list size (" + this.size + ")");
      } else {
         K[] a = this.a;
         K old = (K)a[index];
         --this.size;
         if (index != this.size) {
            System.arraycopy(a, index + 1, a, index, this.size - index);
         }

         a[this.size] = null;

         assert this.size <= a.length;

         return old;
      }
   }

   public boolean remove(Object k) {
      int index = this.indexOf(k);
      if (index == -1) {
         return false;
      } else {
         this.remove(index);

         assert this.size <= this.a.length;

         return true;
      }
   }

   public K set(int index, K k) {
      if (index >= this.size) {
         throw new IndexOutOfBoundsException("Index (" + index + ") is greater than or equal to list size (" + this.size + ")");
      } else {
         K old = (K)this.a[index];
         this.a[index] = k;
         return old;
      }
   }

   public void clear() {
      Arrays.fill(this.a, 0, this.size, (Object)null);
      this.size = 0;

      assert this.size <= this.a.length;

   }

   public int size() {
      return this.size;
   }

   public void size(int size) {
      if (size > this.a.length) {
         this.a = (K[])ObjectArrays.forceCapacity(this.a, size, this.size);
      }

      if (size > this.size) {
         Arrays.fill(this.a, this.size, size, (Object)null);
      } else {
         Arrays.fill(this.a, size, this.size, (Object)null);
      }

      this.size = size;
   }

   public boolean isEmpty() {
      return this.size == 0;
   }

   public void trim() {
      this.trim(0);
   }

   public void trim(int n) {
      if (n < this.a.length && this.size != this.a.length) {
         K[] t = (K[])(new Object[Math.max(n, this.size)]);
         System.arraycopy(this.a, 0, t, 0, this.size);
         this.a = t;

         assert this.size <= this.a.length;

      }
   }

   public ObjectList<K> subList(int from, int to) {
      if (from == 0 && to == this.size()) {
         return this;
      } else {
         this.ensureIndex(from);
         this.ensureIndex(to);
         if (from > to) {
            throw new IndexOutOfBoundsException("Start index (" + from + ") is greater than end index (" + to + ")");
         } else {
            return new SubList(from, to);
         }
      }
   }

   public void getElements(int from, Object[] a, int offset, int length) {
      ObjectArrays.ensureOffsetLength(a, offset, length);
      System.arraycopy(this.a, from, a, offset, length);
   }

   public void removeElements(int from, int to) {
      ac.grim.grimac.shaded.fastutil.Arrays.ensureFromTo(this.size, from, to);
      System.arraycopy(this.a, to, this.a, from, this.size - to);
      this.size -= to - from;

      for(int i = to - from; i-- != 0; this.a[this.size + i] = null) {
      }

   }

   public void addElements(int index, K[] a, int offset, int length) {
      this.ensureIndex(index);
      ObjectArrays.ensureOffsetLength(a, offset, length);
      this.grow(this.size + length);
      System.arraycopy(this.a, index, this.a, index + length, this.size - index);
      System.arraycopy(a, offset, this.a, index, length);
      this.size += length;
   }

   public void setElements(int index, K[] a, int offset, int length) {
      this.ensureIndex(index);
      ObjectArrays.ensureOffsetLength(a, offset, length);
      if (index + length > this.size) {
         throw new IndexOutOfBoundsException("End index (" + (index + length) + ") is greater than list size (" + this.size + ")");
      } else {
         System.arraycopy(a, offset, this.a, index, length);
      }
   }

   public void forEach(Consumer<? super K> action) {
      K[] a = this.a;

      for(int i = 0; i < this.size; ++i) {
         action.accept(a[i]);
      }

   }

   public boolean addAll(int index, Collection<? extends K> c) {
      if (c instanceof ObjectList) {
         return this.addAll(index, (ObjectList)c);
      } else {
         this.ensureIndex(index);
         int n = c.size();
         if (n == 0) {
            return false;
         } else {
            this.grow(this.size + n);
            System.arraycopy(this.a, index, this.a, index + n, this.size - index);
            Iterator<? extends K> i = c.iterator();

            for(this.size += n; n-- != 0; this.a[index++] = i.next()) {
            }

            assert this.size <= this.a.length;

            return true;
         }
      }
   }

   public boolean addAll(int index, ObjectList<? extends K> l) {
      this.ensureIndex(index);
      int n = l.size();
      if (n == 0) {
         return false;
      } else {
         this.grow(this.size + n);
         System.arraycopy(this.a, index, this.a, index + n, this.size - index);
         l.getElements(0, this.a, index, n);
         this.size += n;

         assert this.size <= this.a.length;

         return true;
      }
   }

   public boolean removeAll(Collection<?> c) {
      Object[] a = this.a;
      int j = 0;

      for(int i = 0; i < this.size; ++i) {
         if (!c.contains(a[i])) {
            a[j++] = a[i];
         }
      }

      Arrays.fill(a, j, this.size, (Object)null);
      boolean modified = this.size != j;
      this.size = j;
      return modified;
   }

   public boolean removeIf(Predicate<? super K> filter) {
      K[] a = this.a;
      int j = 0;

      for(int i = 0; i < this.size; ++i) {
         if (!filter.test(a[i])) {
            a[j++] = a[i];
         }
      }

      Arrays.fill(a, j, this.size, (Object)null);
      boolean modified = this.size != j;
      this.size = j;
      return modified;
   }

   public Object[] toArray() {
      int size = this.size();
      return size == 0 ? ObjectArrays.EMPTY_ARRAY : Arrays.copyOf(this.a, size, Object[].class);
   }

   public <T> T[] toArray(T[] a) {
      if (a == null) {
         a = (T[])(new Object[this.size()]);
      } else if (a.length < this.size()) {
         a = (T[])((Object[])Array.newInstance(a.getClass().getComponentType(), this.size()));
      }

      System.arraycopy(this.a, 0, a, 0, this.size());
      if (a.length > this.size()) {
         a[this.size()] = null;
      }

      return a;
   }

   public ObjectListIterator<K> listIterator(final int index) {
      this.ensureIndex(index);
      return new ObjectListIterator<K>() {
         int pos = index;
         int last = -1;

         public boolean hasNext() {
            return this.pos < ObjectArrayList.this.size;
         }

         public boolean hasPrevious() {
            return this.pos > 0;
         }

         public K next() {
            if (!this.hasNext()) {
               throw new NoSuchElementException();
            } else {
               return (K)ObjectArrayList.this.a[this.last = this.pos++];
            }
         }

         public K previous() {
            if (!this.hasPrevious()) {
               throw new NoSuchElementException();
            } else {
               return (K)ObjectArrayList.this.a[this.last = --this.pos];
            }
         }

         public int nextIndex() {
            return this.pos;
         }

         public int previousIndex() {
            return this.pos - 1;
         }

         public void add(K k) {
            ObjectArrayList.this.add(this.pos++, k);
            this.last = -1;
         }

         public void set(K k) {
            if (this.last == -1) {
               throw new IllegalStateException();
            } else {
               ObjectArrayList.this.set(this.last, k);
            }
         }

         public void remove() {
            if (this.last == -1) {
               throw new IllegalStateException();
            } else {
               ObjectArrayList.this.remove(this.last);
               if (this.last < this.pos) {
                  --this.pos;
               }

               this.last = -1;
            }
         }

         public void forEachRemaining(Consumer<? super K> action) {
            K[] a = ObjectArrayList.this.a;

            while(this.pos < ObjectArrayList.this.size) {
               action.accept(a[this.last = this.pos++]);
            }

         }

         public int back(int n) {
            if (n < 0) {
               throw new IllegalArgumentException("Argument must be nonnegative: " + n);
            } else {
               int remaining = this.pos;
               if (n < remaining) {
                  this.pos -= n;
               } else {
                  n = remaining;
                  this.pos = 0;
               }

               this.last = this.pos;
               return n;
            }
         }

         public int skip(int n) {
            if (n < 0) {
               throw new IllegalArgumentException("Argument must be nonnegative: " + n);
            } else {
               int remaining = ObjectArrayList.this.size - this.pos;
               if (n < remaining) {
                  this.pos += n;
               } else {
                  n = remaining;
                  this.pos = ObjectArrayList.this.size;
               }

               this.last = this.pos - 1;
               return n;
            }
         }
      };
   }

   public ObjectSpliterator<K> spliterator() {
      return new Spliterator();
   }

   public void sort(Comparator<? super K> comp) {
      if (comp == null) {
         ObjectArrays.stableSort(this.a, 0, this.size);
      } else {
         ObjectArrays.stableSort(this.a, 0, this.size, comp);
      }

   }

   public void unstableSort(Comparator<? super K> comp) {
      if (comp == null) {
         ObjectArrays.unstableSort(this.a, 0, this.size);
      } else {
         ObjectArrays.unstableSort(this.a, 0, this.size, comp);
      }

   }

   public ObjectArrayList<K> clone() {
      ObjectArrayList<K> cloned = null;
      if (this.getClass() == ObjectArrayList.class) {
         cloned = new ObjectArrayList<K>(copyArraySafe(this.a, this.size), false);
         cloned.size = this.size;
      } else {
         try {
            cloned = (ObjectArrayList)super.clone();
         } catch (CloneNotSupportedException err) {
            throw new InternalError(err);
         }

         cloned.a = (K[])copyArraySafe(this.a, this.size);
      }

      return cloned;
   }

   public boolean equals(ObjectArrayList<K> l) {
      if (l == this) {
         return true;
      } else {
         int s = this.size();
         if (s != l.size()) {
            return false;
         } else {
            K[] a1 = this.a;
            K[] a2 = l.a;
            if (a1 == a2 && s == l.size()) {
               return true;
            } else {
               while(s-- != 0) {
                  if (!Objects.equals(a1[s], a2[s])) {
                     return false;
                  }
               }

               return true;
            }
         }
      }
   }

   public boolean equals(Object o) {
      if (o == this) {
         return true;
      } else if (o == null) {
         return false;
      } else if (!(o instanceof List)) {
         return false;
      } else if (o instanceof ObjectArrayList) {
         return this.equals((ObjectArrayList)o);
      } else {
         return o instanceof SubList ? ((SubList)o).equals(this) : super.equals(o);
      }
   }

   public int compareTo(ObjectArrayList<? extends K> l) {
      int s1 = this.size();
      int s2 = l.size();
      K[] a1 = this.a;
      K[] a2 = l.a;

      int i;
      for(i = 0; i < s1 && i < s2; ++i) {
         K e1 = (K)a1[i];
         K e2 = (K)a2[i];
         int r;
         if ((r = ((Comparable)e1).compareTo(e2)) != 0) {
            return r;
         }
      }

      return i < s2 ? -1 : (i < s1 ? 1 : 0);
   }

   public int compareTo(List<? extends K> l) {
      if (l instanceof ObjectArrayList) {
         return this.compareTo((ObjectArrayList)l);
      } else {
         return l instanceof SubList ? -((SubList)l).compareTo(this) : super.compareTo(l);
      }
   }

   private void writeObject(ObjectOutputStream s) throws IOException {
      s.defaultWriteObject();
      K[] a = this.a;

      for(int i = 0; i < this.size; ++i) {
         s.writeObject(a[i]);
      }

   }

   private void readObject(ObjectInputStream s) throws IOException, ClassNotFoundException {
      s.defaultReadObject();
      K[] a = this.a = (K[])(new Object[this.size]);

      for(int i = 0; i < this.size; ++i) {
         a[i] = s.readObject();
      }

   }

   private class SubList extends AbstractObjectList.ObjectRandomAccessSubList<K> {
      private static final long serialVersionUID = -3185226345314976296L;

      protected SubList(int from, int to) {
         super(ObjectArrayList.this, from, to);
      }

      private K[] getParentArray() {
         return ObjectArrayList.this.a;
      }

      public K get(int i) {
         this.ensureRestrictedIndex(i);
         return (K)ObjectArrayList.this.a[i + this.from];
      }

      public ObjectListIterator<K> listIterator(int index) {
         return new SubListIterator(index);
      }

      public ObjectSpliterator<K> spliterator() {
         return new SubListSpliterator();
      }

      boolean contentsEquals(K[] otherA, int otherAFrom, int otherATo) {
         if (ObjectArrayList.this.a == otherA && this.from == otherAFrom && this.to == otherATo) {
            return true;
         } else if (otherATo - otherAFrom != this.size()) {
            return false;
         } else {
            int pos = this.from;
            int otherPos = otherAFrom;

            while(pos < this.to) {
               if (!Objects.equals(ObjectArrayList.this.a[pos++], otherA[otherPos++])) {
                  return false;
               }
            }

            return true;
         }
      }

      public boolean equals(Object o) {
         if (o == this) {
            return true;
         } else if (o == null) {
            return false;
         } else if (!(o instanceof List)) {
            return false;
         } else if (o instanceof ObjectArrayList) {
            ObjectArrayList<K> other = (ObjectArrayList)o;
            return this.contentsEquals(other.a, 0, other.size());
         } else if (o instanceof SubList) {
            ObjectArrayList<K>.SubList other = (SubList)o;
            return this.contentsEquals(other.getParentArray(), other.from, other.to);
         } else {
            return super.equals(o);
         }
      }

      int contentsCompareTo(K[] otherA, int otherAFrom, int otherATo) {
         int i = this.from;

         for(int j = otherAFrom; i < this.to && i < otherATo; ++j) {
            K e1 = (K)ObjectArrayList.this.a[i];
            K e2 = (K)otherA[j];
            int r;
            if ((r = ((Comparable)e1).compareTo(e2)) != 0) {
               return r;
            }

            ++i;
         }

         return i < otherATo ? -1 : (i < this.to ? 1 : 0);
      }

      public int compareTo(List<? extends K> l) {
         if (l instanceof ObjectArrayList) {
            ObjectArrayList<K> other = (ObjectArrayList)l;
            return this.contentsCompareTo(other.a, 0, other.size());
         } else if (l instanceof SubList) {
            ObjectArrayList<K>.SubList other = (SubList)l;
            return this.contentsCompareTo(other.getParentArray(), other.from, other.to);
         } else {
            return super.compareTo(l);
         }
      }

      private final class SubListIterator extends ObjectIterators.AbstractIndexBasedListIterator<K> {
         SubListIterator(int index) {
            super(0, index);
         }

         protected final K get(int i) {
            return (K)ObjectArrayList.this.a[SubList.this.from + i];
         }

         protected final void add(int i, K k) {
            SubList.this.add(i, k);
         }

         protected final void set(int i, K k) {
            SubList.this.set(i, k);
         }

         protected final void remove(int i) {
            SubList.this.remove(i);
         }

         protected final int getMaxPos() {
            return SubList.this.to - SubList.this.from;
         }

         public K next() {
            if (!this.hasNext()) {
               throw new NoSuchElementException();
            } else {
               return (K)ObjectArrayList.this.a[SubList.this.from + (this.lastReturned = this.pos++)];
            }
         }

         public K previous() {
            if (!this.hasPrevious()) {
               throw new NoSuchElementException();
            } else {
               return (K)ObjectArrayList.this.a[SubList.this.from + (this.lastReturned = --this.pos)];
            }
         }

         public void forEachRemaining(Consumer<? super K> action) {
            K[] a = ObjectArrayList.this.a;
            int max = SubList.this.to - SubList.this.from;

            while(this.pos < max) {
               action.accept(a[SubList.this.from + (this.lastReturned = this.pos++)]);
            }

         }
      }

      private final class SubListSpliterator extends ObjectSpliterators.LateBindingSizeIndexBasedSpliterator<K> {
         SubListSpliterator() {
            super(SubList.this.from);
         }

         private SubListSpliterator(int pos, int maxPos) {
            super(pos, maxPos);
         }

         protected final int getMaxPosFromBackingStore() {
            return SubList.this.to;
         }

         protected final K get(int i) {
            return (K)ObjectArrayList.this.a[i];
         }

         protected final ObjectArrayList<K>.SubList.SubListSpliterator makeForSplit(int pos, int maxPos) {
            return SubList.this.new SubListSpliterator(pos, maxPos);
         }

         public boolean tryAdvance(Consumer<? super K> action) {
            if (this.pos >= this.getMaxPos()) {
               return false;
            } else {
               action.accept(ObjectArrayList.this.a[this.pos++]);
               return true;
            }
         }

         public void forEachRemaining(Consumer<? super K> action) {
            K[] a = ObjectArrayList.this.a;
            int max = this.getMaxPos();

            while(this.pos < max) {
               action.accept(a[this.pos++]);
            }

         }
      }
   }

   private final class Spliterator implements ObjectSpliterator<K> {
      boolean hasSplit;
      int pos;
      int max;

      public Spliterator() {
         this(0, ObjectArrayList.this.size, false);
      }

      private Spliterator(int pos, int max, boolean hasSplit) {
         this.hasSplit = false;

         assert pos <= max : "pos " + pos + " must be <= max " + max;

         this.pos = pos;
         this.max = max;
         this.hasSplit = hasSplit;
      }

      private int getWorkingMax() {
         return this.hasSplit ? this.max : ObjectArrayList.this.size;
      }

      public int characteristics() {
         return 16464;
      }

      public long estimateSize() {
         return (long)(this.getWorkingMax() - this.pos);
      }

      public boolean tryAdvance(Consumer<? super K> action) {
         if (this.pos >= this.getWorkingMax()) {
            return false;
         } else {
            action.accept(ObjectArrayList.this.a[this.pos++]);
            return true;
         }
      }

      public void forEachRemaining(Consumer<? super K> action) {
         K[] a = ObjectArrayList.this.a;

         for(int max = this.getWorkingMax(); this.pos < max; ++this.pos) {
            action.accept(a[this.pos]);
         }

      }

      public long skip(long n) {
         if (n < 0L) {
            throw new IllegalArgumentException("Argument must be nonnegative: " + n);
         } else {
            int max = this.getWorkingMax();
            if (this.pos >= max) {
               return 0L;
            } else {
               int remaining = max - this.pos;
               if (n < (long)remaining) {
                  this.pos = SafeMath.safeLongToInt((long)this.pos + n);
                  return n;
               } else {
                  n = (long)remaining;
                  this.pos = max;
                  return n;
               }
            }
         }
      }

      public ObjectSpliterator<K> trySplit() {
         int max = this.getWorkingMax();
         int retLen = max - this.pos >> 1;
         if (retLen <= 1) {
            return null;
         } else {
            this.max = max;
            int myNewPos = this.pos + retLen;
            int oldPos = this.pos;
            this.pos = myNewPos;
            this.hasSplit = true;
            return ObjectArrayList.this.new Spliterator(oldPos, myNewPos, true);
         }
      }
   }
}
