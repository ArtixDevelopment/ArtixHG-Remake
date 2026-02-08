package artix.artixhg.manager;

import artix.artixhg.principal.Main;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.*;

public class GameModeManager {
    private static GameModeManager instance = new GameModeManager();
    private GameModeType currentMode = GameModeType.NORMAL;
    private Map<GameModeType, GameModeConfig> modeConfigs = new HashMap<>();
    
    public static GameModeManager getInstance() {
        return instance;
    }
    
    public enum GameModeType {
        NORMAL,
        BLITZ,
        MEGA,
        SOLO,
        RANDOM_KIT,
        UHC,
        SPEED
    }
    
    public static class GameModeConfig {
        private String name;
        private String description;
        private int maxPlayers;
        private int minPlayers;
        private boolean kitsEnabled;
        private boolean randomKits;
        private int startingTime;
        private int invincibilityTime;
        
        public GameModeConfig(String name, String description, int maxPlayers, int minPlayers, 
                             boolean kitsEnabled, boolean randomKits, int startingTime, int invincibilityTime) {
            this.name = name;
            this.description = description;
            this.maxPlayers = maxPlayers;
            this.minPlayers = minPlayers;
            this.kitsEnabled = kitsEnabled;
            this.randomKits = randomKits;
            this.startingTime = startingTime;
            this.invincibilityTime = invincibilityTime;
        }
        
        public String getName() { return name; }
        public String getDescription() { return description; }
        public int getMaxPlayers() { return maxPlayers; }
        public int getMinPlayers() { return minPlayers; }
        public boolean isKitsEnabled() { return kitsEnabled; }
        public boolean isRandomKits() { return randomKits; }
        public int getStartingTime() { return startingTime; }
        public int getInvincibilityTime() { return invincibilityTime; }
    }
    
    public void loadGameModes() {
        FileConfiguration config = Main.getPlugin().getConfig();
        modeConfigs.clear();
        
        if (!config.contains("game-modes.modes")) {
            createDefaultModes();
            return;
        }
        
        for (String key : config.getConfigurationSection("game-modes.modes").getKeys(false)) {
            String path = "game-modes.modes." + key;
            String name = config.getString(path + ".name", key);
            String description = config.getString(path + ".description", "");
            int maxPlayers = config.getInt(path + ".max-players", 24);
            int minPlayers = config.getInt(path + ".min-players", 2);
            boolean kitsEnabled = config.getBoolean(path + ".kits-enabled", true);
            boolean randomKits = config.getBoolean(path + ".random-kits", false);
            int startingTime = config.getInt(path + ".starting-time", 300);
            int invincibilityTime = config.getInt(path + ".invincibility-time", 120);
            
            try {
                GameModeType type = GameModeType.valueOf(key.toUpperCase());
                modeConfigs.put(type, new GameModeConfig(name, description, maxPlayers, minPlayers, 
                    kitsEnabled, randomKits, startingTime, invincibilityTime));
            } catch (IllegalArgumentException e) {
                // Invalid mode type
            }
        }
    }
    
    private void createDefaultModes() {
        FileConfiguration config = Main.getPlugin().getConfig();
        
        config.set("game-modes.modes.normal.name", "Normal");
        config.set("game-modes.modes.normal.description", "Modo padrão do jogo");
        config.set("game-modes.modes.normal.max-players", 24);
        config.set("game-modes.modes.normal.min-players", 2);
        config.set("game-modes.modes.normal.kits-enabled", true);
        config.set("game-modes.modes.normal.random-kits", false);
        
        config.set("game-modes.modes.blitz.name", "Blitz");
        config.set("game-modes.modes.blitz.description", "Partidas rápidas e intensas");
        config.set("game-modes.modes.blitz.max-players", 12);
        config.set("game-modes.modes.blitz.min-players", 2);
        config.set("game-modes.modes.blitz.kits-enabled", true);
        config.set("game-modes.modes.blitz.starting-time", 60);
        config.set("game-modes.modes.blitz.invincibility-time", 30);
        
        config.set("game-modes.modes.mega.name", "Mega");
        config.set("game-modes.modes.mega.description", "Partidas com mais jogadores");
        config.set("game-modes.modes.mega.max-players", 50);
        config.set("game-modes.modes.mega.min-players", 10);
        config.set("game-modes.modes.mega.kits-enabled", true);
        
        config.set("game-modes.modes.solo.name", "Solo");
        config.set("game-modes.modes.solo.description", "Sem kits, apenas habilidades");
        config.set("game-modes.modes.solo.kits-enabled", false);
        
        config.set("game-modes.modes.random_kit.name", "Kit Aleatório");
        config.set("game-modes.modes.random_kit.description", "Kits aleatórios para todos");
        config.set("game-modes.modes.random_kit.random-kits", true);
        
        Main.getPlugin().saveConfig();
        loadGameModes();
    }
    
    public void setGameMode(GameModeType mode) {
        this.currentMode = mode;
        GameModeConfig config = modeConfigs.get(mode);
        if (config != null) {
            String message = Main.getPlugin().getConfig().getString("game-modes.mode-changed", 
                "&a&lMODO DE JOGO: &e{mode}");
            message = message.replace("{mode}", config.getName());
            Bukkit.broadcastMessage(ChatColor.translateAlternateColorCodes('&', message));
        }
    }
    
    public GameModeType getCurrentMode() {
        return currentMode;
    }
    
    public GameModeConfig getModeConfig(GameModeType mode) {
        return modeConfigs.get(mode);
    }
    
    public GameModeConfig getCurrentModeConfig() {
        return modeConfigs.get(currentMode);
    }
    
    public boolean shouldUseRandomKits() {
        GameModeConfig config = getCurrentModeConfig();
        return config != null && config.isRandomKits();
    }
    
    public boolean areKitsEnabled() {
        GameModeConfig config = getCurrentModeConfig();
        return config == null || config.isKitsEnabled();
    }

    /** Define o modo a partir do id da fila (ex.: solo, dupla, evento). */
    public void setCurrentModeByQueueId(String queueId) {
        if (queueId == null) {
            currentMode = GameModeType.NORMAL;
            return;
        }
        String id = queueId.toLowerCase();
        if ("solo".equals(id)) {
            currentMode = GameModeType.SOLO;
        } else if ("random_kit".equals(id) || "random".equals(id)) {
            currentMode = GameModeType.RANDOM_KIT;
        } else if ("evento".equals(id) || "torneio".equals(id) || "copa".equals(id) || "cup".equals(id) || "quarterquell".equals(id)) {
            currentMode = GameModeType.BLITZ;
        } else if ("quarteto".equals(id) || "mega".equals(id)) {
            currentMode = GameModeType.MEGA;
        } else {
            currentMode = GameModeType.NORMAL;
        }
    }

    /** Reseta para modo normal (chamar ao iniciar partida sem fila por modo). */
    public void resetToNormal() {
        currentMode = GameModeType.NORMAL;
    }
}

