package ac.grim.grimac.internal.storage.core;

import ac.grim.grimac.api.storage.backend.Backend;
import ac.grim.grimac.api.storage.backend.BackendException;
import ac.grim.grimac.api.storage.backend.StorageEventHandler;
import ac.grim.grimac.api.storage.category.Category;
import ac.grim.grimac.api.storage.config.WritePathConfig;
import ac.grim.grimac.api.storage.event.BlobEvent;
import ac.grim.grimac.api.storage.event.PlayerIdentityEvent;
import ac.grim.grimac.api.storage.event.SessionEvent;
import ac.grim.grimac.api.storage.event.SettingEvent;
import ac.grim.grimac.api.storage.event.ViolationEvent;
import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import com.lmax.disruptor.EventTranslatorOneArg;
import com.lmax.disruptor.RingBuffer;
import com.lmax.disruptor.TimeoutException;
import com.lmax.disruptor.dsl.Disruptor;
import com.lmax.disruptor.dsl.ProducerType;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.logging.Logger;

@ApiStatus.Internal
public final class RingRegistry {
   private final Map<Category<?>, Entry<?>> entries = new LinkedHashMap();
   private final WritePathConfig cfg;
   private final Logger logger;
   private final AtomicLong submittedTotal = new AtomicLong();
   private final AtomicLong droppedOnOverflowTotal = new AtomicLong();
   private static final EventTranslatorOneArg PUBLISH_TRANSLATOR = (event, sequence, cfg) -> {
      Object slot = resetIfKnown(event);
      ((Consumer)cfg).accept(slot);
   };

   public RingRegistry(@NotNull WritePathConfig cfg, @NotNull Logger logger) {
      this.cfg = cfg;
      this.logger = logger;
   }

   public <E> void register(@NotNull Category<E> cat, @NotNull Backend backend) throws BackendException {
      if (this.entries.containsKey(cat)) {
         throw new IllegalStateException("ring already registered for category " + cat.id());
      } else {
         StorageEventHandler<E> handler = backend.<E>eventHandlerFor(cat);
         DisruptorEventHandlerAdapter<E> adapter = new DisruptorEventHandlerAdapter<E>(cat.id(), handler, this.cfg.warnRateMs(), this.logger);
         String var10000 = backend.id();
         ThreadFactory tf = namedDaemon("grim-datastore-" + var10000 + "-" + cat.id());
         Supplier var10002 = cat.newEvent();
         Objects.requireNonNull(var10002);
         Disruptor<E> disruptor = new Disruptor<E>(var10002::get, this.cfg.queueCapacity(), tf, ProducerType.MULTI, WaitStrategies.resolve(this.cfg.waitStrategy(), Math.max(1L, this.cfg.flushIntervalMs())));
         disruptor.handleEventsWith(adapter);
         RingBuffer<E> ring = disruptor.start();
         this.entries.put(cat, new Entry(cat, backend, disruptor, ring, adapter));
      }
   }

   public <E> boolean submit(@NotNull Category<E> cat, @NotNull Consumer<E> configurer) {
      Entry<E> e = (Entry)this.entries.get(cat);
      if (e == null) {
         throw new IllegalArgumentException("no ring registered for category " + cat.id());
      } else {
         boolean ok = e.ring.tryPublishEvent(PUBLISH_TRANSLATOR, configurer);
         if (ok) {
            this.submittedTotal.incrementAndGet();
         } else {
            this.droppedOnOverflowTotal.incrementAndGet();
         }

         return ok;
      }
   }

   private static <E> E resetIfKnown(E event) {
      if (event instanceof ViolationEvent v) {
         v.reset();
         return (E)v;
      } else if (event instanceof SessionEvent s) {
         s.reset();
         return (E)s;
      } else if (event instanceof BlobEvent b) {
         b.reset();
         return (E)b;
      } else if (event instanceof PlayerIdentityEvent p) {
         p.reset();
         return (E)p;
      } else if (event instanceof SettingEvent s) {
         s.reset();
         return (E)s;
      } else {
         return event;
      }
   }

   public int queuedCountFor(@NotNull Category<?> cat) {
      Entry<?> e = (Entry)this.entries.get(cat);
      return e == null ? 0 : queuedCount(e);
   }

   public int queuedCountTotal() {
      int sum = 0;

      for(Entry<?> e : this.entries.values()) {
         sum += queuedCount(e);
      }

      return sum;
   }

   private static int queuedCount(Entry<?> e) {
      return (int)((long)e.ring.getBufferSize() - e.ring.remainingCapacity());
   }

   public long submittedTotal() {
      return this.submittedTotal.get();
   }

   public long droppedOnOverflowTotal() {
      return this.droppedOnOverflowTotal.get();
   }

   public long droppedOnErrorTotal() {
      long sum = 0L;

      for(Entry<?> e : this.entries.values()) {
         sum += e.adapter.droppedOnErrorTotal();
      }

      return sum;
   }

   public long writeBatchLatencyMsEmaMax() {
      long max = 0L;

      for(Entry<?> e : this.entries.values()) {
         max = Math.max(max, e.adapter.batchCommitLatencyMsEma());
      }

      return max;
   }

   public long shutdown(long drainTimeoutMs) {
      long leftover = 0L;

      for(Entry<?> e : this.entries.values()) {
         leftover += this.shutdownOne(e, drainTimeoutMs);
      }

      return leftover;
   }

   private long shutdownOne(Entry<?> e, long drainTimeoutMs) {
      try {
         e.disruptor.shutdown(drainTimeoutMs, TimeUnit.MILLISECONDS);
         return 0L;
      } catch (TimeoutException var9) {
         long leftover = (long)queuedCount(e);
         Logger var10000 = this.logger;
         Level var10001 = Level.WARNING;
         String var10002 = e.category.id();
         var10000.log(var10001, "[grim-datastore] ring " + var10002 + " shutdown timed out with " + leftover + " events unwritten");

         try {
            e.disruptor.halt();
         } catch (RuntimeException var8) {
         }

         return leftover;
      }
   }

   public @Nullable Backend backendFor(@NotNull Category<?> cat) {
      Entry<?> e = (Entry)this.entries.get(cat);
      return e == null ? null : e.backend;
   }

   private static ThreadFactory namedDaemon(String prefix) {
      AtomicInteger seq = new AtomicInteger();
      return (r) -> {
         Thread t = new Thread(r, prefix + "-" + seq.incrementAndGet());
         t.setDaemon(true);
         return t;
      };
   }

   private static record Entry<E>(Category<E> category, Backend backend, Disruptor<E> disruptor, RingBuffer<E> ring, DisruptorEventHandlerAdapter<E> adapter) {
   }
}
