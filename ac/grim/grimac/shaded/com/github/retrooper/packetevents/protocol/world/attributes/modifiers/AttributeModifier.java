package ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.world.attributes.modifiers;

import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.color.AlphaColor;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.color.Color;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.util.CodecNameable;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.util.NbtCodec;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.util.NbtCodecs;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.world.attributes.EnvironmentAttribute;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.util.MapUtil;
import java.util.AbstractMap;
import java.util.Map;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface AttributeModifier<T, A> {
   Map<Operation, AttributeModifier<Boolean, ?>> BOOLEAN_LIBRARY = MapUtil.<Operation, AttributeModifier<Boolean, ?>>createMap(new AbstractMap.SimpleEntry(AttributeModifier.Operation.AND, BooleanModifier.AND), new AbstractMap.SimpleEntry(AttributeModifier.Operation.NAND, BooleanModifier.NAND), new AbstractMap.SimpleEntry(AttributeModifier.Operation.OR, BooleanModifier.OR), new AbstractMap.SimpleEntry(AttributeModifier.Operation.NOR, BooleanModifier.NOR), new AbstractMap.SimpleEntry(AttributeModifier.Operation.XOR, BooleanModifier.XOR), new AbstractMap.SimpleEntry(AttributeModifier.Operation.XNOR, BooleanModifier.XNOR));
   Map<Operation, AttributeModifier<Float, ?>> FLOAT_LIBRARY = MapUtil.<Operation, AttributeModifier<Float, ?>>createMap(new AbstractMap.SimpleEntry(AttributeModifier.Operation.ALPHA_BLEND, FloatModifier.ALPHA_BLEND), new AbstractMap.SimpleEntry(AttributeModifier.Operation.ADD, FloatModifier.ADD), new AbstractMap.SimpleEntry(AttributeModifier.Operation.SUBTRACT, FloatModifier.SUBTRACT), new AbstractMap.SimpleEntry(AttributeModifier.Operation.MULTIPLY, FloatModifier.MULTIPLY), new AbstractMap.SimpleEntry(AttributeModifier.Operation.MINIMUM, FloatModifier.MINIMUM), new AbstractMap.SimpleEntry(AttributeModifier.Operation.MAXIMUM, FloatModifier.MAXIMUM));
   Map<Operation, AttributeModifier<Color, ?>> RGB_COLOR_LIBRARY = MapUtil.<Operation, AttributeModifier<Color, ?>>createMap(new AbstractMap.SimpleEntry(AttributeModifier.Operation.ALPHA_BLEND, ColorModifier.ALPHA_BLEND), new AbstractMap.SimpleEntry(AttributeModifier.Operation.ADD, ColorModifier.ADD), new AbstractMap.SimpleEntry(AttributeModifier.Operation.SUBTRACT, ColorModifier.SUBTRACT), new AbstractMap.SimpleEntry(AttributeModifier.Operation.MULTIPLY, ColorModifier.MULTIPLY), new AbstractMap.SimpleEntry(AttributeModifier.Operation.BLEND_TO_GRAY, ColorModifier.BLEND_TO_GRAY));
   Map<Operation, AttributeModifier<AlphaColor, ?>> ARGB_COLOR_LIBRARY = MapUtil.<Operation, AttributeModifier<AlphaColor, ?>>createMap(new AbstractMap.SimpleEntry(AttributeModifier.Operation.ALPHA_BLEND, AlphaColorModifier.ALPHA_BLEND), new AbstractMap.SimpleEntry(AttributeModifier.Operation.ADD, AlphaColorModifier.ADD), new AbstractMap.SimpleEntry(AttributeModifier.Operation.SUBTRACT, AlphaColorModifier.SUBTRACT), new AbstractMap.SimpleEntry(AttributeModifier.Operation.MULTIPLY, AlphaColorModifier.MULTIPLY), new AbstractMap.SimpleEntry(AttributeModifier.Operation.BLEND_TO_GRAY, AlphaColorModifier.BLEND_TO_GRAY));
   Map<Operation, AttributeModifier<Integer, ?>> INTEGER_LIBRARY = MapUtil.<Operation, AttributeModifier<Integer, ?>>createMap(new AbstractMap.SimpleEntry(AttributeModifier.Operation.ADD, IntegerModifier.ADD), new AbstractMap.SimpleEntry(AttributeModifier.Operation.SUBTRACT, IntegerModifier.SUBTRACT), new AbstractMap.SimpleEntry(AttributeModifier.Operation.MULTIPLY, IntegerModifier.MULTIPLY), new AbstractMap.SimpleEntry(AttributeModifier.Operation.MINIMUM, IntegerModifier.MINIMUM), new AbstractMap.SimpleEntry(AttributeModifier.Operation.MAXIMUM, IntegerModifier.MAXIMUM));

   static <T> AttributeModifier<T, T> override() {
      return AttributeModifier.OverrideModifier.INSTANCE;
   }

   T apply(T value, A arg);

   NbtCodec<A> argumentCodec(EnvironmentAttribute<T> attribute);

   public static enum Operation implements CodecNameable {
      OVERRIDE("override"),
      ALPHA_BLEND("alpha_blend"),
      ADD("add"),
      SUBTRACT("subtract"),
      MULTIPLY("multiply"),
      BLEND_TO_GRAY("blend_to_gray"),
      MINIMUM("minimum"),
      MAXIMUM("maximum"),
      AND("and"),
      NAND("nand"),
      OR("or"),
      NOR("nor"),
      XOR("xor"),
      XNOR("xnor");

      public static final NbtCodec<Operation> CODEC = NbtCodecs.<Operation>forEnum(values());
      private final String name;

      private Operation(String name) {
         this.name = name;
      }

      public String getCodecName() {
         return this.name;
      }

      // $FF: synthetic method
      private static Operation[] $values() {
         return new Operation[]{OVERRIDE, ALPHA_BLEND, ADD, SUBTRACT, MULTIPLY, BLEND_TO_GRAY, MINIMUM, MAXIMUM, AND, NAND, OR, NOR, XOR, XNOR};
      }
   }

   public static final class OverrideModifier<T> implements AttributeModifier<T, T> {
      private static final OverrideModifier<?> INSTANCE = new OverrideModifier();

      public T apply(T value, T arg) {
         return arg;
      }

      public NbtCodec<T> argumentCodec(EnvironmentAttribute<T> attribute) {
         return attribute.getType().getValueCodec();
      }
   }
}
