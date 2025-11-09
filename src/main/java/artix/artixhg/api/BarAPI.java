package artix.artixhg.api;

import java.util.HashMap;
import java.util.logging.Level;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

public class BarAPI implements Listener {
   private static BarAPI c = new BarAPI();
   private static Plugin plugin = Bukkit.getPluginManager().getPlugins()[0];
   private static HashMap<String, BukkitRunnable> toHide = new HashMap<>();

   public static BarAPI getInstance() {
      return c;
   }

   public void removeBar(Player player) {
      this.removeBar(player, 2);
   }

   public void removeBar(Player player, int afterTicks) {
      if (player.hasMetadata("SeesEnderdragon") && !toHide.containsKey(player.getName())) {
         BukkitRunnable runnable = new BukkitRunnable() {
            public void run() {
               // Bar removed
            }
         };
         runnable.runTaskLater(plugin, (long)afterTicks);
         toHide.put(player.getName(), runnable);
      }
   }

   public void setName(Player player, String message, float health) {
      try {
         if (!player.hasMetadata("SeesEnderdragon")) {
            player.setMetadata("SeesEnderdragon", new FixedMetadataValue(plugin, true));
         }

         if (toHide.containsKey(player.getName())) {
            ((BukkitRunnable)toHide.remove(player.getName())).cancel();
         }

         // Simple implementation using action bar
         player.sendMessage("§f" + message);
      } catch (Exception e) {
         if (plugin instanceof JavaPlugin) {
            ((JavaPlugin) plugin).getLogger().severe("Failed to set bar name for " + player.getName() + ": " + e.getMessage());
            ((JavaPlugin) plugin).getLogger().log(Level.SEVERE, "BarAPI error", e);
         }
      }
   }
}
