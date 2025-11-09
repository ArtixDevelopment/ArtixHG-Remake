package artix.artixhg.listeners;

import artix.artixhg.utils.Schematic;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;

public class BordaListeners implements Listener {
   @EventHandler
   public void onBreak(BlockBreakEvent e) {
      Player player = e.getPlayer();
      Block block = e.getBlock();
      if (block == Schematic.getInstance().border) {
         e.setCancelled(true);
         player.sendMessage("§cVocê não pode quebrar blocos da borda do mundo!");
      }

   }

   @EventHandler
   public void onPlace(BlockPlaceEvent e) {
      Player player = e.getPlayer();
      Block block = e.getBlock();
      if (block == Schematic.getInstance().border) {
         e.setCancelled(true);
         player.sendMessage("§cVocê não pode quebrar blocos da borda do mundo!");
      }

   }
}
