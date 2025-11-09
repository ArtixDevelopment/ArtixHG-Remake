package artix.artixhg.cmds.kitcmds;

import artix.artixhg.api.PlayerAPI;
import artix.artixhg.utils.Permission;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class cmdSKit implements CommandExecutor {
   public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
      if (!(sender instanceof Player)) {
         return true;
      } else {
         Player player = (Player)sender;
         if (label.equalsIgnoreCase("skit")) {
            if (player.hasPermission(Permission.getInstance().SKIT)) {
               if (args.length == 0) {
                  player.sendMessage("§cUtilize: /skit (all|nick)");
                  return true;
               }

               Player players;
               if (args[0].equalsIgnoreCase("all") && player.hasPermission(Permission.getInstance().SKIT)) {
                  Player[] var9;
                  int var8 = (var9 = PlayerAPI.getInstance().getPlayers()).length;

                  for(int var7 = 0; var7 < var8; ++var7) {
                     players = var9[var7];
                     if (PlayerAPI.getInstance().hasPlayer(players)) {
                        players.getInventory().setContents(player.getInventory().getContents());
                        players.getInventory().setArmorContents(player.getInventory().getArmorContents());
                     }
                  }

                  Bukkit.broadcastMessage("§a" + player.getName() + " setou o próprio inventário para todos!");
               }

               players = Bukkit.getPlayerExact(args[0]);
               if (players != null) {
                  if (PlayerAPI.getInstance().hasPlayer(players)) {
                     players.getInventory().setContents(player.getInventory().getContents());
                     players.getInventory().setArmorContents(player.getInventory().getArmorContents());
                     players.sendMessage("§a" + player.getName() + " setou seu próprio inventário para você!");
                     player.sendMessage("§cVocê setou seu inventário para: " + players.getName());
                  } else {
                     player.sendMessage("§cEste jogador não está jogando!");
                  }
               } else {
                  player.sendMessage("§cO jogador não foi encontrado!");
               }
            } else {
               player.sendMessage("§cSem permissão!");
            }
         }

         return false;
      }
   }
}
