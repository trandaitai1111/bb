package ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.component.builtin.item;

import ac.grim.grimac.shaded.com.github.retrooper.packetevents.manager.server.ServerVersion;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.component.predicates.ComponentMatchers;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.mapper.MappedEntitySet;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.nbt.NBTCompound;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.world.states.type.StateType;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.world.states.type.StateTypes;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.wrapper.PacketWrapper;
import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ItemAdventurePredicate {
   private List<BlockPredicate> predicates;
   @ApiStatus.Obsolete
   private boolean showInTooltip;

   public ItemAdventurePredicate(List<BlockPredicate> predicates) {
      this(predicates, true);
   }

   @ApiStatus.Obsolete
   public ItemAdventurePredicate(List<BlockPredicate> predicates, boolean showInTooltip) {
      this.predicates = predicates;
      this.showInTooltip = showInTooltip;
   }

   public static ItemAdventurePredicate read(PacketWrapper<?> wrapper) {
      List<BlockPredicate> predicates = wrapper.<BlockPredicate>readList(BlockPredicate::read);
      boolean showInTooltip = wrapper.getServerVersion().isNewerThanOrEquals(ServerVersion.V_1_21_5) || wrapper.readBoolean();
      return new ItemAdventurePredicate(predicates, showInTooltip);
   }

   public static void write(PacketWrapper<?> wrapper, ItemAdventurePredicate predicate) {
      wrapper.writeList(predicate.predicates, BlockPredicate::write);
      if (wrapper.getServerVersion().isOlderThan(ServerVersion.V_1_21_5)) {
         wrapper.writeBoolean(predicate.showInTooltip);
      }

   }

   public void addPredicate(BlockPredicate predicate) {
      this.predicates.add(predicate);
   }

   public List<BlockPredicate> getPredicates() {
      return this.predicates;
   }

   public void setPredicates(List<BlockPredicate> predicates) {
      this.predicates = predicates;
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
      } else if (!(obj instanceof ItemAdventurePredicate)) {
         return false;
      } else {
         ItemAdventurePredicate that = (ItemAdventurePredicate)obj;
         return this.showInTooltip != that.showInTooltip ? false : this.predicates.equals(that.predicates);
      }
   }

   public int hashCode() {
      return Objects.hash(new Object[]{this.predicates, this.showInTooltip});
   }

   public static class BlockPredicate {
      private @Nullable MappedEntitySet<StateType.Mapped> blocks;
      private @Nullable List<PropertyMatcher> properties;
      private @Nullable NBTCompound nbt;
      private ComponentMatchers matchers;

      public BlockPredicate(@Nullable MappedEntitySet<StateType.Mapped> blocks, @Nullable List<PropertyMatcher> properties, @Nullable NBTCompound nbt) {
         this(blocks, properties, nbt, new ComponentMatchers());
      }

      public BlockPredicate(@Nullable MappedEntitySet<StateType.Mapped> blocks, @Nullable List<PropertyMatcher> properties, @Nullable NBTCompound nbt, ComponentMatchers matchers) {
         this.blocks = blocks;
         this.properties = properties;
         this.nbt = nbt;
         this.matchers = matchers;
      }

      public static BlockPredicate read(PacketWrapper<?> wrapper) {
         MappedEntitySet<StateType.Mapped> blocks = (MappedEntitySet)wrapper.readOptional((ew) -> MappedEntitySet.read(ew, StateTypes.getRegistry()));
         List<PropertyMatcher> properties = (List)wrapper.readOptional((ew) -> wrapper.readList(PropertyMatcher::read));
         NBTCompound nbt = (NBTCompound)wrapper.readOptional(PacketWrapper::readNBT);
         ComponentMatchers matchers = wrapper.getServerVersion().isNewerThanOrEquals(ServerVersion.V_1_21_5) ? ComponentMatchers.read(wrapper) : new ComponentMatchers();
         return new BlockPredicate(blocks, properties, nbt, matchers);
      }

      public static void write(PacketWrapper<?> wrapper, BlockPredicate predicate) {
         wrapper.writeOptional(predicate.blocks, MappedEntitySet::write);
         wrapper.writeOptional(predicate.properties, (ew, val) -> ew.writeList(val, PropertyMatcher::write));
         wrapper.writeOptional(predicate.nbt, PacketWrapper::writeNBT);
         if (wrapper.getServerVersion().isNewerThanOrEquals(ServerVersion.V_1_21_5)) {
            ComponentMatchers.write(wrapper, predicate.matchers);
         }

      }

      public @Nullable MappedEntitySet<StateType.Mapped> getBlocks() {
         return this.blocks;
      }

      public void setBlocks(@Nullable MappedEntitySet<StateType.Mapped> blocks) {
         this.blocks = blocks;
      }

      public void addProperty(PropertyMatcher propertyMatcher) {
         if (this.properties == null) {
            this.properties = new ArrayList(4);
         }

         this.properties.add(propertyMatcher);
      }

      public @Nullable List<PropertyMatcher> getProperties() {
         return this.properties;
      }

      public void setProperties(@Nullable List<PropertyMatcher> properties) {
         this.properties = properties;
      }

      public @Nullable NBTCompound getNbt() {
         return this.nbt;
      }

      public void setNbt(@Nullable NBTCompound nbt) {
         this.nbt = nbt;
      }

      public ComponentMatchers getMatchers() {
         return this.matchers;
      }

      public void setMatchers(ComponentMatchers matchers) {
         this.matchers = matchers;
      }

      public boolean equals(Object obj) {
         if (this == obj) {
            return true;
         } else if (!(obj instanceof BlockPredicate)) {
            return false;
         } else {
            BlockPredicate that = (BlockPredicate)obj;
            if (!Objects.equals(this.blocks, that.blocks)) {
               return false;
            } else if (!Objects.equals(this.properties, that.properties)) {
               return false;
            } else {
               return !Objects.equals(this.nbt, that.nbt) ? false : this.matchers.equals(that.matchers);
            }
         }
      }

      public int hashCode() {
         return Objects.hash(new Object[]{this.blocks, this.properties, this.nbt, this.matchers});
      }
   }

   public static class PropertyMatcher {
      private String name;
      private ValueMatcher matcher;

      public PropertyMatcher(String name, ValueMatcher matcher) {
         this.name = name;
         this.matcher = matcher;
      }

      public static PropertyMatcher read(PacketWrapper<?> wrapper) {
         String name = wrapper.readString();
         ValueMatcher matcher = ItemAdventurePredicate.ValueMatcher.read(wrapper);
         return new PropertyMatcher(name, matcher);
      }

      public static void write(PacketWrapper<?> wrapper, PropertyMatcher matcher) {
         wrapper.writeString(matcher.name);
         ItemAdventurePredicate.ValueMatcher.write(wrapper, matcher.matcher);
      }

      public String getName() {
         return this.name;
      }

      public void setName(String name) {
         this.name = name;
      }

      public ValueMatcher getMatcher() {
         return this.matcher;
      }

      public void setMatcher(ValueMatcher matcher) {
         this.matcher = matcher;
      }

      public boolean equals(Object obj) {
         if (this == obj) {
            return true;
         } else if (!(obj instanceof PropertyMatcher)) {
            return false;
         } else {
            PropertyMatcher that = (PropertyMatcher)obj;
            return !this.name.equals(that.name) ? false : this.matcher.equals(that.matcher);
         }
      }

      public int hashCode() {
         return Objects.hash(new Object[]{this.name, this.matcher});
      }
   }

   public interface ValueMatcher {
      static ValueMatcher read(PacketWrapper<?> wrapper) {
         return (ValueMatcher)(wrapper.readBoolean() ? ItemAdventurePredicate.ExactValueMatcher.read(wrapper) : ItemAdventurePredicate.RangedValueMatcher.read(wrapper));
      }

      static void write(PacketWrapper<?> wrapper, ValueMatcher matcher) {
         if (matcher instanceof ExactValueMatcher) {
            wrapper.writeBoolean(true);
            ItemAdventurePredicate.ExactValueMatcher.write(wrapper, (ExactValueMatcher)matcher);
         } else {
            if (!(matcher instanceof RangedValueMatcher)) {
               throw new IllegalArgumentException("Illegal matcher implementation: " + matcher);
            }

            wrapper.writeBoolean(false);
            ItemAdventurePredicate.RangedValueMatcher.write(wrapper, (RangedValueMatcher)matcher);
         }

      }
   }

   public static class ExactValueMatcher implements ValueMatcher {
      private String value;

      public ExactValueMatcher(String value) {
         this.value = value;
      }

      public static ExactValueMatcher read(PacketWrapper<?> wrapper) {
         return new ExactValueMatcher(wrapper.readString());
      }

      public static void write(PacketWrapper<?> wrapper, ExactValueMatcher matcher) {
         wrapper.writeString(matcher.value);
      }

      public String getValue() {
         return this.value;
      }

      public void setValue(String value) {
         this.value = value;
      }

      public boolean equals(Object obj) {
         if (this == obj) {
            return true;
         } else if (!(obj instanceof ExactValueMatcher)) {
            return false;
         } else {
            ExactValueMatcher that = (ExactValueMatcher)obj;
            return this.value.equals(that.value);
         }
      }

      public int hashCode() {
         return Objects.hashCode(this.value);
      }
   }

   public static class RangedValueMatcher implements ValueMatcher {
      private @Nullable String minValue;
      private @Nullable String maxValue;

      public RangedValueMatcher(@Nullable String minValue, @Nullable String maxValue) {
         this.minValue = minValue;
         this.maxValue = maxValue;
      }

      public static RangedValueMatcher read(PacketWrapper<?> wrapper) {
         String minValue = (String)wrapper.readOptional(PacketWrapper::readString);
         String maxValue = (String)wrapper.readOptional(PacketWrapper::readString);
         return new RangedValueMatcher(minValue, maxValue);
      }

      public static void write(PacketWrapper<?> wrapper, RangedValueMatcher matcher) {
         wrapper.writeOptional(matcher.minValue, PacketWrapper::writeString);
         wrapper.writeOptional(matcher.maxValue, PacketWrapper::writeString);
      }

      public @Nullable String getMinValue() {
         return this.minValue;
      }

      public void setMinValue(@Nullable String minValue) {
         this.minValue = minValue;
      }

      public @Nullable String getMaxValue() {
         return this.maxValue;
      }

      public void setMaxValue(@Nullable String maxValue) {
         this.maxValue = maxValue;
      }

      public boolean equals(Object obj) {
         if (this == obj) {
            return true;
         } else if (!(obj instanceof RangedValueMatcher)) {
            return false;
         } else {
            RangedValueMatcher that = (RangedValueMatcher)obj;
            return !Objects.equals(this.minValue, that.minValue) ? false : Objects.equals(this.maxValue, that.maxValue);
         }
      }

      public int hashCode() {
         return Objects.hash(new Object[]{this.minValue, this.maxValue});
      }
   }
}
