package artix.artixhg.manager;

import artix.artixhg.api.ConfigAPI;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Sistema de amigos: lista por jogador, add/remove/list.
 */
public class FriendsManager {
    private static final FriendsManager instance = new FriendsManager();

    /** UUID -> set of friend UUIDs */
    private final Map<UUID, Set<UUID>> friends = new ConcurrentHashMap<>();

    public static FriendsManager getInstance() {
        return instance;
    }

    private FriendsManager() {
    }

    private FileConfiguration getConfig() {
        FileConfiguration c = ConfigAPI.getInstance().getConfig("friends");
        if (c == null) {
            ConfigAPI.getInstance().loadConfig("friends");
            c = ConfigAPI.getInstance().getConfig("friends");
        }
        return c;
    }

    private void load(UUID uuid) {
        if (friends.containsKey(uuid)) return;
        FileConfiguration config = getConfig();
        if (config == null) return;
        List<String> list = config.getStringList("players." + uuid + ".list");
        Set<UUID> set = new HashSet<>();
        if (list != null) {
            for (String s : list) {
                try {
                    set.add(UUID.fromString(s));
                } catch (Exception ignored) { }
            }
        }
        friends.put(uuid, set);
    }

    private void save(UUID uuid) {
        FileConfiguration config = getConfig();
        if (config == null) return;
        Set<UUID> set = friends.get(uuid);
        if (set == null) return;
        List<String> list = new ArrayList<>();
        for (UUID u : set) list.add(u.toString());
        config.set("players." + uuid + ".list", list);
        ConfigAPI.getInstance().save("friends", config);
    }

    public boolean addFriend(Player player, Player friend) {
        if (player == null || friend == null || player.getUniqueId().equals(friend.getUniqueId())) return false;
        load(player.getUniqueId());
        friends.get(player.getUniqueId()).add(friend.getUniqueId());
        load(friend.getUniqueId());
        friends.get(friend.getUniqueId()).add(player.getUniqueId());
        save(player.getUniqueId());
        save(friend.getUniqueId());
        return true;
    }

    public boolean removeFriend(Player player, Player friend) {
        if (player == null || friend == null) return false;
        load(player.getUniqueId());
        boolean a = friends.get(player.getUniqueId()).remove(friend.getUniqueId());
        load(friend.getUniqueId());
        friends.get(friend.getUniqueId()).remove(player.getUniqueId());
        save(player.getUniqueId());
        save(friend.getUniqueId());
        return a;
    }

    /** Remove amigo por nome (procura na lista por nome online ou armazenado). */
    public boolean removeFriendByName(Player player, String targetName) {
        if (player == null || targetName == null) return false;
        Set<UUID> ids = getFriendIds(player);
        for (UUID uuid : ids) {
            Player p = Bukkit.getPlayer(uuid);
            String name = p != null ? p.getName() : artix.artixhg.api.StatsAPI.getInstance().getPlayerName(uuid.toString());
            if (name != null && name.equalsIgnoreCase(targetName)) {
                if (p != null && p.isOnline()) {
                    return removeFriend(player, p);
                }
                load(player.getUniqueId());
                friends.get(player.getUniqueId()).remove(uuid);
                save(player.getUniqueId());
                load(uuid);
                if (friends.get(uuid) != null) {
                    friends.get(uuid).remove(player.getUniqueId());
                    save(uuid);
                }
                return true;
            }
        }
        return false;
    }

    public boolean isFriend(Player player, Player other) {
        if (player == null || other == null) return false;
        load(player.getUniqueId());
        return friends.get(player.getUniqueId()).contains(other.getUniqueId());
    }

    /**
     * Retorna UUIDs dos amigos do jogador.
     */
    public Set<UUID> getFriendIds(Player player) {
        if (player == null) return Collections.emptySet();
        load(player.getUniqueId());
        return new HashSet<>(friends.get(player.getUniqueId()));
    }

    /**
     * Retorna nomes dos amigos online (para listar).
     */
    public List<String> getFriendNames(Player player) {
        Set<UUID> ids = getFriendIds(player);
        List<String> names = new ArrayList<>();
        for (UUID uuid : ids) {
            Player p = Bukkit.getPlayer(uuid);
            if (p != null && p.isOnline()) {
                names.add(p.getName());
            } else {
                String name = artix.artixhg.api.StatsAPI.getInstance().getPlayerName(uuid.toString());
                if (name != null) names.add(name + " (offline)");
            }
        }
        Collections.sort(names);
        return names;
    }
}
