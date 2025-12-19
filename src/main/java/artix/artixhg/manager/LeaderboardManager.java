package artix.artixhg.manager;

import artix.artixhg.api.AdvancedStatsAPI;
import artix.artixhg.principal.Main;
import org.bukkit.entity.Player;

import java.util.*;

public class LeaderboardManager {
    private static LeaderboardManager instance = new LeaderboardManager();
    
    public static LeaderboardManager getInstance() {
        return instance;
    }
    
    public enum LeaderboardType {
        KILLS,
        WINS,
        KDR,
        COINS,
        KILL_STREAK,
        WIN_STREAK,
        WIN_RATE
    }
    
    public class LeaderboardEntry {
        private String playerName;
        private String uuid;
        private double value;
        
        public LeaderboardEntry(String playerName, String uuid, double value) {
            this.playerName = playerName;
            this.uuid = uuid;
            this.value = value;
        }
        
        public String getPlayerName() { return playerName; }
        public String getUuid() { return uuid; }
        public double getValue() { return value; }
    }
    
    public List<LeaderboardEntry> getTopPlayers(LeaderboardType type, int limit) {
        List<LeaderboardEntry> entries = new ArrayList<>();
        String dbType = Main.getPlugin().getConfig().getString("database.type", "flatfile").toLowerCase();
        
        if (dbType.equals("mongodb") && artix.artixhg.api.MongoDBAPI.getInstance().isConnected()) {
            entries = getTopFromMongoDB(type, limit);
        } else if (dbType.equals("mysql") && Main.getPlugin().mysql != null) {
            entries = getTopFromMySQL(type, limit);
        } else {
            entries = getTopFromFlatfile(type, limit);
        }
        
        // Ordenar e limitar
        entries.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));
        return entries.subList(0, Math.min(limit, entries.size()));
    }
    
    public List<LeaderboardEntry> getTopByArena(LeaderboardType type, String arenaName, int limit) {
        // Implementação simplificada - pode ser expandida
        List<LeaderboardEntry> entries = new ArrayList<>();
        
        // Buscar todos os jogadores e filtrar por arena
        for (Player player : org.bukkit.Bukkit.getOnlinePlayers()) {
            if (player == null) continue;
            
            int arenaKills = AdvancedStatsAPI.getInstance().getKillsInArena(player, arenaName);
            int arenaWins = AdvancedStatsAPI.getInstance().getWinsInArena(player, arenaName);
            
            double value = 0;
            switch (type) {
                case KILLS:
                    value = arenaKills;
                    break;
                case WINS:
                    value = arenaWins;
                    break;
                default:
                    value = arenaKills; // Default para kills
                    break;
            }
            
            if (value > 0) {
                entries.add(new LeaderboardEntry(player.getName(), player.getUniqueId().toString(), value));
            }
        }
        
        entries.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));
        return entries.subList(0, Math.min(limit, entries.size()));
    }
    
    public List<LeaderboardEntry> getTopByKit(LeaderboardType type, String kitName, int limit) {
        List<LeaderboardEntry> entries = new ArrayList<>();
        
        for (Player player : org.bukkit.Bukkit.getOnlinePlayers()) {
            if (player == null) continue;
            
            int kitKills = AdvancedStatsAPI.getInstance().getKillsWithKit(player, kitName);
            int kitWins = AdvancedStatsAPI.getInstance().getWinsWithKit(player, kitName);
            
            double value = 0;
            switch (type) {
                case KILLS:
                    value = kitKills;
                    break;
                case WINS:
                    value = kitWins;
                    break;
                default:
                    value = kitKills;
                    break;
            }
            
            if (value > 0) {
                entries.add(new LeaderboardEntry(player.getName(), player.getUniqueId().toString(), value));
            }
        }
        
        entries.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));
        return entries.subList(0, Math.min(limit, entries.size()));
    }
    
    private List<LeaderboardEntry> getTopFromFlatfile(LeaderboardType type, int limit) {
        List<LeaderboardEntry> entries = new ArrayList<>();
        org.bukkit.configuration.file.FileConfiguration stats = artix.artixhg.api.ConfigAPI.getInstance().getStats();
        
        if (!stats.contains("jogadores")) {
            return entries;
        }
        
        for (String uuid : stats.getConfigurationSection("jogadores").getKeys(false)) {
            String playerName = stats.getString("jogadores." + uuid + ".nick", "Unknown");
            if (playerName == null) {
                playerName = org.bukkit.Bukkit.getOfflinePlayer(java.util.UUID.fromString(uuid)).getName();
            }
            
            double value = 0;
            switch (type) {
                case KILLS:
                    value = stats.getInt("jogadores." + uuid + ".kills", 0);
                    break;
                case WINS:
                    value = stats.getInt("jogadores." + uuid + ".wins", 0);
                    break;
                case COINS:
                    value = stats.getInt("jogadores." + uuid + ".coins", 0);
                    break;
                case KILL_STREAK:
                    value = stats.getInt("jogadores." + uuid + ".best_kill_streak", 0);
                    break;
                case WIN_STREAK:
                    value = stats.getInt("jogadores." + uuid + ".best_win_streak", 0);
                    break;
                case KDR:
                    int kills = stats.getInt("jogadores." + uuid + ".kills", 0);
                    int deaths = stats.getInt("jogadores." + uuid + ".deaths", 0);
                    value = deaths > 0 ? (double) kills / deaths : (kills > 0 ? kills : 0);
                    break;
                case WIN_RATE:
                    int wins = stats.getInt("jogadores." + uuid + ".wins", 0);
                    int games = stats.getInt("jogadores." + uuid + ".games_played", 0);
                    value = games > 0 ? ((double) wins / games) * 100.0 : 0;
                    break;
            }
            
            if (value > 0) {
                entries.add(new LeaderboardEntry(playerName, uuid, value));
            }
        }
        
        return entries;
    }
    
    private List<LeaderboardEntry> getTopFromMongoDB(LeaderboardType type, int limit) {
        // Implementação MongoDB - pode ser expandida
        // Por enquanto, usar flatfile como fallback
        return getTopFromFlatfile(type, limit);
    }
    
    private List<LeaderboardEntry> getTopFromMySQL(LeaderboardType type, int limit) {
        // Implementação MySQL - pode ser expandida
        // Por enquanto, usar flatfile como fallback
        return getTopFromFlatfile(type, limit);
    }
    
    public int getPlayerRank(Player player, LeaderboardType type) {
        List<LeaderboardEntry> top = getTopPlayers(type, 1000); // Buscar top 1000 para encontrar o rank
        String uuid = player.getUniqueId().toString();
        
        for (int i = 0; i < top.size(); i++) {
            if (top.get(i).getUuid().equals(uuid)) {
                return i + 1;
            }
        }
        
        return -1; // Não encontrado
    }
    
    public String formatLeaderboardValue(LeaderboardType type, double value) {
        switch (type) {
            case KDR:
            case WIN_RATE:
                return String.format("%.2f", value);
            case KILLS:
            case WINS:
            case COINS:
            case KILL_STREAK:
            case WIN_STREAK:
                return String.format("%.0f", value);
            default:
                return String.valueOf(value);
        }
    }
    
    public String getLeaderboardTypeName(LeaderboardType type) {
        switch (type) {
            case KILLS:
                return "Kills";
            case WINS:
                return "Vitórias";
            case KDR:
                return "K/D Ratio";
            case COINS:
                return "Coins";
            case KILL_STREAK:
                return "Kill Streak";
            case WIN_STREAK:
                return "Win Streak";
            case WIN_RATE:
                return "Win Rate (%)";
            default:
                return "Desconhecido";
        }
    }
}

