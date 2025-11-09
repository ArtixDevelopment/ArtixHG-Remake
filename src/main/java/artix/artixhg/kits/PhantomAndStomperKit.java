package artix.artixhg.kits;

import java.util.HashMap;
import java.util.Iterator;
import artix.artixhg.api.KitAPI;
import artix.artixhg.api.PlayerAPI;
import artix.artixhg.principal.Main;
import artix.artixhg.principal.StateEnum;
import org.bukkit.Color;
import org.bukkit.Effect;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.scheduler.BukkitRunnable;

public class PhantomAndStomperKit implements Listener {
   private HashMap<Player, ItemStack[]> armors = new HashMap();

   @EventHandler(
      priority = EventPriority.HIGH
   )
   private void onPlayerFallStomper(EntityDamageEvent e) {
      if (e.getEntity() instanceof Player) {
         Player player = (Player)e.getEntity();
         if (Main.state == StateEnum.GAME) {
            if (e.getCause() == DamageCause.FALL) {
               if (KitAPI.getInstance().hasKit(player, "Stomper") || KitAPI.getInstance().hasKit2(player, "Stomper")) {
                  Iterator var4 = player.getNearbyEntities(6.0D, 3.0D, 6.0D).iterator();

                  while(true) {
                     while(true) {
                        Player d;
                        do {
                           do {
                              Entity et;
                              do {
                                 if (!var4.hasNext()) {
                                    Location player_location = player.getLocation();
                                    int radius = 2;

                                    for(int i = 0; i < 6; ++i) {
                                       for(double x = (double)(-radius); x <= (double)radius; ++x) {
                                          for(double z = (double)(-radius); z <= (double)radius; ++z) {
                                             Location effect_location = new Location(player_location.getWorld(), player_location.getX() + x, player_location.getY(), player_location.getZ() + z);
                                             effect_location.getWorld().playEffect(effect_location, Effect.WITCH_MAGIC, 500);
                                          }
                                       }
                                    }

                                    if (e.getDamage() > 4.0D) {
                                       e.setDamage(4.0D);
                                    }

                                    return;
                                 }

                                 et = (Entity)var4.next();
                              } while(!(et instanceof Player));

                              d = (Player)et;
                           } while(d == player);
                        } while(!PlayerAPI.getInstance().hasPlayer(d));

                        if (d.isSneaking()) {
                           d.damage(0.1D, player);
                           d.damage(3.9D);
                        } else if (!KitAPI.getInstance().hasKit(d, "Antitower") && !KitAPI.getInstance().hasKit2(d, "Antitower")) {
                           d.damage(0.1D, player);
                           d.damage((double)(player.getFallDistance() - 8.1F));
                        } else {
                           d.damage(0.0D);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @EventHandler
   protected void onPlayerInteractPhantom(PlayerInteractEvent e) {
      final Player p = e.getPlayer();
      if (KitAPI.getInstance().hasKit(p, "Phantom")) {
         if (p.getItemInHand().getType() == Material.FEATHER) {
            if (!KitAPI.getInstance().hasCooldown(p)) {
               KitAPI.getInstance().addCooldown(p, 40);
               p.setAllowFlight(true);
               this.armors.put(p, p.getInventory().getArmorContents());
               p.getInventory().setArmorContents(new ItemStack[]{this.Cor(Material.LEATHER_BOOTS, Color.WHITE), this.Cor(Material.LEATHER_LEGGINGS, Color.WHITE), this.Cor(Material.LEATHER_CHESTPLATE, Color.WHITE), this.Cor(Material.LEATHER_HELMET, Color.WHITE)});
               p.updateInventory();
               (new BukkitRunnable() {
                  int tempo = 5;

                  public void run() {
                     if (this.tempo > 0 && this.tempo != 1) {
                        p.sendMessage("§cVocê ainda tem " + this.tempo + " segundos de vôo!");
                     }

                     if (this.tempo == 1) {
                        p.sendMessage("§cVocê ainda tem " + this.tempo + " segundo de vôo!");
                     }

                     if (this.tempo == 0) {
                        p.setAllowFlight(false);
                        p.getInventory().setArmorContents((ItemStack[])PhantomAndStomperKit.this.armors.get(p));
                        PhantomAndStomperKit.this.armors.remove(p);
                        p.sendMessage("§cSuas asas foiram removidas!");
                        this.cancel();
                     }

                     --this.tempo;
                  }
               }).runTaskTimer(Main.getPlugin(), 0L, 40L); // Reduced frequency
            } else {
               KitAPI.getInstance().messageCooldown(p);
            }
         }
      } else if (KitAPI.getInstance().hasKit2(p, "Phantom")) {
         if (!Main.getPlugin().duoKit()) {
            return;
         }

         if (p.getItemInHand().getType() == Material.FEATHER) {
            if (!KitAPI.getInstance().hasCooldown2(p)) {
               KitAPI.getInstance().addCooldown2(p, 40);
               p.setAllowFlight(true);
               this.armors.put(p, p.getInventory().getArmorContents());
               p.getInventory().setArmorContents(new ItemStack[]{this.Cor(Material.LEATHER_BOOTS, Color.WHITE), this.Cor(Material.LEATHER_LEGGINGS, Color.WHITE), this.Cor(Material.LEATHER_CHESTPLATE, Color.WHITE), this.Cor(Material.LEATHER_HELMET, Color.WHITE)});
               p.updateInventory();
               (new BukkitRunnable() {
                  int tempo = 5;

                  public void run() {
                     if (this.tempo > 0 && this.tempo != 1) {
                        p.sendMessage("§cVocê ainda tem " + this.tempo + " segundos de vôo!");
                     }

                     if (this.tempo == 1) {
                        p.sendMessage("§cVocê ainda tem " + this.tempo + " segundo de vôo!");
                     }

                     if (this.tempo == 0) {
                        p.setAllowFlight(false);
                        p.getInventory().setArmorContents((ItemStack[])PhantomAndStomperKit.this.armors.get(p));
                        PhantomAndStomperKit.this.armors.remove(p);
                        p.sendMessage("§cSuas asas foiram removidas!");
                        this.cancel();
                     }

                     --this.tempo;
                  }
               }).runTaskTimer(Main.getPlugin(), 0L, 40L); // Reduced frequency
            } else {
               KitAPI.getInstance().messageCooldown2(p);
            }
         }
      }

   }

   @EventHandler
   protected void onPlayerThiefPhantomAndDeshfireAndSonic(InventoryClickEvent e) {
      if (e.getWhoClicked() instanceof Player) {
         Player p = (Player)e.getWhoClicked();
         if (e.getCurrentItem() != null && (e.getCurrentItem().getType() == Material.LEATHER_BOOTS || e.getCurrentItem().getType() == Material.LEATHER_CHESTPLATE || e.getCurrentItem().getType() == Material.LEATHER_HELMET || e.getCurrentItem().getType() == Material.LEATHER_LEGGINGS)) {
            if (!KitAPI.getInstance().hasKit(p, "Phantom") && !KitAPI.getInstance().hasKit(p, "Sonic") && !KitAPI.getInstance().hasKit(p, "Deshfire")) {
               if (KitAPI.getInstance().hasKit2(p, "Phantom") || KitAPI.getInstance().hasKit2(p, "Sonic") || KitAPI.getInstance().hasKit2(p, "Deshfire")) {
                  if (!Main.getPlugin().duoKit()) {
                     return;
                  }

                  if (KitAPI.getInstance().hasCooldown2(p)) {
                     e.setCancelled(true);
                  }
               }
            } else if (KitAPI.getInstance().hasCooldown(p)) {
               e.setCancelled(true);
            }
         }

      }
   }

   private ItemStack Cor(Material mat, Color cor) {
      ItemStack armor = new ItemStack(mat);
      LeatherArmorMeta meta = (LeatherArmorMeta)armor.getItemMeta();
      meta.setColor(cor);
      armor.setItemMeta(meta);
      return armor;
   }
}
