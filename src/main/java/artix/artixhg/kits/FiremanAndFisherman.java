package artix.artixhg.kits;

import artix.artixhg.api.KitAPI;
import artix.artixhg.principal.Main;
import artix.artixhg.principal.StateEnum;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.player.PlayerFishEvent;

public class FiremanAndFisherman implements Listener {
   @EventHandler
   private void onPlayerFireman(EntityDamageEvent e) {
      if (e.getEntity() instanceof Player) {
         Player player = (Player)e.getEntity();
         if ((KitAPI.getInstance().hasKit(player, "Fireman") || KitAPI.getInstance().hasKit2(player, "Fireman")) && (e.getCause() == DamageCause.FIRE || e.getCause() == DamageCause.FIRE_TICK || e.getCause() == DamageCause.LAVA)) {
            e.setCancelled(true);
         }

      }
   }

   @EventHandler
   private void onPlayerFisherman(PlayerFishEvent e) {
      Player player = e.getPlayer();
      if (KitAPI.getInstance().hasKit(player, "Fisherman") || KitAPI.getInstance().hasKit2(player, "Fisherman")) {
         if (Main.state != StateEnum.GAME) {
            return;
         }

         if (e.getCaught() instanceof Player) {
            Player player_teleported = (Player)e.getCaught();
            player_teleported.teleport(player);
         }
      }

   }
}
