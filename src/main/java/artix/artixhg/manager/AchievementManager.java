package artix.artixhg.manager;

import artix.artixhg.api.StatsAPI;
import artix.artixhg.principal.Main;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.util.*;

public class AchievementManager {
    private static AchievementManager instance = new AchievementManager();
    private Map<String, Achievement> achievements = new HashMap<>();
    private Map<UUID, Set<String>> playerAchievements = new HashMap<>();
    
    public static AchievementManager getInstance() {
        return instance;
    }
    
    public static class Achievement {
        private String id;
        private String name;
        private String description;
        private String icon;
        private AchievementCategory category;
        private int rewardCoins;
        private int rewardExp;
        private List<String> rewardCommands;
        private Map<String, Object> requirements;
        
        public Achievement(String id, String name, String description, String icon, 
                          AchievementCategory category, int rewardCoins, int rewardExp, 
                          List<String> rewardCommands, Map<String, Object> requirements) {
            this.id = id;
            this.name = name;
            this.description = description;
            this.icon = icon;
            this.category = category;
            this.rewardCoins = rewardCoins;
            this.rewardExp = rewardExp;
            this.rewardCommands = rewardCommands != null ? rewardCommands : new ArrayList<>();
            this.requirements = requirements != null ? requirements : new HashMap<>();
        }
        
        public String getId() { return id; }
        public String getName() { return name; }
        public String getDescription() { return description; }
        public String getIcon() { return icon; }
        public AchievementCategory getCategory() { return category; }
        public int getRewardCoins() { return rewardCoins; }
        public int getRewardExp() { return rewardExp; }
        public List<String> getRewardCommands() { return rewardCommands; }
        public Map<String, Object> getRequirements() { return requirements; }
    }
    
    public enum AchievementCategory {
        KILLS,
        WINS,
        KITS,
        ARENAS,
        STREAKS,
        SPECIAL,
        TIME,
        STATS
    }
    
    public void loadAchievements() {
        FileConfiguration config = Main.getPlugin().getConfig();
        achievements.clear();
        
        if (!config.contains("achievements.list")) {
            createDefaultAchievements();
            return;
        }
        
        for (String key : config.getConfigurationSection("achievements.list").getKeys(false)) {
            String path = "achievements.list." + key;
            String name = config.getString(path + ".name", "Conquista");
            String description = config.getString(path + ".description", "");
            String icon = config.getString(path + ".icon", "DIAMOND");
            String categoryStr = config.getString(path + ".category", "SPECIAL");
            AchievementCategory category = AchievementCategory.valueOf(categoryStr.toUpperCase());
            int coins = config.getInt(path + ".reward.coins", 100);
            int exp = config.getInt(path + ".reward.exp", 20);
            List<String> commands = config.getStringList(path + ".reward.commands");
            
            Map<String, Object> requirements = new HashMap<>();
            if (config.contains(path + ".requirements")) {
                for (String reqKey : config.getConfigurationSection(path + ".requirements").getKeys(false)) {
                    requirements.put(reqKey, config.get(path + ".requirements." + reqKey));
                }
            }
            
            achievements.put(key, new Achievement(key, name, description, icon, category, coins, exp, commands, requirements));
        }
    }
    
    private void createDefaultAchievements() {
        FileConfiguration config = Main.getPlugin().getConfig();
        
        config.set("achievements.list.first_kill.name", "Primeiro Sangue");
        config.set("achievements.list.first_kill.description", "Faça sua primeira kill");
        config.set("achievements.list.first_kill.icon", "IRON_SWORD");
        config.set("achievements.list.first_kill.category", "KILLS");
        config.set("achievements.list.first_kill.reward.coins", 50);
        config.set("achievements.list.first_kill.requirements.kills", 1);
        
        config.set("achievements.list.first_win.name", "Primeira Vitória");
        config.set("achievements.list.first_win.description", "Ganhe sua primeira partida");
        config.set("achievements.list.first_win.icon", "GOLDEN_APPLE");
        config.set("achievements.list.first_win.category", "WINS");
        config.set("achievements.list.first_win.reward.coins", 100);
        config.set("achievements.list.first_win.requirements.wins", 1);
        
        config.set("achievements.list.killer.name", "Assassino");
        config.set("achievements.list.killer.description", "Faça 100 kills");
        config.set("achievements.list.killer.icon", "DIAMOND_SWORD");
        config.set("achievements.list.killer.category", "KILLS");
        config.set("achievements.list.killer.reward.coins", 500);
        config.set("achievements.list.killer.requirements.kills", 100);
        
        config.set("achievements.list.champion.name", "Campeão");
        config.set("achievements.list.champion.description", "Ganhe 50 partidas");
        config.set("achievements.list.champion.icon", "BEACON");
        config.set("achievements.list.champion.category", "WINS");
        config.set("achievements.list.champion.reward.coins", 1000);
        config.set("achievements.list.champion.requirements.wins", 50);
        
        Main.getPlugin().saveConfig();
        loadAchievements();
    }
    
