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
import org.bukkit.event.entity.EntityDamageEvent;

public class cmdDano implements CommandExecutor, Listener {
   public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
      if (!(sender instanceof Player)) {
         return true;
      } else {
         Player player = (Player)sender;
         if (label.equalsIgnoreCase("dano")) {
            if (player.hasPermission(Permission.getInstance().DANO)) {
               if (args.length == 0) {
                  player.sendMessage("§cUtilize: /dano (on|off)");
                  return true;
               }

               if (args[0].equalsIgnoreCase("on")) {
                  if (Main.getPlugin().dano) {
                     player.sendMessage("§cO dano já está ativado!");
                  } else {
                     Bukkit.broadcastMessage("§aO dano está ativado!");
                     Manager.getInstance().sendWarn(player, "O " + player.getName() + " ativou o dano global!");
                     Main.getPlugin().dano = true;
                  }
               }

               if (args[0].equalsIgnoreCase("off")) {
                  if (!Main.getPlugin().dano) {
                     player.sendMessage("§cO dano já está desativado!");
                  } else {
                     Bukkit.broadcastMessage("§aO dano está desativado!");
                     Manager.getInstance().sendWarn(player, "O " + player.getName() + " desativou o dano global!");
                     Main.getPlugin().dano = false;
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
   public void onDamage(EntityDamageEvent e) {
      if (e.getEntity() instanceof Player) {
         if (!Main.getPlugin().dano) {
            e.setCancelled(true);
         }

      }
   }
}
