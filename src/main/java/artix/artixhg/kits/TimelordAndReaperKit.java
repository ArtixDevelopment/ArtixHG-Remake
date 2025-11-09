package artix.artixhg.kits;

import java.util.Iterator;
import java.util.Random;
import artix.artixhg.api.KitAPI;
import artix.artixhg.api.PlayerAPI;
import artix.artixhg.principal.Main;
import artix.artixhg.principal.StateEnum;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class TimelordAndReaperKit implements Listener {
   @EventHandler
   public void onInteract(PlayerInteractEvent e) {
      Player player = e.getPlayer();
      Entity entity;
      Iterator var4;
      if (KitAPI.getInstance().hasKit(player, "Timelord") && player.getItemInHand().getType() == Material.WATCH && (e.getAction() == Action.RIGHT_CLICK_AIR || e.getAction() == Action.RIGHT_CLICK_BLOCK)) {
         e.setCancelled(true);
         if (Main.state == StateEnum.INVINCIBILITY) {
            return;
         }

         if (!KitAPI.getInstance().hasCooldown(player)) {
            KitAPI.getInstance().addCooldown(player, 25);
            var4 = e.getPlayer().getNearbyEntities(20.0D, 20.0D, 20.0D).iterator();

            while(var4.hasNext()) {
               entity = (Entity)var4.next();
               if (!(entity instanceof Player)) {
                  return;
               }

               if (PlayerAPI.getInstance().hasPlayer((Player)entity)) {
                  ((Player)entity).addPotionEffect(new PotionEffect(PotionEffectType.SLOW, 120, 255), true);
                  ((Player)entity).addPotionEffect(new PotionEffect(PotionEffectType.JUMP, 120, 250), true);
               }
            }
         } else {
            KitAPI.getInstance().messageCooldown(player);
         }
      }

      if (Main.getPlugin().duoKit() && KitAPI.getInstance().hasKit2(player, "Timelord") && player.getItemInHand().getType() == Material.WATCH && (e.getAction() == Action.RIGHT_CLICK_AIR || e.getAction() == Action.RIGHT_CLICK_BLOCK)) {
         e.setCancelled(true);
         if (Main.state == StateEnum.INVINCIBILITY) {
            return;
         }

         if (!KitAPI.getInstance().hasCooldown2(player)) {
            KitAPI.getInstance().addCooldown2(player, 25);
            var4 = e.getPlayer().getNearbyEntities(20.0D, 20.0D, 20.0D).iterator();

            while(var4.hasNext()) {
               entity = (Entity)var4.next();
               if (!(entity instanceof Player)) {
                  return;
               }

               if (PlayerAPI.getInstance().hasPlayer((Player)entity)) {
                  ((Player)entity).addPotionEffect(new PotionEffect(PotionEffectType.SLOW, 120, 255), true);
                  ((Player)entity).addPotionEffect(new PotionEffect(PotionEffectType.JUMP, 120, 250), true);
               }
            }
         } else {
            KitAPI.getInstance().messageCooldown2(player);
         }
      }

   }

   @EventHandler
   private void onEntityDamageByEntity(EntityDamageByEntityEvent e) {
      if (e.getEntity() instanceof Player) {
         if (e.getDamager() instanceof Player) {
            Player player = (Player)e.getDamager();
            if ((KitAPI.getInstance().hasKit(player, "Reaper") || KitAPI.getInstance().hasKit2(player, "Reaper")) && (new Random()).nextInt(100) < 33) {
               ((Player)e.getEntity()).addPotionEffect(new PotionEffect(PotionEffectType.WITHER, 100, 0));
            }

         }
      }
   }
}
