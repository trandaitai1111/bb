package ac.grim.grimac.shaded.fastutil.doubles;

import java.io.Serializable;
import java.lang.invoke.SerializedLambda;
import java.util.Comparator;
import java.util.Objects;

@FunctionalInterface
public interface DoubleComparator extends Comparator<Double> {
   int compare(double var1, double var3);

   default DoubleComparator reversed() {
      return DoubleComparators.oppositeComparator(this);
   }

   /** @deprecated */
   @Deprecated
   default int compare(Double ok1, Double ok2) {
      return this.compare(ok1, ok2);
   }

   default DoubleComparator thenComparing(DoubleComparator second) {
      return (DoubleComparator)((Serializable)((k1, k2) -> {
         int comp = this.compare(k1, k2);
         return comp == 0 ? second.compare(k1, k2) : comp;
      }));
   }

   default Comparator<Double> thenComparing(Comparator<? super Double> second) {
      return (Comparator<Double>)(second instanceof DoubleComparator ? this.thenComparing((DoubleComparator)second) : super.thenComparing(second));
   }

   static <U extends Comparable<? super U>> DoubleComparator comparing(Double2ObjectFunction<? extends U> keyExtractor) {
      Objects.requireNonNull(keyExtractor);
      return (DoubleComparator)((Serializable)((k1, k2) -> ((Comparable)keyExtractor.get(k1)).compareTo(keyExtractor.get(k2))));
   }

   static <U extends Comparable<? super U>> DoubleComparator comparing(Double2ObjectFunction<? extends U> keyExtractor, Comparator<? super U> keyComparator) {
      Objects.requireNonNull(keyExtractor);
      Objects.requireNonNull(keyComparator);
      return (DoubleComparator)((Serializable)((k1, k2) -> keyComparator.compare(keyExtractor.get(k1), keyExtractor.get(k2))));
   }

   static DoubleComparator comparingInt(Double2IntFunction keyExtractor) {
      Objects.requireNonNull(keyExtractor);
      return (DoubleComparator)((Serializable)((k1, k2) -> Integer.compare(keyExtractor.get(k1), keyExtractor.get(k2))));
   }

   static DoubleComparator comparingLong(Double2LongFunction keyExtractor) {
      Objects.requireNonNull(keyExtractor);
      return (DoubleComparator)((Serializable)((k1, k2) -> Long.compare(keyExtractor.get(k1), keyExtractor.get(k2))));
   }

   static DoubleComparator comparingDouble(Double2DoubleFunction keyExtractor) {
      Objects.requireNonNull(keyExtractor);
      return (DoubleComparator)((Serializable)((k1, k2) -> Double.compare(keyExtractor.get(k1), keyExtractor.get(k2))));
   }

