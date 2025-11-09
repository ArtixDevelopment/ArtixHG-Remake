package artix.artixhg.kits;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import artix.artixhg.api.KitAPI;
import artix.artixhg.principal.Main;
import artix.artixhg.principal.StateEnum;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;

public class MagmaAndMinerKit implements Listener {
   @EventHandler
   public void onDamageEntity(EntityDamageByEntityEvent e) {
      if (e.getEntity() instanceof Player) {
         if (e.getDamager() instanceof Player) {
            Player player = (Player)e.getEntity();
            Player target = (Player)e.getDamager();
            if (KitAPI.getInstance().hasKit(target, "Magma") || KitAPI.getInstance().hasKit2(target, "Magma")) {
               if (Main.state != StateEnum.STARTING || Main.state != StateEnum.INVINCIBILITY) {
                  return;
               }

               if ((new Random()).nextInt(100) < 33) {
                  player.setFireTicks(100);
               }
            }

         }
      }
   }

   @EventHandler
   public void onBreak(BlockBreakEvent e) {
      Player player = e.getPlayer();
      Material mat = e.getBlock().getType();
      if (KitAPI.getInstance().hasKit(player, "Miner") || KitAPI.getInstance().hasKit2(player, "Miner")) {
         if (!mat.name().contains("ORE")) {
            return;
         }

         e.setCancelled(true);
         int minerio = 0;
         Iterator var6 = this.getNearbyBlocks(e.getBlock(), 5).iterator();

         while(var6.hasNext()) {
            Block b = (Block)var6.next();
            if (b.getType() == mat) {
               ++minerio;
               b.setType(Material.AIR);
            }
         }

         e.getBlock().getWorld().dropItemNaturally(e.getBlock().getLocation(), new ItemStack(mat == Material.COAL_ORE ? Material.COAL : mat, minerio));
      }

   }

   private List<Block> getNearbyBlocks(Block block, int i) {
      List<Block> blocos = new ArrayList();

      for(int x = -i; x <= i; ++x) {
         for(int y = -i; y <= i; ++y) {
            for(int z = -i; z <= i; ++z) {
               blocos.add(block.getLocation().clone().add((double)x, (double)y, (double)z).getBlock());
            }
         }
      }

      return blocos;
   }
}
