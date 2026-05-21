package ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.chat;

import ac.grim.grimac.shaded.com.github.retrooper.packetevents.manager.server.ServerVersion;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.mapper.AbstractMappedEntity;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.player.ClientVersion;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.resources.ResourceLocation;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.util.mappings.TypesBuilderData;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.util.mappings.VersionedRegistry;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.wrapper.PacketWrapper;
import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Function;
import org.jspecify.annotations.NullMarked;

@NullMarked
public final class Parsers {
   private static final VersionedRegistry<Parser> REGISTRY = new VersionedRegistry<Parser>("command_argument_type");
   public static final Parser BRIGADIER_BOOL = define("brigadier:bool", (Reader)null, (Writer)null);
   public static final Parser BRIGADIER_FLOAT = define("brigadier:float", (packetWrapper) -> {
      byte flags = packetWrapper.readByte();
      float min = (flags & 1) != 0 ? packetWrapper.readFloat() : -Float.MAX_VALUE;
      float max = (flags & 2) != 0 ? packetWrapper.readFloat() : Float.MAX_VALUE;
      return Arrays.asList(flags, min, max);
   }, (packetWrapper, properties) -> {
      byte flags = (Byte)properties.get(0);
      packetWrapper.writeByte(flags);
      if ((flags & 1) != 0) {
         packetWrapper.writeFloat((Float)properties.get(1));
      }

      if ((flags & 2) != 0) {
         packetWrapper.writeFloat((Float)properties.get(2));
      }

   });
   public static final Parser BRIGADIER_DOUBLE = define("brigadier:double", (packetWrapper) -> {
      byte flags = packetWrapper.readByte();
      double min = (flags & 1) != 0 ? packetWrapper.readDouble() : -Double.MAX_VALUE;
      double max = (flags & 2) != 0 ? packetWrapper.readDouble() : Double.MAX_VALUE;
      return Arrays.asList(flags, min, max);
   }, (packetWrapper, properties) -> {
      byte flags = (Byte)properties.get(0);
      packetWrapper.writeByte(flags);
      if ((flags & 1) != 0) {
         packetWrapper.writeDouble((Double)properties.get(1));
      }

      if ((flags & 2) != 0) {
         packetWrapper.writeDouble((Double)properties.get(2));
      }

   });
   public static final Parser BRIGADIER_INTEGER = define("brigadier:integer", (packetWrapper) -> {
      byte flags = packetWrapper.readByte();
      int min = (flags & 1) != 0 ? packetWrapper.readInt() : Integer.MIN_VALUE;
      int max = (flags & 2) != 0 ? packetWrapper.readInt() : Integer.MAX_VALUE;
      return Arrays.asList(flags, min, max);
   }, (packetWrapper, properties) -> {
      byte flags = (Byte)properties.get(0);
      packetWrapper.writeByte(flags);
      if ((flags & 1) != 0) {
         packetWrapper.writeInt((Integer)properties.get(1));
      }

      if ((flags & 2) != 0) {
         packetWrapper.writeInt((Integer)properties.get(2));
      }

   });
   public static final Parser BRIGADIER_LONG = define("brigadier:long", (packetWrapper) -> {
      byte flags = packetWrapper.readByte();
      long min = (flags & 1) != 0 ? packetWrapper.readLong() : Long.MIN_VALUE;
      long max = (flags & 2) != 0 ? packetWrapper.readLong() : Long.MAX_VALUE;
      return Arrays.asList(flags, min, max);
   }, (packetWrapper, properties) -> {
      byte flags = (Byte)properties.get(0);
      packetWrapper.writeByte(flags);
      if ((flags & 1) != 0) {
         packetWrapper.writeLong((Long)properties.get(1));
      }

      if ((flags & 2) != 0) {
         packetWrapper.writeLong((Long)properties.get(2));
      }

   });
   public static final Parser BRIGADIER_STRING = define("brigadier:string", (packetWrapper) -> Collections.singletonList(packetWrapper.readVarInt()), (packetWrapper, properties) -> packetWrapper.writeVarInt((Integer)properties.get(0)));
   public static final Parser ENTITY = define("entity", (packetWrapper) -> Collections.singletonList(packetWrapper.readByte()), (packetWrapper, properties) -> packetWrapper.writeByte(((Byte)properties.get(0)).intValue()));
   public static final Parser GAME_PROFILE = define("game_profile", (Reader)null, (Writer)null);
   public static final Parser BLOCK_POS = define("block_pos", (Reader)null, (Writer)null);
   public static final Parser COLUMN_POS = define("column_pos", (Reader)null, (Writer)null);
   public static final Parser VEC3 = define("vec3", (Reader)null, (Writer)null);
   public static final Parser VEC2 = define("vec2", (Reader)null, (Writer)null);
   public static final Parser BLOCK_STATE = define("block_state", (Reader)null, (Writer)null);
   public static final Parser BLOCK_PREDICATE = define("block_predicate", (Reader)null, (Writer)null);
   public static final Parser ITEM_STACK = define("item_stack", (Reader)null, (Writer)null);
   public static final Parser ITEM_PREDICATE = define("item_predicate", (Reader)null, (Writer)null);
   public static final Parser COLOR = define("color", (Reader)null, (Writer)null);
   public static final Parser COMPONENT = define("component", (Reader)null, (Writer)null);
   public static final Parser STYLE = define("style", (Reader)null, (Writer)null);
   public static final Parser MESSAGE = define("message", (Reader)null, (Writer)null);
   public static final Parser NBT_COMPOUND_TAG = define("nbt_compound_tag", (Reader)null, (Writer)null);
   @ApiStatus.Obsolete
   public static final Parser NBT = define("nbt", (Reader)null, (Writer)null);
   public static final Parser NBT_TAG = define("nbt_tag", (Reader)null, (Writer)null);
   public static final Parser NBT_PATH = define("nbt_path", (Reader)null, (Writer)null);
   public static final Parser OBJECTIVE = define("objective", (Reader)null, (Writer)null);
   public static final Parser OBJECTIVE_CRITERIA = define("objective_criteria", (Reader)null, (Writer)null);
   public static final Parser OPERATION = define("operation", (Reader)null, (Writer)null);
   public static final Parser PARTICLE = define("particle", (Reader)null, (Writer)null);
   public static final Parser ANGLE = define("angle", (Reader)null, (Writer)null);
   public static final Parser ROTATION = define("rotation", (Reader)null, (Writer)null);
   public static final Parser SCOREBOARD_SLOT = define("scoreboard_slot", (Reader)null, (Writer)null);
   public static final Parser SCORE_HOLDER = define("score_holder", (packetWrapper) -> Collections.singletonList(packetWrapper.readByte()), (packetWrapper, properties) -> packetWrapper.writeByte(((Byte)properties.get(0)).intValue()));
   public static final Parser SWIZZLE = define("swizzle", (Reader)null, (Writer)null);
   public static final Parser TEAM = define("team", (Reader)null, (Writer)null);
   public static final Parser ITEM_SLOT = define("item_slot", (Reader)null, (Writer)null);
   public static final Parser ITEM_SLOTS = define("item_slots", (Reader)null, (Writer)null);
   public static final Parser RESOURCE_LOCATION = define("resource_location", (Reader)null, (Writer)null);
   public static final Parser MOB_EFFECT = define("mob_effect", (Reader)null, (Writer)null);
   public static final Parser FUNCTION = define("function", (Reader)null, (Writer)null);
   public static final Parser ENTITY_ANCHOR = define("entity_anchor", (Reader)null, (Writer)null);
   public static final Parser INT_RANGE = define("int_range", (Reader)null, (Writer)null);
   public static final Parser FLOAT_RANGE = define("float_range", (Reader)null, (Writer)null);
   public static final Parser ITEM_ENCHANTMENT = define("item_enchantment", (Reader)null, (Writer)null);
   public static final Parser ENTITY_SUMMON = define("entity_summon", (Reader)null, (Writer)null);
   public static final Parser DIMENSION = define("dimension", (Reader)null, (Writer)null);
   public static final Parser GAMEMODE = define("gamemode", (Reader)null, (Writer)null);
   public static final Parser TIME = define("time", (wrapper) -> Collections.singletonList(wrapper.getServerVersion().isNewerThanOrEquals(ServerVersion.V_1_19_4) ? wrapper.readInt() : 0), (wrapper, properties) -> {
      if (wrapper.getServerVersion().isNewerThanOrEquals(ServerVersion.V_1_19_4)) {
         wrapper.writeInt((Integer)properties.get(0));
      }

   });
   public static final Parser RESOURCE_OR_TAG = define("resource_or_tag", (packetWrapper) -> Collections.singletonList(packetWrapper.readIdentifier()), (packetWrapper, properties) -> packetWrapper.writeIdentifier((ResourceLocation)properties.get(0)));
   public static final Parser RESOURCE_OR_TAG_KEY = define("resource_or_tag_key", (packetWrapper) -> Collections.singletonList(packetWrapper.readIdentifier()), (packetWrapper, properties) -> packetWrapper.writeIdentifier((ResourceLocation)properties.get(0)));
   public static final Parser RESOURCE = define("resource", (packetWrapper) -> Collections.singletonList(packetWrapper.readIdentifier()), (packetWrapper, properties) -> packetWrapper.writeIdentifier((ResourceLocation)properties.get(0)));
   public static final Parser RESOURCE_KEY = define("resource_key", (packetWrapper) -> Collections.singletonList(packetWrapper.readIdentifier()), (packetWrapper, properties) -> packetWrapper.writeIdentifier((ResourceLocation)properties.get(0)));
   public static final Parser TEMPLATE_MIRROR = define("template_mirror", (Reader)null, (Writer)null);
   public static final Parser TEMPLATE_ROTATION = define("template_rotation", (Reader)null, (Writer)null);
   public static final Parser HEIGHTMAP = define("heightmap", (Reader)null, (Writer)null);
   public static final Parser LOOT_TABLE = define("loot_table", (Reader)null, (Writer)null);
   public static final Parser LOOT_PREDICATE = define("loot_predicate", (Reader)null, (Writer)null);
   public static final Parser LOOT_MODIFIER = define("loot_modifier", (Reader)null, (Writer)null);
   public static final Parser UUID = define("uuid", (Reader)null, (Writer)null);
   public static final Parser RESOURCE_SELECTOR = define("resource_selector", (wrapper) -> Collections.singletonList(wrapper.readIdentifier()), (wrapper, value) -> wrapper.writeIdentifier((ResourceLocation)value.get(0)));
   public static final Parser HEX_COLOR = define("hex_color", (Reader)null, (Writer)null);
   public static final Parser DIALOG = define("dialog", (Reader)null, (Writer)null);

