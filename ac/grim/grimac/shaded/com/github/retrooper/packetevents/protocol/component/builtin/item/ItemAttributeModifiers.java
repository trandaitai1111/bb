package ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.component.builtin.item;

import ac.grim.grimac.shaded.com.github.retrooper.packetevents.manager.server.ServerVersion;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.attribute.Attribute;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.attribute.AttributeDisplay;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.attribute.AttributeOperation;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.attribute.Attributes;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.attribute.DefaultAttributeDisplay;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.resources.ResourceLocation;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.wrapper.PacketWrapper;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerUpdateAttributes;
import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.kyori.adventure.util.Index;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class ItemAttributeModifiers {
   public static final ItemAttributeModifiers EMPTY = new ItemAttributeModifiers(Collections.emptyList(), true) {
      public void setModifiers(List<ModifierEntry> modifiers) {
         throw new UnsupportedOperationException();
      }

      public void setShowInTooltip(boolean showInTooltip) {
         throw new UnsupportedOperationException();
      }
   };
   private List<ModifierEntry> modifiers;
   @ApiStatus.Obsolete
   private boolean showInTooltip;

   public ItemAttributeModifiers(List<ModifierEntry> modifiers) {
      this(modifiers, true);
   }

   @ApiStatus.Obsolete
   public ItemAttributeModifiers(List<ModifierEntry> modifiers, boolean showInTooltip) {
      this.modifiers = modifiers;
      this.showInTooltip = showInTooltip;
   }

   public static ItemAttributeModifiers read(PacketWrapper<?> wrapper) {
      List<ModifierEntry> modifiers = wrapper.<ModifierEntry>readList(ModifierEntry::read);
      boolean showInTooltip = wrapper.getServerVersion().isNewerThanOrEquals(ServerVersion.V_1_21_5) || wrapper.readBoolean();
      return new ItemAttributeModifiers(modifiers, showInTooltip);
   }

   public static void write(PacketWrapper<?> wrapper, ItemAttributeModifiers modifiers) {
      wrapper.writeList(modifiers.modifiers, ModifierEntry::write);
      if (wrapper.getServerVersion().isOlderThan(ServerVersion.V_1_21_5)) {
         wrapper.writeBoolean(modifiers.showInTooltip);
      }

   }

   public void addModifier(ModifierEntry modifier) {
      this.modifiers.add(modifier);
   }

   public List<ModifierEntry> getModifiers() {
      return this.modifiers;
   }

   public void setModifiers(List<ModifierEntry> modifiers) {
      this.modifiers = modifiers;
   }

   @ApiStatus.Obsolete
   public boolean isShowInTooltip() {
      return this.showInTooltip;
   }

   @ApiStatus.Obsolete
   public void setShowInTooltip(boolean showInTooltip) {
      this.showInTooltip = showInTooltip;
   }

   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      } else if (!(obj instanceof ItemAttributeModifiers)) {
         return false;
      } else {
         ItemAttributeModifiers that = (ItemAttributeModifiers)obj;
         return this.showInTooltip != that.showInTooltip ? false : this.modifiers.equals(that.modifiers);
      }
   }

   public int hashCode() {
      return Objects.hash(new Object[]{this.modifiers, this.showInTooltip});
   }

   public String toString() {
      return "ItemAttributeModifiers{modifiers=" + this.modifiers + ", showInTooltip=" + this.showInTooltip + '}';
   }

   public static class ModifierEntry {
      private Attribute attribute;
      private Modifier modifier;
      private EquipmentSlotGroup slotGroup;
      private AttributeDisplay display;

      @ApiStatus.Obsolete
      public ModifierEntry(Attribute attribute, Modifier modifier, EquipmentSlotGroup slotGroup) {
         this(attribute, modifier, slotGroup, DefaultAttributeDisplay.INSTANCE);
      }

      public ModifierEntry(Attribute attribute, Modifier modifier, EquipmentSlotGroup slotGroup, AttributeDisplay display) {
         this.attribute = attribute;
         this.modifier = modifier;
         this.slotGroup = slotGroup;
         this.display = display;
      }

      public static ModifierEntry read(PacketWrapper<?> wrapper) {
         Attribute attribute = (Attribute)wrapper.readMappedEntity(Attributes::getById);
         Modifier modifier = ItemAttributeModifiers.Modifier.read(wrapper);
         EquipmentSlotGroup slot = (EquipmentSlotGroup)wrapper.readEnum(ItemAttributeModifiers.EquipmentSlotGroup.values());
         AttributeDisplay display = (AttributeDisplay)(wrapper.getServerVersion().isNewerThanOrEquals(ServerVersion.V_1_21_6) ? AttributeDisplay.read(wrapper) : DefaultAttributeDisplay.INSTANCE);
         return new ModifierEntry(attribute, modifier, slot, display);
      }

      public static void write(PacketWrapper<?> wrapper, ModifierEntry entry) {
         wrapper.writeMappedEntity(entry.attribute);
         ItemAttributeModifiers.Modifier.write(wrapper, entry.modifier);
         wrapper.writeEnum(entry.slotGroup);
         if (wrapper.getServerVersion().isNewerThanOrEquals(ServerVersion.V_1_21_6)) {
            AttributeDisplay.write(wrapper, entry.display);
         }

      }

      public Attribute getAttribute() {
         return this.attribute;
      }

      public void setAttribute(Attribute attribute) {
         this.attribute = attribute;
      }

      public Modifier getModifier() {
         return this.modifier;
      }

      public void setModifier(Modifier modifier) {
         this.modifier = modifier;
      }

      public EquipmentSlotGroup getSlotGroup() {
         return this.slotGroup;
      }

      public void setSlotGroup(EquipmentSlotGroup slotGroup) {
         this.slotGroup = slotGroup;
      }

      public boolean equals(Object obj) {
         if (this == obj) {
            return true;
         } else if (!(obj instanceof ModifierEntry)) {
            return false;
         } else {
            ModifierEntry that = (ModifierEntry)obj;
            if (!this.attribute.equals(that.attribute)) {
               return false;
            } else if (!this.modifier.equals(that.modifier)) {
               return false;
            } else {
               return this.slotGroup == that.slotGroup;
            }
         }
      }

      public int hashCode() {
         return Objects.hash(new Object[]{this.attribute, this.modifier, this.slotGroup});
      }

      public String toString() {
         return "ModifierEntry{attribute=" + this.attribute + ", modifier=" + this.modifier + ", slotGroup=" + this.slotGroup + '}';
      }
   }

   public static class Modifier {
      private UUID id;
      private String name;
      private double value;
      private AttributeOperation operation;

      public Modifier(ResourceLocation name, double value, AttributeOperation operation) {
         this(WrapperPlayServerUpdateAttributes.PropertyModifier.generateSemiUniqueId(name), name.toString(), value, operation);
      }

      @ApiStatus.Obsolete
      public Modifier(UUID id, String name, double value, AttributeOperation operation) {
         this.id = id;
         this.name = name;
         this.value = value;
         this.operation = operation;
      }

      public static Modifier read(PacketWrapper<?> wrapper) {
         UUID id;
         String name;
         if (wrapper.getServerVersion().isNewerThanOrEquals(ServerVersion.V_1_21)) {
            ResourceLocation nameKey = wrapper.readIdentifier();
            name = nameKey.toString();
            id = WrapperPlayServerUpdateAttributes.PropertyModifier.generateSemiUniqueId(nameKey);
         } else {
            id = wrapper.readUUID();
            name = wrapper.readString();
         }

         double value = wrapper.readDouble();
         AttributeOperation operation = (AttributeOperation)wrapper.readEnum(AttributeOperation.values());
         return new Modifier(id, name, value, operation);
      }

      public static void write(PacketWrapper<?> wrapper, Modifier modifier) {
         if (wrapper.getServerVersion().isNewerThanOrEquals(ServerVersion.V_1_21)) {
            wrapper.writeIdentifier(new ResourceLocation(modifier.name));
         } else {
            wrapper.writeUUID(modifier.id);
            wrapper.writeString(modifier.name);
         }

         wrapper.writeDouble(modifier.value);
         wrapper.writeEnum(modifier.operation);
      }

      public ResourceLocation getNameKey() {
         return new ResourceLocation(this.name);
      }

      public void setNameKey(ResourceLocation nameKey) {
         this.name = nameKey.toString();
      }

      @ApiStatus.Obsolete
      public UUID getId() {
         return this.id;
      }

      @ApiStatus.Obsolete
      public void setId(UUID id) {
         this.id = id;
      }

      @ApiStatus.Obsolete
      public String getName() {
         return this.name;
      }

      @ApiStatus.Obsolete
      public void setName(String name) {
         this.name = name;
      }

      public double getValue() {
         return this.value;
      }

      public void setValue(double value) {
         this.value = value;
      }

      public AttributeOperation getOperation() {
         return this.operation;
      }

      public void setOperation(AttributeOperation operation) {
         this.operation = operation;
      }

      public boolean equals(Object obj) {
         if (this == obj) {
            return true;
         } else if (!(obj instanceof Modifier)) {
            return false;
         } else {
            Modifier modifier = (Modifier)obj;
            if (Double.compare(modifier.value, this.value) != 0) {
               return false;
            } else if (!this.id.equals(modifier.id)) {
               return false;
            } else if (!this.name.equals(modifier.name)) {
               return false;
            } else {
               return this.operation == modifier.operation;
            }
         }
      }

      public int hashCode() {
         return Objects.hash(new Object[]{this.id, this.name, this.value, this.operation});
      }

      public String toString() {
         return "Modifier{id=" + this.id + ", name='" + this.name + '\'' + ", value=" + this.value + ", operation=" + this.operation + '}';
      }
   }

   public static enum EquipmentSlotGroup {
      ANY("any"),
      MAINHAND("mainhand"),
      OFFHAND("offhand"),
      HAND("hand"),
      FEET("feet"),
      LEGS("legs"),
      CHEST("chest"),
      HEAD("head"),
      ARMOR("armor"),
      BODY("body"),
      SADDLE("saddle");

      public static final Index<String, EquipmentSlotGroup> ID_INDEX = Index.create(EquipmentSlotGroup.class, EquipmentSlotGroup::getId);
      private final String id;

      private EquipmentSlotGroup(String id) {
         this.id = id;
      }

      public String getId() {
         return this.id;
      }

      // $FF: synthetic method
      private static EquipmentSlotGroup[] $values() {
         return new EquipmentSlotGroup[]{ANY, MAINHAND, OFFHAND, HAND, FEET, LEGS, CHEST, HEAD, ARMOR, BODY, SADDLE};
      }
   }
}
