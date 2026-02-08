package artix.artixhg.manager;

import artix.artixhg.api.ConfigAPI;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Gerencia o lobby e a distribuição de jogadores em salas (arenas).
 * Quando o lobby está ativo, jogadores usam /hg join &lt;arena&gt; para entrar numa sala.
 */
public class LobbyManager {
    private static final LobbyManager instance = new LobbyManager();

    /** Jogador -> id da arena em que entrou (null = só no lobby, não em nenhuma sala) */
    private final Map<UUID, String> playerArena = new HashMap<>();

    public static LobbyManager getInstance() {
        return instance;
    }

    private LobbyManager() {
    }

    private FileConfiguration getConfig() {
        return ConfigAPI.getInstance().getConfig("lobby");
    }

    public boolean isEnabled() {
        return getConfig().getBoolean("enabled", false);
    }

    /**
     * Retorna o spawn do lobby (world, x, y, z, yaw, pitch).
     */
    public Location getLobbySpawn() {
        FileConfiguration config = getConfig();
        String worldName = config.getString("spawn.world", "world");
        World world = Bukkit.getWorld(worldName);
        if (world == null) world = Bukkit.getWorlds().isEmpty() ? null : Bukkit.getWorlds().get(0);
        if (world == null) return null;
        double x = config.getDouble("spawn.x", 0.5);
        double y = config.getDouble("spawn.y", 100);
        double z = config.getDouble("spawn.z", 0.5);
        float yaw = (float) config.getDouble("spawn.yaw", 0);
        float pitch = (float) config.getDouble("spawn.pitch", 0);
        return new Location(world, x, y, z, yaw, pitch);
    }

    /**
     * Segundos após o fim da partida para voltar ao lobby (0 = desativado).
     */
    public int getReturnAfterEndSeconds() {
        return getConfig().getInt("return-after-end-seconds", 30);
    }

    public String getMessage(String key, String... replacements) {
        String msg = getConfig().getString("messages." + key, "&7" + key);
        msg = org.bukkit.ChatColor.translateAlternateColorCodes('&', msg);
        if (replacements != null && replacements.length >= 2) {
            for (int i = 0; i < replacements.length - 1; i += 2) {
                msg = msg.replace(replacements[i], replacements[i + 1]);
            }
        }
        return msg;
    }

    /**
     * Coloca o jogador numa sala (arena). Teleporta para o lobby da arena se existir.
     */
    public boolean addToArena(Player player, String arenaId) {
        if (player == null || arenaId == null) return false;
        ArenaManager arenaManager = ArenaManager.getInstance();
        if (!arenaManager.arenaExists(arenaId)) return false;

        ArenaManager.Arena arena = arenaManager.getArena(arenaId);
        int inArena = getPlayersInArena(arenaId).size();
        if (inArena >= arena.getMaxPlayers()) return false;

        playerArena.put(player.getUniqueId(), arenaId);

        if (arena.getLobby() != null) {
            player.teleport(arena.getLobby());
        }
        return true;
    }

    /**
     * Remove o jogador da sala e opcionalmente teleporta para o spawn do lobby.
     */
    public void removeFromArena(Player player, boolean teleportToLobby) {
        if (player == null) return;
        playerArena.remove(player.getUniqueId());
        GameModeQueueManager.getInstance().leaveMode(player);
        if (teleportToLobby) {
            Location lobby = getLobbySpawn();
            if (lobby != null) player.teleport(lobby);
        }
    }

    public void removeFromArena(Player player) {
        removeFromArena(player, false);
    }

    /**
     * Retorna a arena em que o jogador está (null se não está em nenhuma sala).
     */
    public String getPlayerArena(Player player) {
        if (player == null) return null;
        return playerArena.get(player.getUniqueId());
    }

    /**
     * Lista de jogadores que estão na sala (arena).
     */
    public List<Player> getPlayersInArena(String arenaId) {
        if (arenaId == null) return Collections.emptyList();
        return Bukkit.getOnlinePlayers().stream()
            .filter(p -> arenaId.equals(playerArena.get(p.getUniqueId())))
            .collect(Collectors.toList());
    }

    /**
     * Limpa a arena de todos os jogadores (usado ao voltar ao lobby).
     */
    public void clearAll() {
        playerArena.clear();
    }

    /**
     * Retorna IDs das salas disponíveis. Lista vazia no config = todas as arenas.
     */
    public List<String> getAvailableRoomIds() {
        List<String> configured = getConfig().getStringList("rooms");
        if (configured != null && !configured.isEmpty()) return configured;
        return ArenaManager.getInstance().getArenas().stream()
            .map(ArenaManager.Arena::getName)
            .collect(Collectors.toList());
    }

    /**
     * Verifica se a arena está disponível como sala (está na lista ou lista vazia).
     */
    public boolean isRoomAvailable(String arenaId) {
        return getAvailableRoomIds().contains(arenaId);
    }
}
