package artix.artixhg.api;

import java.util.ArrayList;
import java.util.List;
import org.bson.Document;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import artix.artixhg.principal.Main;

public class MongoDBAPI {
    private static MongoDBAPI instance = new MongoDBAPI();
    private MongoClient mongoClient;
    private MongoDatabase database;
    private MongoCollection<Document> playersCollection;
    private MongoCollection<Document> gamesCollection;
    private boolean connected = false;
    
    public static MongoDBAPI getInstance() {
        return instance;
    }
    
    public void connect(String connectionString, String databaseName) {
        if (connected && mongoClient != null) {
            return;
        }
        
        try {
            mongoClient = MongoClients.create(connectionString);
            database = mongoClient.getDatabase(databaseName);
            playersCollection = database.getCollection("players");
            gamesCollection = database.getCollection("games");
            
            createIndexes();
            connected = true;
            Main.getPlugin().getLogger().info("MongoDB connection established successfully");
        } catch (Exception e) {
            Main.getPlugin().getLogger().severe("Failed to connect to MongoDB: " + e.getMessage());
            Main.getPlugin().getLogger().log(java.util.logging.Level.SEVERE, "MongoDB connection error", e);
            connected = false;
        }
    }
    
    public void disconnect() {
        if (mongoClient != null) {
            try {
                mongoClient.close();
                connected = false;
                Main.getPlugin().getLogger().info("MongoDB connection closed");
            } catch (Exception e) {
                Main.getPlugin().getLogger().warning("Error closing MongoDB connection: " + e.getMessage());
            }
        }
    }
    
    private void createIndexes() {
        try {
            playersCollection.createIndex(new Document("uuid", 1));
            playersCollection.createIndex(new Document("name", 1));
            playersCollection.createIndex(new Document("kills", -1));
            playersCollection.createIndex(new Document("wins", -1));
            gamesCollection.createIndex(new Document("start_time", -1));
            gamesCollection.createIndex(new Document("arena_name", 1));
        } catch (Exception e) {
            Main.getPlugin().getLogger().warning("Failed to create MongoDB indexes: " + e.getMessage());
        }
    }
    
    public boolean isConnected() {
        return connected && mongoClient != null;
    }
    
    public void createAccount(String uuid, String name, String rank) {
        if (!isConnected() || uuid == null || name == null) {
            return;
        }
        
        try {
            Document existing = playersCollection.find(Filters.eq("uuid", uuid)).first();
            if (existing == null) {
                Document player = new Document("uuid", uuid)
                    .append("name", name)
                    .append("kills", 0)
                    .append("deaths", 0)
                    .append("wins", 0)
                    .append("coins", 0)
                    .append("rank", rank != null ? rank : "Unranked");
                playersCollection.insertOne(player);
            }
        } catch (Exception e) {
            Main.getPlugin().getLogger().warning("Failed to create account in MongoDB: " + e.getMessage());
        }
    }
    
    public void updateField(String uuid, String field, int value) {
        if (!isConnected() || uuid == null || field == null) {
            return;
        }
        
        try {
            Document update = new Document("$inc", new Document(field, value));
            playersCollection.updateOne(Filters.eq("uuid", uuid), update);
        } catch (Exception e) {
            Main.getPlugin().getLogger().warning("Failed to update field in MongoDB: " + e.getMessage());
        }
    }
    
    public void addKills(String uuid, int kills) {
        updateField(uuid, "kills", kills);
    }
    
    public void addDeaths(String uuid, int deaths) {
        updateField(uuid, "deaths", deaths);
    }
    
    public void addWins(String uuid, int wins) {
        updateField(uuid, "wins", wins);
    }
    
    public void addCoins(String uuid, int coins) {
        updateField(uuid, "coins", coins);
    }
    
    public void removeCoins(String uuid, int coins) {
        if (!isConnected() || uuid == null) {
            return;
        }
        
        try {
            Document update = new Document("$inc", new Document("coins", -coins));
            playersCollection.updateOne(Filters.eq("uuid", uuid), update);
        } catch (Exception e) {
            Main.getPlugin().getLogger().warning("Failed to remove coins in MongoDB: " + e.getMessage());
        }
    }
    
