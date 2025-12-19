package artix.artixhg.manager;

import artix.artixhg.api.StatsAPI;
import artix.artixhg.principal.Main;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.*;

public class BountyManager {
    private static BountyManager instance = new BountyManager();
    private Map<UUID, Integer> bounties = new HashMap<>(); // UUID do alvo -> Quantia da recompensa
    private Map<UUID, UUID> bountyPlacers = new HashMap<>(); // UUID do alvo -> UUID de quem colocou
    private Map<UUID, List<String>> bountyHistory = new HashMap<>(); // UUID do alvo -> Histórico de bounties
    
    public static BountyManager getInstance() {
        return instance;
    }
    
    public class Bounty {
        private UUID target;
        private UUID placer;
        private int amount;
        private long timestamp;
        
        public Bounty(UUID target, UUID placer, int amount) {
            this.target = target;
            this.placer = placer;
            this.amount = amount;
            this.timestamp = System.currentTimeMillis();
        }
        
        public UUID getTarget() { return target; }
        public UUID getPlacer() { return placer; }
        public int getAmount() { return amount; }
        public long getTimestamp() { return timestamp; }
    }
    
    // Colocar recompensa em um jogador
    public boolean placeBounty(Player placer, Player target, int amount) {
        if (placer == null || target == null) {
            return false;
        }
        
        if (amount <= 0) {
            return false;
        }
        
        // Verificar se o jogador tem coins suficientes
        int playerCoins = StatsAPI.getInstance().getCoins(placer);
        if (playerCoins < amount) {
            return false;
        }
        
        UUID targetUuid = target.getUniqueId();
        UUID placerUuid = placer.getUniqueId();
        
        // Remover coins do jogador que está colocando a recompensa
        StatsAPI.getInstance().removeCoins(placer, amount);
        
        // Adicionar ou atualizar recompensa
        int currentBounty = bounties.getOrDefault(targetUuid, 0);
        bounties.put(targetUuid, currentBounty + amount);
        bountyPlacers.put(targetUuid, placerUuid);
        
        // Adicionar ao histórico
        List<String> history = bountyHistory.getOrDefault(targetUuid, new ArrayList<>());
        history.add(placer.getName() + " colocou " + amount + " coins em " + target.getName());
        bountyHistory.put(targetUuid, history);
        
        // Anunciar
        String message = Main.getPlugin().getConfig().getString("bounties.place-message",
            "&c&lRECOMPENSA! &e{placer} &7colocou &a{amount} coins &7na cabeça de &c{target}!");
        message = message.replace("{placer}", placer.getName())
                        .replace("{target}", target.getName())
                        .replace("{amount}", String.valueOf(amount));
        Bukkit.broadcastMessage(org.bukkit.ChatColor.translateAlternateColorCodes('&', message));
        
        return true;
    }
    
    // Coletar recompensa ao matar o jogador
    public void claimBounty(Player killer, Player victim) {
        if (killer == null || victim == null) {
            return;
        }
        
        UUID victimUuid = victim.getUniqueId();
        
        if (!bounties.containsKey(victimUuid)) {
            return;
        }
        
        int bountyAmount = bounties.get(victimUuid);
        
        // Dar coins ao matador
        StatsAPI.getInstance().addCoins(killer, bountyAmount);
        
        // Anunciar
        String message = Main.getPlugin().getConfig().getString("bounties.claim-message",
            "&a&lRECOMPENSA COLETADA! &e{killer} &7matou &c{victim} &7e coletou &a{amount} coins!");
        message = message.replace("{killer}", killer.getName())
                        .replace("{victim}", victim.getName())
                        .replace("{amount}", String.valueOf(bountyAmount));
        Bukkit.broadcastMessage(org.bukkit.ChatColor.translateAlternateColorCodes('&', message));
        
        // Remover recompensa
        bounties.remove(victimUuid);
        bountyPlacers.remove(victimUuid);
    }
    
    // Verificar se jogador tem recompensa
    public boolean hasBounty(Player player) {
        if (player == null) {
            return false;
        }
        return bounties.containsKey(player.getUniqueId());
    }
    
