package artix.artixhg.manager;

import artix.artixhg.api.ConfigAPI;
import artix.artixhg.principal.Main;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;

public class RankLeaderboardManager {
    private static RankLeaderboardManager instance = new RankLeaderboardManager();
    private Map<String, RankEntry> rankLeaderboard = new HashMap<>();
    private List<RankEntry> sortedLeaderboard = new ArrayList<>();
    private long lastUpdate = 0;
    private int updateInterval = 300; // 5 minutos
    
    public static RankLeaderboardManager getInstance() {
        return instance;
    }
    
    public static class RankEntry {
        private String uuid;
        private String playerName;
        private String rank;
        private int kills;
        private int wins;
        private int coins;
        private int position;
        
        public RankEntry(String uuid, String playerName, String rank, int kills, int wins, int coins) {
            this.uuid = uuid;
            this.playerName = playerName;
            this.rank = rank;
            this.kills = kills;
            this.wins = wins;
            this.coins = coins;
        }
        
        public String getUuid() { return uuid; }
        public String getPlayerName() { return playerName; }
        public String getRank() { return rank; }
        public int getKills() { return kills; }
        public int getWins() { return wins; }
        public int getCoins() { return coins; }
        public int getPosition() { return position; }
        public void setPosition(int position) { this.position = position; }
    }
    
    public void initialize() {
        loadConfig();
        updateLeaderboard();
        startAutoUpdate();
    }
    
    private void loadConfig() {
        FileConfiguration lb = artix.artixhg.api.ConfigAPI.getInstance().getConfig("leaderboards");
        // Intervalo específico para ranks, ou geral dos leaderboards, ou fallback padrão
        updateInterval = lb.getInt("leaderboards.ranks.update-interval",
                lb.getInt("leaderboards.update-interval", 300));
    }
    
    private void startAutoUpdate() {
        new BukkitRunnable() {
            @Override
            public void run() {
                updateLeaderboard();
            }
        }.runTaskTimer(Main.getPlugin(), updateInterval * 20L, updateInterval * 20L);
    }
    
    public void updateLeaderboard() {
        rankLeaderboard.clear();
        sortedLeaderboard.clear();
        
        String dbType = Main.getPlugin().getConfig().getString("database.type", "flatfile").toLowerCase();
        
        if (dbType.equals("mongodb") && artix.artixhg.api.MongoDBAPI.getInstance().isConnected()) {
            updateFromMongoDB();
        } else if (dbType.equals("mysql") && Main.getPlugin().mysql != null) {
            updateFromMySQL();
        } else {
            updateFromFlatfile();
        }
        
        sortLeaderboard();
        lastUpdate = System.currentTimeMillis();
    }
    
    private void updateFromFlatfile() {
        FileConfiguration stats = ConfigAPI.getInstance().getStats();
        if (!stats.contains("jogadores")) {
            return;
        }
        
        for (String uuid : stats.getConfigurationSection("jogadores").getKeys(false)) {
            String playerName = stats.getString("jogadores." + uuid + ".nick", "Unknown");
            if (playerName == null) {
                playerName = Bukkit.getOfflinePlayer(java.util.UUID.fromString(uuid)).getName();
            }
            String rank = stats.getString("jogadores." + uuid + ".rank", "Unranked");
            int kills = stats.getInt("jogadores." + uuid + ".kills", 0);
            int wins = stats.getInt("jogadores." + uuid + ".wins", 0);
            int coins = stats.getInt("jogadores." + uuid + ".coins", 0);
            
            rankLeaderboard.put(uuid, new RankEntry(uuid, playerName, rank, kills, wins, coins));
        }
    }
    
    private void updateFromMongoDB() {
        try {
            java.util.List<org.bson.Document> players = artix.artixhg.api.MongoDBAPI.getInstance().getAllPlayers();
            if (players != null) {
                for (org.bson.Document doc : players) {
                    String uuid = doc.getString("uuid");
                    if (uuid == null) continue;
                    
                    String playerName = doc.getString("name");
                    if (playerName == null) playerName = "Unknown";
                    
                    String rank = doc.getString("rank");
                    if (rank == null) rank = "Unranked";
                    
                    int kills = doc.getInteger("kills", 0);
                    int wins = doc.getInteger("wins", 0);
                    int coins = doc.getInteger("coins", 0);
                    
                    rankLeaderboard.put(uuid, new RankEntry(uuid, playerName, rank, kills, wins, coins));
                }
            }
        } catch (Exception e) {
            Main.getPlugin().getLogger().warning("Erro ao atualizar leaderboard do MongoDB: " + e.getMessage());
        }
    }
    
