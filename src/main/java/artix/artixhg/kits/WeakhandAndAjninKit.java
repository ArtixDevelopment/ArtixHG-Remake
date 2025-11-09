package artix.artixhg.kits;

import com.google.common.collect.Maps;
import java.util.HashMap;
import java.util.Random;
import artix.artixhg.api.KitAPI;
import artix.artixhg.principal.Main;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class WeakhandAndAjninKit implements Listener {
   private HashMap<Player, String> ajnin = Maps.newHashMap();

   @EventHandler
   private void onEntityDamageByEntityViper(EntityDamageByEntityEvent e) {
      if (e.getEntity() instanceof Player) {
         if (e.getDamager() instanceof Player) {
            Player player = (Player)e.getDamager();
            if ((KitAPI.getInstance().hasKit(player, "Weakhand") || KitAPI.getInstance().hasKit2(player, "Weakhand")) && (new Random()).nextInt(100) < 33) {
               ((Player)e.getEntity()).addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 100, 0));
               ((Player)e.getEntity()).addPotionEffect(new PotionEffect(PotionEffectType.CONFUSION, 100, 0));
            }

         }
      }
   }

   @EventHandler
   private void onEntityDamageByEntityNinja(EntityDamageByEntityEvent e) {
      if (e.getEntity() instanceof Player) {
         if (e.getDamager() instanceof Player) {
            Player player = (Player)e.getEntity();
            Player damager = (Player)e.getDamager();
            if (KitAPI.getInstance().hasKit(damager, "Ajnin") || KitAPI.getInstance().hasKit2(damager, "Ajnin")) {
               this.ajnin.put(damager, player.getName());
            }

         }
      }
   }

   @EventHandler
   private void onPlayerToggleSneakAjnin(PlayerToggleSneakEvent e) {
      Player player = e.getPlayer();
      if (e.isSneaking()) {
         Player teleport;
         if (KitAPI.getInstance().hasKit(player, "Ajnin")) {
            if (!KitAPI.getInstance().hasCooldown(player)) {
               if (this.ajnin.containsKey(player)) {
                  teleport = Bukkit.getPlayerExact((String)this.ajnin.get(player));
                  if (teleport != null) {
                     if (teleport.getLocation().distance(player.getLocation()) < 50.0D) {
                        teleport.teleport(player);
                        player.sendMessage("§aTeleportado!");
                        KitAPI.getInstance().addCooldown(player, 9);
                        this.ajnin.remove(player);
                     } else {
                        player.sendMessage("§cO último jogador está muito longe!");
                        this.ajnin.remove(player);
                     }
                  } else {
                     player.sendMessage("§cO jogador não foi encontrado!");
                     this.ajnin.remove(player);
                  }
               }
            } else {
               KitAPI.getInstance().messageCooldown(player);
            }

         } else {
            if (Main.getPlugin().duoKit() && KitAPI.getInstance().hasKit2(player, "Ajnin")) {
               if (!KitAPI.getInstance().hasCooldown2(player)) {
                  if (this.ajnin.containsKey(player)) {
                     teleport = Bukkit.getPlayerExact((String)this.ajnin.get(player));
                     if (teleport != null) {
                        if (teleport.getLocation().distance(player.getLocation()) < 50.0D) {
                           teleport.teleport(player);
                           player.sendMessage("§aTeleportado!");
                           KitAPI.getInstance().addCooldown2(player, 9);
                           this.ajnin.remove(player);
                        } else {
                           player.sendMessage("§cO último jogador está muito longe!");
                           this.ajnin.remove(player);
                        }
                     } else {
                        player.sendMessage("§cO jogador não foi encontrado!");
                        this.ajnin.remove(player);
                     }
                  }
               } else {
                  KitAPI.getInstance().messageCooldown2(player);
               }
            }

         }
      }
   }
}
