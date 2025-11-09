package artix.artixhg.cmds.allatorycmds;

import artix.artixhg.principal.Main;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class cmdLoja implements CommandExecutor {
   public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
      if (!(sender instanceof Player)) {
         return true;
      } else {
         Player player = (Player)sender;
         if (label.equalsIgnoreCase("loja") && args.length == 0) {
            player.sendMessage("");
            player.sendMessage("§a" + Main.SITE);
         }

         return false;
      }
   }
}
