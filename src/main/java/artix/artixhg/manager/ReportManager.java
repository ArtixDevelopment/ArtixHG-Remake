package artix.artixhg.manager;

import artix.artixhg.api.ConfigAPI;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Sistema de report: jogadores reportam outros com motivo; staff recebe notificação.
 */
public class ReportManager {
    private static final ReportManager instance = new ReportManager();

    public static final String STAFF_PERMISSION = "artixhg.report.receive";
    /** Cooldown em ms entre reports do mesmo jogador */
    private static final long REPORT_COOLDOWN_MS = 60_000;

    private final Map<UUID, Long> lastReportTime = new ConcurrentHashMap<>();
    private int nextId = 1;

    public static ReportManager getInstance() {
        return instance;
    }

    private ReportManager() {
    }

    private FileConfiguration getConfig() {
        FileConfiguration c = ConfigAPI.getInstance().getConfig("reports");
        if (c == null) {
            ConfigAPI.getInstance().loadConfig("reports");
            c = ConfigAPI.getInstance().getConfig("reports");
        }
        return c;
    }

    public void load() {
        FileConfiguration config = getConfig();
        if (config == null || !config.contains("next-id")) return;
        nextId = config.getInt("next-id", 1);
    }

    private void saveReports(int nextIdValue) {
        FileConfiguration config = getConfig();
        if (config == null) return;
        config.set("next-id", nextIdValue);
        ConfigAPI.getInstance().save("reports", config);
    }

    /**
     * Registra um report e notifica a staff.
     * @return true se o report foi enviado, false se cooldown ou erro
     */
    public boolean submitReport(Player reporter, String reportedPlayerName, String reason) {
        if (reporter == null || reportedPlayerName == null || reportedPlayerName.isEmpty() || reason == null || reason.isEmpty()) {
            return false;
        }
        if (reporter.getName().equalsIgnoreCase(reportedPlayerName)) {
            return false;
        }
        long now = System.currentTimeMillis();
        Long last = lastReportTime.get(reporter.getUniqueId());
        if (last != null && (now - last) < REPORT_COOLDOWN_MS) {
            return false;
        }
        int id = nextId++;
        FileConfiguration config = getConfig();
        if (config == null) return false;
        String path = "reports." + id;
        config.set(path + ".reporter-uuid", reporter.getUniqueId().toString());
        config.set(path + ".reporter-name", reporter.getName());
        config.set(path + ".reported-name", reportedPlayerName);
        config.set(path + ".reason", reason);
        config.set(path + ".time", System.currentTimeMillis());
        saveReports(nextId);
        lastReportTime.put(reporter.getUniqueId(), now);

        String message = "§c§l[REPORT] §f#" + id + " §e" + reporter.getName() + " §7reportou §c" + reportedPlayerName + "§7: §f" + reason;
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (p.hasPermission(STAFF_PERMISSION)) {
                p.sendMessage(message);
            }
        }
        return true;
    }

    /** Retorna quantos segundos faltam no cooldown para o jogador (0 se pode reportar). */
    public long getCooldownSecondsLeft(Player player) {
        if (player == null) return 0;
        Long last = lastReportTime.get(player.getUniqueId());
        if (last == null) return 0;
        long elapsed = System.currentTimeMillis() - last;
        if (elapsed >= REPORT_COOLDOWN_MS) return 0;
        return (REPORT_COOLDOWN_MS - elapsed) / 1000;
    }
}
