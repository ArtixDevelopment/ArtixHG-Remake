package artix.artixhg.cmds.servercmds;

import java.util.ArrayList;
import artix.artixhg.utils.FakeUtils;
import artix.artixhg.utils.Permission;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class cmdFake implements CommandExecutor {
   public static ArrayList<Player> isFake = new ArrayList<>();

   public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
      if (!(sender instanceof Player)) {
         return true;
      } else {
         Player player = (Player)sender;
         if (label.equalsIgnoreCase("fake")) {
            if (player.hasPermission(Permission.getInstance().FAKE)) {
               if (args.length == 0) {
                  player.sendMessage("§cUtilize: /fake (nick|random)");
                  return true;
               }

               if (args[0].equalsIgnoreCase("random")) {
                  if (!isFake.contains(player)) {
                     isFake.add(player);
                     String random = FakeUtils.getInstance().getRandomNick();
                     player.setDisplayName("§7" + random);
                     player.setPlayerListName("§7" + args[0]);
                     
                     player.sendMessage("§aSeu disfarçe agora é: " + player.getDisplayName());
                  } else {
                     player.sendMessage("§cVocê já está disfarçado!");
                  }
               }

               if (args.length == 1) {
                  if (!isFake.contains(player)) {
                     isFake.add(player);
                     player.setDisplayName("§7" + args[0]);
                     player.setPlayerListName("§7" + args[0]);
                     
                     player.sendMessage("§aSeu disfarçe agora é: " + player.getDisplayName());
                  } else {
                     player.sendMessage("§cVocê já está disfarçado!");
                  }
               }
            } else {
               player.sendMessage("§cSem permissão!");
            }
         }

         if (label.equalsIgnoreCase("tfake")) {
            if (player.hasPermission(Permission.getInstance().FAKE)) {
               if (isFake.contains(player)) {
                  isFake.remove(player);
                  player.sendMessage("§cVocê removeu seu disfarçe!");
                  player.setDisplayName("§7" + player.getName());
                  player.setPlayerListName("§7" + player.getName());
                  
               } else {
                  player.sendMessage("§cVocê não está disfarçado!");
               }
            } else {
               player.sendMessage("§cSem permissão!");
            }
         }

         return false;
      }
   }
}
