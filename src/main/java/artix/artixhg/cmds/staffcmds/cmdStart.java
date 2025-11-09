package artix.artixhg.cmds.staffcmds;

import artix.artixhg.manager.Manager;
import artix.artixhg.principal.Main;
import artix.artixhg.principal.StateEnum;
import artix.artixhg.utils.Permission;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class cmdStart implements CommandExecutor {
   public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
      if (!(sender instanceof Player)) {
         return true;
      } else {
         Player player = (Player)sender;
         if (player.hasPermission(Permission.getInstance().START)) {
            if (Main.state == StateEnum.STARTING) {
               Manager.getInstance().invincibilityTime();
               player.sendMessage("§aVocê iniciou a partida.");
               Manager.getInstance().sendWarn(player, "O " + player.getName() + " iniciou a partida!");
            } else {
               player.sendMessage("§cA partida já iniciou.");
            }
         } else {
            player.sendMessage("§cSem permissão!");
         }

         return false;
      }
   }
}
