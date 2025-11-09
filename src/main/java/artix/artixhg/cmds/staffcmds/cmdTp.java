package artix.artixhg.cmds.staffcmds;

import artix.artixhg.utils.Permission;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class cmdTp implements CommandExecutor {
   public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
      if (!(sender instanceof Player)) {
         return true;
      } else {
         Player player = (Player)sender;
         Player players;
         if (label.equalsIgnoreCase("tp")) {
            if (player.hasPermission(Permission.getInstance().TP)) {
               if (args.length == 0) {
                  player.sendMessage("§cUtilize: /tp (nick)");
                  return true;
               }

               if (args.length == 1) {
                  players = Bukkit.getPlayerExact(args[0]);
                  if (players != null) {
                     player.teleport(players);
                     player.sendMessage("§aVocê se teleportou até: " + players.getName());
                  }
               }
            } else {
               player.sendMessage("§cSem permissão!");
            }
         }

         if (label.equalsIgnoreCase("tphere")) {
            if (player.hasPermission(Permission.getInstance().TP)) {
               if (args.length == 0) {
                  player.sendMessage("§cUtilize: /tphere (nick)");
                  return true;
               }

               if (args.length == 1) {
                  players = Bukkit.getPlayerExact(args[0]);
                  player.sendMessage("§aVocê puxou: " + players.getName());
                  players.teleport(player);
               }
            } else {
               player.sendMessage("§cSem permissão!");
            }
         }

         if (label.equalsIgnoreCase("tpall")) {
            if (player.hasPermission(Permission.getInstance().TP)) {
               Player[] var9;
               int var8 = (var9 = Bukkit.getOnlinePlayers().toArray(new Player[0])).length;

               for(int var7 = 0; var7 < var8; ++var7) {
                  players = var9[var7];
                  players.teleport(player);
               }

               player.sendMessage("§aVocê puxou todos até você.");
            } else {
               player.sendMessage("§cSem permissão!");
            }
         }

         return false;
      }
   }
}
