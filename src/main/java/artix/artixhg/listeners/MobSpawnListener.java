package artix.artixhg.listeners;

import artix.artixhg.principal.Main;
import artix.artixhg.principal.StateEnum;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;

public class MobSpawnListener implements Listener {
    
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onCreatureSpawn(CreatureSpawnEvent e) {
        FileConfiguration config = Main.getPlugin().getConfig();
        boolean enabled = config.getBoolean("world.mob-spawning.enabled", false);
        boolean allowedInGame = config.getBoolean("world.mob-spawning.allowed-in-game", true);
        
        if (!enabled) {
            e.setCancelled(true);
            return;
        }
        
        if (!allowedInGame && Main.state == StateEnum.GAME) {
            e.setCancelled(true);
            return;
        }
    }
}

