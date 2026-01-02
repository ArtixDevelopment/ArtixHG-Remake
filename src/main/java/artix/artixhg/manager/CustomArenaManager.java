package artix.artixhg.manager;

import artix.artixhg.api.ConfigAPI;
import org.bukkit.Location;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.util.*;

public class CustomArenaManager {
    private static CustomArenaManager instance = new CustomArenaManager();
    private Map<String, ArenaTemplate> templates = new HashMap<>();
    private Map<UUID, ArenaBuilder> activeBuilders = new HashMap<>();
    
    public static CustomArenaManager getInstance() {
        return instance;
    }
    
    public static class ArenaTemplate {
        private String id;
        private String name;
        private String description;
        private String schematic;
        private int maxPlayers;
        private int minPlayers;
        private int borderSize;
        private int minBorderSize;
        private List<Location> spawns;
        private List<Location> chests;
        
        public ArenaTemplate(String id, String name, String description) {
            this.id = id;
            this.name = name;
            this.description = description;
            this.spawns = new ArrayList<>();
            this.chests = new ArrayList<>();
        }
        
        public String getId() { return id; }
        public String getName() { return name; }
        public String getDescription() { return description; }
        public String getSchematic() { return schematic; }
        public int getMaxPlayers() { return maxPlayers; }
        public int getMinPlayers() { return minPlayers; }
        public int getBorderSize() { return borderSize; }
        public int getMinBorderSize() { return minBorderSize; }
        public List<Location> getSpawns() { return new ArrayList<>(spawns); }
        public List<Location> getChests() { return new ArrayList<>(chests); }
        
        public void setSchematic(String schematic) { this.schematic = schematic; }
        public void setMaxPlayers(int max) { this.maxPlayers = max; }
        public void setMinPlayers(int min) { this.minPlayers = min; }
        public void setBorderSize(int size) { this.borderSize = size; }
        public void setMinBorderSize(int size) { this.minBorderSize = size; }
        public void addSpawn(Location loc) { spawns.add(loc); }
        public void addChest(Location loc) { chests.add(loc); }
    }
    
    public static class ArenaBuilder {
        private UUID player;
        private String arenaName;
        private ArenaTemplate template;
        private List<Location> spawns;
        private List<Location> chests;
        private Location lobby;
        private int borderSize;
        private int minBorderSize;
        
        public ArenaBuilder(Player player, String arenaName) {
            this.player = player.getUniqueId();
            this.arenaName = arenaName;
            this.spawns = new ArrayList<>();
            this.chests = new ArrayList<>();
        }
        
        public UUID getPlayer() { return player; }
        public String getArenaName() { return arenaName; }
        public ArenaTemplate getTemplate() { return template; }
        public List<Location> getSpawns() { return spawns; }
        public List<Location> getChests() { return chests; }
        public Location getLobby() { return lobby; }
        public int getBorderSize() { return borderSize; }
        public int getMinBorderSize() { return minBorderSize; }
        
        public void setTemplate(ArenaTemplate template) { this.template = template; }
        public void addSpawn(Location loc) { spawns.add(loc); }
        public void addChest(Location loc) { chests.add(loc); }
        public void setLobby(Location loc) { this.lobby = loc; }
        public void setBorderSize(int size) { this.borderSize = size; }
        public void setMinBorderSize(int size) { this.minBorderSize = size; }
    }
    
    public void loadTemplates() {
        FileConfiguration config = ConfigAPI.getInstance().getConfig("arenas");
        if (config == null) {
            return;
        }
        
        templates.clear();
        
        if (!config.contains("templates")) {
            return;
        }
        
        for (String key : config.getConfigurationSection("templates").getKeys(false)) {
            String path = "templates." + key;
            String name = config.getString(path + ".name", key);
            String description = config.getString(path + ".description", "");
            
            ArenaTemplate template = new ArenaTemplate(key, name, description);
            template.setSchematic(config.getString(path + ".schematic", ""));
            template.setMaxPlayers(config.getInt(path + ".max-players", 24));
            template.setMinPlayers(config.getInt(path + ".min-players", 2));
            template.setBorderSize(config.getInt(path + ".border-size", 500));
            template.setMinBorderSize(config.getInt(path + ".min-border-size", 50));
            
            templates.put(key, template);
        }
    }
    
    public void startBuilding(Player player, String arenaName) {
        ArenaBuilder builder = new ArenaBuilder(player, arenaName);
        activeBuilders.put(player.getUniqueId(), builder);
    }
    
    public ArenaBuilder getBuilder(Player player) {
        return activeBuilders.get(player.getUniqueId());
    }
    
    public void finishBuilding(Player player) {
        ArenaBuilder builder = getBuilder(player);
        if (builder == null) {
            return;
        }
        
        // Save arena to ArenaManager
        artix.artixhg.manager.ArenaManager arenaManager = artix.artixhg.manager.ArenaManager.getInstance();
        arenaManager.createArena(
            builder.getArenaName(),
            builder.getArenaName(),
            builder.getLobby().getWorld().getName(),
            builder.getTemplate() != null ? builder.getTemplate().getMaxPlayers() : 24,
            builder.getTemplate() != null ? builder.getTemplate().getMinPlayers() : 2,
            builder.getBorderSize(),
            builder.getMinBorderSize()
        );
        
        activeBuilders.remove(player.getUniqueId());
    }
    
    public void cancelBuilding(Player player) {
        activeBuilders.remove(player.getUniqueId());
    }
    
    public ArenaTemplate getTemplate(String id) {
        return templates.get(id);
    }
    
    public List<ArenaTemplate> getAllTemplates() {
        return new ArrayList<>(templates.values());
    }
}

