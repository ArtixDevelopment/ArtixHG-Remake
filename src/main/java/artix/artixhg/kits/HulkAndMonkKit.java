package artix.artixhg.kits;

import java.util.Random;
import artix.artixhg.api.KitAPI;
import artix.artixhg.principal.Main;
import artix.artixhg.principal.StateEnum;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

public class HulkAndMonkKit implements Listener {
   private boolean random = true;

   @EventHandler
   private void onPlayerInteractEntityMonk(PlayerInteractEntityEvent e) {
      if (e.getRightClicked() instanceof Player) {
         Player player = e.getPlayer();
         Player clicked = (Player)e.getRightClicked();
         PlayerInventory inv;
         int slot;
         ItemStack replaced;
         ItemStack replacer;
         if (KitAPI.getInstance().hasKit(player, "Monk")) {
            if (player.getItemInHand().getType() != Material.BLAZE_ROD) {
               return;
            }

            if (Main.state != StateEnum.GAME) {
               return;
            }

            if (!KitAPI.getInstance().hasCooldown(player)) {
               KitAPI.getInstance().addCooldown(player, 35);
               inv = clicked.getInventory();
               slot = (new Random()).nextInt(this.random ? 36 : 9);
               replaced = clicked.getItemInHand();
               if (replaced == null) {
                  replaced = new ItemStack(Material.AIR);
               }

               replacer = inv.getItem(slot);
               clicked.setItemInHand(replacer);
               inv.setItem(slot, replaced);
               player.sendMessage("§aVocê monkou o jogador: " + clicked.getName());
            } else {
               KitAPI.getInstance().messageCooldown(player);
            }
         }

         if (Main.getPlugin().duoKit() && KitAPI.getInstance().hasKit2(player, "Monk")) {
            if (player.getItemInHand().getType() != Material.BLAZE_ROD) {
               return;
            }

            if (Main.state != StateEnum.GAME) {
               return;
            }

            if (!KitAPI.getInstance().hasCooldown2(player)) {
               KitAPI.getInstance().addCooldown2(player, 35);
               inv = clicked.getInventory();
               slot = (new Random()).nextInt(this.random ? 36 : 9);
               replaced = clicked.getItemInHand();
               if (replaced == null) {
                  replaced = new ItemStack(Material.AIR);
               }

               replacer = inv.getItem(slot);
               clicked.setItemInHand(replacer);
               inv.setItem(slot, replaced);
               player.sendMessage("§aVocê monkou o jogador: " + clicked.getName());
            } else {
               KitAPI.getInstance().messageCooldown2(player);
            }
         }

      }
   }

   @EventHandler
   private void onPlayerHulk(PlayerInteractEntityEvent e) {
      if (e.getRightClicked() instanceof Player) {
         Player player = e.getPlayer();
         Player clicked = (Player)e.getRightClicked();
         if (KitAPI.getInstance().hasKit(player, "Hulk")) {
            if (player.getItemInHand().getType() == Material.AIR) {
               if (Main.state == StateEnum.GAME) {
                  if (!KitAPI.getInstance().hasCooldown(player)) {
                     KitAPI.getInstance().addCooldown(player, 15);
                     player.setPassenger(clicked);
                     player.sendMessage("§aVocê puxou o jogador: " + clicked.getName() + " para seu 'cavalinho'!");
                  } else {
                     KitAPI.getInstance().messageCooldown(player);
                  }

               }
            }
         } else {
            if (Main.getPlugin().duoKit() && KitAPI.getInstance().hasKit2(player, "Hulk")) {
               if (player.getItemInHand().getType() != Material.AIR) {
                  return;
               }

               if (Main.state != StateEnum.GAME) {
                  return;
               }

               if (!KitAPI.getInstance().hasCooldown2(player)) {
                  KitAPI.getInstance().addCooldown2(player, 15);
                  player.setPassenger(clicked);
                  player.sendMessage("§aVocê puxou o jogador: " + clicked.getName() + " para seu 'cavalinho'!");
               } else {
                  KitAPI.getInstance().messageCooldown2(player);
               }
            }

         }
      }
   }
}
