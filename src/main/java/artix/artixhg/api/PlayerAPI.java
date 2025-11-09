package artix.artixhg.api;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class PlayerAPI {
    private static PlayerAPI instance = new PlayerAPI();
    private ArrayList<Player> sc = new ArrayList<>();
    private ArrayList<Player> players = new ArrayList<>();

    public static PlayerAPI getInstance() {
        return instance;
    }

    public int getKills(Player player) {
        return 0;
    }

    public boolean hasSc(Player player) {
        return sc.contains(player);
    }

    public void addSc(Player player) {
        if (!sc.contains(player)) {
            sc.add(player);
        }
    }

    public void removeSc(Player player) {
        sc.remove(player);
    }

    public boolean hasPlayer(Player player) {
        return players.contains(player);
    }

    public void addPlayer(Player player) {
        if (!players.contains(player)) {
            players.add(player);
        }
    }

    public void removePlayer(Player player) {
        players.remove(player);
    }

    public void addKills(Player player, int kills) {
    }

    public boolean hasAdmin(Player player) {
        return player.hasPermission("artixhg.cmd.admin");
    }

    public boolean hasEspectator(Player player) {
        return player.hasPermission("artixhg.spectate");
    }

    public Player[] getAdmins() {
        List<Player> admins = new ArrayList<>();
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (hasAdmin(player)) {
                admins.add(player);
            }
        }
        return admins.toArray(new Player[0]);
    }

    public Player[] getPlayers() {
        List<Player> onlinePlayers = new ArrayList<>();
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (hasPlayer(player)) {
                onlinePlayers.add(player);
            }
        }
        return onlinePlayers.toArray(new Player[0]);
    }
}
