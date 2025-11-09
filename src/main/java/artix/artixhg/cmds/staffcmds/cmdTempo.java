package artix.artixhg.cmds.staffcmds;

import artix.artixhg.manager.Manager;
import artix.artixhg.principal.Main;
import artix.artixhg.utils.Countdown;
import artix.artixhg.utils.Permission;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class cmdTempo implements CommandExecutor {
   String prefix;

   public cmdTempo() {
      this.prefix = Main.prefix;
   }

   public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
      if (!(sender instanceof Player)) {
         return true;
      } else {
         Player player = (Player)sender;
         if (player.hasPermission(Permission.getInstance().TIME)) {
            if (args.length == 0) {
               player.sendMessage("§cUtilize: /tempo (número)");
               return true;
            }

            if (args.length == 1) {
               try {
                  Integer newtime = Integer.valueOf(args[0]);
                  Countdown.getCountDown().changeTime(newtime);
                  player.sendMessage("§eO tempo foi alterado para §b" + Countdown.getCountDown().Timer(newtime) + "§a.");
                  Manager.getInstance().sendWarn(player, "O " + player.getName() + " alterou o tempo!");
               } catch (Exception var7) {
                  player.sendMessage("§cUtilize apenas números!");
               }

               return true;
            }
         } else {
            player.sendMessage("§cSem permissão!");
         }

         return false;
      }
   }
}