    private void updateFromMySQL() {
        try {
            java.sql.Connection conn = Main.getPlugin().mysql.getConnection();
            if (conn != null) {
                java.sql.PreparedStatement sts = conn.prepareStatement("SELECT uuid, name, rank, kills, wins, coins FROM " + Main.getPlugin().mysql.getTable());
                java.sql.ResultSet rs = sts.executeQuery();
                while (rs.next()) {
                    String uuid = rs.getString("uuid");
                    String playerName = rs.getString("name");
                    String rank = rs.getString("rank");
                    int kills = rs.getInt("kills");
                    int wins = rs.getInt("wins");
                    int coins = rs.getInt("coins");
                    
                    rankLeaderboard.put(uuid, new RankEntry(uuid, playerName, rank, kills, wins, coins));
                }
                rs.close();
                sts.close();
            }
        } catch (Exception e) {
            Main.getPlugin().getLogger().warning("Erro ao atualizar leaderboard do MySQL: " + e.getMessage());
        }
    }
    
    private void sortLeaderboard() {
        sortedLeaderboard = new ArrayList<>(rankLeaderboard.values());
        
        // Ordenar por rank (hierarquia) e depois por kills/wins
        String[] rankOrder = {"Legendary", "Master", "Elite", "Diamond", "Gold", "Silver", "Expert", "Advanced", "Primary", "Unranked"};
        Map<String, Integer> rankPriority = new HashMap<>();
        for (int i = 0; i < rankOrder.length; i++) {
            rankPriority.put(rankOrder[i], i);
        }
        
        sortedLeaderboard.sort((a, b) -> {
            int rankA = rankPriority.getOrDefault(a.getRank(), 999);
            int rankB = rankPriority.getOrDefault(b.getRank(), 999);
            
            if (rankA != rankB) {
                return Integer.compare(rankA, rankB); // Menor número = rank melhor
            }
            
            // Se mesmo rank, ordenar por kills
            if (a.getKills() != b.getKills()) {
                return Integer.compare(b.getKills(), a.getKills());
            }
            
            // Se mesmo kills, ordenar por wins
            return Integer.compare(b.getWins(), a.getWins());
        });
        
        // Atribuir posições
        for (int i = 0; i < sortedLeaderboard.size(); i++) {
            sortedLeaderboard.get(i).setPosition(i + 1);
        }
    }
    
    public List<RankEntry> getTopPlayers(int limit) {
        if (sortedLeaderboard.isEmpty()) {
            updateLeaderboard();
        }
        return sortedLeaderboard.subList(0, Math.min(limit, sortedLeaderboard.size()));
    }
    
    public int getPlayerPosition(Player player) {
        String uuid = player.getUniqueId().toString();
        for (RankEntry entry : sortedLeaderboard) {
            if (entry.getUuid().equals(uuid)) {
                return entry.getPosition();
            }
        }
        return -1;
    }
    
    public RankEntry getPlayerEntry(Player player) {
        String uuid = player.getUniqueId().toString();
        return rankLeaderboard.get(uuid);
    }
    
