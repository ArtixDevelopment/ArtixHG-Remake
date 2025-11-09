package artix.artixhg.cmds.servercmds;

import artix.artixhg.manager.Manager;
import artix.artixhg.principal.Main;
import artix.artixhg.utils.Permission;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerPickupItemEvent;

public class cmdPickup implements CommandExecutor, Listener {
   public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
      if (!(sender instanceof Player)) {
         return true;
      } else {
         Player player = (Player)sender;
         if (label.equalsIgnoreCase("pickup")) {
            if (player.hasPermission(Permission.getInstance().PICKUP)) {
               if (args.length == 0) {
                  player.sendMessage("§cUtilize: /pickup (on|off)");
                  return true;
               }

               if (args[0].equalsIgnoreCase("on")) {
                  if (!Main.getPlugin().pickup) {
                     Main.getPlugin().pickup = true;
                     Bukkit.broadcastMessage("§aO modo pegar items do chão foi ativado!");
                     Manager.getInstance().sendWarn(player, "O " + player.getName() + " ativou o modo de pegar items do chão");
                  } else {
                     player.sendMessage("§cO modo de pegar items do chão já está ativado!");
                  }
               }

               if (args[0].equalsIgnoreCase("off")) {
                  if (Main.getPlugin().pickup) {
                     Main.getPlugin().pickup = false;
                     Bukkit.broadcastMessage("§aO modo pegar items do chão foi desativado!");
                     Manager.getInstance().sendWarn(player, "O " + player.getName() + " desativou o modo de pegar items do chão!");
                  } else {
                     player.sendMessage("§cO modo de pegar items do chão já está desativado!");
                  }
               }
            } else {
               player.sendMessage("§cSem permissão!");
            }
         }

         return false;
      }
   }

   @EventHandler
   public void onDrop(PlayerPickupItemEvent e) {
      if (!Main.getPlugin().pickup) {
         e.setCancelled(true);
      }

   }
}
