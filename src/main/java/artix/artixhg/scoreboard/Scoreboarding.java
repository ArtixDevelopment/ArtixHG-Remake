package artix.artixhg.scoreboard;

import artix.artixhg.api.ConfigAPI;
import artix.artixhg.api.KitAPI;
import artix.artixhg.api.ScoreboardAPI;
import artix.artixhg.api.StatsAPI;
import artix.artixhg.manager.Manager;
import artix.artixhg.principal.Main;
import artix.artixhg.principal.StateEnum;
import artix.artixhg.utils.Countdown;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.util.List;

public class Scoreboarding {
   static Scoreboarding scoreboard = new Scoreboarding();

   public static Scoreboarding getInstance() {
      return scoreboard;
   }

   private String replacePlaceholders(String line, Player player) {
      FileConfiguration config = Main.getPlugin().getConfig();
      String time = Countdown.getCountDown().Timer(Countdown.getCountDown().getTime());
      int players = Bukkit.getOnlinePlayers().size();
      long admins = Bukkit.getOnlinePlayers().stream().filter(p -> p.hasPermission("artixhg.cmd.admin")).count();
      String kit1 = KitAPI.getInstance().getKit(player);
      String kit2 = KitAPI.getInstance().getKit2(player);
      int kills = StatsAPI.getInstance().getKills(player);
      String rank = Manager.getInstance().getSimbolRanking(player);
      String rankName = Manager.getInstance().getRankName(player);
      String rankWithPosition = Manager.getInstance().getRankWithPosition(player);
      String site = config.getString("settings.site", "loja.artixdevelopment.com");
      
      boolean isDuoKit = Main.getPlugin().duoKit();
      boolean isKit2Enabled = Main.getPlugin().kit2;
      boolean showKit2 = isDuoKit && isKit2Enabled;
      String modo = showKit2 ? "DoubleKit" : "SingleKit";

      return line
         .replace("{time}", time)
         .replace("{players}", String.valueOf(players))
         .replace("{admins}", String.valueOf(admins))
         .replace("{kit1}", kit1)
         .replace("{kit2}", kit2)
         .replace("{kit}", kit1)
         .replace("{kills}", String.valueOf(kills))
         .replace("{rank}", rankWithPosition) // Usa rank com posição por padrão
         .replace("{rank_symbol}", rank)
         .replace("{rank_name}", rankName)
         .replace("{rank_position}", artix.artixhg.manager.GlobalRankingManager.getInstance().getFormattedPosition(player))
         .replace("{rank_with_position}", rankWithPosition)
         .replace("{modo}", modo)
         .replace("{site}", site);
   }

   private void buildScoreboard(Player player, String state, String type) {
      if (player == null || Main.hasScore != null && Main.hasScore.contains(player)) {
         ScoreboardAPI sb = new ScoreboardAPI(" ");
         sb.build();
         sb.send(player);
         return;
      }

      FileConfiguration config = ConfigAPI.getInstance().getConfig("scoreboards");
      String title = ScoreboardTitleAnimation.getInstance().getCurrentTitle();
      List<String> lines = config.getStringList(state + "." + type + ".lines");
      if (lines == null) lines = new java.util.ArrayList<>();

      boolean isDuoKit = Main.getPlugin().duoKit();
      boolean isKit2Enabled = Main.getPlugin().kit2;
      boolean showKit2 = isDuoKit && isKit2Enabled;
      
      ScoreboardAPI sb = new ScoreboardAPI(title);
      for (String line : lines) {
         if (!showKit2 && (line.contains("Kit 2:") || line.contains("{kit2}"))) {
            continue;
         }
         
         String processedLine = ChatColor.translateAlternateColorCodes('&', replacePlaceholders(line, player));
         if (!showKit2 && processedLine.contains("Kit 1:")) {
            processedLine = processedLine.replace("Kit 1:", "Kit:");
         }
         
         if (!processedLine.trim().isEmpty()) {
            sb.setLine(processedLine);
         }
      }
      sb.build();
      sb.send(player);
      
      Manager.getInstance().updatePlayerSuffix(player);
   }

   public void setScoreboard(Player player) {
      if (player == null) return;

      if (Main.state == StateEnum.LOBBY) {
         if (player.hasPermission("artixhg.cmd.admin")) {
            buildScoreboard(player, "lobby", "admin");
         } else {
            buildScoreboard(player, "lobby", "player");
         }
      } else if (Main.state == StateEnum.STARTING) {
         if (player.hasPermission("artixhg.cmd.admin")) {
            buildScoreboard(player, "starting", "admin");
         } else {
            buildScoreboard(player, "starting", "player");
         }
      } else if (Main.state == StateEnum.INVINCIBILITY) {
         if (player.hasPermission("artixhg.cmd.admin")) {
            buildScoreboard(player, "invincibility", "admin");
         } else {
            buildScoreboard(player, "invincibility", "player");
         }
      } else if (Main.state == StateEnum.GAME) {
         if (player.hasPermission("artixhg.cmd.admin")) {
            buildScoreboard(player, "game", "admin");
         } else {
            buildScoreboard(player, "game", "player");
         }
      } else if (Main.state == StateEnum.END) {
         if (player.hasPermission("artixhg.cmd.admin")) {
            buildScoreboard(player, "end", "admin");
         } else {
            buildScoreboard(player, "end", "player");
         }
      }
   }
}
