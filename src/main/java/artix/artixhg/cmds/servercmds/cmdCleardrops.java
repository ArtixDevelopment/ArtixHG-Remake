package artix.artixhg.cmds.servercmds;

import java.util.Iterator;
import artix.artixhg.manager.Manager;
import artix.artixhg.utils.Permission;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;

public class cmdCleardrops implements CommandExecutor {
   public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
      if (!(sender instanceof Player)) {
         return true;
      } else {
         Player player = (Player)sender;
         if (label.equalsIgnoreCase("cleardrops")) {
            if (player.hasPermission(Permission.getInstance().CLEARDROPS)) {
               if (args.length == 0) {
                  Iterator<Entity> var7 = Bukkit.getWorld("world").getEntities().iterator();

                  while(var7.hasNext()) {
                     Entity entity = (Entity)var7.next();
                     if (entity instanceof Item) {
                        entity.remove();
                     }
                  }

                  Bukkit.broadcastMessage("§aO chão foi limpo!");
                  Manager.getInstance().sendWarn(player, "O " + player.getName() + " limpou o chão!");
               }
            } else {
               player.sendMessage("§cSem permissão!");
            }
         }

         return false;
      }
   }
}
