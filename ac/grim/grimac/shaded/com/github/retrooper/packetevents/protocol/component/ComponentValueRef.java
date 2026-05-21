package ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.component;

import ac.grim.grimac.shaded.com.github.retrooper.packetevents.manager.server.ServerVersion;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.netty.buffer.ByteBufHelper;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.netty.buffer.UnpooledByteBufAllocationHelper;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.player.ClientVersion;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.util.mappings.GlobalRegistryHolder;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.util.mappings.IRegistryHolder;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.wrapper.PacketWrapper;
import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import java.util.Map;
import java.util.Objects;
import java.util.WeakHashMap;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface ComponentValueRef<T> {
   @ApiStatus.Internal
   static <T> ComponentValueRef<T> ofBytes(ComponentType<T> type, byte[] bytes, ClientVersion version) {
      ServerVersion serverVersion = version.toServerVersion();
      return asCached((registries) -> {
         Object byteBuf = UnpooledByteBufAllocationHelper.wrappedBuffer(bytes);

         Object var6;
         try {
            PacketWrapper<?> wrapper = PacketWrapper.createUniversalPacketWrapper(byteBuf, serverVersion);
            wrapper.setRegistryHolder(registries);
            var6 = type.read(wrapper);
         } finally {
            ByteBufHelper.release(byteBuf);
         }

         return var6;
      });
   }

   static <T> ComponentValueRef<T> ofStatic(T value) {
      return (registries) -> value;
   }

   static <T> ComponentValueRef<T> asCached(final ComponentValueRef<T> delegate) {
      return new ComponentValueRef<T>() {
         private final Map<IRegistryHolder, T> values = new WeakHashMap();

         public synchronized T resolve(IRegistryHolder registries) {
            Map var10000 = this.values;
            ComponentValueRef var10002 = delegate;
            Objects.requireNonNull(var10002);
            return (T)var10000.computeIfAbsent(registries, var10002::resolve);
         }
      };
   }

   /** @deprecated */
   @Deprecated
   default T resolveUsingGlobals() {
      return (T)this.resolve(GlobalRegistryHolder.INSTANCE);
   }

   T resolve(IRegistryHolder registries);
}
