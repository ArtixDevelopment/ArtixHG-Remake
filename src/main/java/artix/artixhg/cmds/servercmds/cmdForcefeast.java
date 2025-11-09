package artix.artixhg.cmds.servercmds;

import java.util.Random;
import artix.artixhg.manager.FeastManager;
import artix.artixhg.manager.Manager;
import artix.artixhg.principal.Main;
import artix.artixhg.principal.StateEnum;
import artix.artixhg.utils.Permission;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class cmdForcefeast implements CommandExecutor {
   public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
      if (!(sender instanceof Player)) {
         return true;
      } else {
         Player player = (Player)sender;
         if (label.equalsIgnoreCase("forcefeast")) {
            if (Main.state == StateEnum.STARTING) {
               return true;
            }

            if (player.hasPermission(Permission.getInstance().FORCEFEAST)) {
               if (!FeastManager.getInstance().feastspawnado) {
                  int x = (new Random()).nextInt(80);
                  int z = (new Random()).nextInt(80);
                  int y = 100;
                  boolean stop = false;

                  Location location;
                  do {
                     location = new Location(Bukkit.getWorld("world"), (double)x, (double)y, (double)z);
                     if (location.getBlock().getType() == Material.AIR) {
                        --y;
                     } else {
                        location = new Location(Bukkit.getWorld("world"), (double)x, (double)y, (double)z);
                        stop = true;
                     }
                  } while(!stop);

                  FeastManager.getInstance().initialiseFeast(location);
                  Manager.getInstance().sendWarn(player, "O " + player.getName() + " adiantou o tempo do feast para 5 minutos!");
               } else if (FeastManager.getInstance().feastpronto) {
                  player.sendMessage("§cO feast já está pronto!");
               } else {
                  FeastManager.getInstance().feasttime = 6;
                  player.sendMessage("§aVocê adiantou o tempo do feast para: 6s.");
                  Manager.getInstance().sendWarn(player, "O " + player.getName() + " adiantou o tempo do feast para 6 segundos");
               }
            } else {
               player.sendMessage("§cSem permissão!");
            }
         }

         return false;
      }
   }
}
