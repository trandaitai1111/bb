package ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.component;

import ac.grim.grimac.shaded.com.github.retrooper.packetevents.netty.buffer.ByteBufHelper;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.item.ItemStack;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.item.type.ItemType;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.util.mappings.GlobalRegistryHolder;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.util.mappings.IRegistryHolder;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.wrapper.PacketWrapper;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class PatchableComponentMap implements IComponentMap {
   public static final PatchableComponentMap EMPTY = new PatchableComponentMap(Collections.emptyMap(), Collections.emptyMap());
   private final Map<ComponentType<?>, ?> base;
   private final Map<ComponentType<?>, Optional<?>> patches;
   private final IRegistryHolder registries;

   public PatchableComponentMap(StaticComponentMap base) {
      this((Map)base.delegate, new HashMap(), base.registries);
   }

   /** @deprecated */
   @Deprecated
   public PatchableComponentMap(Map<ComponentType<?>, ?> base) {
      this((Map)base, new HashMap(), GlobalRegistryHolder.INSTANCE);
   }

   public PatchableComponentMap(StaticComponentMap base, Map<ComponentType<?>, Optional<?>> patches) {
      this(base.delegate, patches, base.registries);
   }

   /** @deprecated */
   @Deprecated
   public PatchableComponentMap(Map<ComponentType<?>, ?> base, Map<ComponentType<?>, Optional<?>> patches) {
      this(base, patches, GlobalRegistryHolder.INSTANCE);
   }

   public PatchableComponentMap(StaticComponentMap base, IRegistryHolder registries) {
      this((Map)base.delegate, new HashMap(), registries);
   }

   public PatchableComponentMap(Map<ComponentType<?>, ?> base, IRegistryHolder registries) {
      this((Map)base, new HashMap(), registries);
   }

   public PatchableComponentMap(StaticComponentMap base, Map<ComponentType<?>, Optional<?>> patches, IRegistryHolder registries) {
      this(base.delegate, patches, registries);
   }

   public PatchableComponentMap(Map<ComponentType<?>, ?> base, Map<ComponentType<?>, Optional<?>> patches, IRegistryHolder registries) {
      this.base = Collections.unmodifiableMap(new HashMap(base));
      this.patches = patches;
      this.registries = registries;
   }

   public static PatchableComponentMap read(PacketWrapper<?> wrapper, ItemType item, boolean lengthPrefixed) {
      return read(wrapper, item.getComponents(wrapper.getServerVersion().toClientVersion()), lengthPrefixed);
   }

   public static PatchableComponentMap read(PacketWrapper<?> wrapper, StaticComponentMap base, boolean lengthPrefixed) {
      int presentCount = wrapper.readVarInt();
      int absentCount = wrapper.readVarInt();
      if (presentCount == 0 && absentCount == 0) {
         return EMPTY;
      } else {
         PatchableComponentMap components = new PatchableComponentMap(base, new HashMap(presentCount + absentCount), wrapper.getRegistryHolder());

         for(int i = 0; i < presentCount; ++i) {
            ComponentType<?> type = (ComponentType)wrapper.readMappedEntity(ComponentTypes.getRegistry());
            int expectedReaderIndex;
            if (lengthPrefixed) {
               int size = wrapper.readVarInt();
               if (size > ByteBufHelper.readableBytes(wrapper.buffer)) {
                  throw new RuntimeException("Component size " + size + " for " + type.getName() + " out of bounds");
               }

               expectedReaderIndex = ByteBufHelper.readerIndex(wrapper.buffer) + size;
            } else {
               expectedReaderIndex = -1;
            }

            Object value = type.read(wrapper);
            if (expectedReaderIndex != -1) {
               int readerIndex = ByteBufHelper.readerIndex(wrapper.buffer);
               if (readerIndex != expectedReaderIndex) {
                  throw new RuntimeException("Invalid component read for " + type.getName() + "; expected reader index " + expectedReaderIndex + ", got reader index " + readerIndex);
               }
            }

            components.set(type, value);
         }

         for(int i = 0; i < absentCount; ++i) {
            components.unset((ComponentType)wrapper.readMappedEntity(ComponentTypes.getRegistry()));
         }

         return components;
      }
   }

   public static void write(PacketWrapper<?> wrapper, ItemStack stack, boolean lengthPrefixed) {
      if (!stack.hasComponentPatches()) {
         wrapper.writeShort(0);
      } else {
         write(wrapper, stack.getComponents(), lengthPrefixed);
      }

   }

   public static void write(PacketWrapper<?> wrapper, PatchableComponentMap components, boolean lengthPrefixed) {
      Map<ComponentType<?>, Optional<?>> allPatches = components.getPatches();
      int presentCount = 0;
      int absentCount = 0;

      for(Map.Entry<ComponentType<?>, Optional<?>> patch : allPatches.entrySet()) {
         if (((Optional)patch.getValue()).isPresent()) {
            ++presentCount;
         } else {
            ++absentCount;
         }
      }

      wrapper.writeVarInt(presentCount);
      wrapper.writeVarInt(absentCount);

      for(Map.Entry<ComponentType<?>, Optional<?>> patch : allPatches.entrySet()) {
         if (((Optional)patch.getValue()).isPresent()) {
            wrapper.writeVarInt(((ComponentType)patch.getKey()).getId(wrapper.getServerVersion().toClientVersion()));
            if (lengthPrefixed) {
               Object originalBuffer = wrapper.buffer;
               wrapper.buffer = ByteBufHelper.allocateNewBuffer(originalBuffer);
               ((ComponentType)patch.getKey()).write(wrapper, ((Optional)patch.getValue()).get());
               Object componentBuffer = wrapper.buffer;
               wrapper.buffer = originalBuffer;
               wrapper.writeVarInt(ByteBufHelper.readableBytes(componentBuffer));
               ByteBufHelper.writeBytes(wrapper.buffer, componentBuffer);
               ByteBufHelper.release(componentBuffer);
            } else {
               ((ComponentType)patch.getKey()).write(wrapper, ((Optional)patch.getValue()).get());
            }
         }
      }

      for(Map.Entry<ComponentType<?>, Optional<?>> patch : allPatches.entrySet()) {
         if (!((Optional)patch.getValue()).isPresent()) {
            wrapper.writeVarInt(((ComponentType)patch.getKey()).getId(wrapper.getServerVersion().toClientVersion()));
         }
      }

   }

   public <T> @Nullable T get(ComponentType<T> type) {
      Optional<?> patched = (Optional)this.patches.get(type);
      Object v = patched != null ? patched.orElse((Object)null) : this.base.get(type);
      if (v instanceof ComponentValueRef) {
         v = ((ComponentValueRef)v).resolve(this.registries);
      }

      return (T)v;
   }

   public <T> void set(ComponentType<T> type, Optional<T> value) {
      Object baseVal = this.base.get(type);
      if (baseVal instanceof ComponentValueRef) {
         baseVal = ((ComponentValueRef)baseVal).resolve(this.registries);
      }

      T newVal = (T)value.orElse((Object)null);
      if (Objects.equals(baseVal, newVal)) {
         this.patches.remove(type);
      } else {
         this.patches.put(type, value);
      }

   }

   public boolean has(ComponentType<?> type) {
      Optional<?> patched = (Optional)this.patches.get(type);
      return patched != null ? patched.isPresent() : this.base.containsKey(type);
   }

   public PatchableComponentMap withRegistries(IRegistryHolder registries) {
      return this.registries != registries ? new PatchableComponentMap(this.base, this.patches, this.registries) : this;
   }

   public PatchableComponentMap copy() {
      return new PatchableComponentMap(this.base, new HashMap(this.patches), this.registries);
   }

   /** @deprecated */
   @Deprecated
   public Map<ComponentType<?>, ?> getBase() {
      return this.base;
   }

   /** @deprecated */
   @Deprecated
   public Map<ComponentType<?>, Optional<?>> getPatches() {
      return this.patches;
   }

   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      } else if (!(obj instanceof PatchableComponentMap)) {
         return false;
      } else {
         PatchableComponentMap that = (PatchableComponentMap)obj;
         return !this.base.equals(that.base) ? false : this.patches.equals(that.patches);
      }
   }

   public int hashCode() {
      return Objects.hash(new Object[]{this.base, this.patches});
   }

   public String toString() {
      return "PatchableComponentMap{base=" + this.base + ", patches=" + this.patches + '}';
   }
}
