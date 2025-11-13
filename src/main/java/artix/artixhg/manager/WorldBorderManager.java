package artix.artixhg.manager;

import artix.artixhg.principal.Main;
import artix.artixhg.principal.StateEnum;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.WorldBorder;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class WorldBorderManager {
    private static WorldBorderManager instance = new WorldBorderManager();
    private BukkitRunnable borderTask = null;
    private int currentBorderSize = 0;
    private int targetBorderSize = 0;
    private int shrinkSpeed = 1;
    
    public static WorldBorderManager getInstance() {
        return instance;
    }
    
    public void startBorderShrink() {
        if (borderTask != null) {
            borderTask.cancel();
        }
        
        ArenaManager.Arena arena = ArenaManager.getInstance().getCurrentArenaObject();
        if (arena == null) {
            return;
        }
        
        final World world = Bukkit.getWorld(arena.getWorld()) != null ? Bukkit.getWorld(arena.getWorld()) : Bukkit.getWorlds().get(0);
        
        WorldBorder border = world.getWorldBorder();
        currentBorderSize = arena.getBorderSize();
        targetBorderSize = arena.getMinBorderSize();
        
        FileConfiguration config = Main.getPlugin().getConfig();
        shrinkSpeed = config.getInt("world.border.shrink-speed", 1);
        int shrinkInterval = config.getInt("world.border.shrink-interval", 60);
        
        final Location center = arena.getLobby() != null ? arena.getLobby() : world.getSpawnLocation();
        
        border.setCenter(center);
        border.setSize(currentBorderSize * 2);
        
        borderTask = new BukkitRunnable() {
            @Override
            public void run() {
                if (Main.state != StateEnum.GAME) {
                    this.cancel();
                    return;
                }
                
                if (currentBorderSize > targetBorderSize) {
                    currentBorderSize -= shrinkSpeed;
                    if (currentBorderSize < targetBorderSize) {
                        currentBorderSize = targetBorderSize;
                    }
                    
                    border.setSize(currentBorderSize * 2);
                    
                    if (currentBorderSize % 50 == 0 || currentBorderSize <= targetBorderSize + 10) {
                        Bukkit.broadcastMessage("§cA borda está encolhendo! Tamanho atual: §e" + currentBorderSize + " blocos");
                    }
                    
                    for (Player player : Bukkit.getOnlinePlayers()) {
                        if (player.getWorld().equals(world)) {
                            Location loc = player.getLocation();
                            double distance = Math.max(Math.abs(loc.getX() - center.getX()), Math.abs(loc.getZ() - center.getZ()));
                            if (distance > currentBorderSize) {
                                double damage = config.getDouble("world.border.damage-per-second", 1.0);
                                player.damage(damage);
                                player.sendMessage("§cVocê está fora da borda! Volte para dentro!");
                            }
                        }
                    }
                } else {
                    this.cancel();
                }
            }
        };
        
        borderTask.runTaskTimer(Main.getPlugin(), 0L, shrinkInterval * 20L);
    }
    
    public void stopBorderShrink() {
        if (borderTask != null) {
            borderTask.cancel();
            borderTask = null;
        }
    }
    
    public void resetBorder() {
        stopBorderShrink();
        ArenaManager.Arena arena = ArenaManager.getInstance().getCurrentArenaObject();
        if (arena != null) {
            World world = Bukkit.getWorld(arena.getWorld());
            if (world == null) {
                world = Bukkit.getWorlds().get(0);
            }
            
            WorldBorder border = world.getWorldBorder();
            border.setSize(arena.getBorderSize() * 2);
        }
    }
}

