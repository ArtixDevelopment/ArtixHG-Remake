package artix.artixhg.kits;

import artix.artixhg.api.KitAPI;
import artix.artixhg.principal.Main;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;

public class FlashAndBlinkKit implements Listener {
   @EventHandler
   private void onPlayerFlahs(PlayerInteractEvent e) {
      Player player = e.getPlayer();
      Location teleport_location;
      if (KitAPI.getInstance().hasKit(player, "Flash")) {
         if (player.getItemInHand().getType() == Material.REDSTONE_TORCH_ON) {
            if (e.getAction() == Action.RIGHT_CLICK_AIR || e.getAction() == Action.RIGHT_CLICK_BLOCK) {
               e.setCancelled(true);
               player.updateInventory();
            }

            if (!KitAPI.getInstance().hasCooldown(player)) {
               KitAPI.getInstance().addCooldown(player, 40);
               teleport_location = player.getTargetBlock((java.util.Set<org.bukkit.Material>) null, 45).getLocation();
               player.teleport(teleport_location);
            } else {
               KitAPI.getInstance().messageCooldown(player);
            }
         }

      } else {
         if (Main.getPlugin().duoKit() && KitAPI.getInstance().hasKit2(player, "Flash") && player.getItemInHand().getType() == Material.REDSTONE_TORCH_ON) {
            if (e.getAction() == Action.RIGHT_CLICK_AIR || e.getAction() == Action.RIGHT_CLICK_BLOCK) {
               e.setCancelled(true);
               player.updateInventory();
            }

            if (!KitAPI.getInstance().hasCooldown2(player)) {
               KitAPI.getInstance().addCooldown2(player, 40);
               teleport_location = player.getTargetBlock((java.util.Set<org.bukkit.Material>) null, 45).getLocation();
               player.teleport(teleport_location);
            } else {
               KitAPI.getInstance().messageCooldown2(player);
            }
         }

      }
   }

   @EventHandler
   private void onPlayerBlink(PlayerInteractEvent e) {
      Player player = e.getPlayer();
      Location teleport_location;
      if (KitAPI.getInstance().hasKit(player, "Blink")) {
         if (player.getItemInHand().getType() == Material.NETHER_STAR) {
            if (!KitAPI.getInstance().hasCooldown(player)) {
               KitAPI.getInstance().addCooldown(player, 35);
               teleport_location = player.getTargetBlock((java.util.Set<org.bukkit.Material>) null, 7).getLocation();
               teleport_location.getBlock().getRelative(BlockFace.DOWN).setType(Material.LEAVES);
               player.teleport(teleport_location.add(0.0D, 2.0D, 0.0D));
            } else {
               KitAPI.getInstance().messageCooldown(player);
            }
         }

      } else {
         if (Main.getPlugin().duoKit() && KitAPI.getInstance().hasKit2(player, "Blink") && player.getItemInHand().getType() == Material.NETHER_STAR) {
            if (!KitAPI.getInstance().hasCooldown2(player)) {
               KitAPI.getInstance().addCooldown2(player, 35);
               teleport_location = player.getTargetBlock((java.util.Set<org.bukkit.Material>) null, 7).getLocation();
               teleport_location.getBlock().getRelative(BlockFace.DOWN).setType(Material.LEAVES);
               player.teleport(teleport_location.add(0.0D, 2.0D, 0.0D));
            } else {
               KitAPI.getInstance().messageCooldown2(player);
            }
         }

      }
   }
}
