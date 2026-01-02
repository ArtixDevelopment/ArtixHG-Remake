package artix.artixhg.manager;

import artix.artixhg.api.PlayerAPI;
import artix.artixhg.api.StatsAPI;
import artix.artixhg.principal.Main;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.*;

public class TournamentManager {
    private static TournamentManager instance = new TournamentManager();
    private Map<String, Tournament> tournaments = new HashMap<>();
    private Tournament activeTournament = null;
    
    public static TournamentManager getInstance() {
        return instance;
    }
    
    public static class Tournament {
        private String id;
        private String name;
        private long startTime;
        private long registrationEndTime;
        private int maxParticipants;
        private List<UUID> participants = new ArrayList<>();
        private Map<Integer, List<Match>> rounds = new HashMap<>();
        private int currentRound = 0;
        private TournamentStatus status;
        private Map<String, Object> rewards;
        
        public Tournament(String id, String name, long startTime, long registrationEndTime, 
                         int maxParticipants, Map<String, Object> rewards) {
            this.id = id;
            this.name = name;
            this.startTime = startTime;
            this.registrationEndTime = registrationEndTime;
            this.maxParticipants = maxParticipants;
            this.rewards = rewards;
            this.status = TournamentStatus.REGISTRATION;
        }
        
        public String getId() { return id; }
        public String getName() { return name; }
        public long getStartTime() { return startTime; }
        public long getRegistrationEndTime() { return registrationEndTime; }
        public int getMaxParticipants() { return maxParticipants; }
        public List<UUID> getParticipants() { return new ArrayList<>(participants); }
        public TournamentStatus getStatus() { return status; }
        public int getCurrentRound() { return currentRound; }
        public Map<String, Object> getRewards() { return rewards; }
        
        public boolean addParticipant(UUID uuid) {
            if (participants.size() >= maxParticipants) {
                return false;
            }
            if (participants.contains(uuid)) {
                return false;
            }
            participants.add(uuid);
            return true;
        }
        
        public void setStatus(TournamentStatus status) {
            this.status = status;
        }
        
        public void setCurrentRound(int round) {
            this.currentRound = round;
        }
        
        public void addMatch(int round, Match match) {
            if (!rounds.containsKey(round)) {
                rounds.put(round, new ArrayList<>());
            }
            rounds.get(round).add(match);
        }
    }
    
    public static class Match {
        private UUID player1;
        private UUID player2;
        private UUID winner;
        private MatchStatus status;
        
        public Match(UUID player1, UUID player2) {
            this.player1 = player1;
            this.player2 = player2;
            this.status = MatchStatus.PENDING;
        }
        
        public UUID getPlayer1() { return player1; }
        public UUID getPlayer2() { return player2; }
        public UUID getWinner() { return winner; }
        public MatchStatus getStatus() { return status; }
        
        public void setWinner(UUID winner) {
            this.winner = winner;
            this.status = MatchStatus.COMPLETED;
        }
        
        public boolean hasPlayer(UUID uuid) {
            return player1.equals(uuid) || player2.equals(uuid);
        }
    }
    
    public enum TournamentStatus {
        REGISTRATION,
        STARTING,
        IN_PROGRESS,
        FINISHED,
        CANCELLED
    }
    
    public enum MatchStatus {
        PENDING,
        IN_PROGRESS,
        COMPLETED
    }
    
    public void createTournament(String id, String name, long startTime, long registrationEndTime, 
                                int maxParticipants, Map<String, Object> rewards) {
        Tournament tournament = new Tournament(id, name, startTime, registrationEndTime, maxParticipants, rewards);
        tournaments.put(id, tournament);
    }
    
    public boolean registerPlayer(Player player, String tournamentId) {
        Tournament tournament = tournaments.get(tournamentId);
        if (tournament == null) {
            return false;
        }
        
        if (tournament.getStatus() != TournamentStatus.REGISTRATION) {
            return false;
        }
        
        if (System.currentTimeMillis() > tournament.getRegistrationEndTime()) {
            return false;
        }
        
        if (tournament.addParticipant(player.getUniqueId())) {
            String message = Main.getPlugin().getConfig().getString("tournaments.registered", 
                "&aVocê se inscreveu no torneio &e{tournament}&a!");
            message = message.replace("{tournament}", tournament.getName());
            player.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
            return true;
        }
        
        return false;
    }
    
    public void startTournament(String tournamentId) {
        Tournament tournament = tournaments.get(tournamentId);
        if (tournament == null) {
            return;
        }
        
        tournament.setStatus(TournamentStatus.STARTING);
        generateBracket(tournament);
        tournament.setStatus(TournamentStatus.IN_PROGRESS);
        activeTournament = tournament;
        
        String message = Main.getPlugin().getConfig().getString("tournaments.started", 
            "&a&lTORNEIO INICIADO: &e{tournament}");
        message = message.replace("{tournament}", tournament.getName());
        Bukkit.broadcastMessage(ChatColor.translateAlternateColorCodes('&', message));
    }
    
    private void generateBracket(Tournament tournament) {
        List<UUID> participants = tournament.getParticipants();
        Collections.shuffle(participants);
        
        int round = 1;
        List<Match> currentRound = new ArrayList<>();
        
        for (int i = 0; i < participants.size(); i += 2) {
            if (i + 1 < participants.size()) {
                currentRound.add(new Match(participants.get(i), participants.get(i + 1)));
            } else {
                // Bye
                currentRound.add(new Match(participants.get(i), null));
            }
        }
        
        tournament.addMatch(round, currentRound.get(0));
    }
    
    public void onPlayerWin(Player winner, Player loser) {
        if (activeTournament == null) {
            return;
        }
        
        // Find match and update
        // This is simplified - you'd need to track active matches
        checkTournamentProgress();
    }
    
    private void checkTournamentProgress() {
        if (activeTournament == null) {
            return;
        }
        
        // Check if tournament is complete
        // Award rewards to winner
    }
    
    public Tournament getActiveTournament() {
        return activeTournament;
    }
    
    public Tournament getTournament(String id) {
        return tournaments.get(id);
    }
}

