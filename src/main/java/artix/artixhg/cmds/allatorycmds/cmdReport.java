package artix.artixhg.cmds.allatorycmds;

import java.util.ArrayList;
import artix.artixhg.principal.Main;
import artix.artixhg.utils.Permission;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class cmdReport implements CommandExecutor {
   ArrayList<Player> hasCooldown = new ArrayList<>();

   public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
      if (!(sender instanceof Player)) {
         return true;
      } else {
         final Player player = (Player)sender;
         if (label.equalsIgnoreCase("report")) {
            if (args.length <= 1) {
               player.sendMessage("§cUtilize: /report (nick) (motivo)");
               return true;
            }

            if (args.length >= 2) {
               Player target = Bukkit.getPlayerExact(args[0]);
               if (target == null) {
                  player.sendMessage("§cO jogador não foi encontrado!");
                  return true;
               }

               String reason = "";

               for(int i = 1; i < args.length; ++i) {
                  reason = reason + args[i] + " ";
               }

               if (this.hasCooldown.contains(player)) {
                  player.sendMessage("§cVocê já enviou um report recentemente, espere!");
                  return true;
               }

               Player[] var11;
               int var10 = (var11 = Bukkit.getOnlinePlayers().toArray(new Player[0])).length;

               for(int var9 = 0; var9 < var10; ++var9) {
                  Player all = var11[var9];
                  if (all.hasPermission(Permission.getInstance().REPORT)) {
                     all.sendMessage("");
                     all.sendMessage("§e§lNOVO REPORT:");
                     all.sendMessage("");
                     all.sendMessage("  §fReportado §a" + target.getName());
                     all.sendMessage("  §fMotivo §a" + reason);
                     all.sendMessage("  §fReporter §a" + player.getName());
                     all.sendMessage("");
                  }
               }

               player.sendMessage("§aVocê enviou um report!");
               this.hasCooldown.add(player);
               Bukkit.getScheduler().runTaskLater(Main.getPlugin(), new Runnable() {
                  public void run() {
                     cmdReport.this.hasCooldown.remove(player);
                  }
               }, 150L);
            }
         }

         return false;
      }
   }
}