    public void setRank(String uuid, String rank) {
        if (!isConnected() || uuid == null || rank == null) {
            return;
        }
        
        try {
            Document update = new Document("$set", new Document("rank", rank));
            playersCollection.updateOne(Filters.eq("uuid", uuid), update);
        } catch (Exception e) {
            Main.getPlugin().getLogger().warning("Failed to set rank in MongoDB: " + e.getMessage());
        }
    }
    
    public Integer getField(String uuid, String field, int defaultValue) {
        if (!isConnected() || uuid == null || field == null) {
            return defaultValue;
        }
        
        try {
            Document player = playersCollection.find(Filters.eq("uuid", uuid)).first();
            if (player != null && player.containsKey(field)) {
                return player.getInteger(field, defaultValue);
            }
        } catch (Exception e) {
            Main.getPlugin().getLogger().warning("Failed to get field from MongoDB: " + e.getMessage());
        }
        
        return defaultValue;
    }
    
    public Integer getKills(String uuid) {
        return getField(uuid, "kills", 0);
    }
    
    public Integer getDeaths(String uuid) {
        return getField(uuid, "deaths", 0);
    }
    
    public Integer getWins(String uuid) {
        return getField(uuid, "wins", 0);
    }
    
    public Integer getCoins(String uuid) {
        return getField(uuid, "coins", 0);
    }
    
    public String getRank(String uuid) {
        if (!isConnected() || uuid == null) {
            return "Unranked";
        }
        
        try {
            Document player = playersCollection.find(Filters.eq("uuid", uuid)).first();
            if (player != null && player.containsKey("rank")) {
                return player.getString("rank");
            }
        } catch (Exception e) {
            Main.getPlugin().getLogger().warning("Failed to get rank from MongoDB: " + e.getMessage());
        }
        
        return "Unranked";
    }
    
    public String getPlayerName(String uuid) {
        if (!isConnected() || uuid == null) {
            return null;
        }
        
        try {
            Document player = playersCollection.find(Filters.eq("uuid", uuid)).first();
            if (player != null && player.containsKey("name")) {
                return player.getString("name");
            }
        } catch (Exception e) {
            Main.getPlugin().getLogger().warning("Failed to get player name from MongoDB: " + e.getMessage());
        }
        
        return null;
    }
    
    public List<Document> getTopKills(int limit) {
        List<Document> results = new ArrayList<>();
        if (!isConnected()) {
            return results;
        }
        
        try {
            playersCollection.find()
                .sort(Sorts.descending("kills"))
                .limit(limit)
                .into(results);
        } catch (Exception e) {
            Main.getPlugin().getLogger().warning("Failed to get top kills from MongoDB: " + e.getMessage());
        }
        
        return results;
    }
    
    public List<Document> getTopWins(int limit) {
        List<Document> results = new ArrayList<>();
        if (!isConnected()) {
            return results;
        }
        
        try {
            playersCollection.find()
                .sort(Sorts.descending("wins"))
                .limit(limit)
                .into(results);
        } catch (Exception e) {
            Main.getPlugin().getLogger().warning("Failed to get top wins from MongoDB: " + e.getMessage());
        }
        
        return results;
    }
    
    public void saveGame(String arena, String winner, int playerCount, long duration, int totalKills, long timestamp) {
        if (!isConnected()) {
            return;
        }
        
        try {
            Document game = new Document("arena_name", arena)
                .append("winner", winner)
                .append("player_count", playerCount)
                .append("duration", duration)
                .append("total_kills", totalKills)
                .append("start_time", timestamp);
            gamesCollection.insertOne(game);
        } catch (Exception e) {
            Main.getPlugin().getLogger().warning("Failed to save game to MongoDB: " + e.getMessage());
        }
    }
    
    public List<Document> getRecentGames(int limit) {
        List<Document> results = new ArrayList<>();
        if (!isConnected()) {
            return results;
        }
        
        try {
            gamesCollection.find()
                .sort(Sorts.descending("start_time"))
                .limit(limit)
                .into(results);
        } catch (Exception e) {
            Main.getPlugin().getLogger().warning("Failed to get recent games from MongoDB: " + e.getMessage());
        }
        
        return results;
    }
    
    public List<Document> getAllPlayers() {
        List<Document> results = new ArrayList<>();
        if (!isConnected()) {
            return results;
        }
        
        try {
            playersCollection.find().into(results);
        } catch (Exception e) {
            Main.getPlugin().getLogger().warning("Failed to get all players from MongoDB: " + e.getMessage());
        }
        
        return results;
    }
}

