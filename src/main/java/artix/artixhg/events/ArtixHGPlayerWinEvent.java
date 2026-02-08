package artix.artixhg.events;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import java.util.List;

/**
 * Disparado quando um jogador vence a partida.
 */
public class ArtixHGPlayerWinEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();
    private final Player winner;
    private final List<Player> participants;
    private final String arenaName;
    private final long durationSeconds;

    public ArtixHGPlayerWinEvent(Player winner, List<Player> participants, String arenaName, long durationSeconds) {
        this.winner = winner;
        this.participants = participants;
        this.arenaName = arenaName != null ? arenaName : "default";
        this.durationSeconds = durationSeconds;
    }

    public Player getWinner() {
        return winner;
    }

    public List<Player> getParticipants() {
        return participants;
    }

    public String getArenaName() {
        return arenaName;
    }

    public long getDurationSeconds() {
        return durationSeconds;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