   // $FF: synthetic method
   private static Object $deserializeLambda$(SerializedLambda lambda) {
      switch (lambda.getImplMethodName()) {
         case "lambda$comparingLong$ad87f45c$1":
            if (lambda.getImplMethodKind() == 6 && lambda.getFunctionalInterfaceClass().equals("ac/grim/grimac/shaded/fastutil/doubles/DoubleComparator") && lambda.getFunctionalInterfaceMethodName().equals("compare") && lambda.getFunctionalInterfaceMethodSignature().equals("(DD)I") && lambda.getImplClass().equals("ac/grim/grimac/shaded/fastutil/doubles/DoubleComparator") && lambda.getImplMethodSignature().equals("(Lac/grim/grimac/shaded/fastutil/doubles/Double2LongFunction;DD)I")) {
               return (DoubleComparator)(k1, k2) -> Long.compare(keyExtractor.get(k1), keyExtractor.get(k2));
            }
            break;
         case "lambda$comparing$c73e10c9$1":
            if (lambda.getImplMethodKind() == 6 && lambda.getFunctionalInterfaceClass().equals("ac/grim/grimac/shaded/fastutil/doubles/DoubleComparator") && lambda.getFunctionalInterfaceMethodName().equals("compare") && lambda.getFunctionalInterfaceMethodSignature().equals("(DD)I") && lambda.getImplClass().equals("ac/grim/grimac/shaded/fastutil/doubles/DoubleComparator") && lambda.getImplMethodSignature().equals("(Lac/grim/grimac/shaded/fastutil/doubles/Double2ObjectFunction;DD)I")) {
               return (DoubleComparator)(k1, k2) -> ((Comparable)keyExtractor.get(k1)).compareTo(keyExtractor.get(k2));
            }
            break;
         case "lambda$comparingDouble$863b5f72$1":
            if (lambda.getImplMethodKind() == 6 && lambda.getFunctionalInterfaceClass().equals("ac/grim/grimac/shaded/fastutil/doubles/DoubleComparator") && lambda.getFunctionalInterfaceMethodName().equals("compare") && lambda.getFunctionalInterfaceMethodSignature().equals("(DD)I") && lambda.getImplClass().equals("ac/grim/grimac/shaded/fastutil/doubles/DoubleComparator") && lambda.getImplMethodSignature().equals("(Lac/grim/grimac/shaded/fastutil/doubles/Double2DoubleFunction;DD)I")) {
               return (DoubleComparator)(k1, k2) -> Double.compare(keyExtractor.get(k1), keyExtractor.get(k2));
            }
            break;
         case "lambda$comparing$c957134a$1":
            if (lambda.getImplMethodKind() == 6 && lambda.getFunctionalInterfaceClass().equals("ac/grim/grimac/shaded/fastutil/doubles/DoubleComparator") && lambda.getFunctionalInterfaceMethodName().equals("compare") && lambda.getFunctionalInterfaceMethodSignature().equals("(DD)I") && lambda.getImplClass().equals("ac/grim/grimac/shaded/fastutil/doubles/DoubleComparator") && lambda.getImplMethodSignature().equals("(Ljava/util/Comparator;Lac/grim/grimac/shaded/fastutil/doubles/Double2ObjectFunction;DD)I")) {
               return (DoubleComparator)(k1, k2) -> keyComparator.compare(keyExtractor.get(k1), keyExtractor.get(k2));
            }
            break;
         case "lambda$comparingInt$b5e08b0a$1":
            if (lambda.getImplMethodKind() == 6 && lambda.getFunctionalInterfaceClass().equals("ac/grim/grimac/shaded/fastutil/doubles/DoubleComparator") && lambda.getFunctionalInterfaceMethodName().equals("compare") && lambda.getFunctionalInterfaceMethodSignature().equals("(DD)I") && lambda.getImplClass().equals("ac/grim/grimac/shaded/fastutil/doubles/DoubleComparator") && lambda.getImplMethodSignature().equals("(Lac/grim/grimac/shaded/fastutil/doubles/Double2IntFunction;DD)I")) {
               return (DoubleComparator)(k1, k2) -> Integer.compare(keyExtractor.get(k1), keyExtractor.get(k2));
            }
            break;
         case "lambda$thenComparing$f8e9881b$1":
            if (lambda.getImplMethodKind() == 7 && lambda.getFunctionalInterfaceClass().equals("ac/grim/grimac/shaded/fastutil/doubles/DoubleComparator") && lambda.getFunctionalInterfaceMethodName().equals("compare") && lambda.getFunctionalInterfaceMethodSignature().equals("(DD)I") && lambda.getImplClass().equals("ac/grim/grimac/shaded/fastutil/doubles/DoubleComparator") && lambda.getImplMethodSignature().equals("(Lac/grim/grimac/shaded/fastutil/doubles/DoubleComparator;DD)I")) {
               DoubleComparator var10000 = (DoubleComparator)lambda.getCapturedArg(0);
               return (DoubleComparator)(k1, k2) -> {
                  int comp = this.compare(k1, k2);
                  return comp == 0 ? second.compare(k1, k2) : comp;
               };
            }
      }

      throw new IllegalArgumentException("Invalid lambda deserialization");
   }
}
