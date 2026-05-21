package ac.grim.grimac.shaded.fastutil.bytes;

import java.io.Serializable;
import java.lang.invoke.SerializedLambda;
import java.util.Comparator;
import java.util.Objects;

@FunctionalInterface
public interface ByteComparator extends Comparator<Byte> {
   int compare(byte var1, byte var2);

   default ByteComparator reversed() {
      return ByteComparators.oppositeComparator(this);
   }

   /** @deprecated */
   @Deprecated
   default int compare(Byte ok1, Byte ok2) {
      return this.compare(ok1, ok2);
   }

   default ByteComparator thenComparing(ByteComparator second) {
      return (ByteComparator)((Serializable)((k1, k2) -> {
         int comp = this.compare(k1, k2);
         return comp == 0 ? second.compare(k1, k2) : comp;
      }));
   }

   default Comparator<Byte> thenComparing(Comparator<? super Byte> second) {
      return (Comparator<Byte>)(second instanceof ByteComparator ? this.thenComparing((ByteComparator)second) : super.thenComparing(second));
   }

   static <U extends Comparable<? super U>> ByteComparator comparing(Byte2ObjectFunction<? extends U> keyExtractor) {
      Objects.requireNonNull(keyExtractor);
      return (ByteComparator)((Serializable)((k1, k2) -> ((Comparable)keyExtractor.get(k1)).compareTo(keyExtractor.get(k2))));
   }

   static <U extends Comparable<? super U>> ByteComparator comparing(Byte2ObjectFunction<? extends U> keyExtractor, Comparator<? super U> keyComparator) {
      Objects.requireNonNull(keyExtractor);
      Objects.requireNonNull(keyComparator);
      return (ByteComparator)((Serializable)((k1, k2) -> keyComparator.compare(keyExtractor.get(k1), keyExtractor.get(k2))));
   }

   static ByteComparator comparingInt(Byte2IntFunction keyExtractor) {
      Objects.requireNonNull(keyExtractor);
      return (ByteComparator)((Serializable)((k1, k2) -> Integer.compare(keyExtractor.get(k1), keyExtractor.get(k2))));
   }

   static ByteComparator comparingLong(Byte2LongFunction keyExtractor) {
      Objects.requireNonNull(keyExtractor);
      return (ByteComparator)((Serializable)((k1, k2) -> Long.compare(keyExtractor.get(k1), keyExtractor.get(k2))));
   }

   static ByteComparator comparingDouble(Byte2DoubleFunction keyExtractor) {
      Objects.requireNonNull(keyExtractor);
      return (ByteComparator)((Serializable)((k1, k2) -> Double.compare(keyExtractor.get(k1), keyExtractor.get(k2))));
   }

