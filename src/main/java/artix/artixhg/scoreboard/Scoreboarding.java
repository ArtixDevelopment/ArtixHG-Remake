package artix.artixhg.scoreboard;

import artix.artixhg.api.KitAPI;
import artix.artixhg.api.ScoreboardAPI;
import artix.artixhg.principal.Main;
import artix.artixhg.principal.StateEnum;
import artix.artixhg.api.PlayerAPI;
import artix.artixhg.utils.Countdown;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class Scoreboarding {
   static Scoreboarding scoreboard = new Scoreboarding();

   public static Scoreboarding getInstance() {
      return scoreboard;
   }

   public void setScoreboard(Player player) {
      if (player == null) return;
      
      ScoreboardAPI sb;
      if (Main.state != null && Main.state == StateEnum.STARTING) {
         if (Main.hasScore != null && !Main.hasScore.contains(player)) {
            if (player.hasPermission("artixhg.cmd.admin")) {
               sb = new ScoreboardAPI("§b§lHG A1");
               sb.setLine("");
               sb.setLine("§fInicia em: §a" + Countdown.getCountDown().Timer(Countdown.getCountDown().getTime()));
               sb.setLine("§fJogadores: §7" + Bukkit.getOnlinePlayers().size());
               sb.setLine("");
               sb.setLine("§cMODO VANISH §7(" + Bukkit.getOnlinePlayers().stream().filter(p -> p.hasPermission("artixhg.cmd.admin")).count() + ")");
               sb.setLine("");
               sb.setLine("§fRank: §a(I)");
               sb.setLine("");
               sb.setLine("§bloja.artixdevelopment.com");
               sb.build();
               sb.send(player);
            } else {
               sb = new ScoreboardAPI("§b§lHG A1");
               sb.setLine("");
               sb.setLine("§fInicia em: §a" + Countdown.getCountDown().Timer(Countdown.getCountDown().getTime()));
               sb.setLine("§fJogadores: §7" + Bukkit.getOnlinePlayers().size());
               sb.setLine("");
               sb.setLine("§fKit 1: §b" + KitAPI.getInstance().getKit(player));
               sb.setLine("§fKit 2: §b" + KitAPI.getInstance().getKit2(player));
               sb.setLine("");
               sb.setLine("§fRank: §a(I)");
               sb.setLine("§fModo: §bDoubleKit");
               sb.setLine("");
               sb.setLine("§bloja.artixdevelopment.com");
               sb.build();
               sb.send(player);
            }
         } else {
            sb = new ScoreboardAPI(" ");
            sb.build();
            sb.send(player);
         }
      } else if (Main.state != null && Main.state == StateEnum.INVINCIBILITY) {
         if (Main.hasScore != null && !Main.hasScore.contains(player)) {
            if (!player.hasPermission("artixhg.cmd.admin")) {
               sb = new ScoreboardAPI("§b§lHG A1");
               sb.setLine("");
               sb.setLine("§fInvencível por: §7" + Countdown.getCountDown().Timer(Countdown.getCountDown().getTime()));
               sb.setLine("§fJogadores: §7" + Bukkit.getOnlinePlayers().size());
               sb.setLine("");
               sb.setLine("§fKit 1: §b" + KitAPI.getInstance().getKit(player));
               sb.setLine("§fKit 2: §b" + KitAPI.getInstance().getKit2(player));
               sb.setLine("");
               sb.setLine("§fRank: §a(I)");
               sb.setLine("§fModo: §bDoubleKit");
               sb.setLine("");
               sb.setLine("§bloja.artixdevelopment.com");
               sb.build();
               sb.send(player);
            } else {
               sb = new ScoreboardAPI("§b§lHG A1");
               sb.setLine("");
               sb.setLine("§fInvencível por §7" + Countdown.getCountDown().Timer(Countdown.getCountDown().getTime()));
               sb.setLine("§fJogadores: §7" + Bukkit.getOnlinePlayers().size());
               sb.setLine("");
               sb.setLine("§cMODO VANISH §7(" + Bukkit.getOnlinePlayers().stream().filter(p -> p.hasPermission("artixhg.cmd.admin")).count() + ")");
               sb.setLine("");
               sb.setLine("§fRank: §a(I)");
               sb.setLine("");
               sb.setLine("§bloja.artixdevelopment.com");
               sb.build();
               sb.send(player);
            }
         } else {
            sb = new ScoreboardAPI(" ");
            sb.build();
            sb.send(player);
         }
      } else if (Main.state != null && Main.state == StateEnum.GAME) {
         if (Main.hasScore != null && !Main.hasScore.contains(player)) {
            if (!player.hasPermission("artixhg.cmd.admin")) {
               if (!player.hasPermission("artixhg.spectate")) {
                  sb = new ScoreboardAPI("§b§lHG A1");
                  sb.setLine("");
                  sb.setLine("§fTempo: §7" + Countdown.getCountDown().Timer(Countdown.getCountDown().getTime()));
                  sb.setLine("§fJogadores: §7" + Bukkit.getOnlinePlayers().size());
                  sb.setLine("");
                  sb.setLine("§fKit 1: §b" + KitAPI.getInstance().getKit(player));
                  sb.setLine("§fKit 2: §b" + KitAPI.getInstance().getKit2(player));
                  sb.setLine("§fKills: §a0"); // Simplified - no kill tracking
                  sb.setLine("");
                  sb.setLine("§fRank: §a(I)");
                  sb.setLine("§fModo: §bDoubleKit");
                  sb.setLine("");
                  sb.setLine("§bloja.artixdevelopment.com");
                  sb.build();
                  sb.send(player);
               } else {
                  sb = new ScoreboardAPI("§b§lHG A1");
                  sb.setLine("");
                  sb.setLine("§fTempo: §7" + Countdown.getCountDown().Timer(Countdown.getCountDown().getTime()));
                  sb.setLine("§fJogadores: §7" + Bukkit.getOnlinePlayers().size());
                  sb.setLine("");
                  sb.setLine("§fKit 1: §b" + KitAPI.getInstance().getKit(player));
                  sb.setLine("§fKit 2: §b" + KitAPI.getInstance().getKit2(player));
                  sb.setLine("§fKills: §a0"); // Simplified - no kill tracking
                  sb.setLine("");
                  sb.setLine("§fRank: §a(I)");
                  sb.setLine("§fModo: §bDoubleKit");
                  sb.setLine("");
                  sb.setLine("§bloja.artixdevelopment.com");
                  sb.build();
                  sb.send(player);
               }
            } else {
               sb = new ScoreboardAPI("§b§lHG A1");
               sb.setLine("");
               sb.setLine("§fTempo: §7" + Countdown.getCountDown().Timer(Countdown.getCountDown().getTime()));
               sb.setLine("§fJogadores: §7" + Bukkit.getOnlinePlayers().size());
               sb.setLine("");
               sb.setLine("§cMODO VANISH §7(" + Bukkit.getOnlinePlayers().stream().filter(p -> p.hasPermission("artixhg.cmd.admin")).count() + ")");
               sb.setLine("");
               sb.setLine("§bloja.artixdevelopment.com");
               sb.build();
               sb.send(player);
            }
         } else {
            sb = new ScoreboardAPI(" ");
            sb.build();
            sb.send(player);
         }
      } else if (Main.state == StateEnum.END) {
         if (Main.hasScore != null && !Main.hasScore.contains(player)) {
            if (!player.hasPermission("artixhg.cmd.admin")) {
               if (!player.hasPermission("artixhg.spectate")) {
                  sb = new ScoreboardAPI("§b§lHG A1");
                  sb.setLine("§fTempo: §7" + Countdown.getCountDown().Timer(Countdown.getCountDown().getTime()));
                  sb.setLine("§fJogadores: §7" + Bukkit.getOnlinePlayers().size());
                  sb.setLine("");
                  sb.setLine("§fKit 1: §b" + KitAPI.getInstance().getKit(player));
                  sb.setLine("§fKit 2: §b" + KitAPI.getInstance().getKit2(player));
                  sb.setLine("§fKills: §a0"); // Simplified - no kill tracking
                  sb.setLine("");
                  sb.setLine("§fRank: §a(I)");
                  sb.setLine("§fModo: §bDoubleKit");
                  sb.setLine("");
                  sb.setLine("§bloja.artixdevelopment.com");
                  sb.build();
                  sb.send(player);
               } else {
                  sb = new ScoreboardAPI("§b§lHG A1");
                  sb.setLine("");
                  sb.setLine("§fTempo: §7" + Countdown.getCountDown().Timer(Countdown.getCountDown().getTime()));
                  sb.setLine("§fJogadores: §7" + Bukkit.getOnlinePlayers().size());
                  sb.setLine("");
                  sb.setLine("§fKit 1: §b" + KitAPI.getInstance().getKit(player));
                  sb.setLine("§fKit 2: §b" + KitAPI.getInstance().getKit2(player));
                  sb.setLine("§fKills: §a0"); // Simplified - no kill tracking
                  sb.setLine("");
                  sb.setLine("§fRank: §a(I)");
                  sb.setLine("§fModo: §bDoubleKit");
                  sb.setLine("");
                  sb.setLine("§bloja.artixdevelopment.com");
                  sb.build();
                  sb.send(player);
               }
            } else {
               sb = new ScoreboardAPI("§b§lHG A1");
               sb.setLine("");
               sb.setLine("§fTempo: §7" + Countdown.getCountDown().Timer(Countdown.getCountDown().getTime()));
               sb.setLine("§fJogadores: §7" + Bukkit.getOnlinePlayers().size());
               sb.setLine("");
               sb.setLine("§fKit 1: §b" + KitAPI.getInstance().getKit(player));
               sb.setLine("§fKit 2: §b" + KitAPI.getInstance().getKit2(player));
               sb.setLine("§fKills: §a" + PlayerAPI.getInstance().getKills(player));
               sb.setLine("");
               sb.setLine("§fRank: §a(I)");
               sb.setLine("§fModo: §bDoubleKit");
               sb.setLine("");
               sb.setLine("§bloja.artixdevelopment.com");
               sb.build();
               sb.send(player);
            }
         } else {
            sb = new ScoreboardAPI(" ");
            sb.build();
            sb.send(player);
         }
      }

   }
}
