package artix.artixhg.api;

import artix.artixhg.manager.GlobalRankingManager;
import artix.artixhg.manager.MatchmakingManager;
import org.bukkit.entity.Player;

/**
 * API pública para outros plugins consultarem dados do ArtixHG.
 * Placeholders equivalentes: %artixhg_elo%, %artixhg_kit%, %artixhg_kills%, %artixhg_wins%, %artixhg_league%, %artixhg_position%.
 */
public final class ArtixHGAPI {
    private static final ArtixHGAPI instance = new ArtixHGAPI();

    public static ArtixHGAPI getInstance() {
        return instance;
    }

    private ArtixHGAPI() {
    }

    /** Retorna o elo/MMR do jogador (base para ranked). */
    public int getElo(Player player) {
        if (player == null) return 1000;
        try {
            return MatchmakingManager.getInstance().getMMR(player);
        } catch (Exception e) {
            return 1000;
        }
    }

    /** Retorna o kit atual do jogador (nome), ou null se nenhum. */
    public String getKit(Player player) {
        if (player == null) return null;
        return KitAPI.getInstance().getKit(player);
    }

    /** Retorna se o jogador está em partida (vivo na rodada). */
    public boolean isInGame(Player player) {
        if (player == null) return false;
        return PlayerAPI.getInstance().hasPlayer(player);
    }

    /** Total de kills do jogador (estatística global). */
    public int getKills(Player player) {
        if (player == null) return 0;
        return StatsAPI.getInstance().getKills(player);
    }

    /** Total de vitórias do jogador (estatística global). */
    public int getWins(Player player) {
        if (player == null) return 0;
        return StatsAPI.getInstance().getWins(player);
    }

    /** Retorna o nome da liga do jogador (ex.: Bronze, Prata, Ouro, Diamante, Mestre). */
    public String getLeague(Player player) {
        if (player == null) return "Unranked";
        try {
            return MatchmakingManager.getInstance().getLeague(player);
        } catch (Exception e) {
            return "Unranked";
        }
    }

    /** Retorna a posição do jogador no ranking global (1 = primeiro), ou 0 se não rankeado. */
    public int getPosition(Player player) {
        if (player == null) return 0;
        try {
            int pos = GlobalRankingManager.getInstance().getPlayerPosition(player);
            return pos > 0 ? pos : 0;
        } catch (Exception e) {
            return 0;
        }
    }

    /** Moedas do jogador. */
    public int getCoins(Player player) {
        if (player == null) return 0;
        return StatsAPI.getInstance().getCoins(player);
    }
}