   // $FF: synthetic method
   private static Object $deserializeLambda$(SerializedLambda lambda) {
      switch (lambda.getImplMethodName()) {
         case "lambda$thenComparing$6e387fbf$1":
            if (lambda.getImplMethodKind() == 7 && lambda.getFunctionalInterfaceClass().equals("ac/grim/grimac/shaded/fastutil/bytes/ByteComparator") && lambda.getFunctionalInterfaceMethodName().equals("compare") && lambda.getFunctionalInterfaceMethodSignature().equals("(BB)I") && lambda.getImplClass().equals("ac/grim/grimac/shaded/fastutil/bytes/ByteComparator") && lambda.getImplMethodSignature().equals("(Lac/grim/grimac/shaded/fastutil/bytes/ByteComparator;BB)I")) {
               ByteComparator var10000 = (ByteComparator)lambda.getCapturedArg(0);
               return (ByteComparator)(k1, k2) -> {
                  int comp = this.compare(k1, k2);
                  return comp == 0 ? second.compare(k1, k2) : comp;
               };
            }
            break;
         case "lambda$comparingLong$56933f54$1":
            if (lambda.getImplMethodKind() == 6 && lambda.getFunctionalInterfaceClass().equals("ac/grim/grimac/shaded/fastutil/bytes/ByteComparator") && lambda.getFunctionalInterfaceMethodName().equals("compare") && lambda.getFunctionalInterfaceMethodSignature().equals("(BB)I") && lambda.getImplClass().equals("ac/grim/grimac/shaded/fastutil/bytes/ByteComparator") && lambda.getImplMethodSignature().equals("(Lac/grim/grimac/shaded/fastutil/bytes/Byte2LongFunction;BB)I")) {
               return (ByteComparator)(k1, k2) -> Long.compare(keyExtractor.get(k1), keyExtractor.get(k2));
            }
            break;
         case "lambda$comparingDouble$3d98a16a$1":
            if (lambda.getImplMethodKind() == 6 && lambda.getFunctionalInterfaceClass().equals("ac/grim/grimac/shaded/fastutil/bytes/ByteComparator") && lambda.getFunctionalInterfaceMethodName().equals("compare") && lambda.getFunctionalInterfaceMethodSignature().equals("(BB)I") && lambda.getImplClass().equals("ac/grim/grimac/shaded/fastutil/bytes/ByteComparator") && lambda.getImplMethodSignature().equals("(Lac/grim/grimac/shaded/fastutil/bytes/Byte2DoubleFunction;BB)I")) {
               return (ByteComparator)(k1, k2) -> Double.compare(keyExtractor.get(k1), keyExtractor.get(k2));
            }
            break;
         case "lambda$comparingInt$eb9931ae$1":
            if (lambda.getImplMethodKind() == 6 && lambda.getFunctionalInterfaceClass().equals("ac/grim/grimac/shaded/fastutil/bytes/ByteComparator") && lambda.getFunctionalInterfaceMethodName().equals("compare") && lambda.getFunctionalInterfaceMethodSignature().equals("(BB)I") && lambda.getImplClass().equals("ac/grim/grimac/shaded/fastutil/bytes/ByteComparator") && lambda.getImplMethodSignature().equals("(Lac/grim/grimac/shaded/fastutil/bytes/Byte2IntFunction;BB)I")) {
               return (ByteComparator)(k1, k2) -> Integer.compare(keyExtractor.get(k1), keyExtractor.get(k2));
            }
            break;
         case "lambda$comparing$96e806e$1":
            if (lambda.getImplMethodKind() == 6 && lambda.getFunctionalInterfaceClass().equals("ac/grim/grimac/shaded/fastutil/bytes/ByteComparator") && lambda.getFunctionalInterfaceMethodName().equals("compare") && lambda.getFunctionalInterfaceMethodSignature().equals("(BB)I") && lambda.getImplClass().equals("ac/grim/grimac/shaded/fastutil/bytes/ByteComparator") && lambda.getImplMethodSignature().equals("(Ljava/util/Comparator;Lac/grim/grimac/shaded/fastutil/bytes/Byte2ObjectFunction;BB)I")) {
               return (ByteComparator)(k1, k2) -> keyComparator.compare(keyExtractor.get(k1), keyExtractor.get(k2));
            }
            break;
         case "lambda$comparing$905656c1$1":
            if (lambda.getImplMethodKind() == 6 && lambda.getFunctionalInterfaceClass().equals("ac/grim/grimac/shaded/fastutil/bytes/ByteComparator") && lambda.getFunctionalInterfaceMethodName().equals("compare") && lambda.getFunctionalInterfaceMethodSignature().equals("(BB)I") && lambda.getImplClass().equals("ac/grim/grimac/shaded/fastutil/bytes/ByteComparator") && lambda.getImplMethodSignature().equals("(Lac/grim/grimac/shaded/fastutil/bytes/Byte2ObjectFunction;BB)I")) {
               return (ByteComparator)(k1, k2) -> ((Comparable)keyExtractor.get(k1)).compareTo(keyExtractor.get(k2));
            }
      }

      throw new IllegalArgumentException("Invalid lambda deserialization");
   }
}
