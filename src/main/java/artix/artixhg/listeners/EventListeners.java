package artix.artixhg.listeners;

import artix.artixhg.manager.EventManager;
import artix.artixhg.principal.Main;
import artix.artixhg.principal.StateEnum;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerPickupItemEvent;
import org.bukkit.inventory.ItemStack;

public class EventListeners implements Listener {
    
    @EventHandler
    public void onPlayerPickupItem(PlayerPickupItemEvent event) {
        if (Main.state != StateEnum.GAME) {
            return;
        }
        
        Player player = event.getPlayer();
        if (player == null || !player.isOnline()) {
            return;
        }
        
        // Verificar se evento de duplicação está ativo
        if (EventManager.getInstance().isEventActive(EventManager.EventType.DUPLICATION)) {
            Item item = event.getItem();
            ItemStack itemStack = item.getItemStack();
            
            // Duplicar o item
            ItemStack duplicate = itemStack.clone();
            player.getInventory().addItem(duplicate);
            
            String message = Main.getPlugin().getConfig().getString("events.duplication.pickup-message",
                "&a&lDUPLICAÇÃO! &eItem duplicado!");
            player.sendMessage(org.bukkit.ChatColor.translateAlternateColorCodes('&', message));
        }
    }
    
    @EventHandler
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (Main.state != StateEnum.GAME && Main.state != StateEnum.INVINCIBILITY) {
            return;
        }
        
        // Verificar se evento de PvP Forçado está ativo
        if (EventManager.getInstance().isEventActive(EventManager.EventType.FORCED_PVP)) {
            if (event.getEntity() instanceof Player && event.getDamager() instanceof Player) {
                // Permitir PvP mesmo durante invencibilidade
                if (Main.state == StateEnum.INVINCIBILITY) {
                    // Não cancelar o dano - permitir PvP
                    return;
                }
            }
        }
    }
    
    @EventHandler
    public void onEntityDamage(EntityDamageEvent event) {
        if (Main.state != StateEnum.GAME && Main.state != StateEnum.INVINCIBILITY) {
            return;
        }
        
        // Verificar se evento de PvP Forçado está ativo
        if (EventManager.getInstance().isEventActive(EventManager.EventType.FORCED_PVP)) {
            if (event.getEntity() instanceof Player && event instanceof EntityDamageByEntityEvent) {
                EntityDamageByEntityEvent damageEvent = (EntityDamageByEntityEvent) event;
                if (damageEvent.getDamager() instanceof Player) {
                    // Permitir PvP mesmo durante invencibilidade
                    if (Main.state == StateEnum.INVINCIBILITY) {
                        // Não cancelar o dano - permitir PvP
                        return;
                    }
                }
            }
        }
    }
}

