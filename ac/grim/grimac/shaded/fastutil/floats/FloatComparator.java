package ac.grim.grimac.shaded.fastutil.floats;

import java.io.Serializable;
import java.lang.invoke.SerializedLambda;
import java.util.Comparator;
import java.util.Objects;

@FunctionalInterface
public interface FloatComparator extends Comparator<Float> {
   int compare(float var1, float var2);

   default FloatComparator reversed() {
      return FloatComparators.oppositeComparator(this);
   }

   /** @deprecated */
   @Deprecated
   default int compare(Float ok1, Float ok2) {
      return this.compare(ok1, ok2);
   }

   default FloatComparator thenComparing(FloatComparator second) {
      return (FloatComparator)((Serializable)((k1, k2) -> {
         int comp = this.compare(k1, k2);
         return comp == 0 ? second.compare(k1, k2) : comp;
      }));
   }

   default Comparator<Float> thenComparing(Comparator<? super Float> second) {
      return (Comparator<Float>)(second instanceof FloatComparator ? this.thenComparing((FloatComparator)second) : super.thenComparing(second));
   }

   static <U extends Comparable<? super U>> FloatComparator comparing(Float2ObjectFunction<? extends U> keyExtractor) {
      Objects.requireNonNull(keyExtractor);
      return (FloatComparator)((Serializable)((k1, k2) -> ((Comparable)keyExtractor.get(k1)).compareTo(keyExtractor.get(k2))));
   }

   static <U extends Comparable<? super U>> FloatComparator comparing(Float2ObjectFunction<? extends U> keyExtractor, Comparator<? super U> keyComparator) {
      Objects.requireNonNull(keyExtractor);
      Objects.requireNonNull(keyComparator);
      return (FloatComparator)((Serializable)((k1, k2) -> keyComparator.compare(keyExtractor.get(k1), keyExtractor.get(k2))));
   }

   static FloatComparator comparingInt(Float2IntFunction keyExtractor) {
      Objects.requireNonNull(keyExtractor);
      return (FloatComparator)((Serializable)((k1, k2) -> Integer.compare(keyExtractor.get(k1), keyExtractor.get(k2))));
   }

   static FloatComparator comparingLong(Float2LongFunction keyExtractor) {
      Objects.requireNonNull(keyExtractor);
      return (FloatComparator)((Serializable)((k1, k2) -> Long.compare(keyExtractor.get(k1), keyExtractor.get(k2))));
   }

   static FloatComparator comparingDouble(Float2DoubleFunction keyExtractor) {
      Objects.requireNonNull(keyExtractor);
      return (FloatComparator)((Serializable)((k1, k2) -> Double.compare(keyExtractor.get(k1), keyExtractor.get(k2))));
   }

