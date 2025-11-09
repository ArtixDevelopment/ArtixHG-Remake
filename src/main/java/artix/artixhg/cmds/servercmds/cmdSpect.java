package artix.artixhg.cmds.servercmds;

import java.util.ArrayList;
import artix.artixhg.api.PlayerAPI;
import artix.artixhg.utils.Permission;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class cmdSpect implements CommandExecutor {
   ArrayList<Player> hasOff = new ArrayList<>();

   public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
      if (!(sender instanceof Player)) {
         return true;
      } else {
         Player player = (Player)sender;
         if (label.equalsIgnoreCase("specs")) {
            if (player.hasPermission(Permission.getInstance().ADMIN)) {
               if (args.length == 0) {
                  player.sendMessage("§cUtilize: /specs (on|off)");
                  return true;
               }

               Player all;
               int var7;
               int var8;
               Player[] var9;
               Player specs;
               int var11;
               int var12;
               Player[] var13;
               if (args[0].equalsIgnoreCase("on")) {
                  if (this.hasOff.contains(player)) {
                     player.sendMessage("§cOs espectadores já estão ativados para você!");
                  } else {
                     player.sendMessage("§aVocê desativou os espectadores para si mesmo!");
                     this.hasOff.add(player);
                     var8 = (var9 = Bukkit.getOnlinePlayers().toArray(new Player[0])).length;

                     for(var7 = 0; var7 < var8; ++var7) {
                        all = var9[var7];
                        var12 = (var13 = PlayerAPI.getInstance().getAdmins()).length;

                        for(var11 = 0; var11 < var12; ++var11) {
                           specs = var13[var11];
                           all.hidePlayer(specs);
                        }
                     }
                  }
               }

               if (args[0].equalsIgnoreCase("off")) {
                  if (!this.hasOff.contains(player)) {
                     player.sendMessage("§cOs espectadores já estão desativados para você!");
                  } else {
                     player.sendMessage("§aVocê ativou os espectadores para si mesmo!");
                     this.hasOff.remove(player);
                     var8 = (var9 = Bukkit.getOnlinePlayers().toArray(new Player[0])).length;

                     for(var7 = 0; var7 < var8; ++var7) {
                        all = var9[var7];
                        var12 = (var13 = PlayerAPI.getInstance().getAdmins()).length;

                        for(var11 = 0; var11 < var12; ++var11) {
                           specs = var13[var11];
                           all.showPlayer(specs);
                        }
                     }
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
