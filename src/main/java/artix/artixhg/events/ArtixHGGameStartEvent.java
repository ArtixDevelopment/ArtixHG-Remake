package artix.artixhg.events;

import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import java.util.List;
import org.bukkit.entity.Player;

/**
 * Disparado quando a partida inicia (jogadores teleportados, invencibilidade começando).
 */
public class ArtixHGGameStartEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();
    private final List<Player> players;
    private final String arenaName;

    public ArtixHGGameStartEvent(List<Player> players, String arenaName) {
        this.players = players;
        this.arenaName = arenaName != null ? arenaName : "default";
    }

    public List<Player> getPlayers() {
        return players;
    }

    public String getArenaName() {
        return arenaName;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
