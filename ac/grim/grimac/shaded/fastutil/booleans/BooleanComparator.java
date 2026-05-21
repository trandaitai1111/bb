package ac.grim.grimac.shaded.fastutil.booleans;

import java.io.Serializable;
import java.lang.invoke.SerializedLambda;
import java.util.Comparator;
import java.util.Objects;

@FunctionalInterface
public interface BooleanComparator extends Comparator<Boolean> {
   int compare(boolean var1, boolean var2);

   default BooleanComparator reversed() {
      return BooleanComparators.oppositeComparator(this);
   }

   /** @deprecated */
   @Deprecated
   default int compare(Boolean ok1, Boolean ok2) {
      return this.compare(ok1, ok2);
   }

   default BooleanComparator thenComparing(BooleanComparator second) {
      return (BooleanComparator)((Serializable)((k1, k2) -> {
         int comp = this.compare(k1, k2);
         return comp == 0 ? second.compare(k1, k2) : comp;
      }));
   }

   default Comparator<Boolean> thenComparing(Comparator<? super Boolean> second) {
      return (Comparator<Boolean>)(second instanceof BooleanComparator ? this.thenComparing((BooleanComparator)second) : super.thenComparing(second));
   }

   static <U extends Comparable<? super U>> BooleanComparator comparing(Boolean2ObjectFunction<? extends U> keyExtractor) {
      Objects.requireNonNull(keyExtractor);
      return (BooleanComparator)((Serializable)((k1, k2) -> ((Comparable)keyExtractor.get(k1)).compareTo(keyExtractor.get(k2))));
   }

   static <U extends Comparable<? super U>> BooleanComparator comparing(Boolean2ObjectFunction<? extends U> keyExtractor, Comparator<? super U> keyComparator) {
      Objects.requireNonNull(keyExtractor);
      Objects.requireNonNull(keyComparator);
      return (BooleanComparator)((Serializable)((k1, k2) -> keyComparator.compare(keyExtractor.get(k1), keyExtractor.get(k2))));
   }

   static BooleanComparator comparingInt(Boolean2IntFunction keyExtractor) {
      Objects.requireNonNull(keyExtractor);
      return (BooleanComparator)((Serializable)((k1, k2) -> Integer.compare(keyExtractor.get(k1), keyExtractor.get(k2))));
   }

   static BooleanComparator comparingLong(Boolean2LongFunction keyExtractor) {
      Objects.requireNonNull(keyExtractor);
      return (BooleanComparator)((Serializable)((k1, k2) -> Long.compare(keyExtractor.get(k1), keyExtractor.get(k2))));
   }

   static BooleanComparator comparingDouble(Boolean2DoubleFunction keyExtractor) {
      Objects.requireNonNull(keyExtractor);
      return (BooleanComparator)((Serializable)((k1, k2) -> Double.compare(keyExtractor.get(k1), keyExtractor.get(k2))));
   }

