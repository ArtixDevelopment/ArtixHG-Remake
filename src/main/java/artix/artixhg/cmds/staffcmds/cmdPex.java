package artix.artixhg.cmds.staffcmds;

import artix.artixhg.manager.Manager;
import artix.artixhg.utils.Permission;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class cmdPex implements CommandExecutor {
   static String group_default = "default";
   String[] groups = new String[]{"default", "copa", "mvp", "vip", "pro", "ultra", "chartey", "youtuber", "youtuberplus", "trial", "dev", "mod", "admin", "dono"};

   public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
      if (!(sender instanceof Player)) {
         return true;
      } else {
         Player player = (Player)sender;
         int var8;
         if (label.equalsIgnoreCase("permission")) {
            if (player.hasPermission(Permission.getInstance().PERMISSION)) {
               if (args.length == 0 || args.length == 1) {
                  player.sendMessage("§cUtilize: /permission (add|remove) (group) (permission)");
                  return true;
               }

               String group;
               int var12;
               String[] var13;
               if (args[0].equalsIgnoreCase("add")) {
                  var8 = (var13 = this.groups).length;

                  for(var12 = 0; var12 < var8; ++var12) {
                     group = var13[var12];
                     if (args[1].equalsIgnoreCase(group)) {
                        player.sendMessage("§aVocê adicionou a permissão: " + args[2].toLowerCase() + " para o grupo " + group);
                        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "pex group " + group + " add " + args[2]);
                        Manager.getInstance().sendWarn(player, "O " + player.getName() + " adicionou uma permissão ao grupo " + group + "!");
                     }
                  }
               }

               if (args[0].equalsIgnoreCase("remove")) {
                  var8 = (var13 = this.groups).length;

                  for(var12 = 0; var12 < var8; ++var12) {
                     group = var13[var12];
                     if (args[1].equalsIgnoreCase(group)) {
                        player.sendMessage("§aVocê removeu a permissão: " + args[2].toLowerCase() + " para o grupo: " + group);
                        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "pex group " + group + " remove " + args[2]);
                        Manager.getInstance().sendWarn(player, "O " + player.getName() + " removeu uma pemrissão do grupo " + group + "!");
                     }
                  }
               }
            }
         } else if (label.equalsIgnoreCase("groupset") && player.hasPermission(Permission.getInstance().GROUPSET)) {
            if (args.length == 0 || args.length == 1) {
               player.sendMessage("§cUtilize: /groupset (nick) (group)");
               return true;
            }

            Player target = Bukkit.getPlayerExact(args[0]);
            if (target != null) {
               String[] var10;
               int var9 = (var10 = this.groups).length;

               for(var8 = 0; var8 < var9; ++var8) {
                  String group = var10[var8];
                  if (args[1].equalsIgnoreCase(group)) {
                     player.sendMessage("§cVocê setou o grupo: " + group + " para o jogador: " + target.getName());
                     target.sendMessage("§aVocê recebeu o grupo: " + group + " de: " + player.getName());
                     Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "pex user " + target.getName() + " group set " + group_default);
                     Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "pex user " + target.getName() + " group set " + group);
                     Manager.getInstance().sendWarn(player, "O " + player.getName() + " setou o grupo " + group + " para " + target.getName() + "!");
                  }
               }
            } else {
               player.sendMessage("§cO jogador não foi encontrado!");
            }
         }

         return false;
      }
   }
}
