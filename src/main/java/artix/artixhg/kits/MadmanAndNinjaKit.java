package artix.artixhg.kits;

import com.google.common.collect.Maps;
import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.Iterator;
import artix.artixhg.api.BarAPI;
import artix.artixhg.api.KitAPI;
import artix.artixhg.api.PlayerAPI;
import artix.artixhg.principal.Main;
import artix.artixhg.principal.StateEnum;
import artix.artixhg.utils.SecondsEvent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;

public class MadmanAndNinjaKit implements Listener {
   private HashMap<Player, String> ninja = Maps.newHashMap();
   private HashMap<Player, Double> madman = Maps.newHashMap();

   @EventHandler
   private void onMoveMadman(SecondsEvent e) {
      DecimalFormat df = new DecimalFormat("##");
      if (Main.state == StateEnum.GAME) {
         Player[] var6;
         int var5 = (var6 = Bukkit.getOnlinePlayers().toArray(new Player[0])).length;

         for(int var4 = 0; var4 < var5; ++var4) {
            Player player = var6[var4];
            if (KitAPI.getInstance().hasKit(player, "Madman") || KitAPI.getInstance().hasKit2(player, "Madman")) {
               Iterator var8 = player.getNearbyEntities(20.0D, 20.0D, 20.0D).iterator();

               label60:
               while(true) {
                  Player players;
                  do {
                     Entity entitys;
                     do {
                        if (!var8.hasNext()) {
                           break label60;
                        }

                        entitys = (Entity)var8.next();
                     } while(!(entitys instanceof Player));

                     players = (Player)entitys;
                  } while(!PlayerAPI.getInstance().hasPlayer(player));

                  if (this.madman.containsKey(players) && (Double)this.madman.get(players) < 3.0D) {
                     this.madman.put(players, (Double)this.madman.get(players) + 0.03D);
                  } else {
                     if (!this.madman.containsKey(players)) {
                        players.sendMessage("§cVocê está se sentindo tonto.");
                     }

                     this.madman.put(players, 0.03D);
                  }

                  BarAPI.getInstance().setName(players, "Madman - +" + df.format((Double)this.madman.get(players) * 100.0D) + "% (+3% / seg)", 5.0F);
               }
            }

            if (this.madman.containsKey(player)) {
               boolean aremadman = false;
               Iterator var13 = player.getNearbyEntities(20.0D, 20.0D, 20.0D).iterator();

               while(var13.hasNext()) {
                  Entity entitys = (Entity)var13.next();
                  if (entitys instanceof Player) {
                     Player madman = (Player)entitys;
                     if (PlayerAPI.getInstance().hasPlayer(madman) && (KitAPI.getInstance().hasKit(madman, "Madman") || KitAPI.getInstance().hasKit2(madman, "Madman"))) {
                        aremadman = true;
                        break;
                     }
                  }
               }

               if (!aremadman) {
                  if ((Double)this.madman.get(player) - 0.8D <= 0.0D) {
                     this.madman.remove(player);
                     player.sendMessage("§aVocê está bem agora!");
                     BarAPI.getInstance().removeBar(player);
                  } else {
                     this.madman.put(player, (Double)this.madman.get(player) - 0.8D);
                     BarAPI.getInstance().setName(player, "Madman - +" + df.format((Double)this.madman.get(player) * 100.0D) + "% (-8% / seg)", 400.0F);
                  }
               }
            }
         }
      }

   }

   @EventHandler
   private void onEntityDamageMadman(EntityDamageEvent e) {
      if (e.getEntity() instanceof Player) {
         Player player = (Player)e.getEntity();
         if (this.madman.containsKey(player) && (Double)this.madman.get(player) > 0.05D) {
            e.setDamage(e.getDamage() + e.getDamage() * (Double)this.madman.get(player));
         }

      }
   }

   @EventHandler
   private void onEntityDamageByEntityNinja(EntityDamageByEntityEvent e) {
      if (e.getEntity() instanceof Player) {
         if (e.getDamager() instanceof Player) {
            Player player = (Player)e.getEntity();
            Player damager = (Player)e.getDamager();
            if (KitAPI.getInstance().hasKit(damager, "Ninja") || KitAPI.getInstance().hasKit2(damager, "Ninja")) {
               this.ninja.put(damager, player.getName());
            }

         }
      }
   }

   @EventHandler
   private void onPlayerToggleSneakNinja(PlayerToggleSneakEvent e) {
      Player player = e.getPlayer();
      if (e.isSneaking()) {
         Player teleport;
         if (KitAPI.getInstance().hasKit(player, "Ninja")) {
            if (!KitAPI.getInstance().hasCooldown(player)) {
               if (this.ninja.containsKey(player)) {
                  teleport = Bukkit.getPlayerExact((String)this.ninja.get(player));
                  if (teleport != null) {
                     if (teleport.getLocation().distance(player.getLocation()) < 50.0D) {
                        player.teleport(teleport);
                        player.sendMessage("§aTeleportado!");
                        KitAPI.getInstance().addCooldown(player, 6);
                        this.ninja.remove(player);
                     } else {
                        player.sendMessage("§cO último jogador está muito longe!");
                        this.ninja.remove(player);
                     }
                  } else {
                     player.sendMessage("§cO jogador não foi encontrado!");
                     this.ninja.remove(player);
                  }
               }
            } else {
               KitAPI.getInstance().messageCooldown(player);
            }

         } else {
            if (Main.getPlugin().duoKit() && KitAPI.getInstance().hasKit2(player, "Ninja")) {
               if (!KitAPI.getInstance().hasCooldown2(player)) {
                  if (this.ninja.containsKey(player)) {
                     teleport = Bukkit.getPlayerExact((String)this.ninja.get(player));
                     if (teleport != null) {
                        if (teleport.getLocation().distance(player.getLocation()) < 50.0D) {
                           player.teleport(teleport);
                           player.sendMessage("§aTeleportado!");
                           KitAPI.getInstance().addCooldown2(player, 6);
                           this.ninja.remove(player);
                        } else {
                           player.sendMessage("§cO último jogador está muito longe!");
                           this.ninja.remove(player);
                        }
                     } else {
                        player.sendMessage("§cO jogador não foi encontrado!");
                        this.ninja.remove(player);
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