    public List<String> getHologramLines(int limit) {
        List<String> lines = new ArrayList<>();
        FileConfiguration lb = artix.artixhg.api.ConfigAPI.getInstance().getConfig("leaderboards");
        FileConfiguration ligas = ConfigAPI.getInstance().getLigas();
        
        String title = lb.getString("leaderboards.ranks.hologram.title", "&6&l=== TOP RANKS ===");
        lines.add(ChatColor.translateAlternateColorCodes('&', title));
        lines.add("");
        
        List<RankEntry> topPlayers = getTopPlayers(limit);
        
        for (RankEntry entry : topPlayers) {
            String format = lb.getString("leaderboards.ranks.hologram.format", 
                "&7#{position} {player_colored} &7- {rank} {rank_name_colored}");
            
            // Obter cor do rank do ligas.yml
            String rankNameWithColor = ligas.getString("rank.names." + entry.getRank().toLowerCase(), "&f" + entry.getRank());
            // Extrair apenas os códigos de cor (ex: &a, &e, &4, etc)
            String rankColor = extractColorCodes(rankNameWithColor);
            if (rankColor.isEmpty()) {
                // Fallback para cores padrão por rank
                rankColor = getDefaultRankColor(entry.getRank());
            }
            
            // Aplicar cor ao nome do jogador
            String playerNameColored = rankColor + entry.getPlayerName();
            
            // Obter símbolo do rank e aplicar cor
            String rankSymbolRaw = ligas.getString("rank.symbols." + entry.getRank().toLowerCase(), "&f-");
            // Extrair apenas o símbolo sem cor (remover códigos de cor)
            String rankSymbolOnly = removeColorCodes(rankSymbolRaw).trim();
            // Aplicar cor do rank ao símbolo
            String rankSymbol = rankColor + rankSymbolOnly;
            
            Player onlinePlayer = Bukkit.getPlayer(java.util.UUID.fromString(entry.getUuid()));
            if (onlinePlayer != null && onlinePlayer.isOnline()) {
                String playerRankSymbol = Manager.getInstance().getSimbolRanking(onlinePlayer);
                if (playerRankSymbol != null && !playerRankSymbol.isEmpty()) {
                    // Extrair símbolo e aplicar cor
                    String symbolOnly = removeColorCodes(playerRankSymbol).trim();
                    rankSymbol = rankColor + symbolOnly;
                }
            }
            
            // Nome do rank com cor e negrito
            String rankNameColored = rankColor + "&l" + entry.getRank().toUpperCase();
            
            format = format.replace("{position}", String.valueOf(entry.getPosition()))
                          .replace("{player}", entry.getPlayerName())
                          .replace("{player_colored}", playerNameColored)
                          .replace("{rank}", rankSymbol)
                          .replace("{rank_name}", entry.getRank())
                          .replace("{rank_name_colored}", rankNameColored)
                          .replace("{kills}", String.valueOf(entry.getKills()))
                          .replace("{wins}", String.valueOf(entry.getWins()));
            
            lines.add(ChatColor.translateAlternateColorCodes('&', format));
        }
        
        if (topPlayers.isEmpty()) {
            lines.add(ChatColor.translateAlternateColorCodes('&', 
                lb.getString("leaderboards.ranks.hologram.empty", "&7Nenhum jogador encontrado")));
        }
        
        return lines;
    }
    
    public void createHologram(String id, Location location, int limit) {
        List<String> lines = getHologramLines(limit);
        HologramManager.getInstance().createHologram(id, location, lines);
    }
    
    public void updateHologram(String id, int limit) {
        HologramManager.Hologram hologram = HologramManager.getInstance().getHologram(id);
        if (hologram != null) {
            List<String> lines = getHologramLines(limit);
            hologram.setLines(lines);
            HologramManager.getInstance().updateHologram(id);
        }
    }
    
    public long getLastUpdate() {
        return lastUpdate;
    }
    
    private String extractColorCodes(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        
        // Extrair códigos de cor do formato &a, &e, &4, etc
        StringBuilder colors = new StringBuilder();
        for (int i = 0; i < text.length() - 1; i++) {
            if (text.charAt(i) == '&' && isColorCode(text.charAt(i + 1))) {
                colors.append(text.charAt(i)).append(text.charAt(i + 1));
                i++; // Pular o próximo caractere
            }
        }
        
        return colors.toString();
    }
    
    private boolean isColorCode(char c) {
        return (c >= '0' && c <= '9') || (c >= 'a' && c <= 'f') || 
               (c >= 'A' && c <= 'F') || c == 'r' || c == 'R' ||
               (c >= 'k' && c <= 'o') || (c >= 'K' && c <= 'O');
    }
    
    private String getDefaultRankColor(String rank) {
        switch (rank.toLowerCase()) {
            case "legendary": return "&4";
            case "master": return "&6";
            case "elite": return "&5";
            case "diamond": return "&b";
            case "gold": return "&e";
            case "silver": return "&7";
            case "expert": return "&1";
            case "advanced": return "&e";
            case "primary": return "&a";
            case "unranked": 
            default: return "&f";
        }
    }
    
    private String removeColorCodes(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        
        // Remover todos os códigos de cor (&0-9, &a-f, &k-o, &r)
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) == '&' && i + 1 < text.length()) {
                char next = text.charAt(i + 1);
                if (isColorCode(next)) {
                    i++; // Pular o código de cor
                    continue;
                }
            }
            result.append(text.charAt(i));
        }
        
        return result.toString();
    }
}
