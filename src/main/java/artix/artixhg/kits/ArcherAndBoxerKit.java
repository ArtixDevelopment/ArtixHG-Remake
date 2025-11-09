package artix.artixhg.kits;

import artix.artixhg.api.KitAPI;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public class ArcherAndBoxerKit implements Listener {
   @EventHandler
   public void onDamageEntity(EntityDamageByEntityEvent e) {
      if (e.getEntity() instanceof Player) {
         if (e.getDamager() instanceof Player) {
            Player player = (Player)e.getEntity();
            Player target = (Player)e.getDamager();
            if (KitAPI.getInstance().hasKit(target, "Boxer") || KitAPI.getInstance().hasKit2(target, "Boxer")) {
               e.setDamage(e.getDamage() + 1.0D);
            }

            if ((KitAPI.getInstance().hasKit(player, "Boxer") || KitAPI.getInstance().hasKit2(player, "Boxer")) && target.getItemInHand().getType() == Material.AIR) {
               e.setDamage(e.getDamage() - 1.0D);
            }

         }
      }
   }
}
