package artix.artixhg.manager;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.configuration.file.FileConfiguration;
import artix.artixhg.api.ConfigAPI;
import artix.artixhg.principal.Main;

public class GameHistoryManager {
    private static GameHistoryManager instance = new GameHistoryManager();
    
    public static GameHistoryManager getInstance() {
        return instance;
    }
    
    public void saveGame(String arena, String winner, List<String> players, long duration, int totalKills) {
        FileConfiguration config = ConfigAPI.getInstance().getConfig("history");
        if (config == null) {
            ConfigAPI.getInstance().loadConfig("history");
            config = ConfigAPI.getInstance().getConfig("history");
        }
        
        int gameId = config.getInt("nextId", 1);
        long timestamp = System.currentTimeMillis();
        
        config.set("games." + gameId + ".arena", arena);
        config.set("games." + gameId + ".winner", winner);
        config.set("games." + gameId + ".players", players);
        config.set("games." + gameId + ".duration", duration);
        config.set("games." + gameId + ".totalKills", totalKills);
        config.set("games." + gameId + ".timestamp", timestamp);
        config.set("nextId", gameId + 1);
        
        ConfigAPI.getInstance().save("history", config);
        
        String dbType = getDatabaseType();
        if (dbType.equals("mongodb") || dbType.equals("mysql")) {
            saveGameToDatabase(arena, winner, players.size(), duration, totalKills, timestamp);
        }
    }
    
    private String getDatabaseType() {
        String type = Main.getPlugin().getConfig().getString("database.type", "flatfile").toLowerCase();
        if (type.equals("mongodb") && artix.artixhg.api.MongoDBAPI.getInstance().isConnected()) {
            return "mongodb";
        } else if (Main.getPlugin().getConfig().getBoolean("Mysql.ativar") && Main.getPlugin().mysql != null) {
            return "mysql";
        }
        return "flatfile";
    }
    
    private void saveGameToDatabase(String arena, String winner, int playerCount, long duration, int totalKills, long timestamp) {
        String dbType = getDatabaseType();
        
        if (dbType.equals("mongodb")) {
            artix.artixhg.api.MongoDBAPI.getInstance().saveGame(arena, winner, playerCount, duration, totalKills, timestamp);
        } else if (dbType.equals("mysql")) {
            try {
                java.sql.Connection conn = Main.getPlugin().mysql.getConnection();
                if (conn != null) {
                    java.sql.PreparedStatement sts = conn.prepareStatement(
                        "INSERT INTO games (arena_name, winner, player_count, duration, total_kills, start_time) VALUES (?, ?, ?, ?, ?, ?)"
                    );
                    sts.setString(1, arena);
                    sts.setString(2, winner);
                    sts.setInt(3, playerCount);
                    sts.setLong(4, duration);
                    sts.setInt(5, totalKills);
                    sts.setLong(6, timestamp);
                    sts.executeUpdate();
                    sts.close();
                }
            } catch (Exception e) {
                Main.getPlugin().getLogger().warning("Erro ao salvar histórico no MySQL: " + e.getMessage());
            }
        }
    }
    
    public List<GameHistory> getRecentGames(int limit) {
        List<GameHistory> games = new ArrayList<>();
        String dbType = getDatabaseType();
        
        if (dbType.equals("mongodb")) {
            List<org.bson.Document> results = artix.artixhg.api.MongoDBAPI.getInstance().getRecentGames(limit);
            for (org.bson.Document doc : results) {
                GameHistory game = new GameHistory();
                game.arena = doc.getString("arena_name");
                game.winner = doc.getString("winner");
                game.duration = doc.getLong("duration");
                game.totalKills = doc.getInteger("total_kills", 0);
                game.timestamp = doc.getLong("start_time");
                game.players = new ArrayList<>();
                int playerCount = doc.getInteger("player_count", 0);
                for (int i = 0; i < playerCount; i++) {
                    game.players.add("Jogador " + (i + 1));
                }
                games.add(game);
            }
        } else if (dbType.equals("mysql")) {
            try {
                java.sql.Connection conn = Main.getPlugin().mysql.getConnection();
                if (conn != null) {
                    java.sql.PreparedStatement sts = conn.prepareStatement(
                        "SELECT arena_name, winner, player_count, duration, total_kills, start_time FROM games ORDER BY start_time DESC LIMIT ?"
                    );
                    sts.setInt(1, limit);
                    java.sql.ResultSet rs = sts.executeQuery();
                    while (rs.next()) {
                        GameHistory game = new GameHistory();
                        game.arena = rs.getString("arena_name");
                        game.winner = rs.getString("winner");
                        game.duration = rs.getLong("duration");
                        game.totalKills = rs.getInt("total_kills");
                        game.timestamp = rs.getLong("start_time");
                        game.players = new ArrayList<>();
                        for (int i = 0; i < rs.getInt("player_count"); i++) {
                            game.players.add("Jogador " + (i + 1));
                        }
                        games.add(game);
                    }
                    rs.close();
                    sts.close();
                }
            } catch (Exception e) {
                Main.getPlugin().getLogger().warning("Erro ao buscar histórico do MySQL: " + e.getMessage());
            }
        } else {
            FileConfiguration config = ConfigAPI.getInstance().getConfig("history");
            if (config != null && config.contains("games")) {
                for (String key : config.getConfigurationSection("games").getKeys(false)) {
                    GameHistory game = new GameHistory();
                    game.arena = config.getString("games." + key + ".arena", "Desconhecida");
                    game.winner = config.getString("games." + key + ".winner", "Ninguém");
                    game.players = config.getStringList("games." + key + ".players");
                    game.duration = config.getLong("games." + key + ".duration", 0);
                    game.totalKills = config.getInt("games." + key + ".totalKills", 0);
                    game.timestamp = config.getLong("games." + key + ".timestamp", 0);
                    games.add(game);
                }
            }
        }
        
        games.sort((a, b) -> Long.compare(b.timestamp, a.timestamp));
        return games.subList(0, Math.min(limit, games.size()));
    }
    
    public static class GameHistory {
        public String arena;
        public String winner;
        public List<String> players;
        public long duration;
        public int totalKills;
        public long timestamp;
    }
}


