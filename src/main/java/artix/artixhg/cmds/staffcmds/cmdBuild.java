package artix.artixhg.cmds.staffcmds;

import artix.artixhg.manager.Manager;
import artix.artixhg.principal.Main;
import artix.artixhg.utils.Permission;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;

public class cmdBuild implements CommandExecutor, Listener {
   public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
      if (!(sender instanceof Player)) {
         return true;
      } else {
         Player player = (Player)sender;
         if (label.equalsIgnoreCase("build")) {
            if (player.hasPermission(Permission.getInstance().BUILD)) {
               if (args.length == 0) {
                  player.sendMessage("§cUtilize: /build (on|off)");
                  return true;
               }

               if (args[0].equalsIgnoreCase("on")) {
                  if (!Main.getPlugin().build) {
                     Main.getPlugin().build = true;
                     Bukkit.broadcastMessage("§aO modo construção foi ativado!");
                     Manager.getInstance().sendWarn(player, "O " + player.getName() + " ativou o modo build!");
                  } else {
                     player.sendMessage("§cO modo construção já está ativado!");
                  }
               }

               if (args[0].equalsIgnoreCase("off")) {
                  if (Main.getPlugin().build) {
                     Main.getPlugin().build = false;
                     Bukkit.broadcastMessage("§aO modo construção foi desativado!");
                     Manager.getInstance().sendWarn(player, "O " + player.getName() + " desativou o modo build!");
                  } else {
                     player.sendMessage("§cO modo construção já está desativado!");
                  }
               }
            } else {
               player.sendMessage("§cSem permissão!");
            }
         }

         return false;
      }
   }

   @EventHandler
   public void onBreak(BlockBreakEvent e) {
      if (!Main.getPlugin().build) {
         e.setCancelled(true);
      }

   }

   @EventHandler
   public void onPlace(BlockPlaceEvent e) {
      if (!Main.getPlugin().build) {
         e.setCancelled(true);
      }

   }
}
