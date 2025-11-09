package artix.artixhg.kits;

import artix.artixhg.api.KitAPI;
import artix.artixhg.api.PlayerAPI;
import artix.artixhg.principal.Main;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;

public class DemomanAndForgerKit implements Listener {
   @EventHandler
   public void onPlace(BlockPlaceEvent e) {
      Player player = e.getPlayer();
      Block block = e.getBlock();
      if ((KitAPI.getInstance().hasKit(player, "Demoman") || KitAPI.getInstance().hasKit2(player, "Demoman")) && block.getType() == Material.STONE_PLATE) {
         block.setMetadata("demoman", new FixedMetadataValue(Main.getPlugin(), player));
      }

   }

   @EventHandler
   public void onInteract(PlayerInteractEvent e) {
      Player player = e.getPlayer();
      Block block = e.getClickedBlock();
      if (e.getAction() == Action.PHYSICAL && block.hasMetadata("demoman") && block.getRelative(BlockFace.DOWN).getType() == Material.GRAVEL && PlayerAPI.getInstance().hasPlayer(player)) {
         player.getWorld().createExplosion(player.getLocation(), 4.0F);
      }

   }

   @EventHandler
   public void onDamage(EntityDamageEvent e) {
      if (e.getEntity() instanceof Player) {
         Player player = (Player)e.getEntity();
         if ((KitAPI.getInstance().hasKit(player, "Demoman") || KitAPI.getInstance().hasKit2(player, "Demoman")) && (e.getCause() == DamageCause.BLOCK_EXPLOSION || e.getCause() == DamageCause.ENTITY_EXPLOSION)) {
            double d = e.getDamage();
            double porcent = 50.0D;
            if (player.isBlocking()) {
               porcent = 70.0D;
            }

            e.setDamage(e.getDamage() - d / 100.0D * porcent);
         }

      }
   }

   @EventHandler
   public void onInventory(InventoryClickEvent e) {
      ItemStack ci = e.getCurrentItem();
      Player player = (Player)e.getWhoClicked();
      if (ci != null && ci.getType() != Material.AIR && KitAPI.getInstance().hasKit(player, "Forger")) {
         int ca = 0;
         Inventory inv = e.getView().getBottomInventory();
         ItemStack[] var9;
         int var8 = (var9 = inv.getContents()).length;

         int slot;
         for(slot = 0; slot < var8; ++slot) {
            ItemStack item = var9[slot];
            if (item != null && item.getType() == Material.COAL) {
               ca += item.getAmount();
            }
         }

         if (ca == 0) {
            return;
         }

         int hadCoal = ca;
         ItemStack item;
         if (ci.getType() == Material.COAL) {
            for(slot = 0; slot < inv.getSize(); ++slot) {
               item = inv.getItem(slot);
               if (item != null && item.getType().name().contains("ORE")) {
                  while(item.getAmount() > 0 && ca > 0 && (item.getType() == Material.IRON_ORE || item.getType() == Material.GOLD_ORE)) {
                     item.setAmount(item.getAmount() - 1);
                     --ca;
                     if (item.getType() == Material.IRON_ORE) {
                        player.getInventory().addItem(new ItemStack[]{new ItemStack(Material.IRON_INGOT, 1)});
                     } else if (item.getType() == Material.GOLD_ORE) {
                        player.getInventory().addItem(new ItemStack[]{new ItemStack(Material.GOLD_INGOT, 1)});
                     }
                  }

                  if (item.getAmount() == 0) {
                     inv.setItem(slot, new ItemStack(0));
                  }
               }
            }
         } else if (ci.getType().name().contains("ORE")) {
            while(ci.getAmount() > 0 && ca > 0 && (ci.getType() == Material.IRON_ORE || ci.getType() == Material.GOLD_ORE)) {
               ci.setAmount(ci.getAmount() - 1);
               --ca;
               if (ci.getType() == Material.IRON_ORE) {
                  player.getInventory().addItem(new ItemStack[]{new ItemStack(Material.IRON_INGOT, 1)});
               } else if (ci.getType() == Material.GOLD_ORE) {
                  player.getInventory().addItem(new ItemStack[]{new ItemStack(Material.GOLD_INGOT, 1)});
               }
            }

            if (ci.getAmount() == 0) {
               e.setCurrentItem(new ItemStack(0));
            }
         }

         if (ca != hadCoal) {
            for(slot = 0; slot < inv.getSize(); ++slot) {
               item = inv.getItem(slot);
               if (item != null && item.getType() == Material.COAL) {
                  while(ca < hadCoal && item.getAmount() > 0) {
                     item.setAmount(item.getAmount() - 1);
                     ++ca;
                  }

                  if (item.getAmount() == 0) {
                     inv.setItem(slot, new ItemStack(0));
                  }
               }
            }
         }
      }

   }
}
