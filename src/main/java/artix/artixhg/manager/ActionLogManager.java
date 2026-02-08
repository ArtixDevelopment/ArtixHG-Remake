package artix.artixhg.manager;

import artix.artixhg.principal.Main;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Log de ações para análise (anti-cheat, replay): kit usado, kill, vitória.
 */
public class ActionLogManager {
    private static final ActionLogManager instance = new ActionLogManager();
    private static final SimpleDateFormat FMT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    private volatile boolean enabled = false;
    private volatile BufferedWriter writer;

    public static ActionLogManager getInstance() {
        return instance;
    }

    private ActionLogManager() {
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        if (!enabled) close();
        else open();
    }

    public boolean isEnabled() {
        return enabled;
    }

    private void open() {
        try {
            File folder = Main.getPlugin().getDataFolder();
            if (!folder.exists()) folder.mkdirs();
            File log = new File(folder, "actions.log");
            writer = new BufferedWriter(new FileWriter(log, true));
        } catch (IOException e) {
            enabled = false;
        }
    }

    private void close() {
        try {
            if (writer != null) {
                writer.close();
                writer = null;
            }
        } catch (IOException ignored) { }
    }

    private void write(String action, String detail) {
        if (!enabled || writer == null) return;
        try {
            String line = "[" + FMT.format(new Date()) + "] " + action + " " + detail + "\n";
            synchronized (this) {
                if (writer != null) {
                    writer.write(line);
                    writer.flush();
                }
            }
        } catch (IOException ignored) { }
    }

    public void logKitUse(Player player, String kitName, String ability) {
        if (player == null) return;
        write("KIT_USE", player.getUniqueId() + " " + player.getName() + " kit=" + kitName + " ability=" + (ability != null ? ability : ""));
    }

    public void logKill(Player killer, Player victim) {
        if (killer != null && victim != null) {
            write("KILL", killer.getUniqueId() + " " + killer.getName() + " -> " + victim.getUniqueId() + " " + victim.getName());
        }
    }

    public void logWin(Player winner, String arenaName, int durationSeconds) {
        if (winner != null) {
            write("WIN", winner.getUniqueId() + " " + winner.getName() + " arena=" + (arenaName != null ? arenaName : "") + " duration=" + durationSeconds);
        }
    }

    public void logDeath(Player player, String reason) {
        if (player != null) {
            write("DEATH", player.getUniqueId() + " " + player.getName() + " " + (reason != null ? reason : ""));
        }
    }
}
