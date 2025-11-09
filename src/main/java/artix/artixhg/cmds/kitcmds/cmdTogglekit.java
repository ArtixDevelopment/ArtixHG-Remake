package artix.artixhg.cmds.kitcmds;

import java.util.HashMap;
import artix.artixhg.api.KitAPI;
import artix.artixhg.manager.Manager;
import artix.artixhg.principal.Main;
import artix.artixhg.utils.Permission;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class cmdTogglekit implements CommandExecutor {
   public static HashMap<Player, String> hasSaveKit = new HashMap<>();
   public static HashMap<Player, String> hasSaveKit2 = new HashMap<>();

   public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
      if (!(sender instanceof Player)) {
         return true;
      } else {
         Player player = (Player)sender;
         if (label.equalsIgnoreCase("togglekit")) {
            if (player.hasPermission(Permission.getInstance().TOGGLEKIT)) {
               if (args.length == 0 || args.length == 1) {
                  player.sendMessage("§cUtilize: /togglekit (pri|sec) (on|off)");
                  return true;
               }

               Player all;
               int var7;
               int var8;
               Player[] var9;
               if (args[0].equalsIgnoreCase("pri")) {
                  if (args[1].equalsIgnoreCase("on")) {
                     if (Main.getPlugin().kit) {
                        player.sendMessage("§cOs kits primários já estão ativados!");
                     } else {
                        var8 = (var9 = Bukkit.getOnlinePlayers().toArray(new Player[0])).length;

                        for(var7 = 0; var7 < var8; ++var7) {
                           all = var9[var7];
                           KitAPI.getInstance().setKit(all, (String)hasSaveKit.get(all));
                        }

                        Bukkit.broadcastMessage("§aOs kits primários foram ativados!");
                        Manager.getInstance().sendWarn(player, "O " + player.getName() + " ativou os kits primários!");
                        Main.getPlugin().kit = true;
                     }
                  }

                  if (args[1].equalsIgnoreCase("off")) {
                     if (!Main.getPlugin().kit) {
                        player.sendMessage("§cOs kits primários já estão desativados!");
                     } else {
                        var8 = (var9 = Bukkit.getOnlinePlayers().toArray(new Player[0])).length;

                        for(var7 = 0; var7 < var8; ++var7) {
                           all = var9[var7];
                           hasSaveKit.put(all, KitAPI.getInstance().getKit(all));
                           KitAPI.getInstance().removeKit(all);
                        }

                        Bukkit.broadcastMessage("§cOs kits primários foram desativados!");
                        Manager.getInstance().sendWarn(player, "O " + player.getName() + " desativou os kits primários!");
                        Main.getPlugin().kit = false;
                     }
                  }
               }

               if (args[0].equalsIgnoreCase("sec")) {
                  if (args[1].equalsIgnoreCase("on")) {
                     if (Main.getPlugin().kit2) {
                        player.sendMessage("§cOs kits já estão ativados!");
                     } else {
                        var8 = (var9 = Bukkit.getOnlinePlayers().toArray(new Player[0])).length;

                        for(var7 = 0; var7 < var8; ++var7) {
                           all = var9[var7];
                           KitAPI.getInstance().setKit2(all, (String)hasSaveKit2.get(all));
                        }

                        Bukkit.broadcastMessage("§aOs kits secundários foram ativados!");
                        Manager.getInstance().sendWarn(player, "O " + player.getName() + " ativou os kits secundários!");
                        Main.getPlugin().kit2 = true;
                     }
                  }

                  if (args[1].equalsIgnoreCase("off")) {
                     if (!Main.getPlugin().kit2) {
                        player.sendMessage("§cOs kits já estão desativados!");
                     } else {
                        var8 = (var9 = Bukkit.getOnlinePlayers().toArray(new Player[0])).length;

                        for(var7 = 0; var7 < var8; ++var7) {
                           all = var9[var7];
                           hasSaveKit2.put(all, KitAPI.getInstance().getKit2(all));
                           KitAPI.getInstance().removeKit2(all);
                        }

                        Bukkit.broadcastMessage("§cOs kits secundários foram desativados!");
                        Manager.getInstance().sendWarn(player, "O " + player.getName() + " ativou os kits secundários!");
                        Main.getPlugin().kit2 = false;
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
