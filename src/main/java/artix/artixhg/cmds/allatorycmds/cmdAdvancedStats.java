package artix.artixhg.cmds.allatorycmds;

import artix.artixhg.api.AdvancedStatsAPI;
import artix.artixhg.api.StatsAPI;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class cmdAdvancedStats implements CommandExecutor {
    
    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        Player target = null;
        
        if (args.length > 0) {
            if (sender.hasPermission("artixhg.stats.others")) {
                target = Bukkit.getPlayer(args[0]);
                if (target == null) {
                    sender.sendMessage(ChatColor.RED + "Jogador não encontrado!");
                    return true;
                }
            } else {
                sender.sendMessage(ChatColor.RED + "Você não tem permissão para ver estatísticas de outros jogadores!");
                return true;
            }
        } else {
            if (!(sender instanceof Player)) {
                sender.sendMessage(ChatColor.RED + "Use: /stats <jogador>");
                return true;
            }
            target = (Player) sender;
        }
        
        displayAdvancedStats(sender, target);
        return true;
    }
    
    private void displayAdvancedStats(CommandSender sender, Player target) {
        StatsAPI statsAPI = StatsAPI.getInstance();
        AdvancedStatsAPI advancedStats = AdvancedStatsAPI.getInstance();
        
        int kills = statsAPI.getKills(target);
        int deaths = statsAPI.getDeaths(target);
        int wins = statsAPI.getWins(target);
        int coins = statsAPI.getCoins(target);
        String rank = statsAPI.getRank(target);
        
        double kdRatio = advancedStats.getKDRatio(target);
        double winRate = advancedStats.getWinRate(target);
        long avgSurvival = advancedStats.getAverageSurvivalTime(target);
        int bestKillStreak = advancedStats.getBestKillStreak(target);
        int bestWinStreak = advancedStats.getBestWinStreak(target);
        int currentKillStreak = advancedStats.getCurrentKillStreak(target);
        int currentWinStreak = advancedStats.getCurrentWinStreak(target);
        int gamesPlayed = advancedStats.getGamesPlayed(target);
        
        sender.sendMessage(ChatColor.GOLD + "=== Estatísticas de " + target.getName() + " ===");
        sender.sendMessage(ChatColor.YELLOW + "Rank: " + ChatColor.WHITE + rank);
        sender.sendMessage(ChatColor.YELLOW + "Kills: " + ChatColor.WHITE + kills);
        sender.sendMessage(ChatColor.YELLOW + "Deaths: " + ChatColor.WHITE + deaths);
        sender.sendMessage(ChatColor.YELLOW + "Wins: " + ChatColor.WHITE + wins);
        sender.sendMessage(ChatColor.YELLOW + "Coins: " + ChatColor.WHITE + coins);
        sender.sendMessage("");
        sender.sendMessage(ChatColor.GOLD + "=== Estatísticas Avançadas ===");
        sender.sendMessage(ChatColor.YELLOW + "K/D Ratio: " + ChatColor.WHITE + String.format("%.2f", kdRatio));
        sender.sendMessage(ChatColor.YELLOW + "Win Rate: " + ChatColor.WHITE + String.format("%.2f", winRate) + "%");
        sender.sendMessage(ChatColor.YELLOW + "Partidas Jogadas: " + ChatColor.WHITE + gamesPlayed);
        sender.sendMessage(ChatColor.YELLOW + "Tempo Médio de Sobrevivência: " + ChatColor.WHITE + formatTime(avgSurvival));
        sender.sendMessage("");
        sender.sendMessage(ChatColor.GOLD + "=== Sequências ===");
        sender.sendMessage(ChatColor.YELLOW + "Kill Streak Atual: " + ChatColor.WHITE + currentKillStreak);
        sender.sendMessage(ChatColor.YELLOW + "Melhor Kill Streak: " + ChatColor.WHITE + bestKillStreak);
        sender.sendMessage(ChatColor.YELLOW + "Win Streak Atual: " + ChatColor.WHITE + currentWinStreak);
        sender.sendMessage(ChatColor.YELLOW + "Melhor Win Streak: " + ChatColor.WHITE + bestWinStreak);
    }
    
    private String formatTime(long seconds) {
        if (seconds < 60) {
            return seconds + "s";
        } else if (seconds < 3600) {
            return (seconds / 60) + "m " + (seconds % 60) + "s";
        } else {
            long hours = seconds / 3600;
            long minutes = (seconds % 3600) / 60;
            return hours + "h " + minutes + "m";
        }
    }
}

