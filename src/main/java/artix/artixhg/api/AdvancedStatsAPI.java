package artix.artixhg.api;

import artix.artixhg.principal.Main;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class AdvancedStatsAPI {
    private static AdvancedStatsAPI instance = new AdvancedStatsAPI();
    private Map<UUID, Long> gameStartTimes = new HashMap<>();
    private Map<UUID, Integer> currentKillStreak = new HashMap<>();
    private Map<UUID, Integer> bestKillStreak = new HashMap<>();
    private Map<UUID, Integer> currentWinStreak = new HashMap<>();
    private Map<UUID, Integer> bestWinStreak = new HashMap<>();
    private Map<UUID, Long> totalSurvivalTime = new HashMap<>();
    private Map<UUID, Integer> gamesPlayed = new HashMap<>();
    private Map<UUID, Map<String, Integer>> killsPerKit = new HashMap<>();
    private Map<UUID, Map<String, Integer>> winsPerKit = new HashMap<>();
    private Map<UUID, Map<String, Integer>> killsPerArena = new HashMap<>();
    private Map<UUID, Map<String, Integer>> winsPerArena = new HashMap<>();
    
    public static AdvancedStatsAPI getInstance() {
        return instance;
    }
    
    private String getDatabaseType() {
        String type = Main.getPlugin().getConfig().getString("database.type", "flatfile").toLowerCase();
        if (type.equals("mongodb") && MongoDBAPI.getInstance().isConnected()) {
            return "mongodb";
        } else if (Main.getPlugin().getConfig().getBoolean("Mysql.ativar") && Main.getPlugin().mysql != null) {
            return "mysql";
        }
        return "flatfile";
    }
    
    // Iniciar rastreamento de jogo
    public void startGameTracking(Player player) {
        UUID uuid = player.getUniqueId();
        gameStartTimes.put(uuid, System.currentTimeMillis());
        gamesPlayed.put(uuid, getGamesPlayed(player) + 1);
    }
    
    // Finalizar rastreamento de jogo
    public void endGameTracking(Player player, boolean won) {
        UUID uuid = player.getUniqueId();
        if (gameStartTimes.containsKey(uuid)) {
            long startTime = gameStartTimes.get(uuid);
            long survivalTime = System.currentTimeMillis() - startTime;
            totalSurvivalTime.put(uuid, getTotalSurvivalTime(player) + survivalTime);
            gameStartTimes.remove(uuid);
            
            if (won) {
                incrementWinStreak(player);
            } else {
                resetWinStreak(player);
            }
        }
    }
    
    // K/D Ratio
    public double getKDRatio(Player player) {
        int kills = StatsAPI.getInstance().getKills(player);
        int deaths = StatsAPI.getInstance().getDeaths(player);
        if (deaths == 0) {
            return kills > 0 ? kills : 0.0;
        }
        return (double) kills / deaths;
    }
    
    // Win Rate
    public double getWinRate(Player player) {
        int wins = StatsAPI.getInstance().getWins(player);
        int games = getGamesPlayed(player);
        if (games == 0) {
            return 0.0;
        }
        return ((double) wins / games) * 100.0;
    }
    
    // Tempo médio de sobrevivência (em segundos)
    public long getAverageSurvivalTime(Player player) {
        int games = getGamesPlayed(player);
        if (games == 0) {
            return 0;
        }
        return getTotalSurvivalTime(player) / games / 1000; // Converter de ms para segundos
    }
    
    // Kill Streak
    public void incrementKillStreak(Player player) {
        UUID uuid = player.getUniqueId();
        int current = currentKillStreak.getOrDefault(uuid, 0) + 1;
        currentKillStreak.put(uuid, current);
        
        int best = bestKillStreak.getOrDefault(uuid, 0);
        if (current > best) {
            bestKillStreak.put(uuid, current);
            saveBestKillStreak(player, current);
        }
    }
    
    public void resetKillStreak(Player player) {
        UUID uuid = player.getUniqueId();
        currentKillStreak.remove(uuid);
    }
    
    public int getCurrentKillStreak(Player player) {
        return currentKillStreak.getOrDefault(player.getUniqueId(), 0);
    }
    
    public int getBestKillStreak(Player player) {
        UUID uuid = player.getUniqueId();
        int best = bestKillStreak.getOrDefault(uuid, 0);
        if (best == 0) {
            best = loadBestKillStreak(player);
            if (best > 0) {
                bestKillStreak.put(uuid, best);
            }
        }
        return best;
    }
    
    // Win Streak
    public void incrementWinStreak(Player player) {
        UUID uuid = player.getUniqueId();
        int current = currentWinStreak.getOrDefault(uuid, 0) + 1;
        currentWinStreak.put(uuid, current);
        
        int best = bestWinStreak.getOrDefault(uuid, 0);
        if (current > best) {
            bestWinStreak.put(uuid, current);
            saveBestWinStreak(player, current);
        }
    }
    
    public void resetWinStreak(Player player) {
        UUID uuid = player.getUniqueId();
        currentWinStreak.remove(uuid);
    }
    
    public int getCurrentWinStreak(Player player) {
        return currentWinStreak.getOrDefault(player.getUniqueId(), 0);
    }
    
    public int getBestWinStreak(Player player) {
        UUID uuid = player.getUniqueId();
        int best = bestWinStreak.getOrDefault(uuid, 0);
        if (best == 0) {
            best = loadBestWinStreak(player);
            if (best > 0) {
                bestWinStreak.put(uuid, best);
            }
        }
        return best;
    }
    
    // Estatísticas por Kit
    public void addKillWithKit(Player player, String kitName) {
        UUID uuid = player.getUniqueId();
        Map<String, Integer> kitKills = killsPerKit.getOrDefault(uuid, new HashMap<>());
        kitKills.put(kitName, kitKills.getOrDefault(kitName, 0) + 1);
        killsPerKit.put(uuid, kitKills);
        saveKillsPerKit(player, kitName, kitKills.get(kitName));
    }
    
    public void addWinWithKit(Player player, String kitName) {
        UUID uuid = player.getUniqueId();
        Map<String, Integer> kitWins = winsPerKit.getOrDefault(uuid, new HashMap<>());
        kitWins.put(kitName, kitWins.getOrDefault(kitName, 0) + 1);
        winsPerKit.put(uuid, kitWins);
        saveWinsPerKit(player, kitName, kitWins.get(kitName));
    }
    
    public int getKillsWithKit(Player player, String kitName) {
        UUID uuid = player.getUniqueId();
        Map<String, Integer> kitKills = killsPerKit.get(uuid);
        if (kitKills == null) {
            kitKills = loadKillsPerKit(player);
            if (kitKills != null) {
                killsPerKit.put(uuid, kitKills);
            }
        }
        return kitKills != null ? kitKills.getOrDefault(kitName, 0) : 0;
    }
    
    public int getWinsWithKit(Player player, String kitName) {
        UUID uuid = player.getUniqueId();
        Map<String, Integer> kitWins = winsPerKit.get(uuid);
        if (kitWins == null) {
            kitWins = loadWinsPerKit(player);
            if (kitWins != null) {
                winsPerKit.put(uuid, kitWins);
            }
        }
        return kitWins != null ? kitWins.getOrDefault(kitName, 0) : 0;
    }
    
    // Estatísticas por Arena
    public void addKillInArena(Player player, String arenaName) {
        UUID uuid = player.getUniqueId();
        Map<String, Integer> arenaKills = killsPerArena.getOrDefault(uuid, new HashMap<>());
        arenaKills.put(arenaName, arenaKills.getOrDefault(arenaName, 0) + 1);
        killsPerArena.put(uuid, arenaKills);
        saveKillsPerArena(player, arenaName, arenaKills.get(arenaName));
    }
    
    public void addWinInArena(Player player, String arenaName) {
        UUID uuid = player.getUniqueId();
        Map<String, Integer> arenaWins = winsPerArena.getOrDefault(uuid, new HashMap<>());
        arenaWins.put(arenaName, arenaWins.getOrDefault(arenaName, 0) + 1);
        winsPerArena.put(uuid, arenaWins);
        saveWinsPerArena(player, arenaName, arenaWins.get(arenaName));
    }
    
    public int getKillsInArena(Player player, String arenaName) {
        UUID uuid = player.getUniqueId();
        Map<String, Integer> arenaKills = killsPerArena.get(uuid);
        if (arenaKills == null) {
            arenaKills = loadKillsPerArena(player);
            if (arenaKills != null) {
                killsPerArena.put(uuid, arenaKills);
            }
        }
        return arenaKills != null ? arenaKills.getOrDefault(arenaName, 0) : 0;
    }
    
    public int getWinsInArena(Player player, String arenaName) {
        UUID uuid = player.getUniqueId();
        Map<String, Integer> arenaWins = winsPerArena.get(uuid);
        if (arenaWins == null) {
            arenaWins = loadWinsPerArena(player);
            if (arenaWins != null) {
                winsPerArena.put(uuid, arenaWins);
            }
        }
        return arenaWins != null ? arenaWins.getOrDefault(arenaName, 0) : 0;
    }
    
    // Getters básicos
    public long getTotalSurvivalTime(Player player) {
        UUID uuid = player.getUniqueId();
        if (totalSurvivalTime.containsKey(uuid)) {
            return totalSurvivalTime.get(uuid);
        }
        return loadTotalSurvivalTime(player);
    }
    
    public int getGamesPlayed(Player player) {
        UUID uuid = player.getUniqueId();
        if (gamesPlayed.containsKey(uuid)) {
            return gamesPlayed.get(uuid);
        }
        return loadGamesPlayed(player);
    }
    
    // Métodos de persistência (simplificados - usando flatfile como base)
    private void saveBestKillStreak(Player player, int streak) {
        String uuid = player.getUniqueId().toString();
        String dbType = getDatabaseType();
        
        if (dbType.equals("flatfile")) {
            ConfigAPI.getInstance().getStats().set("jogadores." + uuid + ".best_kill_streak", streak);
            ConfigAPI.getInstance().save("status", ConfigAPI.getInstance().getStats());
        }
        // MongoDB e MySQL podem ser implementados depois
    }
    
    private int loadBestKillStreak(Player player) {
        String uuid = player.getUniqueId().toString();
        String dbType = getDatabaseType();
        
        if (dbType.equals("flatfile")) {
            return ConfigAPI.getInstance().getStats().getInt("jogadores." + uuid + ".best_kill_streak", 0);
        }
        return 0;
    }
    
    private void saveBestWinStreak(Player player, int streak) {
        String uuid = player.getUniqueId().toString();
        String dbType = getDatabaseType();
        
        if (dbType.equals("flatfile")) {
            ConfigAPI.getInstance().getStats().set("jogadores." + uuid + ".best_win_streak", streak);
            ConfigAPI.getInstance().save("status", ConfigAPI.getInstance().getStats());
        }
    }
    
    private int loadBestWinStreak(Player player) {
        String uuid = player.getUniqueId().toString();
        String dbType = getDatabaseType();
        
        if (dbType.equals("flatfile")) {
            return ConfigAPI.getInstance().getStats().getInt("jogadores." + uuid + ".best_win_streak", 0);
        }
        return 0;
    }
    
    private long loadTotalSurvivalTime(Player player) {
        String uuid = player.getUniqueId().toString();
        String dbType = getDatabaseType();
        
        if (dbType.equals("flatfile")) {
            return ConfigAPI.getInstance().getStats().getLong("jogadores." + uuid + ".total_survival_time", 0);
        }
        return 0;
    }
    
    private int loadGamesPlayed(Player player) {
        String uuid = player.getUniqueId().toString();
        String dbType = getDatabaseType();
        
        if (dbType.equals("flatfile")) {
            return ConfigAPI.getInstance().getStats().getInt("jogadores." + uuid + ".games_played", 0);
        }
        return 0;
    }
    
    private void saveKillsPerKit(Player player, String kitName, int kills) {
        String uuid = player.getUniqueId().toString();
        String dbType = getDatabaseType();
        
        if (dbType.equals("flatfile")) {
            ConfigAPI.getInstance().getStats().set("jogadores." + uuid + ".kits." + kitName + ".kills", kills);
            ConfigAPI.getInstance().save("status", ConfigAPI.getInstance().getStats());
        }
    }
    
    private Map<String, Integer> loadKillsPerKit(Player player) {
        String uuid = player.getUniqueId().toString();
        String dbType = getDatabaseType();
        
        if (dbType.equals("flatfile")) {
            Map<String, Integer> kitKills = new HashMap<>();
            if (ConfigAPI.getInstance().getStats().contains("jogadores." + uuid + ".kits")) {
                for (String kit : ConfigAPI.getInstance().getStats().getConfigurationSection("jogadores." + uuid + ".kits").getKeys(false)) {
                    int kills = ConfigAPI.getInstance().getStats().getInt("jogadores." + uuid + ".kits." + kit + ".kills", 0);
                    if (kills > 0) {
                        kitKills.put(kit, kills);
                    }
                }
            }
            return kitKills;
        }
        return new HashMap<>();
    }
    
    private void saveWinsPerKit(Player player, String kitName, int wins) {
        String uuid = player.getUniqueId().toString();
        String dbType = getDatabaseType();
        
        if (dbType.equals("flatfile")) {
            ConfigAPI.getInstance().getStats().set("jogadores." + uuid + ".kits." + kitName + ".wins", wins);
            ConfigAPI.getInstance().save("status", ConfigAPI.getInstance().getStats());
        }
    }
    
    private Map<String, Integer> loadWinsPerKit(Player player) {
        String uuid = player.getUniqueId().toString();
        String dbType = getDatabaseType();
        
        if (dbType.equals("flatfile")) {
            Map<String, Integer> kitWins = new HashMap<>();
            if (ConfigAPI.getInstance().getStats().contains("jogadores." + uuid + ".kits")) {
                for (String kit : ConfigAPI.getInstance().getStats().getConfigurationSection("jogadores." + uuid + ".kits").getKeys(false)) {
                    int wins = ConfigAPI.getInstance().getStats().getInt("jogadores." + uuid + ".kits." + kit + ".wins", 0);
                    if (wins > 0) {
                        kitWins.put(kit, wins);
                    }
                }
            }
            return kitWins;
        }
        return new HashMap<>();
    }
    
    private void saveKillsPerArena(Player player, String arenaName, int kills) {
        String uuid = player.getUniqueId().toString();
        String dbType = getDatabaseType();
        
        if (dbType.equals("flatfile")) {
            ConfigAPI.getInstance().getStats().set("jogadores." + uuid + ".arenas." + arenaName + ".kills", kills);
            ConfigAPI.getInstance().save("status", ConfigAPI.getInstance().getStats());
        }
    }
    
    private Map<String, Integer> loadKillsPerArena(Player player) {
        String uuid = player.getUniqueId().toString();
        String dbType = getDatabaseType();
        
        if (dbType.equals("flatfile")) {
            Map<String, Integer> arenaKills = new HashMap<>();
            if (ConfigAPI.getInstance().getStats().contains("jogadores." + uuid + ".arenas")) {
                for (String arena : ConfigAPI.getInstance().getStats().getConfigurationSection("jogadores." + uuid + ".arenas").getKeys(false)) {
                    int kills = ConfigAPI.getInstance().getStats().getInt("jogadores." + uuid + ".arenas." + arena + ".kills", 0);
                    if (kills > 0) {
                        arenaKills.put(arena, kills);
                    }
                }
            }
            return arenaKills;
        }
        return new HashMap<>();
    }
    
    private void saveWinsPerArena(Player player, String arenaName, int wins) {
        String uuid = player.getUniqueId().toString();
        String dbType = getDatabaseType();
        
        if (dbType.equals("flatfile")) {
            ConfigAPI.getInstance().getStats().set("jogadores." + uuid + ".arenas." + arenaName + ".wins", wins);
            ConfigAPI.getInstance().save("status", ConfigAPI.getInstance().getStats());
        }
    }
    
    private Map<String, Integer> loadWinsPerArena(Player player) {
        String uuid = player.getUniqueId().toString();
        String dbType = getDatabaseType();
        
        if (dbType.equals("flatfile")) {
            Map<String, Integer> arenaWins = new HashMap<>();
            if (ConfigAPI.getInstance().getStats().contains("jogadores." + uuid + ".arenas")) {
                for (String arena : ConfigAPI.getInstance().getStats().getConfigurationSection("jogadores." + uuid + ".arenas").getKeys(false)) {
                    int wins = ConfigAPI.getInstance().getStats().getInt("jogadores." + uuid + ".arenas." + arena + ".wins", 0);
                    if (wins > 0) {
                        arenaWins.put(arena, wins);
                    }
                }
            }
            return arenaWins;
        }
        return new HashMap<>();
    }
    
    // Limpar dados temporários ao sair do jogo
    public void clearTemporaryData(Player player) {
        UUID uuid = player.getUniqueId();
        gameStartTimes.remove(uuid);
        currentKillStreak.remove(uuid);
        currentWinStreak.remove(uuid);
    }
}

