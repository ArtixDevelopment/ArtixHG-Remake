package artix.artixhg.cmds.allatorycmds;

import artix.artixhg.principal.Main;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class cmdScore implements CommandExecutor {
   public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
      if (!(sender instanceof Player)) {
         return true;
      } else {
         Player player = (Player)sender;
         if (label.equalsIgnoreCase("score")) {
            if (args.length == 0) {
               player.sendMessage("§cUtilize: /score (on|off)");
               return true;
            }

            if (args[0].equalsIgnoreCase("on")) {
               if (!Main.hasScore.contains(player)) {
                  player.sendMessage("§cVocê já está com a scoreboard desativada!");
               } else {
                  player.sendMessage("§aVocê ativou a scoreboard!");
                  Main.hasScore.remove(player);
               }
            }

            if (args[0].equalsIgnoreCase("off")) {
               if (Main.hasScore.contains(player)) {
                  player.sendMessage("§cVocê já está com a scoreboard ativada!");
               } else {
                  player.sendMessage("§cVocê desativou a scoreboard!");
                  Main.hasScore.add(player);
               }
            }
         }

         return false;
      }
   }
}
