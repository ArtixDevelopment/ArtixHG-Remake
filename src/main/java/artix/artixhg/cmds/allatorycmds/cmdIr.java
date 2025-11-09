package artix.artixhg.cmds.allatorycmds;

import artix.artixhg.api.PlayerAPI;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class cmdIr implements CommandExecutor {
   public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
      if (!(sender instanceof Player)) {
         return true;
      } else {
         Player player = (Player)sender;
         if (label.equalsIgnoreCase("ir")) {
            if (PlayerAPI.getInstance().hasEspectator(player)) {
               if (args.length == 0) {
                  player.sendMessage("§cUtilize: /ir (nick)");
                  return true;
               }

               Player target = Bukkit.getPlayerExact(args[0]);
               if (target != null) {
                  if (PlayerAPI.getInstance().hasPlayer(target)) {
                     player.teleport(target);
                     player.sendMessage("§aVocê se teletransportou até: " + target.getName());
                  } else {
                     player.sendMessage("§cEste jogador não está jogando!");
                  }
               } else {
                  player.sendMessage("§cO jogador não foi encontrado!");
               }
            } else {
               player.sendMessage("§cVocê só pode utilizar este comando em modo espectador!");
            }
         }

         return false;
      }
   }
}
