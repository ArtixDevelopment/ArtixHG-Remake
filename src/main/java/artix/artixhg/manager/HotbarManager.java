package artix.artixhg.manager;

import artix.artixhg.api.ConfigAPI;
import artix.artixhg.api.MessagesAPI;
import artix.artixhg.principal.Main;
import artix.artixhg.principal.StateEnum;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

/**
 * Gerencia os itens da hotbar por estado de jogo, lendo de hotbar.yml.
 */
public class HotbarManager {
    private static final HotbarManager instance = new HotbarManager();

    public static HotbarManager getInstance() {
        return instance;
    }

    private HotbarManager() {
    }

    private FileConfiguration getConfig() {
        return ConfigAPI.getInstance().getConfig("hotbar");
    }

    /**
     * Retorna o nome do estado para a chave no YAML (minúsculo).
     */
    private String stateKey(StateEnum state) {
        if (state == null) return "game";
        switch (state) {
            case LOBBY: return "lobby";
            case STARTING: return "starting";
            case INVINCIBILITY: return "invincibility";
            case GAME: return "game";
            case END: return "end";
            default: return "game";
        }
    }

    /**
     * Resolve o display name do item: usa message_key de messages.yml se existir, senão display_name do hotbar.
     */
    private String resolveDisplayName(String displayName, String messageKey) {
        if (messageKey != null && !messageKey.isEmpty()) {
            String fromMessages = MessagesAPI.getInstance().getMessage(messageKey, false);
            if (fromMessages != null && !fromMessages.isEmpty()) {
                return ChatColor.translateAlternateColorCodes('&', fromMessages);
            }
        }
        return ChatColor.translateAlternateColorCodes('&', displayName != null ? displayName : "");
    }

    /**
     * Aplica a hotbar configurada para o jogador no estado dado.
     * Para STARTING, itens com require_duo_kit só são colocados se duoKit e kit2 estiverem ativos.
     */
    public void applyHotbar(Player player, StateEnum state) {
        if (player == null || !player.isOnline()) return;

        String key = stateKey(state);
        FileConfiguration config = getConfig();
        List<?> items = config.getList(key + ".items");
        if (items == null || items.isEmpty()) return;

        boolean duoKit = Main.getPlugin() != null && Main.getPlugin().duoKit() && Main.getPlugin().kit2;

        for (int i = 0; i < items.size(); i++) {
            String path = key + ".items." + i;
            if (!config.contains(path + ".slot")) continue;

            if (config.getBoolean(path + ".require_duo_kit", false) && !duoKit) continue;

            int slot = config.getInt(path + ".slot", 0);
            String materialName = config.getString(path + ".material", "STONE");
            Material material = Material.matchMaterial(materialName);
            if (material == null) material = Material.STONE;

            String displayName = config.getString(path + ".display_name", "");
            String messageKey = config.getString(path + ".message_key");
            String resolved = resolveDisplayName(displayName, messageKey);

            ItemStack item = new ItemStack(material);
            ItemMeta meta = item.getItemMeta();
            if (meta != null && !resolved.isEmpty()) {
                meta.setDisplayName(resolved);
                item.setItemMeta(meta);
            }
            player.getInventory().setItem(slot, item);
        }
    }

    /**
     * Aplica a hotbar de espectador (usa a chave "spectator" no YAML).
     */
    public void applySpectatorHotbar(Player player) {
        if (player == null || !player.isOnline()) return;
        FileConfiguration config = getConfig();
        List<?> items = config.getList("spectator.items");
        if (items == null || items.isEmpty()) return;

        for (int i = 0; i < items.size(); i++) {
            String path = "spectator.items." + i;
            if (!config.contains(path + ".slot")) continue;

            int slot = config.getInt(path + ".slot", 0);
            String materialName = config.getString(path + ".material", "CHEST");
            Material material = Material.matchMaterial(materialName);
            if (material == null) material = Material.CHEST;

            String displayName = config.getString(path + ".display_name", "");
            String messageKey = config.getString(path + ".message_key");
            String resolved = resolveDisplayName(displayName, messageKey);

            ItemStack item = new ItemStack(material);
            ItemMeta meta = item.getItemMeta();
            if (meta != null && !resolved.isEmpty()) {
                meta.setDisplayName(resolved);
                item.setItemMeta(meta);
            }
            player.getInventory().setItem(slot, item);
        }
    }

    /**
     * Retorna o display name configurado para uma ação no estado dado (para comparar com item do jogador).
     */
    public String getDisplayNameForAction(StateEnum state, String action) {
        String key = stateKey(state);
        FileConfiguration config = getConfig();
        List<?> items = config.getList(key + ".items");
        if (items == null) return null;

        for (int i = 0; i < items.size(); i++) {
            String path = key + ".items." + i;
            if (action.equals(config.getString(path + ".action"))) {
                String displayName = config.getString(path + ".display_name", "");
                String messageKey = config.getString(path + ".message_key");
                return resolveDisplayName(displayName, messageKey);
            }
        }
        return null;
    }

    /**
     * Retorna a ação configurada para um display name no estado dado.
     */
    public String getActionForDisplayName(StateEnum state, String displayName) {
        if (displayName == null || displayName.isEmpty()) return null;
        String key = stateKey(state);
        FileConfiguration config = getConfig();
        List<?> items = config.getList(key + ".items");
        if (items == null) return null;

        for (int i = 0; i < items.size(); i++) {
            String path = key + ".items." + i;
            String dn = config.getString(path + ".display_name", "");
            String messageKey = config.getString(path + ".message_key");
            String resolved = resolveDisplayName(dn, messageKey);
            if (displayName.equals(resolved)) {
                return config.getString(path + ".action");
            }
        }
        return null;
    }

    /**
     * Verifica se no estado "spectator" existe algum item com a ação dada (para comparar display name).
     */
    public String getSpectatorDisplayNameForAction(String action) {
        FileConfiguration config = getConfig();
        List<?> items = config.getList("spectator.items");
        if (items == null) return null;

        for (int i = 0; i < items.size(); i++) {
            String path = "spectator.items." + i;
            if (action.equals(config.getString(path + ".action"))) {
                String displayName = config.getString(path + ".display_name", "");
                String messageKey = config.getString(path + ".message_key");
                return resolveDisplayName(displayName, messageKey);
            }
        }
        return null;
    }
}
