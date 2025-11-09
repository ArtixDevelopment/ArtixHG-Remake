package artix.artixhg.kits;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import artix.artixhg.api.KitAPI;
import artix.artixhg.principal.Main;
import artix.artixhg.principal.StateEnum;
import org.bukkit.Color;
import org.bukkit.Effect;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

public class DeshfireAndSonicKit implements Listener {
   private List<Player> fire = Lists.newArrayList();
   private List<Player> sonic = Lists.newArrayList();
   private HashMap<Player, ItemStack[]> armor = Maps.newHashMap();

   @EventHandler
   private void onPlayerInteractDeshfire(PlayerInteractEvent e) {
      final Player player = e.getPlayer();
      ItemStack item;
      if (KitAPI.getInstance().hasKit(player, "Deshfire")) {
         item = player.getItemInHand();
         if (item.getType() == Material.REDSTONE_BLOCK) {
            if (e.getAction() == Action.RIGHT_CLICK_AIR || e.getAction() == Action.RIGHT_CLICK_BLOCK) {
               e.setCancelled(true);
               player.updateInventory();
            }

            if (Main.state == StateEnum.INVINCIBILITY || Main.state == StateEnum.STARTING) {
               return;
            }

            if (!KitAPI.getInstance().hasCooldown(player)) {
               KitAPI.getInstance().addCooldown(player, 40);
               this.armor.put(player, player.getInventory().getArmorContents());
               player.getInventory().setArmorContents(new ItemStack[]{this.leatherColor(Material.LEATHER_BOOTS, Color.RED), this.leatherColor(Material.LEATHER_LEGGINGS, Color.RED), this.leatherColor(Material.LEATHER_CHESTPLATE, Color.RED), this.leatherColor(Material.LEATHER_HELMET, Color.RED)});
               player.updateInventory();
               player.setVelocity(player.getEyeLocation().getDirection().multiply(6));
               this.fire.add(player);
               (new BukkitRunnable() {
                  public void run() {
                     player.getInventory().setArmorContents((ItemStack[])DeshfireAndSonicKit.this.armor.get(player));
                     player.updateInventory();
                     DeshfireAndSonicKit.this.armor.remove(player);
                     DeshfireAndSonicKit.this.fire.remove(player);
                  }
               }).runTaskLater(Main.getPlugin(), 80L);
            } else {
               KitAPI.getInstance().messageCooldown(player);
            }
         }

      } else {
         if (Main.getPlugin().duoKit() && KitAPI.getInstance().hasKit2(player, "Deshfire")) {
            item = player.getItemInHand();
            if (item.getType() == Material.REDSTONE_BLOCK) {
               if (e.getAction() == Action.RIGHT_CLICK_AIR || e.getAction() == Action.RIGHT_CLICK_BLOCK) {
                  e.setCancelled(true);
                  player.updateInventory();
               }

               if (!KitAPI.getInstance().hasCooldown2(player)) {
                  KitAPI.getInstance().addCooldown2(player, 40);
                  this.armor.put(player, player.getInventory().getArmorContents());
                  player.getInventory().setArmorContents(new ItemStack[]{this.leatherColor(Material.LEATHER_BOOTS, Color.RED), this.leatherColor(Material.LEATHER_LEGGINGS, Color.RED), this.leatherColor(Material.LEATHER_CHESTPLATE, Color.RED), this.leatherColor(Material.LEATHER_HELMET, Color.RED)});
                  player.updateInventory();
                  player.setVelocity(player.getEyeLocation().getDirection().multiply(6));
                  this.fire.add(player);
                  (new BukkitRunnable() {
                     public void run() {
                        player.getInventory().setArmorContents((ItemStack[])DeshfireAndSonicKit.this.armor.get(player));
                        player.updateInventory();
                        DeshfireAndSonicKit.this.armor.remove(player);
                        DeshfireAndSonicKit.this.fire.remove(player);
                     }
                  }).runTaskLater(Main.getPlugin(), 80L);
               } else {
                  KitAPI.getInstance().messageCooldown2(player);
               }
            }
         }

      }
   }

   @EventHandler
   private void onPlayerMoveDeshfire(PlayerMoveEvent e) {
      Player player = e.getPlayer();
      if (this.fire.contains(player)) {
         Location player_location = player.getLocation();
         player.getWorld().playEffect(player_location, Effect.MOBSPAWNER_FLAMES, 10, 0);
         Iterator var5 = player.getNearbyEntities(5.0D, 5.0D, 5.0D).iterator();

         while(var5.hasNext()) {
            Entity nearby_entity = (Entity)var5.next();
            nearby_entity.setFireTicks(150);
         }
      }

   }

