package ac.grim.grimac.shaded.kyori.examination.string;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.kyori.examination.AbstractExaminer;
import java.util.Collection;
import java.util.Map;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.Stream;

public class StringExaminer extends AbstractExaminer<String> {
   private static final Function<String, String> DEFAULT_ESCAPER = (string) -> string.replace("\"", "\\\"").replace("\\", "\\\\").replace("\b", "\\b").replace("\f", "\\f").replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t");
   private static final Collector<CharSequence, ?, String> COMMA_CURLY = Collectors.joining(", ", "{", "}");
   private static final Collector<CharSequence, ?, String> COMMA_SQUARE = Collectors.joining(", ", "[", "]");
   private final Function<String, String> escaper;

   public static @NotNull StringExaminer simpleEscaping() {
      return StringExaminer.Instances.SIMPLE_ESCAPING;
   }

   public StringExaminer(final @NotNull Function<String, String> escaper) {
      this.escaper = escaper;
   }

   protected <E> @NotNull String array(final E @NotNull [] array, final @NotNull Stream<String> elements) {
      return (String)elements.collect(COMMA_SQUARE);
   }

   protected <E> @NotNull String collection(final @NotNull Collection<E> collection, final @NotNull Stream<String> elements) {
      return (String)elements.collect(COMMA_SQUARE);
   }

   protected @NotNull String examinable(final @NotNull String name, final @NotNull Stream<Map.Entry<String, String>> properties) {
      return name + (String)properties.map((property) -> (String)property.getKey() + '=' + (String)property.getValue()).collect(COMMA_CURLY);
   }

   protected <K, V> @NotNull String map(final @NotNull Map<K, V> map, final @NotNull Stream<Map.Entry<String, String>> entries) {
      return (String)entries.map((entry) -> (String)entry.getKey() + '=' + (String)entry.getValue()).collect(COMMA_CURLY);
   }

   protected @NotNull String nil() {
      return "null";
   }

   protected @NotNull String scalar(final @NotNull Object value) {
      return String.valueOf(value);
   }

   public @NotNull String examine(final boolean value) {
      return String.valueOf(value);
   }

   public @NotNull String examine(final byte value) {
      return String.valueOf(value);
   }

   public @NotNull String examine(final char value) {
      return Strings.wrapIn((String)this.escaper.apply(String.valueOf(value)), '\'');
   }

   public @NotNull String examine(final double value) {
      return Strings.withSuffix(String.valueOf(value), 'd');
   }

   public @NotNull String examine(final float value) {
      return Strings.withSuffix(String.valueOf(value), 'f');
   }

   public @NotNull String examine(final int value) {
      return String.valueOf(value);
   }

   public @NotNull String examine(final long value) {
      return String.valueOf(value);
   }

   public @NotNull String examine(final short value) {
      return String.valueOf(value);
   }

   protected <T> @NotNull String stream(final @NotNull Stream<T> stream) {
      return (String)stream.map(this::examine).collect(COMMA_SQUARE);
   }

   protected @NotNull String stream(final @NotNull DoubleStream stream) {
      return (String)stream.mapToObj(this::examine).collect(COMMA_SQUARE);
   }

   protected @NotNull String stream(final @NotNull IntStream stream) {
      return (String)stream.mapToObj(this::examine).collect(COMMA_SQUARE);
   }

   protected @NotNull String stream(final @NotNull LongStream stream) {
      return (String)stream.mapToObj(this::examine).collect(COMMA_SQUARE);
   }

   public @NotNull String examine(final @Nullable String value) {
      return value == null ? this.nil() : Strings.wrapIn((String)this.escaper.apply(value), '"');
   }

   protected @NotNull String array(final int length, final IntFunction<String> value) {
      StringBuilder sb = new StringBuilder();
      sb.append('[');

      for(int i = 0; i < length; ++i) {
         sb.append((String)value.apply(i));
         if (i + 1 < length) {
            sb.append(", ");
         }
      }

      sb.append(']');
      return sb.toString();
   }

   private static final class Instances {
      static final StringExaminer SIMPLE_ESCAPING;

      static {
         SIMPLE_ESCAPING = new StringExaminer(StringExaminer.DEFAULT_ESCAPER);
      }
   }
}
