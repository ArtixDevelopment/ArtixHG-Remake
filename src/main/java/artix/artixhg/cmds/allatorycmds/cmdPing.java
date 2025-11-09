package artix.artixhg.cmds.allatorycmds;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;

public class cmdPing implements CommandExecutor {
   public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
      if (!(sender instanceof Player)) {
         return true;
      } else {
         Player player = (Player)sender;
         if (label.equalsIgnoreCase("ping")) {
            if (args.length == 0) {
               int ping = ((CraftPlayer)player).getHandle().ping;
               player.sendMessage("§aSeu ping é de: " + ping + "ms!");
               return true;
            }

            Player target = Bukkit.getPlayerExact(args[0]);
            if (target != null) {
               int ping = ((CraftPlayer)target).getHandle().ping;
               player.sendMessage("§aO ping de " + target.getName() + " é de " + ping + "ms!");
            } else {
               player.sendMessage("§cO jogador não foi encontrado!");
            }
         }

         return false;
      }
   }
}
