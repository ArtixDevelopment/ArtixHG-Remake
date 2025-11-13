package artix.artixhg.listeners;

import artix.artixhg.manager.Manager;
import artix.artixhg.principal.Main;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

import java.util.HashMap;
import java.util.Map;

public class ChatListener implements Listener {
    private Map<Player, Long> lastMessageTime = new HashMap<>();
    
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerChat(AsyncPlayerChatEvent e) {
        Player player = e.getPlayer();
        FileConfiguration config = Main.getPlugin().getConfig();
        
        if (!config.getBoolean("settings.chat-enabled", true)) {
            e.setCancelled(true);
            player.sendMessage("§cO chat está desabilitado!");
            return;
        }
        
        int spamDelay = config.getInt("chat.spam-delay", 80);
        if (spamDelay > 0) {
            long currentTime = System.currentTimeMillis();
            if (lastMessageTime.containsKey(player)) {
                long lastTime = lastMessageTime.get(player);
                long timeDiff = currentTime - lastTime;
                if (timeDiff < spamDelay * 1000) {
                    e.setCancelled(true);
                    long remaining = (spamDelay * 1000 - timeDiff) / 1000;
                    player.sendMessage("§cAguarde " + remaining + " segundos antes de enviar outra mensagem!");
                    return;
                }
            }
            lastMessageTime.put(player, currentTime);
        }
        
        String format = config.getString("chat.format", "{rank} &7{player}&7: &f{message}");
        if (format != null && !format.isEmpty()) {
            String message = e.getMessage();
            String formatted = Manager.getInstance().replaceRankPlaceholders(format, player);
            formatted = formatted.replace("{message}", message);
            formatted = ChatColor.translateAlternateColorCodes('&', formatted);
            e.setFormat(formatted);
        }
    }
}

