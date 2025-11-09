package artix.artixhg.utils;

import java.lang.reflect.Field;
import java.util.logging.Level;
import artix.artixhg.principal.Main;

public class ReflectionUtils {
   public static void setValue(String field, Class<?> clazz, Object instance, Object value) {
      try {
         Field f = clazz.getDeclaredField(field);
         f.setAccessible(true);
         f.set(instance, value);
      } catch (Exception e) {
         Main.getPlugin().getLogger().warning("Failed to set field " + field + " via reflection: " + e.getMessage());
         Main.getPlugin().getLogger().log(Level.WARNING, "Reflection setValue error", e);
      }

   }

   public static Object getValue(String field, Class<?> clazz, Object instance) {
      try {
         Field f = clazz.getDeclaredField(field);
         f.setAccessible(true);
         return f.get(instance);
      } catch (Exception e) {
         Main.getPlugin().getLogger().warning("Failed to get field " + field + " via reflection: " + e.getMessage());
         Main.getPlugin().getLogger().log(Level.WARNING, "Reflection getValue error", e);
         return null;
      }
   }

   public static void setValue(String field, Object instance, Object value) {
      try {
         Field f = instance.getClass().getDeclaredField(field);
         f.setAccessible(true);
         f.set(instance, value);
      } catch (Exception e) {
         Main.getPlugin().getLogger().warning("Failed to set field " + field + " via reflection: " + e.getMessage());
         Main.getPlugin().getLogger().log(Level.WARNING, "Reflection setValue error", e);
      }

   }

   public static Object getValue(String field, Object instance) {
      try {
         Field f = instance.getClass().getDeclaredField(field);
         f.setAccessible(true);
         return f.get(instance);
      } catch (Exception e) {
         Main.getPlugin().getLogger().warning("Failed to get field " + field + " via reflection: " + e.getMessage());
         Main.getPlugin().getLogger().log(Level.WARNING, "Reflection getValue error", e);
         return null;
      }
   }
}
