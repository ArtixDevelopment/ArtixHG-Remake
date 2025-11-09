package artix.artixhg.listeners;

import artix.artixhg.api.KitAPI;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.inventory.ItemStack;

public class NoDropKitItems implements Listener {
   @EventHandler
   private void onPlayerDropKitItems(PlayerDropItemEvent e) {
      Player player = e.getPlayer();
      ItemStack item = e.getItemDrop().getItemStack();
      if (!this.handle(item, player, "Deshfire", Material.REDSTONE_BLOCK, e) && !this.handle(item, player, "Sonic", Material.LAPIS_BLOCK, e) && !this.handle(item, player, "Flash", Material.REDSTONE_TORCH_ON, e) && !this.handle(item, player, "Blink", Material.NETHER_STAR, e) && !this.handle(item, player, "Grappler", Material.LEASH, e) && !this.handle(item, player, "Endermage", Material.PORTAL, e) && !this.handle(item, player, "Phantom", Material.FEATHER, e) && !this.handle(item, player, "Gladiator", Material.IRON_FENCE, e) && !this.handle(item, player, "Specialist", Material.WRITTEN_BOOK, e) && !this.handle(item, player, "Vacuum", Material.EYE_OF_ENDER, e) && !this.handle(item, player, "Thor", Material.WOOD_AXE, e) && !this.handle(item, player, "Kangaroo", Material.FIREWORK, e) && !this.handle(item, player, "Lumberjack", Material.WOOD_AXE, e) && !this.handle(item, player, "Jackhammer", Material.STONE_AXE, e) && !this.handle(item, player, "Archer", Material.BOWL, e) && !this.handle(item, player, "Archer", Material.ARROW, e) && !this.handle(item, player, "Demoman", Material.GRAVEL, e) && !this.handle(item, player, "Demoman", Material.STONE_PLATE, e)) {
         this.handle(item, player, "Forger", Material.COAL, e);
      }

   }

   @EventHandler
   private void onPlayerDeathKitItems(PlayerDeathEvent e) {
      Player player = e.getEntity();
      e.getDrops().removeIf(item -> {
         return this.handle(item, player, "Deshfire", Material.REDSTONE_BLOCK) || 
                this.handle(item, player, "Sonic", Material.LAPIS_BLOCK) || 
                this.handle(item, player, "Flash", Material.REDSTONE_TORCH_ON) || 
                this.handle(item, player, "Blink", Material.NETHER_STAR) || 
                this.handle(item, player, "Grappler", Material.LEASH) || 
                this.handle(item, player, "Endermage", Material.PORTAL) || 
                this.handle(item, player, "Phantom", Material.FEATHER) || 
                this.handle(item, player, "Gladiator", Material.IRON_FENCE) || 
                this.handle(item, player, "Specialist", Material.WRITTEN_BOOK) || 
                this.handle(item, player, "Vacuum", Material.EYE_OF_ENDER) || 
                this.handle(item, player, "Thor", Material.WOOD_AXE) || 
                this.handle(item, player, "Kangaroo", Material.FIREWORK) || 
                this.handle(item, player, "Lumberjack", Material.WOOD_AXE) || 
                this.handle(item, player, "Jackhammer", Material.STONE_AXE) || 
                this.handle(item, player, "Archer", Material.BOWL) || 
                this.handle(item, player, "Archer", Material.ARROW) || 
                this.handle(item, player, "Demoman", Material.GRAVEL) || 
                this.handle(item, player, "Demoman", Material.STONE_PLATE) || 
                this.handle(item, player, "Forger", Material.COAL);
      });

   }

   private boolean handle(ItemStack item, Player player, String kit, Material material) {
      if (item.getType() != material || !item.hasItemMeta() || !item.getItemMeta().hasDisplayName() || !KitAPI.getInstance().hasKit(player, kit) && !KitAPI.getInstance().hasKit2(player, kit)) {
         return false;
      } else {
         item.setType(Material.AIR);
         item.setAmount(0);
         return true;
      }
   }

   private boolean handle(ItemStack item, Player player, String kit, Material material, PlayerDropItemEvent e) {
      if (item.getType() != material || !item.hasItemMeta() || !item.getItemMeta().hasDisplayName() || !KitAPI.getInstance().hasKit(player, kit) && !KitAPI.getInstance().hasKit2(player, kit)) {
         return false;
      } else {
         e.setCancelled(true);
         player.updateInventory();
         return true;
      }
   }
}
