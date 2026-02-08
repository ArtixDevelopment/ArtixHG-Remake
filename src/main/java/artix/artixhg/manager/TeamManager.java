package artix.artixhg.manager;

import artix.artixhg.api.PlayerAPI;
import artix.artixhg.api.StatsAPI;
import artix.artixhg.principal.Main;
import artix.artixhg.principal.StateEnum;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.*;

public class TeamManager {
    private static TeamManager instance = new TeamManager();
    private Map<UUID, Team> playerTeams = new HashMap<>();
    private Map<String, Team> teams = new HashMap<>();
    private boolean enabled = false;
    
    public static TeamManager getInstance() {
        return instance;
    }
    
    public static class Team {
        private String id;
        private UUID leader;
        private Set<UUID> members = new HashSet<>();
        private int kills = 0;
        private int sharedKills = 0;
        private boolean alive = true;
        
        public Team(String id, UUID leader) {
            this.id = id;
            this.leader = leader;
            this.members.add(leader);
        }
        
        public String getId() { return id; }
        public UUID getLeader() { return leader; }
        public Set<UUID> getMembers() { return new HashSet<>(members); }
        public int getKills() { return kills; }
        public int getSharedKills() { return sharedKills; }
        public boolean isAlive() { return alive; }
        
        public void addMember(UUID member) {
            members.add(member);
        }
        
        public void removeMember(UUID member) {
            members.remove(member);
            if (members.isEmpty()) {
                alive = false;
            } else if (leader.equals(member) && !members.isEmpty()) {
                leader = members.iterator().next();
            }
        }
        
        public void addKill() {
            kills++;
            sharedKills++;
        }
        
        public boolean hasMember(UUID member) {
            return members.contains(member);
        }
        
        public List<Player> getOnlineMembers() {
            List<Player> online = new ArrayList<>();
            for (UUID uuid : members) {
                Player p = Bukkit.getPlayer(uuid);
                if (p != null && p.isOnline()) {
                    online.add(p);
                }
            }
            return online;
        }
        
