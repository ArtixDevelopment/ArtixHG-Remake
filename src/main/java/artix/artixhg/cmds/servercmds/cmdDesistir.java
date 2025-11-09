package artix.artixhg.cmds.servercmds;

import artix.artixhg.api.KitAPI;
import artix.artixhg.api.PlayerAPI;
import artix.artixhg.manager.Manager;
import artix.artixhg.principal.Main;
import artix.artixhg.principal.StateEnum;
import artix.artixhg.utils.Permission;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class cmdDesistir implements CommandExecutor {
   public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
      if (!(sender instanceof Player)) {
         return true;
      } else {
         Player player = (Player)sender;
         if (label.equalsIgnoreCase("desistir") && args.length == 0) {
            if (Main.state == StateEnum.STARTING || Main.state == StateEnum.END) {
               player.sendMessage("§cVocê não pode desistir da partida agora!");
               return true;
            }

            if (!PlayerAPI.getInstance().hasEspectator(player)) {
               String kit;
               if (player.hasPermission(Permission.getInstance().ADMIN)) {
                  kit = KitAPI.getInstance().getKit(player) + " e " + KitAPI.getInstance().getKit2(player);
                  Bukkit.broadcastMessage("§c" + player.getName() + "§l(" + kit + ") §cnão aguente a pressão e desistiu!");
                  player.performCommand("admin");
                  Manager.getInstance().checkWin();
               } else if (player.hasPermission(Permission.getInstance().SPECT)) {
                  kit = KitAPI.getInstance().getKit(player) + " e " + KitAPI.getInstance().getKit2(player);
                  Bukkit.broadcastMessage("§c" + player.getName() + "§l(" + kit + ") §cnão aguente a pressão e desistiu!");
                  Manager.getInstance().setSpectador(player);
                  Manager.getInstance().checkWin();
               } else if (player.hasPermission(Permission.getInstance().SPECT) || player.hasPermission(Permission.getInstance().ADMIN)) {
                  kit = KitAPI.getInstance().getKit(player) + " e " + KitAPI.getInstance().getKit2(player);
                  Bukkit.broadcastMessage("§c" + player.getName() + "§l(" + kit + ") §cnão aguente a pressão e desistiu!");
                  player.kickPlayer("§cVocê desistiu da partida!\n\n!§cCompre VIP para poder espectar a partida!\n§cMais informações em: " + Main.SITE);
                  Manager.getInstance().checkWin();
               }
            } else {
               player.sendMessage("§cVocê já está espectando!");
            }
         }

         return false;
      }
   }
}
