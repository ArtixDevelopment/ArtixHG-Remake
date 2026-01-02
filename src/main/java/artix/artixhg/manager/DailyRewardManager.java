package artix.artixhg.manager;

import artix.artixhg.api.StatsAPI;
import artix.artixhg.principal.Main;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.util.*;

public class DailyRewardManager {
    private static DailyRewardManager instance = new DailyRewardManager();
    private Map<UUID, DailyRewardData> playerData = new HashMap<>();
    private long lastReset = System.currentTimeMillis();
    
    public static DailyRewardManager getInstance() {
        return instance;
    }
    
    public static class DailyRewardData {
        private int currentDay;
        private long lastClaim;
        private int streak;
        private boolean claimedToday;
        
        public DailyRewardData() {
            this.currentDay = 1;
            this.lastClaim = 0;
            this.streak = 0;
            this.claimedToday = false;
        }
        
        public int getCurrentDay() { return currentDay; }
        public long getLastClaim() { return lastClaim; }
        public int getStreak() { return streak; }
        public boolean isClaimedToday() { return claimedToday; }
        
        public void setCurrentDay(int day) { this.currentDay = day; }
        public void setLastClaim(long time) { this.lastClaim = time; }
        public void setStreak(int streak) { this.streak = streak; }
        public void setClaimedToday(boolean claimed) { this.claimedToday = claimed; }
    }
    
    public void checkReset() {
        long resetInterval = 86400000; // 24 horas
        if (System.currentTimeMillis() - lastReset >= resetInterval) {
            resetDailyRewards();
            lastReset = System.currentTimeMillis();
        }
    }
    
    private void resetDailyRewards() {
        for (DailyRewardData data : playerData.values()) {
            data.setClaimedToday(false);
        }
    }
    
    public boolean canClaim(Player player) {
        UUID uuid = player.getUniqueId();
        DailyRewardData data = getOrCreateData(uuid);
        
        if (data.isClaimedToday()) {
            return false;
        }
        
        long timeSinceLastClaim = System.currentTimeMillis() - data.getLastClaim();
        long resetInterval = 86400000; // 24 horas
        
        if (timeSinceLastClaim >= resetInterval) {
            if (timeSinceLastClaim >= resetInterval * 2) {
                data.setStreak(0);
                data.setCurrentDay(1);
            } else {
                data.setStreak(data.getStreak() + 1);
                if (data.getCurrentDay() < getMaxDays()) {
                    data.setCurrentDay(data.getCurrentDay() + 1);
                }
            }
            return true;
        }
        
        return false;
    }
    
    public void claimReward(Player player) {
        UUID uuid = player.getUniqueId();
        DailyRewardData data = getOrCreateData(uuid);
        
        if (!canClaim(player)) {
            String message = Main.getPlugin().getConfig().getString("daily-rewards.already-claimed", 
                "&cVocê já reivindicou sua recompensa diária hoje!");
            player.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
            return;
        }
        
        FileConfiguration config = Main.getPlugin().getConfig();
        int day = data.getCurrentDay();
        String path = "daily-rewards.rewards.day-" + day;
        
        int coins = config.getInt(path + ".coins", 50);
        int exp = config.getInt(path + ".exp", 10);
        List<String> commands = config.getStringList(path + ".commands");
        
        StatsAPI.getInstance().addCoins(player, coins);
        if (exp > 0) {
            player.giveExp(exp);
        }
        
        for (String command : commands) {
            String cmd = command.replace("{player}", player.getName());
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), cmd);
        }
        
        data.setLastClaim(System.currentTimeMillis());
        data.setClaimedToday(true);
        
        String message = config.getString("daily-rewards.claimed", 
            "&a&lRECOMPENSA DIÁRIA RECEBIDA!\n" +
            "&7Dia: &e{day}\n" +
            "&7Sequência: &e{streak} dias\n" +
            "&aRecompensa: &e{coins} coins");
        message = message.replace("{day}", String.valueOf(day))
                        .replace("{streak}", String.valueOf(data.getStreak()))
                        .replace("{coins}", String.valueOf(coins));
        player.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
    }
    
    public DailyRewardData getOrCreateData(UUID uuid) {
        if (!playerData.containsKey(uuid)) {
            playerData.put(uuid, new DailyRewardData());
        }
        return playerData.get(uuid);
    }
    
    public DailyRewardData getData(Player player) {
        return getOrCreateData(player.getUniqueId());
    }
    
    public int getMaxDays() {
        return Main.getPlugin().getConfig().getInt("daily-rewards.max-days", 7);
    }
    
    public void createDefaultRewards() {
        FileConfiguration config = Main.getPlugin().getConfig();
        
        for (int i = 1; i <= 7; i++) {
            String path = "daily-rewards.rewards.day-" + i;
            config.set(path + ".coins", 50 * i);
            config.set(path + ".exp", 10 * i);
            config.set(path + ".commands", new ArrayList<>());
        }
        
        Main.getPlugin().saveConfig();
    }
}