   @EventHandler
   private void onPlayerInteractSonic(PlayerInteractEvent e) {
      final Player player = e.getPlayer();
      ItemStack item;
      if (KitAPI.getInstance().hasKit(player, "Sonic")) {
         item = player.getItemInHand();
         if (item.getType() == Material.LAPIS_BLOCK) {
            if (e.getAction() == Action.RIGHT_CLICK_AIR || e.getAction() == Action.RIGHT_CLICK_BLOCK) {
               e.setCancelled(true);
               player.updateInventory();
            }

            if (Main.state == StateEnum.INVINCIBILITY || Main.state == StateEnum.STARTING) {
               return;
            }

            if (!KitAPI.getInstance().hasCooldown(player)) {
               KitAPI.getInstance().addCooldown(player, 40);
               this.armor.put(player, player.getInventory().getArmorContents());
               player.getInventory().setArmorContents(new ItemStack[]{this.leatherColor(Material.LEATHER_BOOTS, Color.BLUE), this.leatherColor(Material.LEATHER_LEGGINGS, Color.BLUE), this.leatherColor(Material.LEATHER_CHESTPLATE, Color.BLUE), this.leatherColor(Material.LEATHER_HELMET, Color.BLUE)});
               player.updateInventory();
               player.setVelocity(player.getEyeLocation().getDirection().multiply(6));
               this.sonic.add(player);
               (new BukkitRunnable() {
                  public void run() {
                     player.getInventory().setArmorContents((ItemStack[])DeshfireAndSonicKit.this.armor.get(player));
                     player.updateInventory();
                     DeshfireAndSonicKit.this.armor.remove(player);
                     DeshfireAndSonicKit.this.sonic.remove(player);
                  }
               }).runTaskLater(Main.getPlugin(), 80L);
            } else {
               KitAPI.getInstance().messageCooldown(player);
            }
         }

      } else {
         if (Main.getPlugin().duoKit() && KitAPI.getInstance().hasKit2(player, "Sonic")) {
            item = player.getItemInHand();
            if (item.getType() == Material.LAPIS_BLOCK) {
               if (e.getAction() == Action.RIGHT_CLICK_AIR || e.getAction() == Action.RIGHT_CLICK_BLOCK) {
                  e.setCancelled(true);
                  player.updateInventory();
               }

               if (Main.state == StateEnum.INVINCIBILITY || Main.state == StateEnum.STARTING) {
                  return;
               }

               if (!KitAPI.getInstance().hasCooldown2(player)) {
                  KitAPI.getInstance().addCooldown2(player, 40);
                  this.armor.put(player, player.getInventory().getArmorContents());
                  player.getInventory().setArmorContents(new ItemStack[]{this.leatherColor(Material.LEATHER_BOOTS, Color.BLUE), this.leatherColor(Material.LEATHER_LEGGINGS, Color.BLUE), this.leatherColor(Material.LEATHER_CHESTPLATE, Color.BLUE), this.leatherColor(Material.LEATHER_HELMET, Color.BLUE)});
                  player.updateInventory();
                  player.setVelocity(player.getEyeLocation().getDirection().multiply(6));
                  this.sonic.add(player);
                  (new BukkitRunnable() {
                     public void run() {
                        player.getInventory().setArmorContents((ItemStack[])DeshfireAndSonicKit.this.armor.get(player));
                        player.updateInventory();
                        DeshfireAndSonicKit.this.armor.remove(player);
                        DeshfireAndSonicKit.this.sonic.remove(player);
                     }
                  }).runTaskLater(Main.getPlugin(), 80L);
               } else {
                  KitAPI.getInstance().messageCooldown2(player);
               }
            }
         }

      }
   }

   @EventHandler
   private void onPlayerMoveSonic(PlayerMoveEvent e) {
      Player player = e.getPlayer();
      if (this.sonic.contains(player)) {
         Location player_location = player.getLocation();
         player.getWorld().playEffect(player_location, Effect.SMOKE, 10, 0);
         Iterator var5 = player.getNearbyEntities(5.0D, 5.0D, 5.0D).iterator();

         while(var5.hasNext()) {
            Entity nearby_entity = (Entity)var5.next();
            if (nearby_entity instanceof LivingEntity) {
               ((LivingEntity)nearby_entity).addPotionEffect(new PotionEffect(PotionEffectType.POISON, 100, 1));
            }
         }
      }

   }

   private ItemStack leatherColor(Material material, Color color) {
      ItemStack item = new ItemStack(material);
      LeatherArmorMeta armormeta = (LeatherArmorMeta)item.getItemMeta();
      armormeta.setColor(color);
      item.setItemMeta(armormeta);
      return item;
   }
}
