package artix.artixhg.cmds.staffcmds;

import artix.artixhg.api.ConfigAPI;
import artix.artixhg.utils.Permission;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class cmdBug implements CommandExecutor {
   public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
      if (!(sender instanceof Player)) {
         return true;
      } else {
         Player player = (Player)sender;
         if (label.equalsIgnoreCase("reportbug")) {
            if (player.hasPermission(Permission.getInstance().ADMIN)) {
               if (args.length == 0) {
                  player.sendMessage("§cUtilize: /reportbug (bug)");
                  return true;
               }

               String reason = "";

               for(int i = 1; i < args.length; ++i) {
                  reason = reason + args[i] + " ";
               }

               player.sendMessage("§aVocê reportou o bug: " + reason + ", em breve será corrijido!");
               ConfigAPI.getInstance().getBugs().set("bugs." + player.getUniqueId() + ".nick", player.getName());
               ConfigAPI.getInstance().getBugs().set("bugs." + player.getUniqueId() + ".bug", reason);
               ConfigAPI.getInstance().save("bugs", ConfigAPI.getInstance().getBugs());
            } else {
               player.sendMessage("§cSem permissão!");
            }
         }

         return false;
      }
   }
}
