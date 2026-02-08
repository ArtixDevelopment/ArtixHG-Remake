package artix.artixhg.events;

import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/**
 * Disparado quando um jogador mata outro na partida.
 * Outros plugins podem usar para bounties, estatísticas, etc.
 */
public class ArtixHGPlayerKillEvent extends Event implements Cancellable {
    private static final HandlerList HANDLERS = new HandlerList();
    private final Player killer;
    private final Player victim;
    private boolean cancelled;

    public ArtixHGPlayerKillEvent(Player killer, Player victim) {
        this.killer = killer;
        this.victim = victim;
        this.cancelled = false;
    }

    public Player getKiller() {
        return killer;
    }

    public Player getVictim() {
        return victim;
    }

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public void setCancelled(boolean cancel) {
        this.cancelled = cancel;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
