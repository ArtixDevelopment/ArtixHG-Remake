package artix.artixhg.kits;

import java.util.Iterator;
import artix.artixhg.api.KitAPI;
import artix.artixhg.principal.Main;
import artix.artixhg.principal.StateEnum;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.util.Vector;

public class VacuumAndTankKit implements Listener {
   @EventHandler
   private void onPlayerInteractVacuum(PlayerInteractEvent e) {
      Player player = e.getPlayer();
      double v_z;
      Entity en;
      Vector v;
      Iterator var4;
      Player px;
      Location loc;
      double g;
      double d;
      double v_x;
      double v_y;
      if (KitAPI.getInstance().hasKit(player, "Vacuum") && player.getItemInHand().getType() == Material.EYE_OF_ENDER) {
         if (e.getAction() == Action.RIGHT_CLICK_AIR || e.getAction() == Action.RIGHT_CLICK_BLOCK) {
            e.setCancelled(true);
            player.updateInventory();
         }

         if (Main.state != StateEnum.GAME) {
            return;
         }

         if (!KitAPI.getInstance().hasCooldown(player)) {
            KitAPI.getInstance().addCooldown(player, 45);
            var4 = player.getNearbyEntities(20.0D, 15.0D, 20.0D).iterator();

            while(var4.hasNext()) {
               en = (Entity)var4.next();
               if (en instanceof Player) {
                  px = (Player)en;
                  loc = new Location(player.getWorld(), player.getLocation().getX(), player.getLocation().getY(), player.getLocation().getZ());
                  g = -0.2D;
                  d = loc.distance(px.getLocation());
                  v_x = -(g - (loc.getX() - px.getLocation().getX()) / d);
                  v_y = -(g - (loc.getY() - px.getLocation().getY()) / d);
                  v_z = -(g - (loc.getZ() - px.getLocation().getZ()) / d);
                  v = px.getVelocity();
                  v.setX(v_x);
                  v.setY(v_y);
                  v.setZ(v_z);
                  px.setVelocity(v);
               }
            }
         } else {
            KitAPI.getInstance().messageCooldown(player);
         }
      }

      if (Main.getPlugin().duoKit() && KitAPI.getInstance().hasKit2(player, "Vacuum") && player.getItemInHand().getType() == Material.EYE_OF_ENDER) {
         if (e.getAction() == Action.RIGHT_CLICK_AIR || e.getAction() == Action.RIGHT_CLICK_BLOCK) {
            e.setCancelled(true);
            player.updateInventory();
         }

         if (Main.state != StateEnum.GAME) {
            return;
         }

         if (!KitAPI.getInstance().hasCooldown2(player)) {
            KitAPI.getInstance().addCooldown2(player, 45);
            var4 = player.getNearbyEntities(20.0D, 15.0D, 20.0D).iterator();

            while(var4.hasNext()) {
               en = (Entity)var4.next();
               if (en instanceof Player) {
                  px = (Player)en;
                  loc = new Location(player.getWorld(), player.getLocation().getX(), player.getLocation().getY(), player.getLocation().getZ());
                  g = -0.2D;
                  d = loc.distance(px.getLocation());
                  v_x = -(g - (loc.getX() - px.getLocation().getX()) / d);
                  v_y = -(g - (loc.getY() - px.getLocation().getY()) / d);
                  v_z = -(g - (loc.getZ() - px.getLocation().getZ()) / d);
                  v = px.getVelocity();
                  v.setX(v_x);
                  v.setY(v_y);
                  v.setZ(v_z);
                  px.setVelocity(v);
               }
            }
         } else {
            KitAPI.getInstance().messageCooldown2(player);
         }
      }

   }

   @EventHandler
   private void onPlayerDeathTank(PlayerDeathEvent e) {
      if (e.getEntity().getKiller() instanceof Player) {
         Player player = e.getEntity().getKiller();
         if (KitAPI.getInstance().hasKit(player, "Tank") || KitAPI.getInstance().hasKit2(player, "Tank")) {
            e.getEntity().getWorld().createExplosion(e.getEntity().getLocation(), 3.0F);
         }

      }
   }

   @EventHandler
   private void onEntityExplodeTank(EntityDamageEvent e) {
      if (e.getEntity() instanceof Player) {
         Player player = (Player)e.getEntity();
         if ((KitAPI.getInstance().hasKit(player, "Tank") || KitAPI.getInstance().hasKit2(player, "Tank")) && (e.getCause() == DamageCause.BLOCK_EXPLOSION || e.getCause() == DamageCause.ENTITY_EXPLOSION)) {
            e.setCancelled(true);
         }

      }
   }
}
