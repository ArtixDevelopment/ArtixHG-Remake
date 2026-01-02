package artix.artixhg.manager;

import artix.artixhg.api.StatsAPI;
import artix.artixhg.principal.Main;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.util.*;

public class DailyChallengeManager {
    private static DailyChallengeManager instance = new DailyChallengeManager();
    private Map<UUID, Map<String, Integer>> playerProgress = new HashMap<>();
    private Map<UUID, Set<String>> completedChallenges = new HashMap<>();
    private Map<String, Challenge> challenges = new HashMap<>();
    private long lastReset = System.currentTimeMillis();
    
    public static DailyChallengeManager getInstance() {
        return instance;
    }
    
    public static class Challenge {
        private String id;
        private String name;
        private String description;
        private ChallengeType type;
        private int target;
        private int rewardCoins;
        private int rewardExp;
        private List<String> rewardCommands;
        
        public Challenge(String id, String name, String description, ChallengeType type, 
                        int target, int rewardCoins, int rewardExp, List<String> rewardCommands) {
            this.id = id;
            this.name = name;
            this.description = description;
            this.type = type;
            this.target = target;
            this.rewardCoins = rewardCoins;
            this.rewardExp = rewardExp;
            this.rewardCommands = rewardCommands != null ? rewardCommands : new ArrayList<>();
        }
        
        public String getId() { return id; }
        public String getName() { return name; }
        public String getDescription() { return description; }
        public ChallengeType getType() { return type; }
        public int getTarget() { return target; }
        public int getRewardCoins() { return rewardCoins; }
        public int getRewardExp() { return rewardExp; }
        public List<String> getRewardCommands() { return rewardCommands; }
    }
    
    public enum ChallengeType {
        KILLS,
        WINS,
        SURVIVE_TIME,
        DAMAGE_DEALT,
        ITEMS_COLLECTED,
        CHEST_OPENED,
        DISTANCE_TRAVELED,
        KIT_USED
    }
    
    public void loadChallenges() {
        FileConfiguration config = Main.getPlugin().getConfig();
        challenges.clear();
        
        if (!config.contains("daily-challenges.challenges")) {
            createDefaultChallenges();
            return;
        }
        
        for (String key : config.getConfigurationSection("daily-challenges.challenges").getKeys(false)) {
            String path = "daily-challenges.challenges." + key;
            String name = config.getString(path + ".name", "Desafio");
            String description = config.getString(path + ".description", "");
            String typeStr = config.getString(path + ".type", "KILLS");
            ChallengeType type = ChallengeType.valueOf(typeStr.toUpperCase());
            int target = config.getInt(path + ".target", 1);
            int coins = config.getInt(path + ".reward.coins", 50);
            int exp = config.getInt(path + ".reward.exp", 10);
            List<String> commands = config.getStringList(path + ".reward.commands");
            
            challenges.put(key, new Challenge(key, name, description, type, target, coins, exp, commands));
        }
    }
    
    private void createDefaultChallenges() {
        FileConfiguration config = Main.getPlugin().getConfig();
        config.set("daily-challenges.challenges.kill_3.name", "Caçador");
        config.set("daily-challenges.challenges.kill_3.description", "Mate 3 jogadores");
        config.set("daily-challenges.challenges.kill_3.type", "KILLS");
        config.set("daily-challenges.challenges.kill_3.target", 3);
        config.set("daily-challenges.challenges.kill_3.reward.coins", 100);
        config.set("daily-challenges.challenges.kill_3.reward.exp", 20);
        
        config.set("daily-challenges.challenges.win_1.name", "Vencedor");
        config.set("daily-challenges.challenges.win_1.description", "Ganhe 1 partida");
        config.set("daily-challenges.challenges.win_1.type", "WINS");
        config.set("daily-challenges.challenges.win_1.target", 1);
        config.set("daily-challenges.challenges.win_1.reward.coins", 200);
        config.set("daily-challenges.challenges.win_1.reward.exp", 50);
        
        config.set("daily-challenges.challenges.survive_10.name", "Sobrevivente");
        config.set("daily-challenges.challenges.survive_10.description", "Sobreviva 10 minutos");
        config.set("daily-challenges.challenges.survive_10.type", "SURVIVE_TIME");
        config.set("daily-challenges.challenges.survive_10.target", 600);
        config.set("daily-challenges.challenges.survive_10.reward.coins", 150);
        config.set("daily-challenges.challenges.survive_10.reward.exp", 30);
        
        Main.getPlugin().saveConfig();
        loadChallenges();
    }
    
