package ac.grim.grimac.shaded.io.github.retrooper.packetevents.util.protocolsupport;

import ac.grim.grimac.shaded.com.github.retrooper.packetevents.PacketEvents;
import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import java.lang.reflect.Method;
import java.net.SocketAddress;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/** @deprecated */
@NullMarked
@Deprecated
public final class ProtocolSupportUtil {
   private static ProtocolSupportState available;
   private static @Nullable Method getProtocolVersionByAddress;
   private static @Nullable Method getProtocolVersionByPlayer;
   private static @Nullable Method getId;

   private ProtocolSupportUtil() {
   }

   public static boolean isAvailable() {
      if (available != ProtocolSupportState.UNKNOWN) {
         return available == ProtocolSupportState.ENABLED;
      } else {
         try {
            ClassLoader classLoader = PacketEvents.getAPI().getPlugin().getClass().getClassLoader();
            Class<?> apiClass = classLoader.loadClass("protocolsupport.api.ProtocolSupportAPI");
            getProtocolVersionByAddress = apiClass.getMethod("getProtocolVersion", SocketAddress.class);
            getProtocolVersionByPlayer = apiClass.getMethod("getProtocolVersion", Player.class);
            Class<?> versionClass = classLoader.loadClass("protocolsupport.api.ProtocolVersion");
            getId = versionClass.getMethod("getId");
            available = ProtocolSupportState.ENABLED;
            return true;
         } catch (Exception var3) {
            available = ProtocolSupportState.DISABLED;
            return false;
         }
      }
   }

   /** @deprecated */
   @Deprecated
   @ApiStatus.Internal
   public static void checkIfProtocolSupportIsPresent() {
      isAvailable();
   }

   public static int getProtocolVersion(SocketAddress address) {
      if (getId != null && getProtocolVersionByAddress != null) {
         try {
            return (Integer)getId.invoke(getProtocolVersionByAddress.invoke((Object)null, address));
         } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Error while trying to access ProtocolSupport", exception);
         }
      } else {
         throw new IllegalStateException("ProtocolSupport is not loaded");
      }
   }

   public static int getProtocolVersion(Player player) {
      if (getId != null && getProtocolVersionByPlayer != null) {
         try {
            return (Integer)getId.invoke(getProtocolVersionByPlayer.invoke((Object)null, player));
         } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Error while trying to access ProtocolSupport", exception);
         }
      } else {
         throw new IllegalStateException("ProtocolSupport is not loaded");
      }
   }

   static {
      available = ProtocolSupportState.UNKNOWN;
   }
}
