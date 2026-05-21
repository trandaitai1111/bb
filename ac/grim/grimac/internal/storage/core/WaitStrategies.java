package ac.grim.grimac.internal.storage.core;

import ac.grim.grimac.api.storage.config.WaitStrategyType;
import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import com.lmax.disruptor.BlockingWaitStrategy;
import com.lmax.disruptor.BusySpinWaitStrategy;
import com.lmax.disruptor.SleepingWaitStrategy;
import com.lmax.disruptor.TimeoutBlockingWaitStrategy;
import com.lmax.disruptor.WaitStrategy;
import com.lmax.disruptor.YieldingWaitStrategy;
import java.util.concurrent.TimeUnit;

@ApiStatus.Internal
final class WaitStrategies {
   private WaitStrategies() {
   }

   static @NotNull WaitStrategy resolve(@NotNull WaitStrategyType type, long timeoutBlockingMs) {
      Object var10000;
      switch (type) {
         case BLOCKING -> var10000 = new BlockingWaitStrategy();
         case TIMEOUT_BLOCKING -> var10000 = new TimeoutBlockingWaitStrategy(Math.max(1L, timeoutBlockingMs), TimeUnit.MILLISECONDS);
         case SLEEPING -> var10000 = new SleepingWaitStrategy();
         case YIELDING -> var10000 = new YieldingWaitStrategy();
         case BUSY_SPIN -> var10000 = new BusySpinWaitStrategy();
         default -> throw new IncompatibleClassChangeError();
      }

      return (WaitStrategy)var10000;
   }
}
