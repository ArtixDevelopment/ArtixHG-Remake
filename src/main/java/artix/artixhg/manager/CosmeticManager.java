package artix.artixhg.manager;

import artix.artixhg.api.ConfigAPI;
import artix.artixhg.principal.Main;
import org.bukkit.Bukkit;
import org.bukkit.Effect;
import org.bukkit.Location;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Cosméticos: partículas ao redor do jogador.
 * Partícula é aplicada em um task periódico para todos que têm uma selecionada.
 */
public class CosmeticManager {
    private static final CosmeticManager instance = new CosmeticManager();

    /** UUID -> nome do tipo de partícula (ou null/off) */
    private final Map<UUID, String> playerParticle = new ConcurrentHashMap<>();
    /** UUID -> título cosmético no chat (ex.: &6[Campeão]) */
    private final Map<UUID, String> playerTitle = new ConcurrentHashMap<>();
    private BukkitTask particleTask = null;

    public static CosmeticManager getInstance() {
        return instance;
    }

    private CosmeticManager() {
    }

    private FileConfiguration getConfig() {
        FileConfiguration c = ConfigAPI.getInstance().getConfig("cosmetics");
        if (c == null) {
            ConfigAPI.getInstance().loadConfig("cosmetics");
            c = ConfigAPI.getInstance().getConfig("cosmetics");
        }
        return c;
    }

    public void load() {
        FileConfiguration config = getConfig();
        if (config == null || !config.contains("players")) return;
        for (String key : config.getConfigurationSection("players").getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(key);
                String type = config.getString("players." + key + ".particle");
                if (type != null && !type.isEmpty() && !"off".equalsIgnoreCase(type)) {
                    playerParticle.put(uuid, type);
                }
                String title = config.getString("players." + key + ".title");
                if (title != null && !title.isEmpty()) {
                    playerTitle.put(uuid, title);
                }
            } catch (Exception ignored) { }
        }
    }

    private void save(Player player) {
        FileConfiguration config = getConfig();
        if (config == null) return;
        String type = playerParticle.get(player.getUniqueId());
        if (type != null && !type.isEmpty()) {
            config.set("players." + player.getUniqueId() + ".particle", type);
        } else {
            config.set("players." + player.getUniqueId() + ".particle", "off");
        }
        String title = playerTitle.get(player.getUniqueId());
        config.set("players." + player.getUniqueId() + ".title", title != null ? title : "");
        ConfigAPI.getInstance().save("cosmetics", config);
    }

    /**
     * Define a partícula do jogador (null ou "off" para desativar).
     */
    public void setParticle(Player player, String particleType) {
        if (player == null) return;
        if (particleType == null || particleType.isEmpty() || "off".equalsIgnoreCase(particleType)) {
            playerParticle.remove(player.getUniqueId());
        } else {
            playerParticle.put(player.getUniqueId(), particleType);
        }
        save(player);
    }

    public String getParticle(Player player) {
        if (player == null) return null;
        return playerParticle.get(player.getUniqueId());
    }

    /** Define o título cosmético (ex.: &6[Campeão]). null ou "off" para remover. */
    public void setTitle(Player player, String title) {
        if (player == null) return;
        if (title == null || title.isEmpty() || "off".equalsIgnoreCase(title)) {
            playerTitle.remove(player.getUniqueId());
        } else {
            playerTitle.put(player.getUniqueId(), title);
        }
        save(player);
    }

    /** Retorna o título cosmético do jogador (para usar no chat). */
    public String getTitle(Player player) {
        if (player == null) return "";
        String t = playerTitle.get(player.getUniqueId());
        return t != null ? t : "";
    }

    /**
     * Lista de tipos de partícula disponíveis (do config).
     */
    public List<String> getAvailableParticles() {
        FileConfiguration config = getConfig();
        if (config == null || !config.contains("particles.available")) {
            return Arrays.asList("FLAME", "HAPPY_VILLAGER", "HEART", "EXPLOSION_NORMAL", "CRIT", "CLOUD", "SMOKE");
        }
        return config.getStringList("particles.available");
    }

    /**
     * Inicia o task que spawna partículas (chamar no onEnable).
     */
    public void startParticleTask() {
        stopParticleTask();
        if (!getConfig().getBoolean("particles.enabled", true)) return;
        int interval = getConfig().getInt("particles.interval-ticks", 40);
        particleTask = Bukkit.getScheduler().runTaskTimer(Main.getPlugin(), () -> {
            for (Player p : Bukkit.getOnlinePlayers()) {
                if (p == null || !p.isOnline() || !p.isValid()) continue;
                String type = playerParticle.get(p.getUniqueId());
                if (type == null || type.isEmpty()) continue;
                spawnParticleAround(p, type);
            }
        }, 60L, Math.max(10, interval));
    }

    public void stopParticleTask() {
        if (particleTask != null) {
            particleTask.cancel();
            particleTask = null;
        }
    }

    private void spawnParticleAround(Player player, String typeName) {
        Effect effect = parseEffect(typeName);
        if (effect == null) return;
        Location loc = player.getLocation().add(0, 1, 0);
        try {
            player.getWorld().playEffect(loc, effect, 0);
        } catch (Exception ignored) { }
    }

    private Effect parseEffect(String name) {
        try {
            return Effect.valueOf(name.toUpperCase().replace(" ", "_"));
        } catch (Exception e) {
            return null;
        }
    }
}
