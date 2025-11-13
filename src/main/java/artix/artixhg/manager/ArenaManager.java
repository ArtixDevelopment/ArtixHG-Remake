package artix.artixhg.manager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.bukkit.Location;
import org.bukkit.configuration.file.FileConfiguration;
import artix.artixhg.api.ConfigAPI;

public class ArenaManager {
    private static ArenaManager instance = new ArenaManager();
    private Map<String, Arena> arenas = new HashMap<>();
    private String currentArena = null;
    
    public static ArenaManager getInstance() {
        return instance;
    }
    
    public void loadArenas() {
        FileConfiguration config = ConfigAPI.getInstance().getConfig("arenas");
        if (config == null) {
            ConfigAPI.getInstance().loadConfig("arenas");
            config = ConfigAPI.getInstance().getConfig("arenas");
        }
        
        if (config.contains("arenas")) {
            for (String name : config.getConfigurationSection("arenas").getKeys(false)) {
                Arena arena = new Arena(name);
                arena.setDisplayName(config.getString("arenas." + name + ".display", name));
                arena.setWorld(config.getString("arenas." + name + ".world", "world"));
                arena.setMaxPlayers(config.getInt("arenas." + name + ".max", 24));
                arena.setMinPlayers(config.getInt("arenas." + name + ".min", 2));
                arena.setBorderSize(config.getInt("arenas." + name + ".border", 500));
                arena.setMinBorderSize(config.getInt("arenas." + name + ".minborder", 50));
                
                if (config.contains("arenas." + name + ".lobby")) {
                    String world = config.getString("arenas." + name + ".lobby.world", "world");
                    double x = config.getDouble("arenas." + name + ".lobby.x", 0);
                    double y = config.getDouble("arenas." + name + ".lobby.y", 100);
                    double z = config.getDouble("arenas." + name + ".lobby.z", 0);
                    float yaw = (float) config.getDouble("arenas." + name + ".lobby.yaw", 0);
                    float pitch = (float) config.getDouble("arenas." + name + ".lobby.pitch", 0);
                    arena.setLobby(new Location(org.bukkit.Bukkit.getWorld(world), x, y, z, yaw, pitch));
                }
                
                if (config.contains("arenas." + name + ".spawns")) {
                    List<Location> spawns = new ArrayList<>();
                    for (String key : config.getConfigurationSection("arenas." + name + ".spawns").getKeys(false)) {
                        String world = config.getString("arenas." + name + ".spawns." + key + ".world", "world");
                        double x = config.getDouble("arenas." + name + ".spawns." + key + ".x", 0);
                        double y = config.getDouble("arenas." + name + ".spawns." + key + ".y", 100);
                        double z = config.getDouble("arenas." + name + ".spawns." + key + ".z", 0);
                        float yaw = (float) config.getDouble("arenas." + name + ".spawns." + key + ".yaw", 0);
                        float pitch = (float) config.getDouble("arenas." + name + ".spawns." + key + ".pitch", 0);
                        spawns.add(new Location(org.bukkit.Bukkit.getWorld(world), x, y, z, yaw, pitch));
                    }
                    arena.setSpawns(spawns);
                }
                
                if (config.contains("arenas." + name + ".chests")) {
                    List<Location> chests = new ArrayList<>();
                    for (String key : config.getConfigurationSection("arenas." + name + ".chests").getKeys(false)) {
                        String world = config.getString("arenas." + name + ".chests." + key + ".world", "world");
                        double x = config.getDouble("arenas." + name + ".chests." + key + ".x", 0);
                        double y = config.getDouble("arenas." + name + ".chests." + key + ".y", 100);
                        double z = config.getDouble("arenas." + name + ".chests." + key + ".z", 0);
                        chests.add(new Location(org.bukkit.Bukkit.getWorld(world), x, y, z));
                    }
                    arena.setChests(chests);
                }
                
                arenas.put(name, arena);
            }
        }
    }
    
