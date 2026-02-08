package artix.artixhg.manager;

import artix.artixhg.api.ConfigAPI;
import artix.artixhg.principal.Main;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Battle pass / temporada simples: jogadores ganham XP por partida (participação, kill, vitória).
 * Níveis com recompensas configuráveis em battlepass.yml.
 */
public class BattlePassManager {
    private static final BattlePassManager instance = new BattlePassManager();

    private final Map<UUID, Integer> playerXp = new ConcurrentHashMap<>();
    private final Map<UUID, Integer> playerClaimedLevel = new ConcurrentHashMap<>();

    public static BattlePassManager getInstance() {
        return instance;
    }

    private BattlePassManager() {
    }

    private FileConfiguration getConfig() {
        FileConfiguration c = ConfigAPI.getInstance().getConfig("battlepass");
        if (c == null) {
            ConfigAPI.getInstance().loadConfig("battlepass");
            c = ConfigAPI.getInstance().getConfig("battlepass");
        }
        return c;
    }

    public boolean isEnabled() {
        FileConfiguration c = getConfig();
        return c != null && c.getBoolean("enabled", false);
    }

    /**
     * Retorna o XP total do jogador na temporada atual.
     */
    public int getXp(Player player) {
        if (player == null) return 0;
        loadIfNeeded(player);
        return playerXp.getOrDefault(player.getUniqueId(), 0);
    }

    /**
     * Retorna o nível atual do jogador (baseado no XP).
     */
    public int getLevel(Player player) {
        return xpToLevel(getXp(player));
    }

    /**
     * Converte XP total em nível usando os limites do config.
     */
    public int xpToLevel(int totalXp) {
        FileConfiguration config = getConfig();
        if (config == null || !config.contains("levels")) return 1;
        List<Integer> thresholds = config.getIntegerList("levels");
        if (thresholds == null || thresholds.isEmpty()) return 1;
        int level = 1;
        for (int i = 0; i < thresholds.size(); i++) {
            if (totalXp >= thresholds.get(i)) {
                level = i + 1;
            }
        }
        return level;
    }

    /**
     * Adiciona XP ao jogador e aplica recompensas de nível se subir.
     */
    public void addXp(Player player, int xp) {
        if (player == null || !isEnabled() || xp <= 0) return;
        loadIfNeeded(player);
        int before = playerXp.getOrDefault(player.getUniqueId(), 0);
        int after = before + xp;
        playerXp.put(player.getUniqueId(), after);
        int levelBefore = xpToLevel(before);
        int levelAfter = xpToLevel(after);
        save(player);
        for (int l = levelBefore + 1; l <= levelAfter; l++) {
            grantLevelReward(player, l);
        }
    }

    private void loadIfNeeded(Player player) {
        if (player == null) return;
        UUID uuid = player.getUniqueId();
        if (playerXp.containsKey(uuid)) return;
        FileConfiguration config = getConfig();
        if (config != null && config.contains("players." + uuid + ".xp")) {
            playerXp.put(uuid, config.getInt("players." + uuid + ".xp", 0));
            playerClaimedLevel.put(uuid, config.getInt("players." + uuid + ".claimed-level", 0));
        }
    }

    private void save(Player player) {
        if (player == null) return;
        FileConfiguration config = getConfig();
        if (config == null) return;
        String path = "players." + player.getUniqueId();
        config.set(path + ".xp", playerXp.getOrDefault(player.getUniqueId(), 0));
        config.set(path + ".claimed-level", playerClaimedLevel.getOrDefault(player.getUniqueId(), 0));
        ConfigAPI.getInstance().save("battlepass", config);
    }

    private void grantLevelReward(Player player, int level) {
        FileConfiguration config = getConfig();
        if (config == null) return;
        List<String> commands = config.getStringList("rewards.level-" + level + ".commands");
        if (commands != null && !commands.isEmpty()) {
            for (String cmd : commands) {
                String run = cmd.replace("%player%", player.getName()).replace("{player}", player.getName());
                if (run.startsWith("/")) run = run.substring(1);
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), run);
            }
        }
        String message = config.getString("rewards.level-" + level + ".message");
        if (message != null && !message.isEmpty()) {
            player.sendMessage(org.bukkit.ChatColor.translateAlternateColorCodes('&', message));
        }
    }

    /**
     * Chamado ao fim da partida: dá XP de participação, kills e vitória.
     */
    public void onGameEnd(Player player, boolean won, int kills) {
        if (player == null || !isEnabled()) return;
        FileConfiguration config = getConfig();
        int xp = config.getInt("xp.participation", 10);
        xp += kills * config.getInt("xp.per-kill", 5);
        if (won) xp += config.getInt("xp.win", 50);
        addXp(player, xp);
    }
}
