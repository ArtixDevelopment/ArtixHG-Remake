package artix.artixhg.cmds.allatorycmds;

import artix.artixhg.principal.Main;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class cmdLoja implements CommandExecutor {
   public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
      if (!(sender instanceof Player)) {
         return true;
      } else {
         Player player = (Player)sender;
         if (label.equalsIgnoreCase("loja")) {
            String site = Main.getPlugin().getConfig().getString("settings.site", "loja.artixdevelopment.com");
            player.sendMessage("");
            player.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b&l=== &a&lLOJA &b&l==="));
            player.sendMessage("");
            player.sendMessage(ChatColor.translateAlternateColorCodes('&', "&aSite: &e" + site));
            player.sendMessage(ChatColor.translateAlternateColorCodes('&', "&7Clique no link acima para acessar nossa loja!"));
            player.sendMessage("");
         }

         return false;
      }
   }
}
