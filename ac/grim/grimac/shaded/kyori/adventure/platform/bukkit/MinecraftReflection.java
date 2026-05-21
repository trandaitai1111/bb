package ac.grim.grimac.shaded.kyori.adventure.platform.bukkit;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Objects;
import org.bukkit.Bukkit;

final class MinecraftReflection {
   private static final MethodHandles.Lookup LOOKUP = MethodHandles.lookup();
   private static final String PREFIX_NMS = "net.minecraft.server";
   private static final String PREFIX_MC = "net.minecraft.";
   private static final String PREFIX_CRAFTBUKKIT = "org.bukkit.craftbukkit";
   private static final String CRAFT_SERVER = "CraftServer";
   private static final @Nullable String VERSION;

   private MinecraftReflection() {
   }

   public static @Nullable Class<?> findClass(final @NotNull String... classNames) {
      for(String clazz : classNames) {
         if (clazz != null) {
            try {
               Class<?> classObj = Class.forName(clazz);
               return classObj;
            } catch (ClassNotFoundException var6) {
            }
         }
      }

      return null;
   }

   public static @NotNull Class<?> needClass(final @NotNull String... className) {
      return (Class)Objects.requireNonNull(findClass(className), "Could not find class from candidates" + Arrays.toString(className));
   }

   public static boolean hasClass(final String... classNames) {
      return findClass(classNames) != null;
   }

   public static @Nullable MethodHandle findMethod(final @Nullable Class<?> holderClass, final String methodName, final @Nullable Class<?> returnClass, final Class<?>... parameterClasses) {
      return findMethod(holderClass, new String[]{methodName}, returnClass, parameterClasses);
   }

   public static @Nullable MethodHandle findMethod(final @Nullable Class<?> holderClass, final @Nullable String @NotNull [] methodNames, final @Nullable Class<?> returnClass, final Class<?>... parameterClasses) {
      if (holderClass != null && returnClass != null) {
         for(Class<?> parameterClass : parameterClasses) {
            if (parameterClass == null) {
               return null;
            }
         }

         for(String methodName : methodNames) {
            if (methodName != null) {
               try {
                  return LOOKUP.findVirtual(holderClass, methodName, MethodType.methodType(returnClass, parameterClasses));
               } catch (IllegalAccessException | NoSuchMethodException var9) {
               }
            }
         }

         return null;
      } else {
         return null;
      }
   }

   public static MethodHandle searchMethod(final @Nullable Class<?> holderClass, final @Nullable Integer modifier, final String methodName, final @Nullable Class<?> returnClass, final Class<?>... parameterClasses) {
      return searchMethod(holderClass, modifier, new String[]{methodName}, returnClass, parameterClasses);
   }

   public static MethodHandle searchMethod(final @Nullable Class<?> holderClass, final @Nullable Integer modifier, final @Nullable String @NotNull [] methodNames, final @Nullable Class<?> returnClass, final Class<?>... parameterClasses) {
      if (holderClass != null && returnClass != null) {
         for(Class<?> parameterClass : parameterClasses) {
            if (parameterClass == null) {
               return null;
            }
         }

         for(String methodName : methodNames) {
            if (methodName != null) {
               try {
                  if (modifier != null && Modifier.isStatic(modifier)) {
                     return LOOKUP.findStatic(holderClass, methodName, MethodType.methodType(returnClass, parameterClasses));
                  }

                  return LOOKUP.findVirtual(holderClass, methodName, MethodType.methodType(returnClass, parameterClasses));
               } catch (IllegalAccessException | NoSuchMethodException var11) {
               }
            }
         }

         for(Method method : holderClass.getDeclaredMethods()) {
            if (modifier != null && (method.getModifiers() & modifier) != 0 && Arrays.equals(method.getParameterTypes(), parameterClasses)) {
               try {
                  if (Modifier.isStatic(modifier)) {
                     return LOOKUP.findStatic(holderClass, method.getName(), MethodType.methodType(returnClass, parameterClasses));
                  }

                  return LOOKUP.findVirtual(holderClass, method.getName(), MethodType.methodType(returnClass, parameterClasses));
               } catch (IllegalAccessException | NoSuchMethodException var10) {
               }
            }
         }

         return null;
      } else {
         return null;
      }
   }