    public void checkAchievements(Player player) {
        for (Achievement achievement : achievements.values()) {
            if (hasAchievement(player, achievement.getId())) {
                continue;
            }
            
            if (checkRequirements(player, achievement)) {
                unlockAchievement(player, achievement);
            }
        }
    }
    
    private boolean checkRequirements(Player player, Achievement achievement) {
        Map<String, Object> requirements = achievement.getRequirements();
        StatsAPI stats = StatsAPI.getInstance();
        
        for (Map.Entry<String, Object> entry : requirements.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();
            
            switch (key.toLowerCase()) {
                case "kills":
                    if (stats.getKills(player) < ((Number) value).intValue()) {
                        return false;
                    }
                    break;
                case "wins":
                    if (stats.getWins(player) < ((Number) value).intValue()) {
                        return false;
                    }
                    break;
                case "deaths":
                    if (stats.getDeaths(player) < ((Number) value).intValue()) {
                        return false;
                    }
                    break;
                case "coins":
                    if (stats.getCoins(player) < ((Number) value).intValue()) {
                        return false;
                    }
                    break;
                case "rank":
                    String currentRank = stats.getRank(player);
                    String requiredRank = value.toString();
                    if (!currentRank.equalsIgnoreCase(requiredRank)) {
                        return false;
                    }
                    break;
            }
        }
        
        return true;
    }
    
    public void unlockAchievement(Player player, Achievement achievement) {
        UUID uuid = player.getUniqueId();
        if (!playerAchievements.containsKey(uuid)) {
            playerAchievements.put(uuid, new HashSet<>());
        }
        playerAchievements.get(uuid).add(achievement.getId());
        
        StatsAPI.getInstance().addCoins(player, achievement.getRewardCoins());
        if (achievement.getRewardExp() > 0) {
            player.giveExp(achievement.getRewardExp());
        }
        
        for (String command : achievement.getRewardCommands()) {
            String cmd = command.replace("{player}", player.getName());
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), cmd);
        }
        
        String message = Main.getPlugin().getConfig().getString("achievements.unlocked", 
            "&6&l═══════════════════════\n" +
            "&e&lCONQUISTA DESBLOQUEADA!\n" +
            "&6{name}\n" +
            "&7{description}\n" +
            "&aRecompensa: &e{coins} coins\n" +
            "&6&l═══════════════════════");
        message = message.replace("{name}", achievement.getName())
                        .replace("{description}", achievement.getDescription())
                        .replace("{coins}", String.valueOf(achievement.getRewardCoins()));
        
        player.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
        
        boolean broadcast = Main.getPlugin().getConfig().getBoolean("achievements.broadcast", true);
        if (broadcast) {
            String broadcastMsg = Main.getPlugin().getConfig().getString("achievements.broadcast-message", 
                "&6{player} &edesbloqueou a conquista &a{name}&e!");
            broadcastMsg = broadcastMsg.replace("{player}", player.getName())
                                       .replace("{name}", achievement.getName());
            Bukkit.broadcastMessage(ChatColor.translateAlternateColorCodes('&', broadcastMsg));
        }
    }
    
    public boolean hasAchievement(Player player, String achievementId) {
        UUID uuid = player.getUniqueId();
        if (!playerAchievements.containsKey(uuid)) {
            return false;
        }
        return playerAchievements.get(uuid).contains(achievementId);
    }
    
    public Set<String> getPlayerAchievements(Player player) {
        UUID uuid = player.getUniqueId();
        if (!playerAchievements.containsKey(uuid)) {
            return new HashSet<>();
        }
        return new HashSet<>(playerAchievements.get(uuid));
    }
    
    public List<Achievement> getAchievementsByCategory(AchievementCategory category) {
        List<Achievement> result = new ArrayList<>();
        for (Achievement achievement : achievements.values()) {
            if (achievement.getCategory() == category) {
                result.add(achievement);
            }
        }
        return result;
    }
    
    public List<Achievement> getAllAchievements() {
        return new ArrayList<>(achievements.values());
    }
    
    public Achievement getAchievement(String id) {
        return achievements.get(id);
    }
}

