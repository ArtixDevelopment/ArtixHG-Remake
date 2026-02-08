package artix.artixhg.manager;

import artix.artixhg.api.ConfigAPI;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Votação de mapa no lobby: jogadores votam em uma arena; ao iniciar a partida
 * pode-se usar a arena mais votada (configurável).
 */
public class MapVoteManager {
    private static final MapVoteManager instance = new MapVoteManager();

    /** UUID do jogador -> id da arena em que votou */
    private final Map<UUID, String> votes = new ConcurrentHashMap<>();

    public static MapVoteManager getInstance() {
        return instance;
    }

    private MapVoteManager() {
    }

    public boolean isVoteEnabled() {
        return ConfigAPI.getInstance().getConfig("lobby") != null
            && ConfigAPI.getInstance().getConfig("lobby").getBoolean("vote-enabled", false);
    }

    /**
     * Registra o voto do jogador para a arena (só em lobby).
     */
    public boolean vote(Player player, String arenaId) {
        if (player == null || arenaId == null || !isVoteEnabled()) return false;
        if (!ArenaManager.getInstance().arenaExists(arenaId)) return false;
        List<String> allowed = getVoteArenas();
        if (!allowed.isEmpty() && !allowed.contains(arenaId.toLowerCase())) return false;
        votes.put(player.getUniqueId(), arenaId.toLowerCase());
        return true;
    }

    /**
     * Remove o voto do jogador.
     */
    public void removeVote(Player player) {
        if (player != null) votes.remove(player.getUniqueId());
    }

    /**
     * Retorna a arena em que o jogador votou (null se não votou).
     */
    public String getVote(Player player) {
        if (player == null) return null;
        return votes.get(player.getUniqueId());
    }

    /**
     * Retorna a arena vencedora (mais votos). Em empate, retorna uma aleatória entre as empatadas.
     */
    public String getWinningArena() {
        if (votes.isEmpty()) return null;
        Map<String, Integer> count = new HashMap<>();
        for (String arenaId : votes.values()) {
            count.put(arenaId, count.getOrDefault(arenaId, 0) + 1);
        }
        int max = Collections.max(count.values());
        List<String> tied = new ArrayList<>();
        for (Map.Entry<String, Integer> e : count.entrySet()) {
            if (e.getValue() == max) tied.add(e.getKey());
        }
        return tied.get(new Random().nextInt(tied.size()));
    }

    /**
     * Limpa todos os votos (chamar ao iniciar partida).
     */
    public void clearVotes() {
        votes.clear();
    }

    /**
     * Lista de arenas que podem ser votadas (vazia = todas as salas disponíveis).
     */
    public List<String> getVoteArenas() {
        if (ConfigAPI.getInstance().getConfig("lobby") == null) return Collections.emptyList();
        List<String> list = ConfigAPI.getInstance().getConfig("lobby").getStringList("vote-arenas");
        if (list == null) return Collections.emptyList();
        List<String> lower = new ArrayList<>();
        for (String s : list) if (s != null && !s.isEmpty()) lower.add(s.toLowerCase());
        return lower;
    }

    /**
     * Contagem de votos por arena (para exibir no /hg list ou scoreboard).
     */
    public Map<String, Integer> getVoteCounts() {
        Map<String, Integer> count = new HashMap<>();
        for (String arenaId : votes.values()) {
            count.put(arenaId, count.getOrDefault(arenaId, 0) + 1);
        }
        return count;
    }
}