   public static @Nullable MethodHandle findStaticMethod(final @Nullable Class<?> holderClass, final String methodNames, final @Nullable Class<?> returnClass, final Class<?>... parameterClasses) {
      return findStaticMethod(holderClass, new String[]{methodNames}, returnClass, parameterClasses);
   }

   public static @Nullable MethodHandle findStaticMethod(final @Nullable Class<?> holderClass, final String[] methodNames, final @Nullable Class<?> returnClass, final Class<?>... parameterClasses) {
      if (holderClass != null && returnClass != null) {
         for(Class<?> parameterClass : parameterClasses) {
            if (parameterClass == null) {
               return null;
            }
         }

         for(String methodName : methodNames) {
            try {
               return LOOKUP.findStatic(holderClass, methodName, MethodType.methodType(returnClass, parameterClasses));
            } catch (IllegalAccessException | NoSuchMethodException var9) {
            }
         }

         return null;
      } else {
         return null;
      }
   }

   public static boolean hasField(final @Nullable Class<?> holderClass, final Class<?> type, final String... names) {
      if (holderClass == null) {
         return false;
      } else {
         for(String name : names) {
            try {
               Field field = holderClass.getDeclaredField(name);
               if (field.getType() == type) {
                  return true;
               }
            } catch (NoSuchFieldException var8) {
            }
         }

         return false;
      }
   }

   public static boolean hasMethod(final @Nullable Class<?> holderClass, final String methodName, final Class<?>... parameterClasses) {
      return hasMethod(holderClass, new String[]{methodName}, parameterClasses);
   }

   public static boolean hasMethod(final @Nullable Class<?> holderClass, final String[] methodNames, final Class<?>... parameterClasses) {
      if (holderClass == null) {
         return false;
      } else {
         for(Class<?> parameterClass : parameterClasses) {
            if (parameterClass == null) {
               return false;
            }
         }

         for(String methodName : methodNames) {
            try {
               holderClass.getMethod(methodName, parameterClasses);
               return true;
            } catch (NoSuchMethodException var8) {
            }
         }

         return false;
      }
   }

   public static @Nullable MethodHandle findConstructor(final @Nullable Class<?> holderClass, final Class<?>... parameterClasses) {
      if (holderClass == null) {
         return null;
      } else {
         for(Class<?> parameterClass : parameterClasses) {
            if (parameterClass == null) {
               return null;
            }
         }

         try {
            return LOOKUP.findConstructor(holderClass, MethodType.methodType(Void.TYPE, parameterClasses));
         } catch (IllegalAccessException | NoSuchMethodException var6) {
            return null;
         }
      }
   }

   public static @NotNull Field needField(final @NotNull Class<?> holderClass, final @NotNull String fieldName) throws NoSuchFieldException {
      Field field = holderClass.getDeclaredField(fieldName);
      field.setAccessible(true);
      return field;
   }

   public static @Nullable Field findField(final @Nullable Class<?> holderClass, final String... fieldName) {
      return findField(holderClass, (Class)null, fieldName);
   }

   public static @Nullable Field findField(final @Nullable Class<?> holderClass, final @Nullable Class<?> expectedType, final String... fieldNames) {
      if (holderClass == null) {
         return null;
      } else {
         for(String fieldName : fieldNames) {
            Field field;
            try {
               field = holderClass.getDeclaredField(fieldName);
            } catch (NoSuchFieldException var9) {
               continue;
            }

            field.setAccessible(true);
            if (expectedType == null || expectedType.isAssignableFrom(field.getType())) {
               return field;
            }
         }

         return null;
      }
   }

   public static @Nullable MethodHandle findSetterOf(final @Nullable Field field) {
      if (field == null) {
         return null;
      } else {
         try {
            return LOOKUP.unreflectSetter(field);
         } catch (IllegalAccessException var2) {
            return null;
         }
      }
   }