    public void checkReset() {
        long resetInterval = Main.getPlugin().getConfig().getLong("daily-challenges.reset-interval", 86400000);
        if (System.currentTimeMillis() - lastReset >= resetInterval) {
            resetAllChallenges();
            lastReset = System.currentTimeMillis();
        }
    }
    
    public void resetAllChallenges() {
        playerProgress.clear();
        completedChallenges.clear();
        Bukkit.broadcastMessage(ChatColor.translateAlternateColorCodes('&', 
            Main.getPlugin().getConfig().getString("daily-challenges.reset-message", 
            "&a&lDESAFIOS DIÁRIOS RESETADOS! &7Use /desafios para ver os novos desafios!")));
    }
    
    public void progressChallenge(Player player, ChallengeType type, int amount) {
        for (Challenge challenge : challenges.values()) {
            if (challenge.getType() != type) continue;
            if (isCompleted(player, challenge.getId())) continue;
            
            int current = getProgress(player, challenge.getId());
            int newProgress = Math.min(current + amount, challenge.getTarget());
            
            setProgress(player, challenge.getId(), newProgress);
            
            if (newProgress >= challenge.getTarget()) {
                completeChallenge(player, challenge);
            }
        }
    }
    
    public void setProgress(Player player, String challengeId, int progress) {
        UUID uuid = player.getUniqueId();
        if (!playerProgress.containsKey(uuid)) {
            playerProgress.put(uuid, new HashMap<>());
        }
        playerProgress.get(uuid).put(challengeId, progress);
    }
    
    public int getProgress(Player player, String challengeId) {
        UUID uuid = player.getUniqueId();
        if (!playerProgress.containsKey(uuid)) {
            return 0;
        }
        return playerProgress.get(uuid).getOrDefault(challengeId, 0);
    }
    
    public boolean isCompleted(Player player, String challengeId) {
        UUID uuid = player.getUniqueId();
        if (!completedChallenges.containsKey(uuid)) {
            return false;
        }
        return completedChallenges.get(uuid).contains(challengeId);
    }
    
    public void completeChallenge(Player player, Challenge challenge) {
        UUID uuid = player.getUniqueId();
        if (!completedChallenges.containsKey(uuid)) {
            completedChallenges.put(uuid, new HashSet<>());
        }
        completedChallenges.get(uuid).add(challenge.getId());
        
        StatsAPI.getInstance().addCoins(player, challenge.getRewardCoins());
        if (challenge.getRewardExp() > 0) {
            player.giveExp(challenge.getRewardExp());
        }
        
        for (String command : challenge.getRewardCommands()) {
            String cmd = command.replace("{player}", player.getName());
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), cmd);
        }
        
        String message = Main.getPlugin().getConfig().getString("daily-challenges.completed", 
            "&a&lDESAFIO COMPLETO! &e{challenge} &7- Recompensa: &a{coins} coins");
        message = message.replace("{challenge}", challenge.getName())
                        .replace("{coins}", String.valueOf(challenge.getRewardCoins()));
        player.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
    }
    
    public List<Challenge> getActiveChallenges() {
        return new ArrayList<>(challenges.values());
    }
    
    public Map<String, Integer> getPlayerChallenges(Player player) {
        UUID uuid = player.getUniqueId();
        if (!playerProgress.containsKey(uuid)) {
            return new HashMap<>();
        }
        return new HashMap<>(playerProgress.get(uuid));
    }
    
    public Set<String> getCompletedChallenges(Player player) {
        UUID uuid = player.getUniqueId();
        if (!completedChallenges.containsKey(uuid)) {
            return new HashSet<>();
        }
        return new HashSet<>(completedChallenges.get(uuid));
    }
}

