package artix.artixhg.cmds.allatorycmds;

import artix.artixhg.principal.Main;
import artix.artixhg.principal.StateEnum;
import artix.artixhg.utils.Permission;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class cmdFly implements CommandExecutor {
   public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
      if (!(sender instanceof Player)) {
         return true;
      } else {
         Player player = (Player)sender;
         if (label.equalsIgnoreCase("fly") && player.hasPermission(Permission.getInstance().FLY)) {
            if (Main.state == StateEnum.STARTING) {
               if (!player.getAllowFlight()) {
                  player.sendMessage("§aVocê ativou o modo voar!");
                  player.setAllowFlight(true);
               } else {
                  player.sendMessage("§cVocê desativou o modo voar!");
                  player.setAllowFlight(false);
               }
            } else {
               player.sendMessage("§cUtilize isso apenas durante o pregame!");
            }
         }

         return false;
      }
   }
}
