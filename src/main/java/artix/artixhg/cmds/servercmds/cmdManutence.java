package artix.artixhg.cmds.servercmds;

import artix.artixhg.manager.Manager;
import artix.artixhg.principal.Main;
import artix.artixhg.utils.Permission;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class cmdManutence implements CommandExecutor {
   public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
      if (!(sender instanceof Player)) {
         return true;
      } else {
         Player player = (Player)sender;
         if (label.equalsIgnoreCase("manutencao")) {
            if (player.hasPermission(Permission.getInstance().MANUTENCAO)) {
               if (args.length == 0) {
                  player.sendMessage("§cUtilize: /manutencao (on|off)");
                  return true;
               }

               if (args[0].equalsIgnoreCase("on")) {
                  if (Main.getPlugin().manutencao) {
                     player.sendMessage("§cO modo manutenção já está ativado!");
                  } else {
                     Main.getPlugin().manutencao = true;
                     Bukkit.broadcastMessage("§cO modo manutenção foi ativado!");
                     Player[] var9;
                     int var8 = (var9 = Bukkit.getOnlinePlayers().toArray(new Player[0])).length;

                     for(int var7 = 0; var7 < var8; ++var7) {
                        Player all = var9[var7];
                        if (!all.hasPermission(Permission.getInstance().ADMIN)) {
                           all.kickPlayer("§cO servidor entrou em manutenção!§cVoltarmos mais tarde, aguarde!§cPara ficar por dentro de nossas atualizações siga-nos no twitter: @brxwk");
                        }
                     }

                     Manager.getInstance().sendWarn(player, "O " + player.getName() + " ativou o modo manutenção no servidor!");
                  }
               }

               if (args[0].equalsIgnoreCase("off")) {
                  if (Main.getPlugin().manutencao) {
                     Main.getPlugin().manutencao = false;
                     Bukkit.broadcastMessage("§aO modo manutenção foi desativado!");
                     Manager.getInstance().sendWarn(player, "O " + player.getName() + " removeu o modo manutenção do servidor!");
                  } else {
                     player.sendMessage("§cO modo manutenção já está desativado!");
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
