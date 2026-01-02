package artix.artixhg.manager;

import artix.artixhg.api.StatsAPI;
import artix.artixhg.principal.Main;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.*;

public class CrateManager {
    private static CrateManager instance = new CrateManager();
    private Map<String, Crate> crates = new HashMap<>();
    private Map<UUID, Map<String, Integer>> playerCrates = new HashMap<>();
    
    public static CrateManager getInstance() {
        return instance;
    }
    
    public static class Crate {
        private String id;
        private String name;
        private String displayName;
        private Material icon;
        private CrateRarity rarity;
        private List<CrateItem> items = new ArrayList<>();
        
        public Crate(String id, String name, String displayName, Material icon, CrateRarity rarity) {
            this.id = id;
            this.name = name;
            this.displayName = displayName;
            this.icon = icon;
            this.rarity = rarity;
        }
        
        public String getId() { return id; }
        public String getName() { return name; }
        public String getDisplayName() { return displayName; }
        public Material getIcon() { return icon; }
        public CrateRarity getRarity() { return rarity; }
        public List<CrateItem> getItems() { return new ArrayList<>(items); }
        
        public void addItem(CrateItem item) {
            items.add(item);
        }
        
        public CrateItem rollItem() {
            if (items.isEmpty()) return null;
            
            Random random = new Random();
            double totalWeight = 0;
            for (CrateItem item : items) {
                totalWeight += item.getChance();
            }
            
            double randomValue = random.nextDouble() * totalWeight;
            double currentWeight = 0;
            
            for (CrateItem item : items) {
                currentWeight += item.getChance();
                if (randomValue <= currentWeight) {
                    return item;
                }
            }
            
            return items.get(items.size() - 1);
        }
    }
    
    public static class CrateItem {
        private String type;
        private ItemStack item;
        private int coins;
        private int exp;
        private List<String> commands;
        private double chance;
        private CrateRarity rarity;
        
        public CrateItem(String type, ItemStack item, int coins, int exp, 
                        List<String> commands, double chance, CrateRarity rarity) {
            this.type = type;
            this.item = item;
            this.coins = coins;
            this.exp = exp;
            this.commands = commands != null ? commands : new ArrayList<>();
            this.chance = chance;
            this.rarity = rarity;
        }
        
        public String getType() { return type; }
        public ItemStack getItem() { return item; }
        public int getCoins() { return coins; }
        public int getExp() { return exp; }
        public List<String> getCommands() { return commands; }
        public double getChance() { return chance; }
        public CrateRarity getRarity() { return rarity; }
    }
    
    public enum CrateRarity {
        COMMON("&7Comum", ChatColor.GRAY),
        RARE("&9Raro", ChatColor.BLUE),
        EPIC("&5Épico", ChatColor.DARK_PURPLE),
        LEGENDARY("&6Lendário", ChatColor.GOLD);
        
        private String displayName;
        private ChatColor color;
        
        CrateRarity(String displayName, ChatColor color) {
            this.displayName = displayName;
            this.color = color;
        }
        
        public String getDisplayName() { return displayName; }
        public ChatColor getColor() { return color; }
    }
    
    public void loadCrates() {
        FileConfiguration config = Main.getPlugin().getConfig();
        crates.clear();
        
        if (!config.contains("crates.list")) {
            createDefaultCrates();
            return;
        }
        
        for (String key : config.getConfigurationSection("crates.list").getKeys(false)) {
            String path = "crates.list." + key;
            String name = config.getString(path + ".name", "Caixa");
            String displayName = config.getString(path + ".display-name", "&7Caixa");
            String iconStr = config.getString(path + ".icon", "CHEST");
            Material icon = Material.valueOf(iconStr.toUpperCase());
            String rarityStr = config.getString(path + ".rarity", "COMMON");
            CrateRarity rarity = CrateRarity.valueOf(rarityStr.toUpperCase());
            
            Crate crate = new Crate(key, name, displayName, icon, rarity);
            
            if (config.contains(path + ".items")) {
                for (String itemKey : config.getConfigurationSection(path + ".items").getKeys(false)) {
                    String itemPath = path + ".items." + itemKey;
                    String type = config.getString(itemPath + ".type", "ITEM");
                    String materialStr = config.getString(itemPath + ".material", "DIAMOND");
                    Material material = Material.valueOf(materialStr.toUpperCase());
                    int amount = config.getInt(itemPath + ".amount", 1);
                    ItemStack item = new ItemStack(material, amount);
                    
                    int coins = config.getInt(itemPath + ".coins", 0);
                    int exp = config.getInt(itemPath + ".exp", 0);
                    List<String> commands = config.getStringList(itemPath + ".commands");
                    double chance = config.getDouble(itemPath + ".chance", 1.0);
                    String itemRarityStr = config.getString(itemPath + ".rarity", "COMMON");
                    CrateRarity itemRarity = CrateRarity.valueOf(itemRarityStr.toUpperCase());
                    
                    crate.addItem(new CrateItem(type, item, coins, exp, commands, chance, itemRarity));
                }
            }
            
            crates.put(key, crate);
        }
    }
    
