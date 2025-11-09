package artix.artixhg.cmds.staffcmds;

import artix.artixhg.api.PlayerAPI;
import artix.artixhg.utils.Permission;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class cmdSc implements CommandExecutor {
   public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
      if (!(sender instanceof Player)) {
         return true;
      } else {
         Player player = (Player)sender;
         if (label.equalsIgnoreCase("sc")) {
            if (player.hasPermission(Permission.getInstance().SC)) {
               if (args.length == 0) {
                  player.sendMessage("§cUtilize: /sc (on|off)");
                  return true;
               }

               if (args[0].equalsIgnoreCase("on")) {
                  if (!PlayerAPI.getInstance().hasSc(player)) {
                     PlayerAPI.getInstance().addSc(player);
                     player.sendMessage("§aVocê entrou no staffchat!");
                  } else {
                     player.sendMessage("§cVocê já está no staffchat!");
                  }
               }

               if (args[0].equalsIgnoreCase("off")) {
                  if (PlayerAPI.getInstance().hasSc(player)) {
                     PlayerAPI.getInstance().removeSc(player);
                     player.sendMessage("§cVocê saiu do staffchat!");
                  } else {
                     player.sendMessage("§cVocê não está no staffchat!");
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
