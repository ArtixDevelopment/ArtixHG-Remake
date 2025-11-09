package artix.artixhg.cmds.allatorycmds;

import artix.artixhg.manager.FeastManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class cmdFeast implements CommandExecutor {
   public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
      if (!(sender instanceof Player)) {
         return true;
      } else {
         Player player = (Player)sender;
         if (label.equalsIgnoreCase("feast")) {
            if (!FeastManager.getInstance().feastspawnado) {
               player.sendMessage("§cO feast ainda não foi anúnciado!");
            } else {
               player.setCompassTarget(FeastManager.getInstance().feast);
               player.sendMessage("§aBússola apontando diretamente para o Feast!");
            }
         }

         return false;
      }
   }
}
