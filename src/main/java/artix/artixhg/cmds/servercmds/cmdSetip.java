package artix.artixhg.cmds.servercmds;

import artix.artixhg.principal.Main;
import artix.artixhg.utils.Permission;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class cmdSetip implements CommandExecutor {
   public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
      if (!(sender instanceof Player)) {
         return true;
      } else {
         Player player = (Player)sender;
         if (label.equalsIgnoreCase("setip")) {
            if (player.hasPermission(Permission.getInstance().SETIP)) {
               if (args.length == 0) {
                  player.sendMessage("§cUtilize: /setip (a1|a2|a3)");
                  return true;
               }

               if (args[0].equalsIgnoreCase("a1")) {
                  Main.getPlugin().getConfig().set("Ip.", args[0]);
                  player.sendMessage("§cO ip do servidor foi setado para A1!");
               }

               if (args[0].equalsIgnoreCase("a2")) {
                  Main.getPlugin().getConfig().set("Ip.", args[0]);
                  player.sendMessage("§cO ip do servidor foi setado para A2");
               }

               if (args[0].equalsIgnoreCase("a3")) {
                  Main.getPlugin().getConfig().set("Ip.", args[0]);
                  player.sendMessage("§cO ip do servidor foi setado para A3!");
               }
            } else {
               player.sendMessage("§cSem permissão!");
            }
         }

         return false;
      }
   }
}
