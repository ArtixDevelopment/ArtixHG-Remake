package artix.artixhg.kits;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import artix.artixhg.api.KitAPI;
import artix.artixhg.api.PlayerAPI;
import org.bukkit.Material;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.util.Vector;

public class KangarooKit implements Listener {
   List<Player> kanga = new ArrayList();
   HashMap<Player, Long> hitNerf = new HashMap();

   @EventHandler
   public void onInteract(PlayerInteractEvent e) {
      Player player = e.getPlayer();
      if ((KitAPI.getInstance().hasKit(player, "Kangaroo") || KitAPI.getInstance().hasKit2(player, "Kangaroo")) && player.getItemInHand().getType() == Material.FIREWORK) {
         e.setCancelled(true);
         if (this.kanga.contains(player)) {
            return;
         }

         if (this.hitNerf.containsKey(player) && (Long)this.hitNerf.get(player) > System.currentTimeMillis()) {
            player.setVelocity(new Vector(0.0D, -1.0D, 0.0D));
            player.sendMessage("§cVocê está em combate!");
            return;
         }

         new Vector();
         Vector v;
         if (player.isSneaking()) {
            v = player.getEyeLocation().getDirection().multiply(1.25F).setY(0.6F);
         } else {
            v = player.getEyeLocation().getDirection().multiply(0.2F).setY(0.8F);
         }

         player.setVelocity(v);
         this.kanga.add(player);
      }

   }

   @EventHandler
   public void onMove(PlayerMoveEvent e) {
      Player player = e.getPlayer();
      if (this.kanga.contains(player) && (player.getLocation().getBlock().getRelative(BlockFace.DOWN).getType() != Material.AIR || player.isOnGround())) {
         this.kanga.remove(player);
      }

   }

   @EventHandler
   public void onDamageEntity(EntityDamageByEntityEvent e) {
      if (e.getDamager() instanceof Player) {
         if (e.getEntity() instanceof Player) {
            Player player = (Player)e.getEntity();
            Player target = (Player)e.getDamager();
            if ((KitAPI.getInstance().hasKit(player, "Kangaroo") || KitAPI.getInstance().hasKit2(player, "Kangaroo")) && PlayerAPI.getInstance().hasPlayer(target)) {
               this.hitNerf.put(player, System.currentTimeMillis() + 5000L);
            }

         }
      }
   }

   @EventHandler
   public void onDamage(EntityDamageEvent e) {
      if (e.getEntity() instanceof Player) {
         Player player = (Player)e.getEntity();
         if (e.getCause() == DamageCause.FALL && (KitAPI.getInstance().hasKit(player, "Kangaroo") || KitAPI.getInstance().hasKit2(player, "Kangaroo")) && e.getDamage() >= 5.0D) {
            e.setDamage(4.0D);
         }

      }
   }
}