   // $FF: synthetic method
   private static Object $deserializeLambda$(SerializedLambda lambda) {
      switch (lambda.getImplMethodName()) {
         case "lambda$comparingInt$7569105c$1":
            if (lambda.getImplMethodKind() == 6 && lambda.getFunctionalInterfaceClass().equals("ac/grim/grimac/shaded/fastutil/booleans/BooleanComparator") && lambda.getFunctionalInterfaceMethodName().equals("compare") && lambda.getFunctionalInterfaceMethodSignature().equals("(ZZ)I") && lambda.getImplClass().equals("ac/grim/grimac/shaded/fastutil/booleans/BooleanComparator") && lambda.getImplMethodSignature().equals("(Lac/grim/grimac/shaded/fastutil/booleans/Boolean2IntFunction;ZZ)I")) {
               return (BooleanComparator)(k1, k2) -> Integer.compare(keyExtractor.get(k1), keyExtractor.get(k2));
            }
            break;
         case "lambda$comparingLong$63d03596$1":
            if (lambda.getImplMethodKind() == 6 && lambda.getFunctionalInterfaceClass().equals("ac/grim/grimac/shaded/fastutil/booleans/BooleanComparator") && lambda.getFunctionalInterfaceMethodName().equals("compare") && lambda.getFunctionalInterfaceMethodSignature().equals("(ZZ)I") && lambda.getImplClass().equals("ac/grim/grimac/shaded/fastutil/booleans/BooleanComparator") && lambda.getImplMethodSignature().equals("(Lac/grim/grimac/shaded/fastutil/booleans/Boolean2LongFunction;ZZ)I")) {
               return (BooleanComparator)(k1, k2) -> Long.compare(keyExtractor.get(k1), keyExtractor.get(k2));
            }
            break;
         case "lambda$comparing$54a0cf1c$1":
            if (lambda.getImplMethodKind() == 6 && lambda.getFunctionalInterfaceClass().equals("ac/grim/grimac/shaded/fastutil/booleans/BooleanComparator") && lambda.getFunctionalInterfaceMethodName().equals("compare") && lambda.getFunctionalInterfaceMethodSignature().equals("(ZZ)I") && lambda.getImplClass().equals("ac/grim/grimac/shaded/fastutil/booleans/BooleanComparator") && lambda.getImplMethodSignature().equals("(Ljava/util/Comparator;Lac/grim/grimac/shaded/fastutil/booleans/Boolean2ObjectFunction;ZZ)I")) {
               return (BooleanComparator)(k1, k2) -> keyComparator.compare(keyExtractor.get(k1), keyExtractor.get(k2));
            }
            break;
         case "lambda$thenComparing$e8be742d$1":
            if (lambda.getImplMethodKind() == 7 && lambda.getFunctionalInterfaceClass().equals("ac/grim/grimac/shaded/fastutil/booleans/BooleanComparator") && lambda.getFunctionalInterfaceMethodName().equals("compare") && lambda.getFunctionalInterfaceMethodSignature().equals("(ZZ)I") && lambda.getImplClass().equals("ac/grim/grimac/shaded/fastutil/booleans/BooleanComparator") && lambda.getImplMethodSignature().equals("(Lac/grim/grimac/shaded/fastutil/booleans/BooleanComparator;ZZ)I")) {
               BooleanComparator var10000 = (BooleanComparator)lambda.getCapturedArg(0);
               return (BooleanComparator)(k1, k2) -> {
                  int comp = this.compare(k1, k2);
                  return comp == 0 ? second.compare(k1, k2) : comp;
               };
            }
            break;
         case "lambda$comparingDouble$1b10f46c$1":
            if (lambda.getImplMethodKind() == 6 && lambda.getFunctionalInterfaceClass().equals("ac/grim/grimac/shaded/fastutil/booleans/BooleanComparator") && lambda.getFunctionalInterfaceMethodName().equals("compare") && lambda.getFunctionalInterfaceMethodSignature().equals("(ZZ)I") && lambda.getImplClass().equals("ac/grim/grimac/shaded/fastutil/booleans/BooleanComparator") && lambda.getImplMethodSignature().equals("(Lac/grim/grimac/shaded/fastutil/booleans/Boolean2DoubleFunction;ZZ)I")) {
               return (BooleanComparator)(k1, k2) -> Double.compare(keyExtractor.get(k1), keyExtractor.get(k2));
            }
            break;
         case "lambda$comparing$b49bc183$1":
            if (lambda.getImplMethodKind() == 6 && lambda.getFunctionalInterfaceClass().equals("ac/grim/grimac/shaded/fastutil/booleans/BooleanComparator") && lambda.getFunctionalInterfaceMethodName().equals("compare") && lambda.getFunctionalInterfaceMethodSignature().equals("(ZZ)I") && lambda.getImplClass().equals("ac/grim/grimac/shaded/fastutil/booleans/BooleanComparator") && lambda.getImplMethodSignature().equals("(Lac/grim/grimac/shaded/fastutil/booleans/Boolean2ObjectFunction;ZZ)I")) {
               return (BooleanComparator)(k1, k2) -> ((Comparable)keyExtractor.get(k1)).compareTo(keyExtractor.get(k2));
            }
      }

      throw new IllegalArgumentException("Invalid lambda deserialization");
   }
}
