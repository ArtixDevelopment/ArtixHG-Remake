package artix.artixhg.cmds.staffcmds;

import artix.artixhg.manager.Manager;
import artix.artixhg.principal.Main;
import artix.artixhg.principal.StateEnum;
import artix.artixhg.utils.Permission;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class cmdEvento implements CommandExecutor {
   public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
      if (!(sender instanceof Player)) {
         return true;
      } else {
         Player player = (Player)sender;
         if (label.equalsIgnoreCase("evento") && player.hasPermission(Permission.getInstance().EVENT)) {
            if (args.length == 0) {
               player.sendMessage("§cUtilize: /evento (on|off)");
               return true;
            }

            if (args[0].equalsIgnoreCase("on")) {
               if (Main.state != StateEnum.STARTING) {
                  return true;
               }

               if (!Main.getPlugin().evento) {
                  Main.getPlugin().evento = true;
                  Bukkit.broadcastMessage("§aO modo evento foi ativado!");
                  Manager.getInstance().sendWarn(player, "O " + player.getName() + " ativou o modo evento!");
               } else {
                  player.sendMessage("§cO modo evento já está ativado!");
               }
            }

            if (args[0].equalsIgnoreCase("off")) {
               if (Main.state != StateEnum.STARTING) {
                  return true;
               }

               if (Main.getPlugin().evento) {
                  Main.getPlugin().evento = false;
                  Bukkit.broadcastMessage("§cO modo evento foi desativado!");
                  Manager.getInstance().sendWarn(player, "O " + player.getName() + " desativou o modo evento!");
               } else {
                  player.sendMessage("§cO modo evento já está desativado!");
               }
            }
         }

         return false;
      }
   }
}
