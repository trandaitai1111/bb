package ac.grim.grimac.shaded.com.github.retrooper.packetevents.wrapper.play.server;

import ac.grim.grimac.shaded.com.github.retrooper.packetevents.event.PacketSendEvent;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.manager.server.ServerVersion;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.packettype.PacketType;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.packettype.PacketTypeCommon;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.resources.ResourceLocation;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.wrapper.PacketWrapper;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WrapperPlayServerTags extends PacketWrapper<WrapperPlayServerTags> {
   private Map<ResourceLocation, List<Tag>> tags;

   public WrapperPlayServerTags(PacketSendEvent event) {
      super(event);
   }

   public WrapperPlayServerTags(Map<ResourceLocation, List<Tag>> tags) {
      super((PacketTypeCommon)PacketType.Play.Server.TAGS);
      this.tags = tags;
   }

   public void read() {
      if (this.serverVersion.isNewerThanOrEquals(ServerVersion.V_1_17)) {
         this.tags = this.readMap(PacketWrapper::readIdentifier, (ew) -> ew.readList(Tag::read));
      } else {
         this.tags = new HashMap(4);
         this.tags.put(ResourceLocation.minecraft("block"), this.readList(Tag::read));
         this.tags.put(ResourceLocation.minecraft("item"), this.readList(Tag::read));
         this.tags.put(ResourceLocation.minecraft("fluid"), this.readList(Tag::read));
         if (this.serverVersion.isNewerThanOrEquals(ServerVersion.V_1_14)) {
            this.tags.put(ResourceLocation.minecraft("entity_type"), this.readList(Tag::read));
         }
      }

   }

   public void write() {
      if (this.serverVersion.isNewerThanOrEquals(ServerVersion.V_1_17)) {
         this.writeMap(this.tags, PacketWrapper::writeIdentifier, (ew, tags) -> ew.writeList(tags, Tag::write));
      } else {
         this.writeList((List)this.tags.get(ResourceLocation.minecraft("block")), Tag::write);
         this.writeList((List)this.tags.get(ResourceLocation.minecraft("item")), Tag::write);
         this.writeList((List)this.tags.get(ResourceLocation.minecraft("fluid")), Tag::write);
         if (this.serverVersion.isNewerThanOrEquals(ServerVersion.V_1_14)) {
            this.writeList((List)this.tags.get(ResourceLocation.minecraft("entity_type")), Tag::write);
         }
      }

   }

   public void copy(WrapperPlayServerTags wrapper) {
      this.tags = wrapper.tags;
   }

   public Map<ResourceLocation, List<Tag>> getTagMap() {
      return this.tags;
   }

   public void setTagMap(Map<ResourceLocation, List<Tag>> tags) {
      this.tags = tags;
   }

   /** @deprecated */
   @Deprecated
   public Map<String, List<Tag>> getTags() {
      if (this.tags == null) {
         return null;
      } else {
         Map<String, List<Tag>> tags = new HashMap(this.tags.size());

         for(Map.Entry<ResourceLocation, List<Tag>> entry : this.tags.entrySet()) {
            tags.put(((ResourceLocation)entry.getKey()).toString(), (List)entry.getValue());
         }

         return Collections.unmodifiableMap(tags);
      }
   }

   /** @deprecated */
   @Deprecated
   public void setTags(HashMap<String, List<Tag>> tags) {
      if (tags == null) {
         this.tags = null;
      } else {
         this.tags = new HashMap(tags.size());

         for(Map.Entry<String, List<Tag>> entry : tags.entrySet()) {
            this.tags.put(new ResourceLocation((String)entry.getKey()), (List)entry.getValue());
         }
      }

   }

   public static class Tag {
      private ResourceLocation key;
      private List<Integer> values;

      public Tag(String name, List<Integer> values) {
         this(new ResourceLocation(name), values);
      }

      public Tag(ResourceLocation key, List<Integer> values) {
         this.key = key;
         this.values = values;
      }

      public static Tag read(PacketWrapper<?> wrapper) {
         ResourceLocation tagName = wrapper.readIdentifier();
         List<Integer> values = wrapper.<Integer>readList(PacketWrapper::readVarInt);
         return new Tag(tagName, values);
      }

      public static void write(PacketWrapper<?> wrapper, Tag tag) {
         wrapper.writeIdentifier(tag.key);
         wrapper.writeList(tag.values, PacketWrapper::writeVarInt);
      }

      public String getName() {
         return this.key.toString();
      }

      public void setName(String name) {
         this.key = new ResourceLocation(name);
      }

      public ResourceLocation getKey() {
         return this.key;
      }

      public void setKey(ResourceLocation key) {
         this.key = key;
      }

      public List<Integer> getValues() {
         return this.values;
      }

      public void setValues(List<Integer> values) {
         this.values = values;
      }
   }
}
