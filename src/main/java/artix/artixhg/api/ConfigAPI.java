package artix.artixhg.api;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;
import artix.artixhg.principal.Main;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

public class ConfigAPI {
    private static ConfigAPI instance = new ConfigAPI();
    private Map<String, FileConfiguration> configs = new HashMap<>();
    private Map<String, File> configFiles = new HashMap<>();

    public static ConfigAPI getInstance() {
        return instance;
    }

    public void setup() {
        loadConfig("status");
        loadConfig("bugs");
        loadConfig("messages");
        loadConfig("ligas");
        loadConfig("arenas");
        loadConfig("history");
        loadConfig("leaderboards");
        loadConfig("scoreboards");
        loadConfig("hotbar");
        loadConfig("menus");
        loadConfig("npc");
        loadConfig("lobby");
        loadConfig("battlepass");
        loadConfig("friends");
        loadConfig("cosmetics");
        loadConfig("reports");
        loadConfig("clans");
        loadConfig("tournaments");
        loadConfig("weekly-roulette");
    }

    public void loadConfig(String name) {
        File file = new File(Main.getPlugin().getDataFolder(), name + ".yml");
        if (!file.exists()) {
            try {
                file.getParentFile().mkdirs();
                InputStream defaultStream = Main.getPlugin().getResource(name + ".yml");
                if (defaultStream != null) {
                    try {
                        Files.copy(defaultStream, file.toPath());
                    } finally {
                        defaultStream.close();
                    }
                } else {
                    file.createNewFile();
                }
            } catch (IOException e) {
                Main.getPlugin().getLogger().severe("Failed to create " + name + ".yml: " + e.getMessage());
                Main.getPlugin().getLogger().log(java.util.logging.Level.SEVERE, "Config creation error", e);
            }
        }
        configFiles.put(name, file);
        configs.put(name, YamlConfiguration.loadConfiguration(file));
    }

    public FileConfiguration getConfig(String name) {
        if (!configs.containsKey(name)) {
            loadConfig(name);
        }
        return configs.get(name);
    }

    public void reloadConfig(String name) {
        if (configFiles.containsKey(name)) {
            configs.put(name, YamlConfiguration.loadConfiguration(configFiles.get(name)));
        } else {
            loadConfig(name);
        }
    }

    public void reloadAll() {
        for (String name : configs.keySet()) {
            reloadConfig(name);
        }
    }

    public void saveConfig(String name) {
        if (configs.containsKey(name) && configFiles.containsKey(name)) {
            try {
                configs.get(name).save(configFiles.get(name));
            } catch (IOException e) {
                Main.getPlugin().getLogger().severe("Failed to save " + name + ".yml: " + e.getMessage());
                Main.getPlugin().getLogger().log(java.util.logging.Level.SEVERE, "Config save error", e);
            }
        }
    }

    public FileConfiguration getStats() {
        return getConfig("status");
    }

    public FileConfiguration getBugs() {
        return getConfig("bugs");
    }

    public FileConfiguration getMessages() {
        return getConfig("messages");
    }

    public FileConfiguration getLigas() {
        return getConfig("ligas");
    }

    public void setConfig(String name, FileConfiguration config) {
        if (name == null || name.isEmpty()) {
            Main.getPlugin().getLogger().warning("Invalid config name for setConfig");
            return;
        }
        configs.put(name, config);
        if (!configFiles.containsKey(name)) {
            File file = new File(Main.getPlugin().getDataFolder(), name + ".yml");
            configFiles.put(name, file);
        }
    }

    public void save(String name, FileConfiguration config) {
        if (name == null || name.isEmpty()) {
            Main.getPlugin().getLogger().warning("Invalid config name for save");
            return;
        }
        setConfig(name, config);
        saveConfig(name);
    }
}