   // $FF: synthetic method
   private static Object $deserializeLambda$(SerializedLambda lambda) {
      switch (lambda.getImplMethodName()) {
         case "lambda$comparingInt$3765281c$1":
            if (lambda.getImplMethodKind() == 6 && lambda.getFunctionalInterfaceClass().equals("ac/grim/grimac/shaded/fastutil/floats/FloatComparator") && lambda.getFunctionalInterfaceMethodName().equals("compare") && lambda.getFunctionalInterfaceMethodSignature().equals("(FF)I") && lambda.getImplClass().equals("ac/grim/grimac/shaded/fastutil/floats/FloatComparator") && lambda.getImplMethodSignature().equals("(Lac/grim/grimac/shaded/fastutil/floats/Float2IntFunction;FF)I")) {
               return (FloatComparator)(k1, k2) -> Integer.compare(keyExtractor.get(k1), keyExtractor.get(k2));
            }
            break;
         case "lambda$comparingDouble$889bf4ac$1":
            if (lambda.getImplMethodKind() == 6 && lambda.getFunctionalInterfaceClass().equals("ac/grim/grimac/shaded/fastutil/floats/FloatComparator") && lambda.getFunctionalInterfaceMethodName().equals("compare") && lambda.getFunctionalInterfaceMethodSignature().equals("(FF)I") && lambda.getImplClass().equals("ac/grim/grimac/shaded/fastutil/floats/FloatComparator") && lambda.getImplMethodSignature().equals("(Lac/grim/grimac/shaded/fastutil/floats/Float2DoubleFunction;FF)I")) {
               return (FloatComparator)(k1, k2) -> Double.compare(keyExtractor.get(k1), keyExtractor.get(k2));
            }
            break;
         case "lambda$comparing$47bb00dc$1":
            if (lambda.getImplMethodKind() == 6 && lambda.getFunctionalInterfaceClass().equals("ac/grim/grimac/shaded/fastutil/floats/FloatComparator") && lambda.getFunctionalInterfaceMethodName().equals("compare") && lambda.getFunctionalInterfaceMethodSignature().equals("(FF)I") && lambda.getImplClass().equals("ac/grim/grimac/shaded/fastutil/floats/FloatComparator") && lambda.getImplMethodSignature().equals("(Ljava/util/Comparator;Lac/grim/grimac/shaded/fastutil/floats/Float2ObjectFunction;FF)I")) {
               return (FloatComparator)(k1, k2) -> keyComparator.compare(keyExtractor.get(k1), keyExtractor.get(k2));
            }
            break;
         case "lambda$comparingLong$69064d56$1":
            if (lambda.getImplMethodKind() == 6 && lambda.getFunctionalInterfaceClass().equals("ac/grim/grimac/shaded/fastutil/floats/FloatComparator") && lambda.getFunctionalInterfaceMethodName().equals("compare") && lambda.getFunctionalInterfaceMethodSignature().equals("(FF)I") && lambda.getImplClass().equals("ac/grim/grimac/shaded/fastutil/floats/FloatComparator") && lambda.getImplMethodSignature().equals("(Lac/grim/grimac/shaded/fastutil/floats/Float2LongFunction;FF)I")) {
               return (FloatComparator)(k1, k2) -> Long.compare(keyExtractor.get(k1), keyExtractor.get(k2));
            }
            break;
         case "lambda$thenComparing$99a1156d$1":
            if (lambda.getImplMethodKind() == 7 && lambda.getFunctionalInterfaceClass().equals("ac/grim/grimac/shaded/fastutil/floats/FloatComparator") && lambda.getFunctionalInterfaceMethodName().equals("compare") && lambda.getFunctionalInterfaceMethodSignature().equals("(FF)I") && lambda.getImplClass().equals("ac/grim/grimac/shaded/fastutil/floats/FloatComparator") && lambda.getImplMethodSignature().equals("(Lac/grim/grimac/shaded/fastutil/floats/FloatComparator;FF)I")) {
               FloatComparator var10000 = (FloatComparator)lambda.getCapturedArg(0);
               return (FloatComparator)(k1, k2) -> {
                  int comp = this.compare(k1, k2);
                  return comp == 0 ? second.compare(k1, k2) : comp;
               };
            }
            break;
         case "lambda$comparing$b2521a43$1":
            if (lambda.getImplMethodKind() == 6 && lambda.getFunctionalInterfaceClass().equals("ac/grim/grimac/shaded/fastutil/floats/FloatComparator") && lambda.getFunctionalInterfaceMethodName().equals("compare") && lambda.getFunctionalInterfaceMethodSignature().equals("(FF)I") && lambda.getImplClass().equals("ac/grim/grimac/shaded/fastutil/floats/FloatComparator") && lambda.getImplMethodSignature().equals("(Lac/grim/grimac/shaded/fastutil/floats/Float2ObjectFunction;FF)I")) {
               return (FloatComparator)(k1, k2) -> ((Comparable)keyExtractor.get(k1)).compareTo(keyExtractor.get(k2));
            }
      }

      throw new IllegalArgumentException("Invalid lambda deserialization");
   }
}