   public static @Nullable MethodHandle findGetterOf(final @Nullable Field field) {
      if (field == null) {
         return null;
      } else {
         try {
            return LOOKUP.unreflectGetter(field);
         } catch (IllegalAccessException var2) {
            return null;
         }
      }
   }

   public static @Nullable Object findEnum(final @Nullable Class<?> enumClass, final @NotNull String enumName) {
      return findEnum(enumClass, enumName, Integer.MAX_VALUE);
   }

   public static @Nullable Object findEnum(final @Nullable Class<?> enumClass, final @NotNull String enumName, final int enumFallbackOrdinal) {
      if (enumClass != null && Enum.class.isAssignableFrom(enumClass)) {
         try {
            return Enum.valueOf(enumClass.asSubclass(Enum.class), enumName);
         } catch (IllegalArgumentException var5) {
            Object[] constants = enumClass.getEnumConstants();
            return constants.length > enumFallbackOrdinal ? constants[enumFallbackOrdinal] : null;
         }
      } else {
         return null;
      }
   }

   public static boolean isCraftBukkit() {
      return VERSION != null;
   }

   public static @Nullable String findCraftClassName(final @NotNull String className) {
      return isCraftBukkit() ? "org.bukkit.craftbukkit" + VERSION + className : null;
   }

   public static @Nullable Class<?> findCraftClass(final @NotNull String className) {
      String craftClassName = findCraftClassName(className);
      return craftClassName == null ? null : findClass(craftClassName);
   }

   public static <T> @Nullable Class<? extends T> findCraftClass(final @NotNull String className, final @NotNull Class<T> superClass) {
      Class<?> craftClass = findCraftClass(className);
      return craftClass != null && ((Class)Objects.requireNonNull(superClass, "superClass")).isAssignableFrom(craftClass) ? craftClass.asSubclass(superClass) : null;
   }

   public static @NotNull Class<?> needCraftClass(final @NotNull String className) {
      return (Class)Objects.requireNonNull(findCraftClass(className), "Could not find org.bukkit.craftbukkit class " + className);
   }

   public static @Nullable String findNmsClassName(final @NotNull String className) {
      return isCraftBukkit() ? "net.minecraft.server" + VERSION + className : null;
   }

   public static @Nullable Class<?> findNmsClass(final @NotNull String className) {
      String nmsClassName = findNmsClassName(className);
      return nmsClassName == null ? null : findClass(nmsClassName);
   }

   public static @NotNull Class<?> needNmsClass(final @NotNull String className) {
      return (Class)Objects.requireNonNull(findNmsClass(className), "Could not find net.minecraft.server class " + className);
   }

   public static @Nullable String findMcClassName(final @NotNull String className) {
      return isCraftBukkit() ? "net.minecraft." + className : null;
   }

   public static @Nullable Class<?> findMcClass(final String... classNames) {
      for(String clazz : classNames) {
         String nmsClassName = findMcClassName(clazz);
         if (nmsClassName != null) {
            Class<?> candidate = findClass(nmsClassName);
            if (candidate != null) {
               return candidate;
            }
         }
      }

      return null;
   }

   public static @NotNull Class<?> needMcClass(final String... className) {
      return (Class)Objects.requireNonNull(findMcClass(className), "Could not find net.minecraft class from candidates" + Arrays.toString(className));
   }

   public static MethodHandles.@NotNull Lookup lookup() {
      return LOOKUP;
   }

   static {
      Class<?> serverClass = Bukkit.getServer().getClass();
      if (!serverClass.getSimpleName().equals("CraftServer")) {
         VERSION = null;
      } else if (serverClass.getName().equals("org.bukkit.craftbukkit.CraftServer")) {
         VERSION = ".";
      } else {
         String name = serverClass.getName();
         name = name.substring("org.bukkit.craftbukkit".length());
         name = name.substring(0, name.length() - "CraftServer".length());
         VERSION = name;
      }

   }
}