        public void setAlive(boolean alive) {
            this.alive = alive;
        }
    }
    
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        if (!enabled) {
            clearAllTeams();
        }
    }
    
    public boolean isEnabled() {
        return enabled;
    }
    
    /**
     * Cria times a partir de uma lista (ex.: fila dupla/trio/quarteto).
     * teamSize 1 = não habilita times; 2+ = divide jogadores em grupos de N.
     */
    public void createTeamsFromList(List<Player> players, int teamSize) {
        clearAllTeams();
        if (players == null || players.isEmpty() || teamSize <= 1) {
            setEnabled(false);
            return;
        }
        setEnabled(true);
        for (int i = 0; i < players.size(); i += teamSize) {
            int end = Math.min(i + teamSize, players.size());
            List<Player> group = players.subList(i, end);
            if (group.isEmpty()) continue;
            Player leader = group.get(0);
            String teamId = UUID.randomUUID().toString().substring(0, 8);
            Team team = new Team(teamId, leader.getUniqueId());
            teams.put(teamId, team);
            playerTeams.put(leader.getUniqueId(), team);
            for (int j = 1; j < group.size(); j++) {
                Player member = group.get(j);
                if (member != null && !leader.getUniqueId().equals(member.getUniqueId())) {
                    team.addMember(member.getUniqueId());
                    playerTeams.put(member.getUniqueId(), team);
                }
            }
        }
    }

    public Team createTeam(Player leader, Player member) {
        if (!enabled || Main.state != StateEnum.STARTING) {
            return null;
        }
        
        if (leader == null || member == null || leader.equals(member)) {
            return null;
        }
        
        if (hasTeam(leader) || hasTeam(member)) {
            return null;
        }
        
        String teamId = UUID.randomUUID().toString().substring(0, 8);
        Team team = new Team(teamId, leader.getUniqueId());
        team.addMember(member.getUniqueId());
        
        teams.put(teamId, team);
        playerTeams.put(leader.getUniqueId(), team);
        playerTeams.put(member.getUniqueId(), team);
        
        String message = Main.getPlugin().getConfig().getString("teams.created", 
            "&aVocê formou uma equipe com &e{member}&a!");
        message = message.replace("{member}", member.getName());
        leader.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
        
        message = Main.getPlugin().getConfig().getString("teams.joined", 
            "&aVocê entrou na equipe de &e{leader}&a!");
        message = message.replace("{leader}", leader.getName());
        member.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
        
        return team;
    }
    
    public boolean hasTeam(Player player) {
        return playerTeams.containsKey(player.getUniqueId());
    }
    
    public Team getTeam(Player player) {
        return playerTeams.get(player.getUniqueId());
    }
    
    public Team getTeamByLeader(Player leader) {
        Team team = getTeam(leader);
        if (team != null && team.getLeader().equals(leader.getUniqueId())) {
            return team;
        }
        return null;
    }
    
    public void leaveTeam(Player player) {
        Team team = getTeam(player);
        if (team == null) return;
        
        team.removeMember(player.getUniqueId());
        playerTeams.remove(player.getUniqueId());
        
        if (team.getMembers().isEmpty()) {
            teams.remove(team.getId());
        } else {
            for (UUID member : team.getMembers()) {
                Player p = Bukkit.getPlayer(member);
                if (p != null && p.isOnline()) {
                    String message = Main.getPlugin().getConfig().getString("teams.member-left", 
                        "&c{player} saiu da equipe!");
                    message = message.replace("{player}", player.getName());
                    p.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
                }
            }
        }
    }
    
    public void onPlayerKill(Player killer, Player victim) {
        if (!enabled) return;
        
        Team killerTeam = getTeam(killer);
        Team victimTeam = getTeam(victim);
        
        if (killerTeam != null) {
            killerTeam.addKill();
            int coinsPerKill = Main.getPlugin().getConfig().getInt("teams.rewards.kill.coins", 3);
            int expPerKill = Main.getPlugin().getConfig().getInt("teams.rewards.kill.exp", 3);
            
            for (UUID member : killerTeam.getMembers()) {
                Player p = Bukkit.getPlayer(member);
                if (p != null && p.isOnline()) {
                    StatsAPI.getInstance().addCoins(p, coinsPerKill);
                    if (expPerKill > 0) {
                        p.giveExp(expPerKill);
                    }
                }
            }
        }
        
        if (victimTeam != null) {
            victimTeam.removeMember(victim.getUniqueId());
            playerTeams.remove(victim.getUniqueId());
            
            if (victimTeam.getMembers().isEmpty()) {
                victimTeam.setAlive(false);
                teams.remove(victimTeam.getId());
            } else {
                for (UUID member : victimTeam.getMembers()) {
                    Player p = Bukkit.getPlayer(member);
                    if (p != null && p.isOnline()) {
                        String message = Main.getPlugin().getConfig().getString("teams.member-died", 
                            "&c{member} foi eliminado da equipe!");
                        message = message.replace("{member}", victim.getName());
                        p.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
                    }
                }
            }
        }
    }
    
    public void onPlayerQuit(Player player) {
        if (!enabled) return;
        
        Team team = getTeam(player);
        if (team == null) return;
        
        team.removeMember(player.getUniqueId());
        playerTeams.remove(player.getUniqueId());
        
        if (team.getMembers().isEmpty()) {
            teams.remove(team.getId());
        }
    }
    
    public void checkTeamWin() {
        if (!enabled || Main.state != StateEnum.GAME) {
            return;
        }
        
        List<Team> aliveTeams = new ArrayList<>();
        for (Team team : teams.values()) {
            boolean hasAliveMember = false;
            for (UUID member : team.getMembers()) {
                Player p = Bukkit.getPlayer(member);
                if (p != null && p.isOnline() && !p.isDead() && 
                    PlayerAPI.getInstance().hasPlayer(p)) {
                    hasAliveMember = true;
                    break;
                }
            }
            if (hasAliveMember) {
                aliveTeams.add(team);
            } else {
                team.setAlive(false);
            }
        }
        
        if (aliveTeams.size() == 1) {
            Team winnerTeam = aliveTeams.get(0);
            List<Player> winners = winnerTeam.getOnlineMembers();
            
            if (!winners.isEmpty()) {
                int coinsPerWin = Main.getPlugin().getConfig().getInt("teams.rewards.win.coins", 50);
                int expPerWin = Main.getPlugin().getConfig().getInt("teams.rewards.win.exp", 25);
                
                for (Player winner : winners) {
                    StatsAPI.getInstance().addWins(winner, 1);
                    StatsAPI.getInstance().addCoins(winner, coinsPerWin);
                    if (expPerWin > 0) {
                        winner.giveExp(expPerWin);
                    }
                }
                
                String message = Main.getPlugin().getConfig().getString("teams.win-message", 
                    "&a&lEQUIPE VENCEDORA: &e{members}");
                StringBuilder membersList = new StringBuilder();
                for (int i = 0; i < winners.size(); i++) {
                    if (i > 0) membersList.append(" &7e ");
                    membersList.append("&a").append(winners.get(i).getName());
                }
                message = message.replace("{members}", membersList.toString());
                Bukkit.broadcastMessage(ChatColor.translateAlternateColorCodes('&', message));
            }
        }
    }
    
    public void clearAllTeams() {
        playerTeams.clear();
        teams.clear();
    }
    
    public List<Team> getAllTeams() {
        return new ArrayList<>(teams.values());
    }
    
    public void sendTeamMessage(Player sender, String message) {
        Team team = getTeam(sender);
        if (team == null) return;
        
        String format = Main.getPlugin().getConfig().getString("teams.chat-format", 
            "&7[&bEquipe&7] &f{player}&7: &f{message}");
        format = format.replace("{player}", sender.getName())
                      .replace("{message}", message);
        
        for (UUID member : team.getMembers()) {
            Player p = Bukkit.getPlayer(member);
            if (p != null && p.isOnline()) {
                p.sendMessage(ChatColor.translateAlternateColorCodes('&', format));
            }
        }
    }
}