    // Obter valor da recompensa
    public int getBountyAmount(Player player) {
        if (player == null) {
            return 0;
        }
        return bounties.getOrDefault(player.getUniqueId(), 0);
    }
    
    // Remover recompensa (admin)
    public void removeBounty(Player target) {
        if (target == null) {
            return;
        }
        
        UUID targetUuid = target.getUniqueId();
        int amount = bounties.getOrDefault(targetUuid, 0);
        
        if (amount > 0) {
            UUID placerUuid = bountyPlacers.get(targetUuid);
            if (placerUuid != null) {
                // Devolver coins para quem colocou
                Player placer = Bukkit.getPlayer(placerUuid);
                if (placer != null && placer.isOnline()) {
                    StatsAPI.getInstance().addCoins(placer, amount);
                }
            }
            
            bounties.remove(targetUuid);
            bountyPlacers.remove(targetUuid);
        }
    }
    
    // Listar todas as recompensas ativas
    public Map<UUID, Integer> getActiveBounties() {
        return new HashMap<>(bounties);
    }
    
    // Sistema de recompensas automáticas
    public void checkAutoBounties(Player player) {
        if (player == null) {
            return;
        }
        
        // Recompensa automática para líder do ranking
        boolean autoBountyLeader = Main.getPlugin().getConfig().getBoolean("bounties.auto.leader.enabled", false);
        if (autoBountyLeader) {
            int leaderRank = artix.artixhg.manager.LeaderboardManager.getInstance()
                .getPlayerRank(player, artix.artixhg.manager.LeaderboardManager.LeaderboardType.KILLS);
            
            if (leaderRank == 1) {
                int autoAmount = Main.getPlugin().getConfig().getInt("bounties.auto.leader.amount", 500);
                if (!hasBounty(player)) {
                    bounties.put(player.getUniqueId(), autoAmount);
                    
                    String message = Main.getPlugin().getConfig().getString("bounties.auto.leader.message",
                        "&c&lRECOMPENSA AUTOMÁTICA! &eO líder do ranking &c{player} &etem &a{amount} coins &ena cabeça!");
                    message = message.replace("{player}", player.getName())
                                    .replace("{amount}", String.valueOf(autoAmount));
                    Bukkit.broadcastMessage(org.bukkit.ChatColor.translateAlternateColorCodes('&', message));
                }
            }
        }
        
        // Recompensa automática para streak alta
        boolean autoBountyStreak = Main.getPlugin().getConfig().getBoolean("bounties.auto.streak.enabled", false);
        if (autoBountyStreak) {
            int currentStreak = artix.artixhg.api.AdvancedStatsAPI.getInstance().getCurrentKillStreak(player);
            int requiredStreak = Main.getPlugin().getConfig().getInt("bounties.auto.streak.required", 5);
            
            if (currentStreak >= requiredStreak && !hasBounty(player)) {
                int autoAmount = Main.getPlugin().getConfig().getInt("bounties.auto.streak.amount", 300);
                bounties.put(player.getUniqueId(), autoAmount);
                
                String message = Main.getPlugin().getConfig().getString("bounties.auto.streak.message",
                    "&c&lRECOMPENSA AUTOMÁTICA! &e{player} &etem uma sequência de &c{streak} kills &ee ganhou &a{amount} coins &ena cabeça!");
                message = message.replace("{player}", player.getName())
                                .replace("{streak}", String.valueOf(currentStreak))
                                .replace("{amount}", String.valueOf(autoAmount));
                Bukkit.broadcastMessage(org.bukkit.ChatColor.translateAlternateColorCodes('&', message));
            }
        }
    }
    
    // Limpar recompensas ao finalizar jogo
    public void clearAllBounties() {
        // Devolver coins para quem colocou
        for (Map.Entry<UUID, Integer> entry : bounties.entrySet()) {
            UUID targetUuid = entry.getKey();
            int amount = entry.getValue();
            UUID placerUuid = bountyPlacers.get(targetUuid);
            
            if (placerUuid != null) {
                Player placer = Bukkit.getPlayer(placerUuid);
                if (placer != null && placer.isOnline()) {
                    StatsAPI.getInstance().addCoins(placer, amount);
                }
            }
        }
        
        bounties.clear();
        bountyPlacers.clear();
    }
}

