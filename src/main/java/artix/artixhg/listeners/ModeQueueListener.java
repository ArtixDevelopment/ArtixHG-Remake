package artix.artixhg.listeners;

import artix.artixhg.manager.GameModeQueueManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

/**
 * Remove o jogador da fila de modo ao sair do servidor.
 */
public class ModeQueueListener implements Listener {

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        GameModeQueueManager.getInstance().leaveMode(event.getPlayer());
        artix.artixhg.manager.PrivateRoomManager.getInstance().leaveRoom(event.getPlayer());
    }
}
