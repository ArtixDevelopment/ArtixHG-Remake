package artix.artixhg.manager;

import artix.artixhg.principal.Main;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EntityType;

import java.util.*;

public class HologramManager {
    private static HologramManager instance = new HologramManager();
    private Map<String, Hologram> holograms = new HashMap<>();
    private boolean useHolographicDisplays = false;
    private boolean useDecentHolograms = false;
    
    public static HologramManager getInstance() {
        return instance;
    }
    
    public static class Hologram {
        private String id;
        private Location location;
        private List<String> lines;
        private List<ArmorStand> armorStands;
        private boolean enabled;
        private long updateInterval;
        
        public Hologram(String id, Location location, List<String> lines) {
            this.id = id;
            this.location = location;
            this.lines = new ArrayList<>(lines);
            this.armorStands = new ArrayList<>();
            this.enabled = true;
            this.updateInterval = 20L;
        }
        
        public String getId() { return id; }
        public Location getLocation() { return location; }
        public List<String> getLines() { return new ArrayList<>(lines); }
        public boolean isEnabled() { return enabled; }
        
        public void setLines(List<String> lines) {
            this.lines = new ArrayList<>(lines);
        }
        
        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }
    }
    
    public void initialize() {
        // Check for hologram plugins
        if (Bukkit.getPluginManager().getPlugin("HolographicDisplays") != null) {
            useHolographicDisplays = true;
            Main.getPlugin().getLogger().info("HolographicDisplays encontrado! Usando para hologramas.");
        } else if (Bukkit.getPluginManager().getPlugin("DecentHolograms") != null) {
            useDecentHolograms = true;
            Main.getPlugin().getLogger().info("DecentHolograms encontrado! Usando para hologramas.");
        } else {
            Main.getPlugin().getLogger().info("Nenhum plugin de hologramas encontrado. Usando ArmorStands nativos.");
        }
        
        loadHolograms();
    }
    
    public void loadHolograms() {
        FileConfiguration config = Main.getPlugin().getConfig();
        holograms.clear();
        
        if (!config.contains("holograms.list")) {
            createDefaultHolograms();
            return;
        }
        
        for (String key : config.getConfigurationSection("holograms.list").getKeys(false)) {
            String path = "holograms.list." + key;
            String world = config.getString(path + ".location.world", "world");
            double x = config.getDouble(path + ".location.x", 0);
            double y = config.getDouble(path + ".location.y", 100);
            double z = config.getDouble(path + ".location.z", 0);
            Location location = new Location(Bukkit.getWorld(world), x, y, z);
            List<String> lines = config.getStringList(path + ".lines");
            boolean enabled = config.getBoolean(path + ".enabled", true);
            
            Hologram hologram = new Hologram(key, location, lines);
            hologram.setEnabled(enabled);
            holograms.put(key, hologram);
            
            if (enabled) {
                createHologram(hologram);
            }
        }
    }
    
    private void createDefaultHolograms() {
        FileConfiguration config = Main.getPlugin().getConfig();
        
        config.set("holograms.list.lobby-stats.location.world", "world");
        config.set("holograms.list.lobby-stats.location.x", 0);
        config.set("holograms.list.lobby-stats.location.y", 100);
        config.set("holograms.list.lobby-stats.location.z", 0);
        config.set("holograms.list.lobby-stats.lines", Arrays.asList(
            "&6&l=== ESTATÍSTICAS ===",
            "&eJogadores Online: &a{online}",
            "&ePartidas Hoje: &a{games_today}",
            "&eTop Kill: &a{top_kill}"
        ));
        config.set("holograms.list.lobby-stats.enabled", true);
        
        Main.getPlugin().saveConfig();
        loadHolograms();
    }
    
    public void createHologram(Hologram hologram) {
        if (useHolographicDisplays) {
            createHolographicDisplaysHologram(hologram);
        } else if (useDecentHolograms) {
            createDecentHologramsHologram(hologram);
        } else {
            createNativeHologram(hologram);
        }
    }
    
    private void createNativeHologram(Hologram hologram) {
        Location loc = hologram.getLocation().clone();
        List<String> lines = hologram.getLines();
        
        for (int i = 0; i < lines.size(); i++) {
            String line = ChatColor.translateAlternateColorCodes('&', lines.get(i));
            ArmorStand stand = (ArmorStand) loc.getWorld().spawnEntity(
                loc.clone().add(0, -0.25 * i, 0), EntityType.ARMOR_STAND);
            stand.setCustomName(line);
            stand.setCustomNameVisible(true);
            stand.setGravity(false);
            stand.setVisible(false);
            stand.setSmall(i == lines.size() - 1);
            hologram.armorStands.add(stand);
        }
    }
    
    private void createHolographicDisplaysHologram(Hologram hologram) {
        try {
            Class<?> apiClass = Class.forName("com.gmail.filoghost.holographicdisplays.api.HologramsAPI");
            Object hologramObj = apiClass.getMethod("createHologram", Main.getPlugin().getClass(), Location.class)
                .invoke(null, Main.getPlugin(), hologram.getLocation());
            
            for (String line : hologram.getLines()) {
                String processedLine = ChatColor.translateAlternateColorCodes('&', line);
                hologramObj.getClass().getMethod("appendTextLine", String.class)
                    .invoke(hologramObj, processedLine);
            }
        } catch (Exception e) {
            Main.getPlugin().getLogger().warning("Erro ao criar holograma com HolographicDisplays: " + e.getMessage());
            createNativeHologram(hologram);
        }
    }
    
    private void createDecentHologramsHologram(Hologram hologram) {
        try {
            Class<?> apiClass = Class.forName("eu.decentsoftware.holograms.api.DHAPI");
            Object hologramObj = apiClass.getMethod("createHologram", String.class, Location.class, List.class)
                .invoke(null, hologram.getId(), hologram.getLocation(), hologram.getLines());
        } catch (Exception e) {
            Main.getPlugin().getLogger().warning("Erro ao criar holograma com DecentHolograms: " + e.getMessage());
            createNativeHologram(hologram);
        }
    }
    
    public void updateHologram(String id) {
        Hologram hologram = holograms.get(id);
        if (hologram == null || !hologram.isEnabled()) {
            return;
        }
        
        // Remove old hologram
        deleteHologram(id);
        
        // Create new one
        createHologram(hologram);
    }
    
    public void deleteHologram(String id) {
        Hologram hologram = holograms.get(id);
        if (hologram == null) {
            return;
        }
        
        for (ArmorStand stand : hologram.armorStands) {
            if (stand != null && !stand.isDead()) {
                stand.remove();
            }
        }
        hologram.armorStands.clear();
    }
    
    public Hologram getHologram(String id) {
        return holograms.get(id);
    }
    
    public void createHologram(String id, Location location, List<String> lines) {
        Hologram hologram = new Hologram(id, location, lines);
        holograms.put(id, hologram);
        createHologram(hologram);
    }
}

