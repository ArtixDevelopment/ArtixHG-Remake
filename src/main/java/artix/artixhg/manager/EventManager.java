package artix.artixhg.manager;

import artix.artixhg.principal.Main;
import artix.artixhg.principal.StateEnum;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EventManager {
    private static EventManager instance = new EventManager();
    private Map<String, BukkitTask> activeEvents = new HashMap<>();
    private Map<String, Long> eventEndTimes = new HashMap<>();
    private BukkitTask randomEventSchedulerTask = null;
    
    public static EventManager getInstance() {
        return instance;
    }
    
    public enum EventType {
        ITEM_RAIN("Chuva de Itens"),
        SPEED("Velocidade"),
        INVISIBILITY("Invisibilidade"),
        REGENERATION("Regeneração"),
        STRENGTH("Força"),
        SUDDEN_DEATH("Morte Súbita"),
        DUPLICATION("Duplicação"),
        FORCED_PVP("PvP Forçado"),
        INVINCIBILITY_30S("Invencibilidade 30s"),
        REVEAL_FEAST("Revelar Feast"),
        STORM("Tempestade"),
        NO_HUNGER_1MIN("Fome Zero 1min"),
        HUNT_LEADER("Caça ao Líder");
        
        private final String displayName;
        
        EventType(String displayName) {
            this.displayName = displayName;
        }
        
        public String getDisplayName() {
            return displayName;
        }
    }
    
    public boolean isEventActive(EventType type) {
        return activeEvents.containsKey(type.name());
    }
    
    public long getEventRemainingTime(EventType type) {
        if (!eventEndTimes.containsKey(type.name())) {
            return 0;
        }
        long remaining = eventEndTimes.get(type.name()) - System.currentTimeMillis();
        return Math.max(0, remaining / 1000);
    }
    
    public void startEvent(EventType type, int duration) {
        if (Main.state != StateEnum.GAME) {
            return;
        }
        
        // Cancelar evento anterior do mesmo tipo se existir
        stopEvent(type);
        
        long endTime = System.currentTimeMillis() + (duration * 1000L);
        eventEndTimes.put(type.name(), endTime);
        
        BukkitTask task = null;
        
        switch (type) {
            case ITEM_RAIN:
                task = startItemRainEvent(duration);
                break;
            case SPEED:
                task = startSpeedEvent(duration);
                break;
            case INVISIBILITY:
                task = startInvisibilityEvent(duration);
                break;
            case REGENERATION:
                task = startRegenerationEvent(duration);
                break;
            case STRENGTH:
                task = startStrengthEvent(duration);
                break;
            case SUDDEN_DEATH:
                task = startSuddenDeathEvent(duration);
                break;
            case DUPLICATION:
                task = startDuplicationEvent(duration);
                break;
            case FORCED_PVP:
                task = startForcedPvPEvent(duration);
                break;
            case INVINCIBILITY_30S:
                task = startInvicibility30sEvent(duration);
                break;
            case REVEAL_FEAST:
                task = startRevealFeastEvent(duration);
                break;
            case STORM:
                task = startStormEvent(duration);
                break;
            case NO_HUNGER_1MIN:
                task = startNoHungerEvent(duration);
                break;
            case HUNT_LEADER:
                task = startHuntLeaderEvent(duration);
                break;
        }
        
        if (task != null) {
            activeEvents.put(type.name(), task);
            String message = Main.getPlugin().getConfig().getString("events." + type.name().toLowerCase() + ".start-message", 
                "&a&lEVENTO ESPECIAL: &e" + type.getDisplayName() + " &aativado por &e" + duration + " &asegundos!");
            Bukkit.broadcastMessage(org.bukkit.ChatColor.translateAlternateColorCodes('&', message));
        }
    }
    
    public void stopEvent(EventType type) {
        if (activeEvents.containsKey(type.name())) {
            BukkitTask task = activeEvents.get(type.name());
            if (task != null) {
                try {
                    task.cancel();
                } catch (Exception e) {
                    // Task já foi cancelado ou não existe mais
                }
            }
            activeEvents.remove(type.name());
            eventEndTimes.remove(type.name());
            
            // Remover efeitos dos jogadores
            removeEventEffects(type);
            
            String message = Main.getPlugin().getConfig().getString("events." + type.name().toLowerCase() + ".end-message",
                "&c&lEVENTO ESPECIAL: &e" + type.getDisplayName() + " &cfoi finalizado!");
            Bukkit.broadcastMessage(org.bukkit.ChatColor.translateAlternateColorCodes('&', message));
        }
    }
    
    public void stopAllEvents() {
        for (EventType type : EventType.values()) {
            stopEvent(type);
        }
        stopRandomEventScheduler();
    }
    
    /** Inicia o scheduler de eventos aleatórios durante a partida (a cada X minutos). */
    public void startRandomEventScheduler() {
        stopRandomEventScheduler();
        int intervalSeconds = Main.getPlugin().getConfig().getInt("events.random-interval-seconds", 180);
        if (intervalSeconds <= 0) return;
        randomEventSchedulerTask = new BukkitRunnable() {
            @Override
            public void run() {
                if (Main.state != StateEnum.GAME) {
                    this.cancel();
                    return;
                }
                EventType[] types = EventType.values();
                EventType chosen = types[new java.util.Random().nextInt(types.length)];
                int duration = Main.getPlugin().getConfig().getInt("events." + chosen.name().toLowerCase() + ".duration", 30);
                if (duration <= 0) duration = 30;
                startEvent(chosen, duration);
            }
        }.runTaskTimer(Main.getPlugin(), intervalSeconds * 20L, intervalSeconds * 20L);
    }
    
    public void stopRandomEventScheduler() {
        if (randomEventSchedulerTask != null) {
            try { randomEventSchedulerTask.cancel(); } catch (Exception e) { }
            randomEventSchedulerTask = null;
        }
    }
    
    private BukkitTask startItemRainEvent(int duration) {
        return new BukkitRunnable() {
            int ticks = 0;
            
            @Override
            public void run() {
                if (Main.state != StateEnum.GAME || ticks >= duration * 20) {
                    this.cancel();
                    return;
                }
                
                if (ticks % 40 == 0) { // A cada 2 segundos
                    List<Player> players = getAlivePlayers();
                    if (players.isEmpty()) {
                        this.cancel();
                        return;
                    }
                    
                    for (Player player : players) {
                        if (player == null || !player.isOnline() || player.isDead()) continue;
                        
                        org.bukkit.Location loc = player.getLocation();
                        loc.setY(loc.getY() + 20);
                        
                        List<String> items = Main.getPlugin().getConfig().getStringList("events.item_rain.items");
                        if (items.isEmpty()) {
                            items = getDefaultRainItems();
                        }
                        
                        if (!items.isEmpty()) {
                            String itemStr = items.get(new java.util.Random().nextInt(items.size()));
                            org.bukkit.inventory.ItemStack item = parseItemString(itemStr);
                            if (item != null) {
                                player.getWorld().dropItem(loc, item);
                            }
                        }
                    }
                }
                
                ticks++;
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 1L);
    }
    
    private BukkitTask startSpeedEvent(int duration) {
        return new BukkitRunnable() {
            @Override
            public void run() {
                if (Main.state != StateEnum.GAME) {
                    this.cancel();
                    return;
                }
                
                int level = Main.getPlugin().getConfig().getInt("events.speed.level", 2);
                for (Player player : getAlivePlayers()) {
                    if (player != null && player.isOnline() && !player.isDead()) {
                        player.addPotionEffect(new org.bukkit.potion.PotionEffect(
                            org.bukkit.potion.PotionEffectType.SPEED, 60, level - 1, true, false));
                    }
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 40L);
    }
    
    private BukkitTask startInvisibilityEvent(int duration) {
        return new BukkitRunnable() {
            @Override
            public void run() {
                if (Main.state != StateEnum.GAME) {
                    this.cancel();
                    return;
                }
                
                for (Player player : getAlivePlayers()) {
                    if (player != null && player.isOnline() && !player.isDead()) {
                        player.addPotionEffect(new org.bukkit.potion.PotionEffect(
                            org.bukkit.potion.PotionEffectType.INVISIBILITY, 60, 0, true, false));
                    }
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 40L);
    }
    
    private BukkitTask startRegenerationEvent(int duration) {
        return new BukkitRunnable() {
            @Override
            public void run() {
                if (Main.state != StateEnum.GAME) {
                    this.cancel();
                    return;
                }
                
                int level = Main.getPlugin().getConfig().getInt("events.regeneration.level", 1);
                for (Player player : getAlivePlayers()) {
                    if (player != null && player.isOnline() && !player.isDead()) {
                        player.addPotionEffect(new org.bukkit.potion.PotionEffect(
                            org.bukkit.potion.PotionEffectType.REGENERATION, 60, level - 1, true, false));
                    }
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 40L);
    }
    
    private BukkitTask startStrengthEvent(int duration) {
        return new BukkitRunnable() {
            @Override
            public void run() {
                if (Main.state != StateEnum.GAME) {
                    this.cancel();
                    return;
                }
                
                int level = Main.getPlugin().getConfig().getInt("events.strength.level", 1);
                for (Player player : getAlivePlayers()) {
                    if (player != null && player.isOnline() && !player.isDead()) {
                        player.addPotionEffect(new org.bukkit.potion.PotionEffect(
                            org.bukkit.potion.PotionEffectType.INCREASE_DAMAGE, 60, level - 1, true, false));
                    }
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 40L);
    }
    
    private BukkitTask startSuddenDeathEvent(int duration) {
        return new BukkitRunnable() {
            @Override
            public void run() {
                if (Main.state != StateEnum.GAME) {
                    this.cancel();
                    return;
                }
                
                int shrinkSpeed = Main.getPlugin().getConfig().getInt("events.sudden_death.shrink-speed", 5);
                
                // Aumentar velocidade de encolhimento da borda
                org.bukkit.World world = Bukkit.getWorlds().isEmpty() ? null : Bukkit.getWorlds().get(0);
                if (world != null) {
                    org.bukkit.WorldBorder border = world.getWorldBorder();
                    double currentSize = border.getSize();
                    double newSize = Math.max(50, currentSize - shrinkSpeed);
                    border.setSize(newSize);
                    
                    if (newSize <= 50) {
                        this.cancel();
                    }
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 20L);
    }
    
    private BukkitTask startDuplicationEvent(int duration) {
        // Este evento será tratado no EventListener quando jogadores pegarem itens
        return new BukkitRunnable() {
            @Override
            public void run() {
                if (Main.state != StateEnum.GAME) {
                    this.cancel();
                    return;
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 20L);
    }
    
    private BukkitTask startForcedPvPEvent(int duration) {
        // Este evento será tratado no EventListener para permitir PvP mesmo durante invencibilidade
        return new BukkitRunnable() {
            @Override
            public void run() {
                if (Main.state != StateEnum.GAME) {
                    this.cancel();
                    return;
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 20L);
    }
    
    private void removeEventEffects(EventType type) {
        List<Player> players = getAlivePlayers();
        
        switch (type) {
            case SPEED:
                for (Player player : players) {
                    if (player != null && player.isOnline()) {
                        player.removePotionEffect(org.bukkit.potion.PotionEffectType.SPEED);
                    }
                }
                break;
            case INVISIBILITY:
                for (Player player : players) {
                    if (player != null && player.isOnline()) {
                        player.removePotionEffect(org.bukkit.potion.PotionEffectType.INVISIBILITY);
                    }
                }
                break;
            case REGENERATION:
                for (Player player : players) {
                    if (player != null && player.isOnline()) {
                        player.removePotionEffect(org.bukkit.potion.PotionEffectType.REGENERATION);
                    }
                }
                break;
            case STRENGTH:
                for (Player player : players) {
                    if (player != null && player.isOnline()) {
                        player.removePotionEffect(org.bukkit.potion.PotionEffectType.INCREASE_DAMAGE);
                    }
                }
                break;
            case ITEM_RAIN:
            case SUDDEN_DEATH:
            case DUPLICATION:
            case FORCED_PVP:
            case REVEAL_FEAST:
            case NO_HUNGER_1MIN:
            case HUNT_LEADER:
                break;
            case INVINCIBILITY_30S:
                for (Player player : players) {
                    if (player != null && player.isOnline()) {
                        player.removePotionEffect(org.bukkit.potion.PotionEffectType.DAMAGE_RESISTANCE);
                    }
                }
                break;
            case STORM:
                org.bukkit.World w = Bukkit.getWorlds().isEmpty() ? null : Bukkit.getWorlds().get(0);
                if (w != null) {
                    w.setStorm(false);
                }
                break;
        }
    }
    
    private BukkitTask startInvicibility30sEvent(int duration) {
        return new BukkitRunnable() {
            @Override
            public void run() {
                if (Main.state != StateEnum.GAME) {
                    this.cancel();
                    return;
                }
                for (Player player : getAlivePlayers()) {
                    if (player != null && player.isOnline() && !player.isDead()) {
                        player.addPotionEffect(new org.bukkit.potion.PotionEffect(
                            org.bukkit.potion.PotionEffectType.DAMAGE_RESISTANCE, duration * 20, 4, true, false));
                    }
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 40L);
    }
    
    private BukkitTask startRevealFeastEvent(int duration) {
        return new BukkitRunnable() {
            @Override
            public void run() {
                if (Main.state != StateEnum.GAME) {
                    this.cancel();
                    return;
                }
                Location feastLoc = FeastManager.getInstance().feast;
                if (feastLoc != null) {
                    int x = (int) feastLoc.getX();
                    int z = (int) feastLoc.getZ();
                    Bukkit.broadcastMessage(org.bukkit.ChatColor.translateAlternateColorCodes('&', 
                        "&e&lFEAST revelado! &fCoordenadas: &bX " + x + " &f| &bZ " + z));
                }
            }
        }.runTask(Main.getPlugin());
    }
    
    private BukkitTask startStormEvent(int duration) {
        org.bukkit.World world = Bukkit.getWorlds().isEmpty() ? null : Bukkit.getWorlds().get(0);
        if (world != null) {
            world.setStorm(true);
        }
        return new BukkitRunnable() {
            int ticks = 0;
            @Override
            public void run() {
                if (Main.state != StateEnum.GAME || ticks >= duration * 20) {
                    if (world != null) world.setStorm(false);
                    this.cancel();
                    return;
                }
                ticks++;
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 1L);
    }
    
    private BukkitTask startNoHungerEvent(int duration) {
        return new BukkitRunnable() {
            int ticks = 0;
            @Override
            public void run() {
                if (Main.state != StateEnum.GAME) {
                    this.cancel();
                    return;
                }
                if (ticks >= duration * 20) {
                    this.cancel();
                    return;
                }
                for (Player player : getAlivePlayers()) {
                    if (player != null && player.isOnline() && !player.isDead()) {
                        player.setFoodLevel(20);
                        player.setSaturation(20f);
                    }
                }
                ticks++;
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 20L);
    }
    
    private BukkitTask startHuntLeaderEvent(int duration) {
        return new BukkitRunnable() {
            @Override
            public void run() {
                if (Main.state != StateEnum.GAME) {
                    this.cancel();
                    return;
                }
                Player leader = null;
                int maxKills = -1;
                for (Player p : getAlivePlayers()) {
                    if (p == null || !p.isOnline()) continue;
                    int k = artix.artixhg.api.StatsAPI.getInstance().getKills(p);
                    if (k > maxKills) {
                        maxKills = k;
                        leader = p;
                    }
                }
                if (leader != null && leader.isOnline()) {
                    org.bukkit.Location loc = leader.getLocation();
                    int x = (int) loc.getX();
                    int z = (int) loc.getZ();
                    Bukkit.broadcastMessage(org.bukkit.ChatColor.translateAlternateColorCodes('&', 
                        "&c&lCAÇA AO LÍDER: &e" + leader.getName() + " &festá em &bX " + x + " &f| &bZ " + z));
                }
            }
        }.runTask(Main.getPlugin());
    }
    
    private List<Player> getAlivePlayers() {
        List<Player> players = new ArrayList<>();
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player != null && player.isOnline() && !player.isDead() && 
                artix.artixhg.api.PlayerAPI.getInstance().hasPlayer(player) &&
                !player.hasPermission(artix.artixhg.utils.Permission.getInstance().SPECT)) {
                players.add(player);
            }
        }
        return players;
    }
    
    private List<String> getDefaultRainItems() {
        List<String> items = new ArrayList<>();
        items.add("261,1"); // Bow
        items.add("262,16"); // Arrows
        items.add("276,1"); // Diamond Sword
        items.add("310,1"); // Diamond Helmet
        items.add("311,1"); // Diamond Chestplate
        items.add("312,1"); // Diamond Leggings
        items.add("313,1"); // Diamond Boots
        items.add("322,3"); // Golden Apple
        items.add("373;16426,1"); // Health Potion
        items.add("373;16388,1"); // Speed Potion
        return items;
    }
    
    @SuppressWarnings("deprecation")
    private org.bukkit.inventory.ItemStack parseItemString(String itemStr) {
        try {
            String[] parts = itemStr.split(",");
            if (parts.length < 2) return null;
            
            int id = Integer.parseInt(parts[0]);
            int amount = Integer.parseInt(parts[1]);
            
            org.bukkit.inventory.ItemStack item;
            
            if (parts[0].contains(";")) {
                String[] idParts = parts[0].split(";");
                id = Integer.parseInt(idParts[0]);
                short durability = Short.parseShort(idParts[1]);
                item = new org.bukkit.inventory.ItemStack(org.bukkit.Material.getMaterial(id), amount, durability);
            } else {
                item = new org.bukkit.inventory.ItemStack(org.bukkit.Material.getMaterial(id), amount);
            }
            
            return item;
        } catch (Exception e) {
            return null;
        }
    }
    
    public List<EventType> getActiveEvents() {
        List<EventType> events = new ArrayList<>();
        for (String eventName : activeEvents.keySet()) {
            try {
                events.add(EventType.valueOf(eventName));
            } catch (IllegalArgumentException e) {
                // Ignore
            }
        }
        return events;
    }
}