    private void createDefaultCrates() {
        FileConfiguration config = Main.getPlugin().getConfig();
        
        config.set("crates.list.common.name", "Caixa Comum");
        config.set("crates.list.common.display-name", "&7Caixa Comum");
        config.set("crates.list.common.icon", "CHEST");
        config.set("crates.list.common.rarity", "COMMON");
        
        config.set("crates.list.common.items.coins_50.type", "COINS");
        config.set("crates.list.common.items.coins_50.coins", 50);
        config.set("crates.list.common.items.coins_50.chance", 30.0);
        config.set("crates.list.common.items.coins_50.rarity", "COMMON");
        
        config.set("crates.list.common.items.coins_100.type", "COINS");
        config.set("crates.list.common.items.coins_100.coins", 100);
        config.set("crates.list.common.items.coins_100.chance", 20.0);
        config.set("crates.list.common.items.coins_100.rarity", "COMMON");
        
        config.set("crates.list.rare.name", "Caixa Rara");
        config.set("crates.list.rare.display-name", "&9Caixa Rara");
        config.set("crates.list.rare.icon", "ENDER_CHEST");
        config.set("crates.list.rare.rarity", "RARE");
        
        Main.getPlugin().saveConfig();
        loadCrates();
    }
    
    public void giveCrate(Player player, String crateId, int amount) {
        UUID uuid = player.getUniqueId();
        if (!playerCrates.containsKey(uuid)) {
            playerCrates.put(uuid, new HashMap<>());
        }
        
        int current = playerCrates.get(uuid).getOrDefault(crateId, 0);
        playerCrates.get(uuid).put(crateId, current + amount);
        
        Crate crate = crates.get(crateId);
        if (crate != null) {
            String message = Main.getPlugin().getConfig().getString("crates.received", 
                "&aVocê recebeu &e{amount}x {crate}&a!");
            message = message.replace("{amount}", String.valueOf(amount))
                            .replace("{crate}", crate.getDisplayName());
            player.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
        }
    }
    
    public void openCrate(Player player, String crateId) {
        UUID uuid = player.getUniqueId();
        if (!playerCrates.containsKey(uuid)) {
            return;
        }
        
        int amount = playerCrates.get(uuid).getOrDefault(crateId, 0);
        if (amount <= 0) {
            String message = Main.getPlugin().getConfig().getString("crates.no-crate", 
                "&cVocê não tem esta caixa!");
            player.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
            return;
        }
        
        Crate crate = crates.get(crateId);
        if (crate == null) {
            return;
        }
        
        playerCrates.get(uuid).put(crateId, amount - 1);
        if (amount - 1 == 0) {
            playerCrates.get(uuid).remove(crateId);
        }
        
        CrateItem reward = crate.rollItem();
        if (reward == null) {
            return;
        }
        
        giveReward(player, reward);
        
        String message = Main.getPlugin().getConfig().getString("crates.opened", 
            "&aVocê abriu {crate} e recebeu: &e{reward}");
        String rewardText = formatReward(reward);
        message = message.replace("{crate}", crate.getDisplayName())
                        .replace("{reward}", rewardText);
        player.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
    }
    
    private void giveReward(Player player, CrateItem reward) {
        if (reward.getCoins() > 0) {
            StatsAPI.getInstance().addCoins(player, reward.getCoins());
        }
        
        if (reward.getExp() > 0) {
            player.giveExp(reward.getExp());
        }
        
        if (reward.getItem() != null && reward.getType().equals("ITEM")) {
            player.getInventory().addItem(reward.getItem());
        }
        
        for (String command : reward.getCommands()) {
            String cmd = command.replace("{player}", player.getName());
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), cmd);
        }
    }
    
    private String formatReward(CrateItem reward) {
        if (reward.getCoins() > 0) {
            return "&a" + reward.getCoins() + " coins";
        }
        if (reward.getExp() > 0) {
            return "&e" + reward.getExp() + " XP";
        }
        if (reward.getItem() != null) {
            return reward.getItem().getType().name();
        }
        return "&7Recompensa";
    }
    
    public int getCrateAmount(Player player, String crateId) {
        UUID uuid = player.getUniqueId();
        if (!playerCrates.containsKey(uuid)) {
            return 0;
        }
        return playerCrates.get(uuid).getOrDefault(crateId, 0);
    }
    
    public Map<String, Integer> getPlayerCrates(Player player) {
        UUID uuid = player.getUniqueId();
        if (!playerCrates.containsKey(uuid)) {
            return new HashMap<>();
        }
        return new HashMap<>(playerCrates.get(uuid));
    }
    
    public List<Crate> getAllCrates() {
        return new ArrayList<>(crates.values());
    }
    
    public Crate getCrate(String id) {
        return crates.get(id);
    }
}

