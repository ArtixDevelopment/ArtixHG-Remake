package artix.artixhg.manager;

import artix.artixhg.api.AdvancedStatsAPI;
import artix.artixhg.api.PlayerAPI;
import artix.artixhg.api.StatsAPI;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.*;

public class MatchmakingManager {
    private static MatchmakingManager instance = new MatchmakingManager();
    private Map<UUID, Integer> playerMMR = new HashMap<>();
    private Map<UUID, Integer> playerSkill = new HashMap<>();
    private boolean enabled = false;
    private int mmrRange = 200;
    
    public static MatchmakingManager getInstance() {
        return instance;
    }
    
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
    
    public boolean isEnabled() {
        return enabled;
    }
    
    public int getMMR(Player player) {
        UUID uuid = player.getUniqueId();
        if (!playerMMR.containsKey(uuid)) {
            calculateMMR(player);
        }
        return playerMMR.get(uuid);
    }
    
    public void calculateMMR(Player player) {
        UUID uuid = player.getUniqueId();
        StatsAPI stats = StatsAPI.getInstance();
        AdvancedStatsAPI advancedStats = AdvancedStatsAPI.getInstance();
        
        int kills = stats.getKills(player);
        int wins = stats.getWins(player);
        int deaths = stats.getDeaths(player);
        double kdr = deaths > 0 ? (double) kills / deaths : kills;
        double winRate = advancedStats.getWinRate(player);
        
        int baseMMR = 1000;
        int mmr = baseMMR;
        
        mmr += kills * 5;
        mmr += wins * 50;
        mmr += (int) (kdr * 20);
        mmr += (int) (winRate * 10);
        
        playerMMR.put(uuid, Math.max(0, mmr));
    }
    
    public void updateMMR(Player player, boolean won, int kills, int deaths) {
        UUID uuid = player.getUniqueId();
        int currentMMR = getMMR(player);
        
        int mmrChange = 0;
        if (won) {
            mmrChange = 30 + (kills * 5) - (deaths * 3);
        } else {
            mmrChange = -20 + (kills * 3) - (deaths * 5);
        }
        
        int newMMR = Math.max(0, currentMMR + mmrChange);
        playerMMR.put(uuid, newMMR);
    }
    
    public List<Player> findBalancedMatch(Player player) {
        if (!enabled) {
            return new ArrayList<>(Bukkit.getOnlinePlayers());
        }
        
        int playerMMR = getMMR(player);
        List<Player> candidates = new ArrayList<>();
        
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (p.equals(player)) continue;
            if (!PlayerAPI.getInstance().hasPlayer(p)) continue;
            
            int otherMMR = getMMR(p);
            if (Math.abs(playerMMR - otherMMR) <= mmrRange) {
                candidates.add(p);
            }
        }
        
        if (candidates.isEmpty()) {
            return new ArrayList<>(Bukkit.getOnlinePlayers());
        }
        
        candidates.sort((p1, p2) -> {
            int mmr1 = getMMR(p1);
            int mmr2 = getMMR(p2);
            return Integer.compare(Math.abs(playerMMR - mmr1), Math.abs(playerMMR - mmr2));
        });
        
        return candidates;
    }
    
    public int getSkillLevel(Player player) {
        UUID uuid = player.getUniqueId();
        if (!playerSkill.containsKey(uuid)) {
            calculateSkillLevel(player);
        }
        return playerSkill.get(uuid);
    }
    
    public void calculateSkillLevel(Player player) {
        int mmr = getMMR(player);
        int skillLevel;
        
        if (mmr < 500) {
            skillLevel = 1; // Bronze
        } else if (mmr < 1000) {
            skillLevel = 2; // Silver
        } else if (mmr < 1500) {
            skillLevel = 3; // Gold
        } else if (mmr < 2000) {
            skillLevel = 4; // Platinum
        } else if (mmr < 2500) {
            skillLevel = 5; // Diamond
        } else if (mmr < 3000) {
            skillLevel = 6; // Master
        } else {
            skillLevel = 7; // Grandmaster
        }
        
        playerSkill.put(player.getUniqueId(), skillLevel);
    }
    
    public String getSkillName(int level) {
        switch (level) {
            case 1: return "Bronze";
            case 2: return "Silver";
            case 3: return "Gold";
            case 4: return "Platinum";
            case 5: return "Diamond";
            case 6: return "Master";
            case 7: return "Grandmaster";
            default: return "Unranked";
        }
    }

    /** Retorna o nome da liga do jogador em português (para placeholders e API). */
    public String getLeague(Player player) {
        if (player == null) return "Unranked";
        int level = getSkillLevel(player);
        switch (level) {
            case 1: return "Bronze";
            case 2: return "Prata";
            case 3: return "Ouro";
            case 4: return "Platina";
            case 5: return "Diamante";
            case 6: return "Mestre";
            case 7: return "Grão-Mestre";
            default: return "Unranked";
        }
    }
}

