package artix.artixhg.manager;

import artix.artixhg.principal.Main;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;

public class TemporaryEventManager {
    private static TemporaryEventManager instance = new TemporaryEventManager();
    private Map<String, TemporaryEvent> activeEvents = new HashMap<>();
    private Map<String, TemporaryEvent> scheduledEvents = new HashMap<>();
    
    public static TemporaryEventManager getInstance() {
        return instance;
    }
    
    public static class TemporaryEvent {
        private String id;
        private String name;
        private String description;
        private long startTime;
        private long endTime;
        private EventType type;
        private Map<String, Object> data;
        private boolean active;
        
        public TemporaryEvent(String id, String name, String description, long startTime, 
                            long endTime, EventType type, Map<String, Object> data) {
            this.id = id;
            this.name = name;
            this.description = description;
            this.startTime = startTime;
            this.endTime = endTime;
            this.type = type;
            this.data = data != null ? data : new HashMap<>();
            this.active = false;
        }
        
        public String getId() { return id; }
        public String getName() { return name; }
        public String getDescription() { return description; }
        public long getStartTime() { return startTime; }
        public long getEndTime() { return endTime; }
        public EventType getType() { return type; }
        public Map<String, Object> getData() { return data; }
        public boolean isActive() { return active; }
        public void setActive(boolean active) { this.active = active; }
        
        public boolean isExpired() {
            return System.currentTimeMillis() > endTime;
        }
        
        public boolean shouldStart() {
            return System.currentTimeMillis() >= startTime && !active;
        }
    }
    
    public enum EventType {
        DOUBLE_COINS,
        DOUBLE_EXP,
        HALF_PRICE_KITS,
        FREE_KITS,
        BONUS_REWARDS,
        SPECIAL_CRATES,
        CUSTOM
    }
    
    public void loadScheduledEvents() {
        FileConfiguration config = Main.getPlugin().getConfig();
        scheduledEvents.clear();
        
        if (!config.contains("temporary-events.scheduled")) {
            return;
        }
        
        for (String key : config.getConfigurationSection("temporary-events.scheduled").getKeys(false)) {
            String path = "temporary-events.scheduled." + key;
            String name = config.getString(path + ".name", "Evento");
            String description = config.getString(path + ".description", "");
            long startTime = config.getLong(path + ".start-time", System.currentTimeMillis());
            long duration = config.getLong(path + ".duration", 3600000);
            long endTime = startTime + duration;
            String typeStr = config.getString(path + ".type", "CUSTOM");
            EventType type = EventType.valueOf(typeStr.toUpperCase());
            
            Map<String, Object> data = new HashMap<>();
            if (config.contains(path + ".data")) {
                for (String dataKey : config.getConfigurationSection(path + ".data").getKeys(false)) {
                    data.put(dataKey, config.get(path + ".data." + dataKey));
                }
            }
            
            scheduledEvents.put(key, new TemporaryEvent(key, name, description, startTime, endTime, type, data));
        }
        
        startEventChecker();
    }
    
    private void startEventChecker() {
        new BukkitRunnable() {
            @Override
            public void run() {
                checkScheduledEvents();
                checkActiveEvents();
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 20L * 60L); // Check every minute
    }
    
    private void checkScheduledEvents() {
        for (TemporaryEvent event : new ArrayList<>(scheduledEvents.values())) {
            if (event.shouldStart()) {
                startEvent(event);
            }
        }
    }
    
    private void checkActiveEvents() {
        for (TemporaryEvent event : new ArrayList<>(activeEvents.values())) {
            if (event.isExpired()) {
                endEvent(event);
            }
        }
    }
    
    public void startEvent(TemporaryEvent event) {
        event.setActive(true);
        activeEvents.put(event.getId(), event);
        
        String message = Main.getPlugin().getConfig().getString("temporary-events.started", 
            "&a&lEVENTO TEMPORÁRIO: &e{name}\n&7{description}");
        message = message.replace("{name}", event.getName())
                        .replace("{description}", event.getDescription());
        Bukkit.broadcastMessage(ChatColor.translateAlternateColorCodes('&', message));
        
        applyEventEffects(event);
    }
    
    public void endEvent(TemporaryEvent event) {
        event.setActive(false);
        activeEvents.remove(event.getId());
        scheduledEvents.remove(event.getId());
        
        String message = Main.getPlugin().getConfig().getString("temporary-events.ended", 
            "&c&lEVENTO TEMPORÁRIO FINALIZADO: &e{name}");
        message = message.replace("{name}", event.getName());
        Bukkit.broadcastMessage(ChatColor.translateAlternateColorCodes('&', message));
        
        removeEventEffects(event);
    }
    
    private void applyEventEffects(TemporaryEvent event) {
        switch (event.getType()) {
            case DOUBLE_COINS:
                // Applied in reward methods
                break;
            case DOUBLE_EXP:
                // Applied in reward methods
                break;
            case HALF_PRICE_KITS:
                // Applied in kit purchase
                break;
            case FREE_KITS:
                // Applied in kit purchase
                break;
            case BONUS_REWARDS:
            case SPECIAL_CRATES:
            case CUSTOM:
                // Custom effects
                break;
        }
    }
    
    private void removeEventEffects(TemporaryEvent event) {
        // Remove effects if needed
    }
    
    public boolean isEventActive(String eventId) {
        TemporaryEvent event = activeEvents.get(eventId);
        return event != null && event.isActive();
    }
    
    public TemporaryEvent getActiveEvent(EventType type) {
        for (TemporaryEvent event : activeEvents.values()) {
            if (event.getType() == type && event.isActive()) {
                return event;
            }
        }
        return null;
    }
    
    public double getCoinMultiplier() {
        TemporaryEvent event = getActiveEvent(EventType.DOUBLE_COINS);
        return event != null ? 2.0 : 1.0;
    }
    
    public double getExpMultiplier() {
        TemporaryEvent event = getActiveEvent(EventType.DOUBLE_EXP);
        return event != null ? 2.0 : 1.0;
    }
    
    public boolean areKitsFree() {
        return getActiveEvent(EventType.FREE_KITS) != null;
    }
    
    public double getKitPriceMultiplier() {
        TemporaryEvent event = getActiveEvent(EventType.HALF_PRICE_KITS);
        return event != null ? 0.5 : 1.0;
    }
    
    public List<TemporaryEvent> getActiveEvents() {
        return new ArrayList<>(activeEvents.values());
    }
}