   private Parsers() {
   }

   @ApiStatus.Internal
   public static Parser define(String key) {
      return define(key, (Reader)null, (Writer)null);
   }

   @ApiStatus.Internal
   public static Parser define(String key, @Nullable Reader reader, @Nullable Writer writer) {
      return (Parser)REGISTRY.define(key, (data) -> new Parser(data, reader, writer));
   }

   public static Parser getByName(String name) {
      return (Parser)REGISTRY.getByName(name);
   }

   public static Parser getById(ClientVersion version, int id) {
      return REGISTRY.getById(version, id);
   }

   public static List<Parser> getParsers() {
      return new ArrayList(REGISTRY.getEntries());
   }

   public static VersionedRegistry<Parser> getRegistry() {
      return REGISTRY;
   }

   static {
      REGISTRY.unloadMappings();
   }

   public static final class Parser extends AbstractMappedEntity {
      private final Reader reader;
      private final Writer writer;

      /** @deprecated */
      @Deprecated
      public Parser(String name, @Nullable Function<PacketWrapper<?>, List<Object>> read, @Nullable BiConsumer<PacketWrapper<?>, List<Object>> write) {
         TypesBuilderData var10001 = new TypesBuilderData(new ResourceLocation(name), new int[0]);
         Reader var10002;
         if (read == null) {
            var10002 = null;
         } else {
            Objects.requireNonNull(read);
            var10002 = read::apply;
         }

         Writer var10003;
         if (write == null) {
            var10003 = null;
         } else {
            Objects.requireNonNull(write);
            var10003 = write::accept;
         }

         this(var10001, var10002, var10003);
      }

      @ApiStatus.Internal
      public Parser(@Nullable TypesBuilderData data, @Nullable Reader reader, @Nullable Writer writer) {
         super(data);
         this.reader = reader;
         this.writer = writer;
      }

      public Optional<List<Object>> readProperties(PacketWrapper<?> wrapper) {
         return this.reader != null ? Optional.of((List)this.reader.apply(wrapper)) : Optional.empty();
      }

      public void writeProperties(PacketWrapper<?> wrapper, List<Object> properties) {
         if (this.writer != null) {
            this.writer.accept(wrapper, properties);
         }

      }
   }

   @FunctionalInterface
   public interface Reader extends Function<PacketWrapper<?>, List<Object>> {
   }

   @FunctionalInterface
   public interface Writer extends BiConsumer<PacketWrapper<?>, List<Object>> {
   }
}
