package artix.artixhg.kits;

import artix.artixhg.api.KitAPI;
import artix.artixhg.api.PlayerAPI;
import artix.artixhg.principal.Main;
import org.bukkit.Bukkit;
import org.bukkit.Effect;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;

public class LumberjackAndEndermageKit implements Listener {
   @EventHandler
   private void onPlayerInteractEndermage(PlayerInteractEvent e) {
      final Player player = e.getPlayer();
      if (e.getAction() == Action.RIGHT_CLICK_BLOCK && player.getItemInHand().getType() == Material.PORTAL && (KitAPI.getInstance().hasKit(player, "Endermage") || KitAPI.getInstance().hasKit2(player, "Endermage"))) {
         e.setCancelled(true);
         player.setItemInHand((ItemStack)null);
         player.updateInventory();
         final Block block = e.getClickedBlock();
         final Location location = block.getLocation();
         final BlockState blockstate = block.getState();
         block.setType(Material.ENDER_PORTAL_FRAME);
         Player[] var9;
         int var8 = (var9 = Bukkit.getOnlinePlayers().toArray(new Player[0])).length;

         for(int var7 = 0; var7 < var8; ++var7) {
            final Player players = var9[var7];
            (new BukkitRunnable() {
               int tempo = 5;

               public void run() {
                  ItemStack portal;
                  ItemMeta mportal;
                  if (!players.getInventory().contains(Material.ENDER_PORTAL_FRAME) && PlayerAPI.getInstance().hasPlayer(players) && players != player && LumberjackAndEndermageKit.this.Endermage(location, players.getLocation())) {
                     block.setType(blockstate.getType());
                     block.setData(blockstate.getBlock().getData());
                     this.cancel();
                     player.teleport(location.clone().add(0.0D, 1.0D, 0.0D));
                     players.teleport(location.clone().add(0.0D, 1.0D, 0.0D));
                     player.sendMessage("§aVocê puxou alguém, ambos tem 5 segundos de invencibilidade!");
                     players.sendMessage("§aVocê foi puxado por alguém, ambos tem 5 segundos de invencibilidade!");
                     player.setNoDamageTicks(100);
                     players.setNoDamageTicks(100);
                     players.getWorld().playEffect(players.getLocation(), Effect.ENDER_SIGNAL, 9);
                     player.getWorld().playEffect(location, Effect.ENDER_SIGNAL, 9);
                     players.playSound(players.getLocation(), Sound.ENDERMAN_TELEPORT, 1.2F, 1.0F);
                     player.playSound(player.getLocation(), Sound.ENDERMAN_TELEPORT, 1.2F, 1.0F);
                     if (!player.getInventory().contains(Material.PORTAL) && (KitAPI.getInstance().hasKit(player, "Endermage") || KitAPI.getInstance().hasKit2(player, "Endermage"))) {
                        portal = new ItemStack(Material.PORTAL);
                        mportal = portal.getItemMeta();
                        mportal.setDisplayName("§5Endermage");
                        portal.setItemMeta(mportal);
                        player.getInventory().addItem(new ItemStack[]{portal});
                        player.updateInventory();
                     }

                  } else if (this.tempo != 0) {
                     --this.tempo;
                  } else {
                     this.cancel();
                     block.setType(blockstate.getType());
                     block.setData(blockstate.getBlock().getData());
                     if (!player.getInventory().contains(Material.PORTAL) && (KitAPI.getInstance().hasKit(player, "Endermage") || KitAPI.getInstance().hasKit2(player, "Endermage"))) {
                        portal = new ItemStack(Material.PORTAL);
                        mportal = portal.getItemMeta();
                        mportal.setDisplayName("§5Endermage");
                        portal.setItemMeta(mportal);
                        player.getInventory().addItem(new ItemStack[]{portal});
                        player.updateInventory();
                     }

                  }
               }
            }).runTaskTimer(Main.getPlugin(), 0L, 40L); // Reduced frequency
         }
      }

   }

   @EventHandler
   private void onPlayerLumberJack(BlockBreakEvent e) {
      Player player = e.getPlayer();
      Block block = e.getBlock();
      ItemStack item = player.getItemInHand();
      if (KitAPI.getInstance().hasKit(player, "Lumberjack") || KitAPI.getInstance().hasKit2(player, "Lumberjack") && item.getType() == Material.WOOD_AXE) {
         World w = player.getWorld();
         Double y = block.getLocation().getY() + 1.0D;
         Location wood_location = new Location(w, (double)block.getX(), y, (double)block.getZ());

         while(wood_location.getBlock().getType() == Material.LOG) {
            wood_location.getBlock().breakNaturally();
            y = y + 1.0D;
            wood_location.setY(y);
         }

         while(wood_location.getBlock().getType() == Material.LOG_2) {
            wood_location.getBlock().breakNaturally();
            y = y + 1.0D;
            wood_location.setY(y);
         }
      }

   }

   boolean Endermage(Location portal, Location target) {
      return Math.abs(portal.getX() - target.getX()) < 2.5D && Math.abs(portal.getZ() - target.getZ()) < 2.5D && Math.abs(portal.getY() - target.getY()) > 3.0D;
   }
}
