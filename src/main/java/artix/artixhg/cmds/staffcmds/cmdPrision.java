package artix.artixhg.cmds.staffcmds;

import artix.artixhg.manager.Manager;
import artix.artixhg.utils.Permission;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class cmdPrision implements CommandExecutor {
   public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
      if (!(sender instanceof Player)) {
         return true;
      } else {
         Player player = (Player)sender;
         if (label.equalsIgnoreCase("prision")) {
            if (player.hasPermission(Permission.getInstance().PRISION)) {
               if (args.length == 0) {
                  player.sendMessage("§cUtilize: /prision (nick)");
                  return true;
               }

               if (args.length == 1) {
                  if (args[0] == null || args[0].isEmpty() || args[0].length() > 16) {
                     player.sendMessage("§cNome de jogador inválido!");
                     return true;
                  }
                  Player target = Bukkit.getPlayerExact(args[0]);
                  if (target == null) {
                     player.sendMessage("§cEste jogador não foi encontrado!");
                     return true;
                  }
                  if (target == player) {
                     player.sendMessage("§cVocê não pode prender a si mesmo!");
                     return true;
                  }
                  
                  target.getLocation().add(0.0D, 13.0D, 0.0D).getBlock().setType(Material.BEDROCK);
                  target.getLocation().add(0.0D, 11.0D, 1.0D).getBlock().setType(Material.BEDROCK);
                  target.getLocation().add(1.0D, 11.0D, 0.0D).getBlock().setType(Material.BEDROCK);
                  target.getLocation().add(0.0D, 11.0D, -1.0D).getBlock().setType(Material.BEDROCK);
                  target.getLocation().add(-1.0D, 11.0D, 0.0D).getBlock().setType(Material.BEDROCK);
                  target.getLocation().add(0.0D, 10.0D, 0.0D).getBlock().setType(Material.BEDROCK);
                  target.teleport(target.getLocation().add(0.0D, 11.0D, -0.05D));
                  player.sendMessage("§aVocê prendeu o jogador: " + target.getName());
                  Manager.getInstance().sendWarn(player, "O " + player.getName() + " prendeu " + target.getName() + "!");
               }
            } else {
               player.sendMessage("§cSem permissão!");
            }
         }

         return false;
      }
   }
}
