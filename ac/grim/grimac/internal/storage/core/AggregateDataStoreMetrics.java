package ac.grim.grimac.internal.storage.core;

import ac.grim.grimac.api.storage.DataStoreMetrics;
import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import java.util.concurrent.atomic.AtomicLong;

@ApiStatus.Internal
public final class AggregateDataStoreMetrics implements DataStoreMetrics {
   private final RingRegistry rings;
   private final AtomicLong readLatencyMsEma = new AtomicLong();

   public AggregateDataStoreMetrics(RingRegistry rings) {
      this.rings = rings;
   }

   public void observeReadLatencyMs(long observed) {
      long prev = this.readLatencyMsEma.get();
      long next = prev == 0L ? observed : (prev * 7L + observed) / 8L;
      this.readLatencyMsEma.lazySet(next);
   }

   public long queuedCount() {
      return (long)this.rings.queuedCountTotal();
   }

   public long submittedTotal() {
      return this.rings.submittedTotal();
   }

   public long droppedOnOverflowTotal() {
      return this.rings.droppedOnOverflowTotal();
   }

   public long droppedOnErrorTotal() {
      return this.rings.droppedOnErrorTotal();
   }

   public long writeBatchLatencyMsEma() {
      return this.rings.writeBatchLatencyMsEmaMax();
   }

   public long readLatencyMsEma() {
      return this.readLatencyMsEma.get();
   }
}
