package artix.artixhg.scoreboard;

import artix.artixhg.principal.Main;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.List;

public class ScoreboardTitleAnimation {
    private static ScoreboardTitleAnimation instance = new ScoreboardTitleAnimation();
    private List<String> frames = new ArrayList<>();
    private int currentFrame = 0;
    private int animationInterval = 20; // ticks (1 segundo = 20 ticks)
    private BukkitTask animationTask = null;
    private boolean enabled = false;

    private ScoreboardTitleAnimation() {
    }

    public static ScoreboardTitleAnimation getInstance() {
        return instance;
    }

    public void loadFromConfig() {
        FileConfiguration config = Main.getPlugin().getConfig();
        
        // Verifica se há frames configurados
        if (config.contains("scoreboard.title.frames") && config.isList("scoreboard.title.frames")) {
            List<String> configFrames = config.getStringList("scoreboard.title.frames");
            frames.clear();
            
            for (String frame : configFrames) {
                frames.add(ChatColor.translateAlternateColorCodes('&', frame));
            }
            
            // Carrega intervalo de animação (em ticks)
            animationInterval = config.getInt("scoreboard.title.interval", 20);
            if (animationInterval < 1) {
                animationInterval = 20; // Default: 1 segundo
            }
            
            enabled = frames.size() > 0;
            currentFrame = 0;
            
            // Para a task anterior se existir
            stopAnimation();
            
            // Inicia a animação se houver frames
            if (enabled && frames.size() > 1) {
                startAnimation();
            }
        } else {
            // Se não há frames, desabilita animação
            enabled = false;
            stopAnimation();
        }
    }

    public String getCurrentTitle() {
        if (!enabled || frames.isEmpty()) {
            // Se não há animação, retorna título estático do config
            FileConfiguration config = Main.getPlugin().getConfig();
            String staticTitle = config.getString("scoreboard.title", "&b&lHG A1");
            return ChatColor.translateAlternateColorCodes('&', staticTitle);
        }
        
        return frames.get(currentFrame);
    }

    private void startAnimation() {
        if (animationTask != null) {
            return;
        }
        
        animationTask = new BukkitRunnable() {
            @Override
            public void run() {
                if (frames.size() > 1) {
                    currentFrame = (currentFrame + 1) % frames.size();
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0L, animationInterval);
    }

    private void stopAnimation() {
        if (animationTask != null) {
            try {
                animationTask.cancel();
            } catch (Exception e) {
                // Ignora erros ao cancelar task
            }
            animationTask = null;
        }
    }

    public void reload() {
        stopAnimation();
        loadFromConfig();
    }

    public boolean isEnabled() {
        return enabled;
    }
}
