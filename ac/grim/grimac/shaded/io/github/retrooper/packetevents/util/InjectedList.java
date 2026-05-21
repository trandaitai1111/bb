package ac.grim.grimac.shaded.io.github.retrooper.packetevents.util;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.function.Consumer;

public class InjectedList<E> implements List<E> {
   private final List<E> originalList;
   private final Consumer<E> pushBackAction;

   public InjectedList(List<E> originalList, Consumer<E> pushBackAction) {
      for(E key : originalList) {
         pushBackAction.accept(key);
      }

      this.originalList = originalList;
      this.pushBackAction = pushBackAction;
   }

   public List<E> originalList() {
      return this.originalList;
   }

   public Consumer<E> pushBackAction() {
      return this.pushBackAction;
   }

   public synchronized boolean add(E e) {
      this.pushBackAction.accept(e);
      return this.originalList.add(e);
   }

   public synchronized boolean addAll(@NotNull Collection<? extends E> c) {
      for(E element : c) {
         this.pushBackAction.accept(element);
      }

      return this.originalList.addAll(c);
   }

   public synchronized boolean addAll(int index, @NotNull Collection<? extends E> c) {
      for(E element : c) {
         this.pushBackAction.accept(element);
      }

      return this.originalList.addAll(index, c);
   }

   public synchronized void add(int index, E element) {
      this.pushBackAction.accept(element);
      this.originalList.add(index, element);
   }

   public synchronized int size() {
      return this.originalList.size();
   }

   public synchronized boolean isEmpty() {
      return this.originalList.isEmpty();
   }

   public synchronized boolean contains(Object o) {
      return this.originalList.contains(o);
   }

   public synchronized @NotNull Iterator<E> iterator() {
      return this.originalList.iterator();
   }

   public synchronized @NotNull Object[] toArray() {
      return this.originalList.toArray();
   }

   public synchronized <T> @NotNull T[] toArray(@NotNull T[] a) {
      return (T[])this.originalList.toArray(a);
   }

   public synchronized boolean remove(Object o) {
      return this.originalList.remove(o);
   }

   public synchronized boolean containsAll(@NotNull Collection<?> c) {
      return this.originalList.containsAll(c);
   }

   public synchronized boolean removeAll(@NotNull Collection<?> c) {
      return this.originalList.removeAll(c);
   }

   public synchronized boolean retainAll(@NotNull Collection<?> c) {
      return this.originalList.retainAll(c);
   }

   public synchronized void clear() {
      this.originalList.clear();
   }

   public synchronized E get(int index) {
      return (E)this.originalList.get(index);
   }

   public synchronized E set(int index, E element) {
      return (E)this.originalList.set(index, element);
   }

   public synchronized E remove(int index) {
      return (E)this.originalList.remove(index);
   }

   public synchronized int indexOf(Object o) {
      return this.originalList.indexOf(o);
   }

   public synchronized int lastIndexOf(Object o) {
      return this.originalList.lastIndexOf(o);
   }

   public synchronized @NotNull ListIterator<E> listIterator() {
      return this.originalList.listIterator();
   }

   public synchronized @NotNull ListIterator<E> listIterator(int index) {
      return this.originalList.listIterator(index);
   }

   public synchronized @NotNull List<E> subList(int fromIndex, int toIndex) {
      return this.originalList.subList(fromIndex, toIndex);
   }
}
