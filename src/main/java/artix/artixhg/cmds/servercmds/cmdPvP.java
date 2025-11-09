package artix.artixhg.cmds.servercmds;

import artix.artixhg.manager.Manager;
import artix.artixhg.utils.Permission;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class cmdPvP implements CommandExecutor {
   public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
      if (!(sender instanceof Player)) {
         return true;
      } else {
         Player player = (Player)sender;
         if (label.equalsIgnoreCase("pvp")) {
            if (player.hasPermission(Permission.getInstance().PVP)) {
               if (args.length == 0) {
                  player.sendMessage("§cUtilize: /pvp (on|off)");
                  return true;
               }

               if (args[0].equalsIgnoreCase("on")) {
                  if (Bukkit.getWorld("world").getPVP()) {
                     player.sendMessage("§cO pvp já está ativado!");
                  } else {
                     Bukkit.broadcastMessage("§aO pvp foi ativado!");
                     Manager.getInstance().sendWarn(player, "O " + player.getName() + " ativou o pvp global!");
                     Bukkit.getWorld("world").setPVP(true);
                  }
               }

               if (args[0].equalsIgnoreCase("off")) {
                  if (!Bukkit.getWorld("world").getPVP()) {
                     player.sendMessage("§cO pvp já está desativado!");
                  } else {
                     Bukkit.broadcastMessage("§aO pvp foi desativado!");
                     Manager.getInstance().sendWarn(player, "O " + player.getName() + " desativou o modo global!");
                     Bukkit.getWorld("world").setPVP(false);
                  }
               }
            } else {
               player.sendMessage("§cSem permissão!");
            }
         }

         return false;
      }
   }
}
