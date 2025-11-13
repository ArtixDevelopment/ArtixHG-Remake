package artix.artixhg.listeners;

import artix.artixhg.principal.Main;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.weather.WeatherChangeEvent;
import org.bukkit.scheduler.BukkitRunnable;

public class WorldListener implements Listener {
    
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onWeatherChange(WeatherChangeEvent e) {
        FileConfiguration config = Main.getPlugin().getConfig();
        if (config.getBoolean("world.weather-locked", true)) {
            if (e.toWeatherState()) {
                e.setCancelled(true);
            }
        }
    }
    
    public static void startWorldTimeTask() {
        FileConfiguration config = Main.getPlugin().getConfig();
        long fixedTime = config.getLong("world.time", 0);
        boolean weatherLocked = config.getBoolean("world.weather-locked", true);
        
        new BukkitRunnable() {
            @Override
            public void run() {
                for (World world : org.bukkit.Bukkit.getWorlds()) {
                    if (fixedTime >= 0 && fixedTime <= 24000) {
                        world.setTime(fixedTime);
                    }
                    if (weatherLocked) {
                        world.setStorm(false);
                        world.setThundering(false);
                    }
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 20L);
    }
}