    public void saveArenas() {
        FileConfiguration config = ConfigAPI.getInstance().getConfig("arenas");
        if (config == null) {
            ConfigAPI.getInstance().loadConfig("arenas");
            config = ConfigAPI.getInstance().getConfig("arenas");
        }
        
        for (Map.Entry<String, Arena> entry : arenas.entrySet()) {
            String name = entry.getKey();
            Arena arena = entry.getValue();
            
            config.set("arenas." + name + ".display", arena.getDisplayName());
            config.set("arenas." + name + ".world", arena.getWorld());
            config.set("arenas." + name + ".max", arena.getMaxPlayers());
            config.set("arenas." + name + ".min", arena.getMinPlayers());
            config.set("arenas." + name + ".border", arena.getBorderSize());
            config.set("arenas." + name + ".minborder", arena.getMinBorderSize());
            
            if (arena.getLobby() != null) {
                Location lobby = arena.getLobby();
                config.set("arenas." + name + ".lobby.world", lobby.getWorld().getName());
                config.set("arenas." + name + ".lobby.x", lobby.getX());
                config.set("arenas." + name + ".lobby.y", lobby.getY());
                config.set("arenas." + name + ".lobby.z", lobby.getZ());
                config.set("arenas." + name + ".lobby.yaw", lobby.getYaw());
                config.set("arenas." + name + ".lobby.pitch", lobby.getPitch());
            }
            
            if (!arena.getSpawns().isEmpty()) {
                int i = 0;
                for (Location spawn : arena.getSpawns()) {
                    config.set("arenas." + name + ".spawns." + i + ".world", spawn.getWorld().getName());
                    config.set("arenas." + name + ".spawns." + i + ".x", spawn.getX());
                    config.set("arenas." + name + ".spawns." + i + ".y", spawn.getY());
                    config.set("arenas." + name + ".spawns." + i + ".z", spawn.getZ());
                    config.set("arenas." + name + ".spawns." + i + ".yaw", spawn.getYaw());
                    config.set("arenas." + name + ".spawns." + i + ".pitch", spawn.getPitch());
                    i++;
                }
            }
            
            if (!arena.getChests().isEmpty()) {
                int i = 0;
                for (Location chest : arena.getChests()) {
                    config.set("arenas." + name + ".chests." + i + ".world", chest.getWorld().getName());
                    config.set("arenas." + name + ".chests." + i + ".x", chest.getX());
                    config.set("arenas." + name + ".chests." + i + ".y", chest.getY());
                    config.set("arenas." + name + ".chests." + i + ".z", chest.getZ());
                    i++;
                }
            }
        }
        
        ConfigAPI.getInstance().save("arenas", config);
    }
    
    public void createArena(String name, String display, String world, int max, int min, int border, int minBorder) {
        Arena arena = new Arena(name);
        arena.setDisplayName(display);
        arena.setWorld(world);
        arena.setMaxPlayers(max);
        arena.setMinPlayers(min);
        arena.setBorderSize(border);
        arena.setMinBorderSize(minBorder);
        arenas.put(name, arena);
        saveArenas();
    }
    
    public Arena getArena(String name) {
        return arenas.get(name);
    }
    
    public List<Arena> getArenas() {
        return new ArrayList<>(arenas.values());
    }
    
    public boolean arenaExists(String name) {
        return arenas.containsKey(name);
    }
    
    public void setCurrentArena(String name) {
        this.currentArena = name;
    }
    
    public String getCurrentArena() {
        return currentArena;
    }
    
    public Arena getCurrentArenaObject() {
        return currentArena != null ? arenas.get(currentArena) : null;
    }
    
    public static class Arena {
        private String name;
        private String displayName;
        private String world;
        private int maxPlayers;
        private int minPlayers;
        private int borderSize;
        private int minBorderSize;
        private Location lobby;
        private List<Location> spawns = new ArrayList<>();
        private List<Location> chests = new ArrayList<>();
        
        public Arena(String name) {
            this.name = name;
            this.displayName = name;
        }
        
        public String getName() { return name; }
        public String getDisplayName() { return displayName; }
        public void setDisplayName(String displayName) { this.displayName = displayName; }
        public String getWorld() { return world; }
        public void setWorld(String world) { this.world = world; }
        public int getMaxPlayers() { return maxPlayers; }
        public void setMaxPlayers(int maxPlayers) { this.maxPlayers = maxPlayers; }
        public int getMinPlayers() { return minPlayers; }
        public void setMinPlayers(int minPlayers) { this.minPlayers = minPlayers; }
        public int getBorderSize() { return borderSize; }
        public void setBorderSize(int borderSize) { this.borderSize = borderSize; }
        public int getMinBorderSize() { return minBorderSize; }
        public void setMinBorderSize(int minBorderSize) { this.minBorderSize = minBorderSize; }
        public Location getLobby() { return lobby; }
        public void setLobby(Location lobby) { this.lobby = lobby; }
        public List<Location> getSpawns() { return spawns; }
        public void setSpawns(List<Location> spawns) { this.spawns = spawns; }
        public void addSpawn(Location spawn) { this.spawns.add(spawn); }
        public List<Location> getChests() { return chests; }
        public void setChests(List<Location> chests) { this.chests = chests; }
        public void addChest(Location chest) { this.chests.add(chest); }
    }
}

