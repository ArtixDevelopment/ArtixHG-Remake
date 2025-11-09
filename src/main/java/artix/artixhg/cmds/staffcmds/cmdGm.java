package artix.artixhg.cmds.staffcmds;

import artix.artixhg.manager.Manager;
import artix.artixhg.utils.Permission;
import org.bukkit.GameMode;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class cmdGm implements CommandExecutor {
   public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
      if (!(sender instanceof Player)) {
         return true;
      } else {
         Player player = (Player)sender;
         if (label.equalsIgnoreCase("gm")) {
            if (player.hasPermission(Permission.getInstance().GM)) {
               if (args.length == 0) {
                  player.sendMessage("§cUtilize: /gm (0|1|2)");
                  return true;
               }

               if (args.length == 1) {
                  try {
                     int gamemode = Integer.valueOf(args[0]);
                     if (gamemode == 0) {
                        player.setGameMode(GameMode.SURVIVAL);
                        player.sendMessage("§aVocê mudou o seu modo de jogo para: Survival.");
                        Manager.getInstance().sendWarn(player, "O " + player.getName() + " alterou o gamemode para survival!");
                     } else if (gamemode == 1) {
                        player.setGameMode(GameMode.CREATIVE);
                        player.sendMessage("§aVocê mudou o seu modo de jogo para: Criativo.");
                        Manager.getInstance().sendWarn(player, "O " + player.getName() + " alterou o gamemode para criativo!");
                     } else {
                        if (gamemode != 2) {
                           player.sendMessage("§cEste gamemode não foi encontrado!");
                           return true;
                        }

                        player.setGameMode(GameMode.ADVENTURE);
                        player.sendMessage("§aVocê mudou o seu modo de jogo para: Aventura.");
                        Manager.getInstance().sendWarn(player, "O " + player.getName() + " alterou o gamemode para aventura!");
                     }
                  } catch (Exception var7) {
                     player.sendMessage("§cUtilize apenas números!");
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
