package artix.artixhg.cmds.staffcmds;

import artix.artixhg.manager.Manager;
import artix.artixhg.utils.Permission;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class cmdInvsee implements CommandExecutor {
   public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
      if (!(sender instanceof Player)) {
         return true;
      } else {
         Player player = (Player)sender;
         if (label.equalsIgnoreCase("invsee")) {
            if (player.hasPermission(Permission.getInstance().ADMIN)) {
               if (args.length == 0) {
                  player.sendMessage("§cUtilize: /invsee (nick)");
                  return true;
               }

               if (args.length == 1) {
                  Player target = Bukkit.getPlayerExact(args[0]);
                  if (target != null) {
                     player.openInventory(target.getInventory());
                     player.sendMessage("§aVocê abriu o inventário de: " + target.getName());
                     Manager.getInstance().sendWarn(player, "O " + player.getName() + " está olhando o inventário de " + target.getName() + "!");
                  } else {
                     player.sendMessage("§cO jogador não foi encontrado!");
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
