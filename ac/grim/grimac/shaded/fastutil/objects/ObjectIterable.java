package ac.grim.grimac.shaded.fastutil.objects;

public interface ObjectIterable<K> extends Iterable<K> {
   ObjectIterator<K> iterator();

   default ObjectSpliterator<K> spliterator() {
      return ObjectSpliterators.<K>asSpliteratorUnknownSize(this.iterator(), 0);
   }
}
