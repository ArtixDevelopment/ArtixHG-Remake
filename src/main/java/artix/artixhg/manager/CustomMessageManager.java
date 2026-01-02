package artix.artixhg.manager;

import artix.artixhg.api.PlaceholderAPI;
import artix.artixhg.principal.Main;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.util.*;

public class CustomMessageManager {
    private static CustomMessageManager instance = new CustomMessageManager();
    private Map<String, FileConfiguration> languageConfigs = new HashMap<>();
    private String currentLanguage = "pt_BR";
    
    public static CustomMessageManager getInstance() {
        return instance;
    }
    
    public void loadLanguages() {
        File languagesFolder = new File(Main.getPlugin().getDataFolder(), "languages");
        if (!languagesFolder.exists()) {
            languagesFolder.mkdirs();
        }
        
        // Load default language
        loadLanguage("pt_BR");
        
        // Load other languages if they exist
        File[] files = languagesFolder.listFiles((dir, name) -> name.endsWith(".yml"));
        if (files != null) {
            for (File file : files) {
                String lang = file.getName().replace(".yml", "");
                if (!lang.equals("pt_BR")) {
                    loadLanguage(lang);
                }
            }
        }
    }
    
    private void loadLanguage(String language) {
        File languageFile = new File(Main.getPlugin().getDataFolder(), "languages/" + language + ".yml");
        if (!languageFile.exists()) {
            Main.getPlugin().saveResource("languages/" + language + ".yml", false);
        }
        
        FileConfiguration config = org.bukkit.configuration.file.YamlConfiguration.loadConfiguration(languageFile);
        languageConfigs.put(language, config);
    }
    
    public String getMessage(String key, Player player) {
        return getMessage(key, player, currentLanguage);
    }
    
    public String getMessage(String key, Player player, String language) {
        FileConfiguration config = languageConfigs.get(language);
        if (config == null) {
            config = languageConfigs.get("pt_BR");
        }
        
        if (config == null) {
            return key;
        }
        
        String message = config.getString(key, key);
        if (player != null) {
            message = PlaceholderAPI.getInstance().replacePlaceholders(message, player);
        } else {
            message = PlaceholderAPI.getInstance().replacePlaceholders(message);
        }
        
        return ChatColor.translateAlternateColorCodes('&', message);
    }
    
    public String getMessage(String key) {
        return getMessage(key, null);
    }
    
    public void setLanguage(String language) {
        this.currentLanguage = language;
    }
    
    public String getCurrentLanguage() {
        return currentLanguage;
    }
    
    public List<String> getAvailableLanguages() {
        return new ArrayList<>(languageConfigs.keySet());
    }
    
    public void setPlayerLanguage(Player player, String language) {
        // Store player language preference
        FileConfiguration config = Main.getPlugin().getConfig();
        config.set("player-languages." + player.getUniqueId().toString(), language);
        Main.getPlugin().saveConfig();
    }
    
    public String getPlayerLanguage(Player player) {
        FileConfiguration config = Main.getPlugin().getConfig();
        return config.getString("player-languages." + player.getUniqueId().toString(), currentLanguage);
    }
    
    public void createDefaultLanguageFile() {
        File languageFile = new File(Main.getPlugin().getDataFolder(), "languages/pt_BR.yml");
        if (languageFile.exists()) {
            return;
        }
        
        FileConfiguration config = org.bukkit.configuration.file.YamlConfiguration.loadConfiguration(languageFile);
        
        // Copy from messages.yml
        FileConfiguration messages = artix.artixhg.api.ConfigAPI.getInstance().getMessages();
        if (messages != null) {
            for (String key : messages.getKeys(true)) {
                if (!messages.isConfigurationSection(key)) {
                    config.set(key, messages.getString(key));
                }
            }
        }
        
        try {
            config.save(languageFile);
        } catch (Exception e) {
            Main.getPlugin().getLogger().warning("Erro ao salvar arquivo de idioma: " + e.getMessage());
        }
    }
}

