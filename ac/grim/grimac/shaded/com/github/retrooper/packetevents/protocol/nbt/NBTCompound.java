package ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.nbt;

import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.util.NbtCodecException;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.util.NbtDecoder;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.util.NbtEncoder;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.wrapper.PacketWrapper;
import ac.grim.grimac.shaded.jetbrains.annotations.Contract;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class NBTCompound extends NBT {
   protected final Map<String, NBT> tags = new LinkedHashMap();

   public NBTType<NBTCompound> getType() {
      return NBTType.COMPOUND;
   }

   public boolean isEmpty() {
      return this.tags.isEmpty();
   }

   public boolean contains(String key) {
      return this.tags.containsKey(key);
   }

   public Set<String> getTagNames() {
      return Collections.unmodifiableSet(this.tags.keySet());
   }

   public Map<String, NBT> getTags() {
      return Collections.unmodifiableMap(this.tags);
   }

   public int size() {
      return this.tags.size();
   }

   public NBT getTagOrThrow(String key) throws NbtCodecException {
      NBT tag = this.getTagOrNull(key);
      if (tag == null) {
         throw new NbtCodecException("Tag " + key + " doesn't exist");
      } else {
         return tag;
      }
   }

   public @Nullable NBT getTagOrNull(String key) {
      return (NBT)this.tags.get(key);
   }

   public <T extends NBT> T getTagOfTypeOrThrow(String key, Class<T> type) throws NbtCodecException {
      NBT tag = this.getTagOrThrow(key);
      if (type.isInstance(tag)) {
         return (T)tag;
      } else {
         throw new NbtCodecException(MessageFormat.format("NBT {0} has unexpected type, expected {1}, but got {2}", key, type, tag.getClass()));
      }
   }

   public <T extends NBT> @Nullable T getTagOfTypeOrNull(String key, Class<T> type) {
      NBT tag = this.getTagOrNull(key);
      return (T)(type.isInstance(tag) ? tag : null);
   }

   public <T extends NBT> NBTList<T> getTagListOfTypeOrThrow(String key, Class<T> type) throws NbtCodecException {
      NBTList<? extends NBT> list = (NBTList)this.getTagOfTypeOrThrow(key, NBTList.class);
      if (!type.isAssignableFrom(list.getTagsType().getNBTClass())) {
         throw new NbtCodecException(MessageFormat.format("NBTList {0} tags type has unexpected type, expected {1}, but got {2}", key, type, list.getTagsType().getNBTClass()));
      } else {
         return list;
      }
   }

   public <T extends NBT> @Nullable NBTList<T> getTagListOfTypeOrNull(String key, Class<T> type) {
      NBTList<? extends NBT> list = (NBTList)this.getTagOfTypeOrNull(key, NBTList.class);
      return list != null && type.isAssignableFrom(list.getTagsType().getNBTClass()) ? list : null;
   }

   public NBTCompound getCompoundTagOrThrow(String key) {
      return (NBTCompound)this.getTagOfTypeOrThrow(key, NBTCompound.class);
   }

   public @Nullable NBTCompound getCompoundTagOrNull(String key) {
      return (NBTCompound)this.getTagOfTypeOrNull(key, NBTCompound.class);
   }

   public Number getNumberTagValueOrThrow(String key) {
      return this.getNumberTagOrThrow(key).getAsNumber();
   }

   public @Nullable Number getNumberTagValueOrNull(String key) {
      return this.getNumberTagValueOrDefault(key, (Number)null);
   }

   @Contract("_, !null -> !null")
   public @Nullable Number getNumberTagValueOrDefault(String key, @Nullable Number number) {
      NBTNumber tag = this.getNumberTagOrNull(key);
      return tag != null ? tag.getAsNumber() : number;
   }

   public NBTNumber getNumberTagOrThrow(String key) {
      return (NBTNumber)this.getTagOfTypeOrThrow(key, NBTNumber.class);
   }

   public @Nullable NBTNumber getNumberTagOrNull(String key) {
      return (NBTNumber)this.getTagOfTypeOrNull(key, NBTNumber.class);
   }

   public NBTString getStringTagOrThrow(String key) {
      return (NBTString)this.getTagOfTypeOrThrow(key, NBTString.class);
   }

   public @Nullable NBTString getStringTagOrNull(String key) {
      return (NBTString)this.getTagOfTypeOrNull(key, NBTString.class);
   }

   public NBTList<NBTCompound> getCompoundListTagOrThrow(String key) {
      return this.<NBTCompound>getTagListOfTypeOrThrow(key, NBTCompound.class);
   }

   public @Nullable NBTList<NBTCompound> getCompoundListTagOrNull(String key) {
      return this.<NBTCompound>getTagListOfTypeOrNull(key, NBTCompound.class);
   }

   public NBTList<NBTNumber> getNumberTagListTagOrThrow(String key) {
      return this.<NBTNumber>getTagListOfTypeOrThrow(key, NBTNumber.class);
   }

   public @Nullable NBTList<NBTNumber> getNumberListTagOrNull(String key) {
      return this.<NBTNumber>getTagListOfTypeOrNull(key, NBTNumber.class);
   }

   public NBTList<NBTString> getStringListTagOrThrow(String key) {
      return this.<NBTString>getTagListOfTypeOrThrow(key, NBTString.class);
   }

   public @Nullable NBTList<NBTString> getStringListTagOrNull(String key) {
      return this.<NBTString>getTagListOfTypeOrNull(key, NBTString.class);
   }

   public String getStringTagValueOrThrow(String key) {
      return this.getStringTagOrThrow(key).getValue();
   }

   public @Nullable String getStringTagValueOrNull(String key) {
      NBT tag = this.getTagOrNull(key);
      return tag instanceof NBTString ? ((NBTString)tag).getValue() : null;
   }

   public String getStringTagValueOrDefault(String key, String defaultValue) {
      NBT tag = this.getTagOrNull(key);
      return tag instanceof NBTString ? ((NBTString)tag).getValue() : defaultValue;
   }

   public NBT removeTag(String key) {
      return (NBT)this.tags.remove(key);
   }

   public <T extends NBT> @Nullable T removeTagAndReturnIfType(String key, Class<T> type) {
      NBT tag = this.removeTag(key);
      return (T)(type.isInstance(tag) ? tag : null);
   }

   public <T extends NBT> @Nullable NBTList<T> removeTagAndReturnIfListType(String key, Class<T> type) {
      NBTList<?> list = (NBTList)this.removeTagAndReturnIfType(key, NBTList.class);
      return list != null && type.isAssignableFrom(list.getTagsType().getNBTClass()) ? list : null;
   }

   public void setTag(String key, @Nullable NBT tag) {
      if (tag != null) {
         this.tags.put(key, tag);
      } else {
         this.tags.remove(key);
      }

   }

   public NBTCompound copy() {
      NBTCompound clone = new NBTCompound();

      for(Map.Entry<String, NBT> entry : this.tags.entrySet()) {
         clone.setTag((String)entry.getKey(), ((NBT)entry.getValue()).copy());
      }

      return clone;
   }

   public boolean getBoolean(String string) {
      return this.getBooleanOr(string, false);
   }

   public boolean getBooleanOr(String string, boolean defaultValue) {
      NBTNumber nbtByte = (NBTNumber)this.getTagOfTypeOrNull(string, NBTNumber.class);
      return nbtByte != null ? nbtByte.getAsByte() != 0 : defaultValue;
   }

   public boolean getBooleanOrThrow(String string) {
      return ((NBTNumber)this.getTagOfTypeOrThrow(string, NBTNumber.class)).getAsByte() != 0;
   }

   @Contract("_, _, !null, _ -> !null")
   public <T> @Nullable T getOr(String key, NbtDecoder<T> decoder, @Nullable T def, PacketWrapper<?> wrapper) {
      NBT tag = this.getTagOrNull(key);
      return (T)(tag != null ? decoder.decode(tag, wrapper) : def);
   }

   public <T> @Nullable T getOrSupply(String key, NbtDecoder<T> decoder, Supplier<@Nullable T> def, PacketWrapper<?> wrapper) {
      NBT tag = this.getTagOrNull(key);
      return (T)(tag != null ? decoder.decode(tag, wrapper) : def.get());
   }

   public <T> @Nullable T getOrNull(String key, NbtDecoder<T> decoder, PacketWrapper<?> wrapper) {
      return (T)this.getOr(key, decoder, (Object)null, wrapper);
   }

   public <T> T getOrThrow(String key, NbtDecoder<T> decoder, PacketWrapper<?> wrapper) {
      return decoder.decode(this.getTagOrThrow(key), wrapper);
   }

   @Contract("_, _, !null, _ -> !null")
   public <T> @Nullable List<T> getListOr(String key, NbtDecoder<T> decoder, @Nullable List<T> def, PacketWrapper<?> wrapper) {
      NBT tag = this.getTagOrNull(key);
      if (!(tag instanceof NBTList)) {
         if (tag != null) {
            List<T> list = new ArrayList(1);
            list.add(decoder.decode(tag, wrapper));
            return list;
         } else {
            return def;
         }
      } else {
         List<? extends NBT> tags = ((NBTList)tag).unwrapTags();
         List<T> list = new ArrayList(tags.size());

         for(NBT element : tags) {
            list.add(decoder.decode(element, wrapper));
         }

         return list;
      }
   }

   public <T> @Nullable List<T> getListOrNull(String key, NbtDecoder<T> decoder, PacketWrapper<?> wrapper) {
      return this.<T>getListOr(key, decoder, (List)null, wrapper);
   }

   public <T> List<T> getListOrEmpty(String key, NbtDecoder<T> decoder, PacketWrapper<?> wrapper) {
      return this.<T>getListOr(key, decoder, Collections.emptyList(), wrapper);
   }

   public <T> List<T> getListOrThrow(String key, NbtDecoder<T> decoder, PacketWrapper<?> wrapper) {
      List<T> list = this.<T>getListOrNull(key, decoder, wrapper);
      if (list == null) {
         throw new IllegalStateException(MessageFormat.format("NBT {0} does not exist", key));
      } else {
         return list;
      }
   }

   public <T> void set(String key, T value, NbtEncoder<T> encoder, PacketWrapper<?> wrapper) {
      this.setTag(key, encoder.encode(wrapper, value));
   }

   public <T> void setList(String key, List<T> value, NbtEncoder<T> encoder, PacketWrapper<?> wrapper) {
      if (value.isEmpty()) {
         this.setTag(key, new NBTList(NBTType.END, 0));
      } else {
         int size = value.size();
         List<NBT> tags = new ArrayList(size);

         for(T elem : value) {
            tags.add(encoder.encode(wrapper, elem));
         }

         NBTList<?> list = new NBTList(NBTList.getCommonTagType(tags), size);

         for(NBT tag : tags) {
            list.addTagOrWrap(tag);
         }

         this.setTag(key, list);
      }

   }

   public <T> void setCompactList(String key, List<T> value, NbtEncoder<T> encoder, PacketWrapper<?> wrapper) {
      if (value.size() == 1) {
         this.set(key, value.get(0), encoder, wrapper);
      } else {
         this.setList(key, value, encoder, wrapper);
      }

   }

   public boolean equals(@Nullable Object other) {
      if (other instanceof NBTCompound) {
         return this.isEmpty() && ((NBTCompound)other).isEmpty() ? true : this.tags.equals(((NBTCompound)other).tags);
      } else {
         return false;
      }
   }

   public int hashCode() {
      return this.tags.hashCode();
   }

   public String toString() {
      return "Compound{" + this.tags + "}";
   }
}
