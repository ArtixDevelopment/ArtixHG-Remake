package artix.artixhg.manager;

import org.bukkit.entity.Player;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Gerencia a fila por modo de jogo (solo, dupla, trio, etc.).
 * Usado pelos NPCs de seleção de modo e pelos hologramas que mostram a contagem.
 */
public class GameModeQueueManager {
    private static final GameModeQueueManager instance = new GameModeQueueManager();

    /** Jogador (UUID) -> id do modo em que está (solo, dupla, trio, ...) */
    private final Map<UUID, String> playerToMode = new ConcurrentHashMap<>();

    public static GameModeQueueManager getInstance() {
        return instance;
    }

    private GameModeQueueManager() {
    }

    /**
     * Coloca o jogador no modo indicado (sai do modo anterior se estiver em outro).
     */
    public void joinMode(Player player, String modeId) {
        if (player == null || modeId == null || modeId.isEmpty()) return;
        playerToMode.put(player.getUniqueId(), modeId.toLowerCase());
    }

    /**
     * Remove o jogador da fila de modo.
     */
    public void leaveMode(Player player) {
        if (player == null) return;
        playerToMode.remove(player.getUniqueId());
    }

    /**
     * Remove o jogador da fila (por UUID, útil no quit).
     */
    public void leaveMode(UUID playerId) {
        if (playerId == null) return;
        playerToMode.remove(playerId);
    }

    /**
     * Retorna quantos jogadores estão na fila do modo.
     */
    public int getPlayersInModeCount(String modeId) {
        if (modeId == null) return 0;
        String id = modeId.toLowerCase();
        int count = 0;
        for (String m : playerToMode.values()) {
            if (id.equals(m)) count++;
        }
        return count;
    }

    /**
     * Retorna o modo em que o jogador está (null se não está em nenhum).
     */
    public String getPlayerMode(Player player) {
        if (player == null) return null;
        return playerToMode.get(player.getUniqueId());
    }

    /**
     * Retorna lista de jogadores online que estão na fila do modo.
     */
    public java.util.List<Player> getPlayersInMode(String modeId) {
        if (modeId == null) return java.util.Collections.emptyList();
        String id = modeId.toLowerCase();
        java.util.List<Player> out = new java.util.ArrayList<>();
        for (java.util.Map.Entry<UUID, String> e : playerToMode.entrySet()) {
            if (!id.equals(e.getValue())) continue;
            Player p = org.bukkit.Bukkit.getPlayer(e.getKey());
            if (p != null && p.isOnline()) out.add(p);
        }
        return out;
    }

    /** Tamanho de time por modo (1=solo, 2=dupla, 3=trio, 4=quarteto). Outros = 1. */
    public static int getTeamSizeForMode(String modeId) {
        if (modeId == null) return 1;
        switch (modeId.toLowerCase()) {
            case "dupla": return 2;
            case "trio": return 3;
            case "quarteto": return 4;
            default: return 1;
        }
    }

    /**
     * IDs de modos suportados (para validação e hologramas).
     */
    public static final List<String> MODE_IDS = Arrays.asList(
        "solo", "dupla", "trio", "quarteto",
        "evento", "torneio", "copa", "cup", "quarterquell"
    );
}
