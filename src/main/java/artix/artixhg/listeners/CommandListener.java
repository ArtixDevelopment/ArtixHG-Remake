package artix.artixhg.listeners;

import artix.artixhg.principal.Main;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;

import java.util.List;

public class CommandListener implements Listener {
    
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerCommand(PlayerCommandPreprocessEvent e) {
        Player player = e.getPlayer();
        
        if (player.hasPermission("artixhg.admin") || player.isOp()) {
            return;
        }
        
        FileConfiguration config = Main.getPlugin().getConfig();
        List<String> blockedCommands = config.getStringList("chat.blocked-commands");
        
        if (blockedCommands != null && !blockedCommands.isEmpty()) {
            String command = e.getMessage().toLowerCase().split(" ")[0];
            
            for (String blocked : blockedCommands) {
                String blockedLower = blocked.toLowerCase();
                if (command.equals(blockedLower) || command.equals("/" + blockedLower) || 
                    command.equals(blockedLower.replace("/", ""))) {
                    e.setCancelled(true);
                    player.sendMessage("§cEste comando está bloqueado durante o jogo!");
                    return;
                }
            }
        }
    }
}

