package artix.artixhg.api;

import artix.artixhg.manager.Manager;
import artix.artixhg.principal.Main;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

public class PlaceholderAPI {
    private static PlaceholderAPI instance = new PlaceholderAPI();
    
    public static PlaceholderAPI getInstance() {
        return instance;
    }
    
    public String replacePlaceholders(String text, Player player) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        
        FileConfiguration config = Main.getPlugin().getConfig();
        String site = config.getString("settings.site", "loja.artixdevelopment.com");
        int online = Bukkit.getOnlinePlayers().size();
        int max = Bukkit.getMaxPlayers();
        
        String result = text;
        
        if (player != null) {
            result = Manager.getInstance().replaceRankPlaceholders(result, player);
            result = result.replace("{player}", player.getName());
            result = result.replace("{displayname}", player.getDisplayName());
        }
        
        result = result.replace("{site}", site);
        result = result.replace("{online}", String.valueOf(online));
        result = result.replace("{max}", String.valueOf(max));
        
        return result;
    }
    
    public String replacePlaceholders(String text) {
        return replacePlaceholders(text, null);
    }
}

