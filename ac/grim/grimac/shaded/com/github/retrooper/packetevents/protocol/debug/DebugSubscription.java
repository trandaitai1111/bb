package ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.debug;

import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.mapper.MappedEntity;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.wrapper.PacketWrapper;
import java.util.Objects;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public interface DebugSubscription<T> extends MappedEntity {
   T read(PacketWrapper<?> wrapper);

   void write(PacketWrapper<?> wrapper, T value);

   public static final class Event<T> {
      private final DebugSubscription<T> subscription;
      private final T value;

      public Event(DebugSubscription<T> subscription, T value) {
         this.subscription = subscription;
         this.value = value;
      }

      public static Event<?> read(PacketWrapper<?> wrapper) {
         DebugSubscription<? super Object> subscription = (DebugSubscription)wrapper.readMappedEntity(DebugSubscriptions.getRegistry());
         Object value = subscription.read(wrapper);
         return new Event(subscription, value);
      }

      public static <T> void write(PacketWrapper<?> wrapper, Event<T> event) {
         wrapper.writeMappedEntity(event.subscription);
         event.subscription.write(wrapper, event.value);
      }

      public DebugSubscription<T> getSubscription() {
         return this.subscription;
      }

      public T getValue() {
         return this.value;
      }
   }

   public static final class Update<T> {
      private final DebugSubscription<T> subscription;
      private final @Nullable T value;

      public Update(DebugSubscription<T> subscription, @Nullable T value) {
         this.subscription = subscription;
         this.value = value;
      }

      public static Update<?> read(PacketWrapper<?> wrapper) {
         DebugSubscription<? super Object> subscription = (DebugSubscription)wrapper.readMappedEntity(DebugSubscriptions.getRegistry());
         Objects.requireNonNull(subscription);
         Object value = wrapper.readOptional(subscription::read);
         return new Update(subscription, value);
      }

      public static <T> void write(PacketWrapper<?> wrapper, Update<T> event) {
         wrapper.writeMappedEntity(event.subscription);
         Object var10001 = event.value;
         DebugSubscription var10002 = event.subscription;
         Objects.requireNonNull(var10002);
         wrapper.writeOptional(var10001, var10002::write);
      }

      public DebugSubscription<T> getSubscription() {
         return this.subscription;
      }

      public @Nullable T getValue() {
         return this.value;
      }
   }
}
