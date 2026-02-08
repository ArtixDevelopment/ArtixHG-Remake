package artix.artixhg.cmds.allatorycmds;

import artix.artixhg.api.KitAPI;
import artix.artixhg.api.PlayerAPI;
import artix.artixhg.principal.Main;
import artix.artixhg.principal.StateEnum;
import artix.artixhg.utils.Countdown;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class cmdInfo implements CommandExecutor {
   public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
      if (!(sender instanceof Player)) {
         return true;
      } else {
         Player player = (Player)sender;
         if (label.equalsIgnoreCase("info")) {
            if (Main.state == StateEnum.LOBBY) {
               player.sendMessage("");
               player.sendMessage("§b§lINFORMAÇÕES");
               player.sendMessage("");
               player.sendMessage("  §fEstágio §eLobby");
               player.sendMessage("  §fUse §b/hg list §fpara ver salas e §b/hg join <sala> §fpara entrar.");
               player.sendMessage("");
               return true;
            }
            if (Main.state == StateEnum.STARTING) {
               player.sendMessage("");
               player.sendMessage("§b§lINFORMAÇÕES");
               player.sendMessage("");
               player.sendMessage("  §fEstágio §aIniciando");
               player.sendMessage("  §fTempo §a" + Countdown.getCountDown().Timer(Countdown.getCountDown().getTime()));
               if (Main.getPlugin().duoKit()) {
                  player.sendMessage("  §fKit primário §b" + KitAPI.getInstance().getKit(player));
                  player.sendMessage("  §fKit secundário §b" + KitAPI.getInstance().getKit2(player));
                  player.sendMessage("");
               } else {
                  player.sendMessage("  §fKit §a" + KitAPI.getInstance().getKit(player));
                  player.sendMessage("");
               }
            } else if (Main.state == StateEnum.INVINCIBILITY) {
               player.sendMessage("");
               player.sendMessage("§b§lINFORMAÇÕES");
               player.sendMessage("");
               player.sendMessage("  §fEstágio §aIniciando");
               player.sendMessage("  §fTempo §7" + Countdown.getCountDown().Timer(Countdown.getCountDown().getTime()));
               if (Main.getPlugin().duoKit()) {
                  player.sendMessage("  §fKit primário §b" + KitAPI.getInstance().getKit(player));
                  player.sendMessage("  §fKit secundário §b" + KitAPI.getInstance().getKit2(player));
                  player.sendMessage("");
               } else {
                  player.sendMessage("  §fKit §b" + KitAPI.getInstance().getKit(player));
                  player.sendMessage("");
               }

               player.sendMessage("  §fKills §a" + PlayerAPI.getInstance().getKills(player));
            } else if (Main.state == StateEnum.GAME) {
               player.sendMessage("");
               player.sendMessage("§b§lINFORMAÇÕES");
               player.sendMessage("");
               player.sendMessage("  §fEstágio §aIniciando");
               player.sendMessage("  §fTempo §7" + Countdown.getCountDown().Timer(Countdown.getCountDown().getTime()));
               if (Main.getPlugin().duoKit()) {
                  player.sendMessage("  §fKit primário §b" + KitAPI.getInstance().getKit(player));
                  player.sendMessage("  §fKit secundário §b" + KitAPI.getInstance().getKit2(player));
                  player.sendMessage("");
               } else {
                  player.sendMessage("  §fKit §b" + KitAPI.getInstance().getKit(player));
               }

               player.sendMessage("  §fKills §a" + PlayerAPI.getInstance().getKills(player));
               player.sendMessage("");
            } else if (Main.state == StateEnum.END) {
               player.sendMessage("");
               player.sendMessage("§b§lINFORMAÇÕES");
               player.sendMessage("");
               player.sendMessage("  §fEstágio §aIniciando");
               player.sendMessage("  §fTempo §7" + Countdown.getCountDown().Timer(Countdown.getCountDown().getTime()));
               if (Main.getPlugin().duoKit()) {
                  player.sendMessage("  §fKit primário §b" + KitAPI.getInstance().getKit(player));
                  player.sendMessage("  §fKit secundário §b" + KitAPI.getInstance().getKit2(player));
               } else {
                  player.sendMessage("  §fKit §b" + KitAPI.getInstance().getKit(player));
               }

               player.sendMessage("  §fKills §a" + PlayerAPI.getInstance().getKills(player));
               player.sendMessage("");
            }
         }

         return false;
      }
   }
}
