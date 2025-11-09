package artix.artixhg.cmds.servercmds;

import artix.artixhg.utils.Permission;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class cmdFinalbattle implements CommandExecutor {
   public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
      if (!(sender instanceof Player)) {
         return true;
      } else {
         Player player = (Player)sender;
         if (label.equalsIgnoreCase("finalbattle")) {
            if (player.hasPermission(Permission.getInstance().FINALBATTLE)) {
               if (args.length == 0) {
                  player.sendMessage("§cEste comando está em manutenção!");
               }
            } else {
               player.sendMessage("§cSem permissão!");
            }
         }

         return false;
      }
   }
}
