package artix.artixhg.api;

import artix.artixhg.principal.Main;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.util.List;

public class MessagesAPI {
    private static MessagesAPI instance = new MessagesAPI();
    private FileConfiguration messages;

    public static MessagesAPI getInstance() {
        return instance;
    }

    public void setup() {
        if (messages == null) {
            messages = ConfigAPI.getInstance().getMessages();
        }
    }

    public void reload() {
        messages = ConfigAPI.getInstance().getMessages();
    }

    public String getMessage(String path) {
        return getMessage(path, true);
    }

    public String getMessage(String path, boolean usePrefix) {
        if (messages == null) {
            setup();
        }
        String message = messages.getString(path, "&cMessage not found: " + path);
        if (usePrefix && !message.startsWith("§") && !message.startsWith("&")) {
            String prefix = Main.getPlugin().getConfig().getString("messages.prefix", "&bArtix&fHG");
            message = prefix + " &7» " + message;
        }
        return ChatColor.translateAlternateColorCodes('&', message);
    }

    public String getMessage(String path, String... replacements) {
        String message = getMessage(path);
        for (int i = 0; i < replacements.length; i += 2) {
            if (i + 1 < replacements.length) {
                message = message.replace(replacements[i], replacements[i + 1]);
            }
        }
        return message;
    }

    public List<String> getMessageList(String path) {
        if (messages == null) {
            setup();
        }
        List<String> list = messages.getStringList(path);
        for (int i = 0; i < list.size(); i++) {
            list.set(i, ChatColor.translateAlternateColorCodes('&', list.get(i)));
        }
        return list;
    }

    public void sendMessage(Player player, String path) {
        player.sendMessage(getMessage(path));
    }

    public void sendMessage(Player player, String path, String... replacements) {
        player.sendMessage(getMessage(path, replacements));
    }

    public void sendMessage(Player player, String path, boolean usePrefix) {
        player.sendMessage(getMessage(path, usePrefix));
    }

    public void broadcastMessage(String path) {
        Main.getPlugin().getServer().broadcastMessage(getMessage(path));
    }

    public void broadcastMessage(String path, String... replacements) {
        Main.getPlugin().getServer().broadcastMessage(getMessage(path, replacements));
    }
}

