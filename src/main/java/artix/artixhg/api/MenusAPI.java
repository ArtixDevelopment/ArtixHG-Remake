package artix.artixhg.api;

import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;

/**
 * Lê títulos e tamanhos de menus a partir de menus.yml.
 */
public class MenusAPI {
    private static final MenusAPI instance = new MenusAPI();

    public static MenusAPI getInstance() {
        return instance;
    }

    private MenusAPI() {
    }

    private FileConfiguration getConfig() {
        return ConfigAPI.getInstance().getConfig("menus");
    }

    /**
     * Retorna o título do menu (com & traduzido para §).
     */
    public String getTitle(String menuId) {
        FileConfiguration config = getConfig();
        String path = menuId + ".title";
        String title = config.getString(path, "");
        if (title.isEmpty()) {
            if ("kit_selector_1".equals(menuId)) return "Kit primário [1]";
            if ("kit_selector_2".equals(menuId)) return "Kit primário [2]";
            if ("kit_selector_secondary".equals(menuId)) return "Kit secundário [1]";
            if ("kit_selector_secondary_2".equals(menuId)) return "Kit secundário [2]";
            if ("stats".equals(menuId)) return "§cStatus";
        }
        return ChatColor.translateAlternateColorCodes('&', title);
    }

    /**
     * Retorna o tamanho do inventário (9, 18, 27, 36, 45 ou 54).
     */
    public int getSize(String menuId) {
        FileConfiguration config = getConfig();
        int size = config.getInt(menuId + ".size", 54);
        if (size != 9 && size != 18 && size != 27 && size != 36 && size != 45 && size != 54) {
            size = 54;
        }
        return size;
    }
}
