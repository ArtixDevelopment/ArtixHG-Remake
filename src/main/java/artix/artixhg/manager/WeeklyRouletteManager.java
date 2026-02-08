package artix.artixhg.manager;

import artix.artixhg.api.ConfigAPI;
import artix.artixhg.api.StatsAPI;
import artix.artixhg.principal.Main;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Roleta semanal: um giro por semana por jogador, recompensa aleatória (coins ou caixa).
 */
public class WeeklyRouletteManager {
    private static final WeeklyRouletteManager instance = new WeeklyRouletteManager();
    private static final long WEEK_MS = 7L * 24 * 60 * 60 * 1000;
    private final Map<UUID, Long> lastSpin = new ConcurrentHashMap<>();

    public static WeeklyRouletteManager getInstance() {
        return instance;
    }

    private WeeklyRouletteManager() {
    }

    private FileConfiguration getConfig() {
        FileConfiguration c = ConfigAPI.getInstance().getConfig("weekly-roulette");
        if (c == null) {
            ConfigAPI.getInstance().loadConfig("weekly-roulette");
            c = ConfigAPI.getInstance().getConfig("weekly-roulette");
        }
        return c;
    }

    public void load() {
        lastSpin.clear();
        FileConfiguration config = getConfig();
        if (config == null || !config.contains("players")) return;
        for (String key : config.getConfigurationSection("players").getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(key);
                long time = config.getLong("players." + key);
                lastSpin.put(uuid, time);
            } catch (Exception ignored) { }
        }
    }

    private void save(UUID uuid, long time) {
        FileConfiguration config = getConfig();
        if (config == null) return;
        config.set("players." + uuid.toString(), time);
        ConfigAPI.getInstance().save("weekly-roulette", config);
    }

    public boolean canSpin(Player player) {
        if (player == null) return false;
        Long last = lastSpin.get(player.getUniqueId());
        if (last == null) return true;
        return System.currentTimeMillis() - last >= WEEK_MS;
    }

    public long getNextSpinInMs(Player player) {
        if (player == null) return 0;
        Long last = lastSpin.get(player.getUniqueId());
        if (last == null) return 0;
        long elapsed = System.currentTimeMillis() - last;
        if (elapsed >= WEEK_MS) return 0;
        return WEEK_MS - elapsed;
    }

    /**
     * Executa um giro e dá a recompensa. Retorna true se girou, false se ainda em cooldown.
     */
    public boolean spin(Player player) {
        if (player == null) return false;
        if (!canSpin(player)) return false;

        FileConfiguration config = getConfig();
        if (config == null) {
            defaultReward(player);
        } else {
            List<String> rewards = config.getStringList("rewards");
            if (rewards == null || rewards.isEmpty()) {
                defaultReward(player);
            } else {
                String reward = rewards.get(new Random().nextInt(rewards.size()));
                giveReward(player, reward, config);
            }
        }

        lastSpin.put(player.getUniqueId(), System.currentTimeMillis());
        save(player.getUniqueId(), System.currentTimeMillis());
        return true;
    }

    private void defaultReward(Player player) {
        int coins = 50 + new Random().nextInt(151);
        StatsAPI.getInstance().addCoins(player, coins);
        player.sendMessage(ChatColor.translateAlternateColorCodes('&', "&aRoleta semanal! Você ganhou &e" + coins + " coins&a!"));
    }

    private void giveReward(Player player, String reward, FileConfiguration config) {
        if (reward == null || reward.isEmpty()) {
            defaultReward(player);
            return;
        }
        String r = reward.trim().toLowerCase();
        if (r.startsWith("coins:")) {
            String part = r.substring("coins:".length()).trim();
            String[] range = part.split("-");
            int min = 50, max = 200;
            if (range.length >= 2) {
                try {
                    min = Integer.parseInt(range[0].trim());
                    max = Integer.parseInt(range[1].trim());
                } catch (NumberFormatException ignored) { }
            }
            int amount = min + new Random().nextInt(Math.max(1, max - min + 1));
            StatsAPI.getInstance().addCoins(player, amount);
            player.sendMessage(ChatColor.translateAlternateColorCodes('&', "&aRoleta semanal! Você ganhou &e" + amount + " coins&a!"));
        } else if (r.startsWith("crate:")) {
            String crateId = r.substring("crate:".length()).trim();
            if (!crateId.isEmpty()) {
                CrateManager.getInstance().giveCrate(player, crateId, 1);
                player.sendMessage(ChatColor.translateAlternateColorCodes('&', "&aRoleta semanal! Você ganhou uma &ecaixa " + crateId + "&a!"));
            } else {
                defaultReward(player);
            }
        } else {
            defaultReward(player);
        }
    }
}
