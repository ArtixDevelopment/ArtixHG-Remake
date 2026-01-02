package artix.artixhg.manager;

import artix.artixhg.principal.Main;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.*;

public class CustomKitManager {
    private static CustomKitManager instance = new CustomKitManager();
    private Map<String, CustomKit> customKits = new HashMap<>();
    
    public static CustomKitManager getInstance() {
        return instance;
    }
    
    public static class CustomKit {
        private String id;
        private String name;
        private String description;
        private Material icon;
        private int price;
        private List<ItemStack> items;
        private ItemStack[] armor;
        private List<String> abilities;
        private String permission;
        private boolean enabled;
        
        public CustomKit(String id, String name) {
            this.id = id;
            this.name = name;
            this.items = new ArrayList<>();
            this.armor = new ItemStack[4];
            this.abilities = new ArrayList<>();
            this.enabled = true;
        }
        
        public String getId() { return id; }
        public String getName() { return name; }
        public String getDescription() { return description; }
        public Material getIcon() { return icon; }
        public int getPrice() { return price; }
        public List<ItemStack> getItems() { return new ArrayList<>(items); }
        public ItemStack[] getArmor() { return armor; }
        public List<String> getAbilities() { return new ArrayList<>(abilities); }
        public String getPermission() { return permission; }
        public boolean isEnabled() { return enabled; }
        
        public void setDescription(String desc) { this.description = desc; }
        public void setIcon(Material icon) { this.icon = icon; }
        public void setPrice(int price) { this.price = price; }
        public void addItem(ItemStack item) { this.items.add(item); }
        public void setArmor(int slot, ItemStack item) { this.armor[slot] = item; }
        public void addAbility(String ability) { this.abilities.add(ability); }
        public void setPermission(String perm) { this.permission = perm; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
    }
    
    public void loadCustomKits() {
        FileConfiguration config = Main.getPlugin().getConfig();
        customKits.clear();
        
        if (!config.contains("custom-kits.kits")) {
            return;
        }
        
        for (String key : config.getConfigurationSection("custom-kits.kits").getKeys(false)) {
            String path = "custom-kits.kits." + key;
            String name = config.getString(path + ".name", key);
            String description = config.getString(path + ".description", "");
            String iconStr = config.getString(path + ".icon", "DIAMOND_SWORD");
            Material icon = Material.valueOf(iconStr.toUpperCase());
            int price = config.getInt(path + ".price", 0);
            String permission = config.getString(path + ".permission", "");
            boolean enabled = config.getBoolean(path + ".enabled", true);
            
            CustomKit kit = new CustomKit(key, name);
            kit.setDescription(description);
            kit.setIcon(icon);
            kit.setPrice(price);
            kit.setPermission(permission);
            kit.setEnabled(enabled);
            
            // Load items
            if (config.contains(path + ".items")) {
                for (String itemKey : config.getConfigurationSection(path + ".items").getKeys(false)) {
                    String itemPath = path + ".items." + itemKey;
                    String materialStr = config.getString(itemPath + ".material", "AIR");
                    Material material = Material.valueOf(materialStr.toUpperCase());
                    int amount = config.getInt(itemPath + ".amount", 1);
                    ItemStack item = new ItemStack(material, amount);
                    kit.addItem(item);
                }
            }
            
            // Load armor
            if (config.contains(path + ".armor")) {
                String[] slots = {"helmet", "chestplate", "leggings", "boots"};
                for (int i = 0; i < slots.length; i++) {
                    if (config.contains(path + ".armor." + slots[i])) {
                        String materialStr = config.getString(path + ".armor." + slots[i] + ".material", "AIR");
                        Material material = Material.valueOf(materialStr.toUpperCase());
                        ItemStack armor = new ItemStack(material, 1);
                        kit.setArmor(i, armor);
                    }
                }
            }
            
            customKits.put(key, kit);
        }
    }
    
    public void giveKit(Player player, String kitId) {
        CustomKit kit = customKits.get(kitId);
        if (kit == null || !kit.isEnabled()) {
            return;
        }
        
        if (kit.getPermission() != null && !kit.getPermission().isEmpty()) {
            if (!player.hasPermission(kit.getPermission())) {
                return;
            }
        }
        
        // Clear inventory
        player.getInventory().clear();
        player.getInventory().setArmorContents(null);
        
        // Give items
        for (ItemStack item : kit.getItems()) {
            player.getInventory().addItem(item);
        }
        
        // Give armor
        player.getInventory().setArmorContents(kit.getArmor());
        
        player.updateInventory();
    }
    
    public CustomKit getKit(String id) {
        return customKits.get(id);
    }
    
    public List<CustomKit> getAllKits() {
        return new ArrayList<>(customKits.values());
    }
    
    public void createKit(String id, String name) {
        CustomKit kit = new CustomKit(id, name);
        customKits.put(id, kit);
    }
    
    public void saveKit(CustomKit kit) {
        FileConfiguration config = Main.getPlugin().getConfig();
        String path = "custom-kits.kits." + kit.getId();
        
        config.set(path + ".name", kit.getName());
        config.set(path + ".description", kit.getDescription());
        config.set(path + ".icon", kit.getIcon().name());
        config.set(path + ".price", kit.getPrice());
        config.set(path + ".permission", kit.getPermission());
        config.set(path + ".enabled", kit.isEnabled());
        
        // Save items
        int i = 0;
        for (ItemStack item : kit.getItems()) {
            config.set(path + ".items." + i + ".material", item.getType().name());
            config.set(path + ".items." + i + ".amount", item.getAmount());
            i++;
        }
        
        // Save armor
        String[] slots = {"helmet", "chestplate", "leggings", "boots"};
        for (int j = 0; j < slots.length; j++) {
            if (kit.getArmor()[j] != null) {
                config.set(path + ".armor." + slots[j] + ".material", kit.getArmor()[j].getType().name());
            }
        }
        
        Main.getPlugin().saveConfig();
    }
}

