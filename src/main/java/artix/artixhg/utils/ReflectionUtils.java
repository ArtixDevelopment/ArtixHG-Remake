package artix.artixhg.utils;

import java.lang.reflect.Field;

public class ReflectionUtils {
   public static void setValue(String field, Class<?> clazz, Object instance, Object value) {
      try {
         Field f = clazz.getDeclaredField(field);
         f.setAccessible(true);
         f.set(instance, value);
      } catch (Exception var5) {
         var5.printStackTrace();
      }

   }

   public static Object getValue(String field, Class<?> clazz, Object instance) {
      try {
         Field f = clazz.getDeclaredField(field);
         f.setAccessible(true);
         return f.get(instance);
      } catch (Exception var4) {
         var4.printStackTrace();
         return null;
      }
   }

   public static void setValue(String field, Object instance, Object value) {
      try {
         Field f = instance.getClass().getDeclaredField(field);
         f.setAccessible(true);
         f.set(instance, value);
      } catch (Exception var4) {
         var4.printStackTrace();
      }

   }

   public static Object getValue(String field, Object instance) {
      try {
         Field f = instance.getClass().getDeclaredField(field);
         f.setAccessible(true);
         return f.get(instance);
      } catch (Exception var3) {
         var3.printStackTrace();
         return null;
      }
   }
}
