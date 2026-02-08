package artix.artixhg.integration;

import artix.artixhg.api.PlaceholderAPI;
import artix.artixhg.principal.Main;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

/**
 * Expansão opcional para o plugin PlaceholderAPI (externo).
 * Registra placeholders %artixhg_elo%, %artixhg_kit%, etc.
 */
public class PlaceholderAPIExpansion extends PlaceholderExpansion {

    private final Main plugin;

    public PlaceholderAPIExpansion(Main plugin) {
        this.plugin = plugin;
    }

    @Override
    public String getAuthor() {
        return plugin.getDescription().getAuthors().isEmpty() ? "ArtixDevelopment" : String.join(", ", plugin.getDescription().getAuthors());
    }

    @Override
    public String getIdentifier() {
        return "artixhg";
    }

    @Override
    public String getVersion() {
        return plugin.getDescription().getVersion();
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public String onRequest(OfflinePlayer offline, String params) {
        Player player = offline != null && offline.isOnline() ? offline.getPlayer() : null;
        String placeholder = "{" + params + "}";
        String value = PlaceholderAPI.getInstance().replacePlaceholders(placeholder, player);
        if (value == null || value.equals(placeholder)) {
            return null;
        }
        return value;
    }
}
