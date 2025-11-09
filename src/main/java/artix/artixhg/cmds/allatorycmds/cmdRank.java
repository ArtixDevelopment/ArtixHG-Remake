package artix.artixhg.cmds.allatorycmds;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class cmdRank implements CommandExecutor {
   public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
      if (!(sender instanceof Player)) {
         return true;
      } else {
         Player player = (Player)sender;
         if (label.equalsIgnoreCase("rank") && args.length == 0) {
            player.sendMessage("");
            player.sendMessage("§b§lINFORMAÇÕES:");
            player.sendMessage("");
            player.sendMessage("");
            player.sendMessage("§fsegue abaixo os ranks e suas respectivas 'metas'!");
            player.sendMessage("");
            player.sendMessage("§f- Unranked §fÉ preciso 0 kills!");
            player.sendMessage("§a☰ Primary §fÉ preciso 50 kills! ");
            player.sendMessage("§e☲ Advanced §fÉ preciso 100 kills! ");
            player.sendMessage("§1☷ Expert §fÉ preciso 150 kills! ");
            player.sendMessage("§7✶ Silver §fÉ preciso 200 kills! ");
            player.sendMessage("§e✶ Gold §fÉ preciso 300 kills! ");
            player.sendMessage("§b✦ Diamond §fÉ preciso 400 kills! ");
            player.sendMessage("§5✹ Elite §fÉ preciso 500 kills! ");
            player.sendMessage("§c✫ Master §fÉ preciso 600 kills! ");
            player.sendMessage("§4✪ Legendary §fÉ preciso 1000 kills! ");
            player.sendMessage("");
            player.sendMessage("");
            player.sendMessage("");
            return true;
         } else {
            return false;
         }
      }
   }
}
