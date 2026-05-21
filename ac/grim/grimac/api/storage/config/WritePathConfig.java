package ac.grim.grimac.api.storage.config;

import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;

@ApiStatus.Experimental
public record WritePathConfig(int queueCapacity, int batchSize, long flushIntervalMs, long warnRateMs, long shutdownDrainTimeoutMs, @NotNull WaitStrategyType waitStrategy) {
   public WritePathConfig(int queueCapacity, int batchSize, long flushIntervalMs, long warnRateMs, long shutdownDrainTimeoutMs, @NotNull WaitStrategyType waitStrategy) {
      if (queueCapacity > 0 && Integer.bitCount(queueCapacity) == 1) {
         if (waitStrategy == null) {
            waitStrategy = WaitStrategyType.BLOCKING;
         }

         this.queueCapacity = queueCapacity;
         this.batchSize = batchSize;
         this.flushIntervalMs = flushIntervalMs;
         this.warnRateMs = warnRateMs;
         this.shutdownDrainTimeoutMs = shutdownDrainTimeoutMs;
         this.waitStrategy = waitStrategy;
      } else {
         throw new IllegalArgumentException("queueCapacity must be a positive power of two (got " + queueCapacity + ")");
      }
   }

   public static WritePathConfig defaults() {
      return new WritePathConfig(16384, 256, 1000L, 10000L, 5000L, WaitStrategyType.BLOCKING);
   }
}
