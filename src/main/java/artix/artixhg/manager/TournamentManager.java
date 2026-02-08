package artix.artixhg.manager;

import artix.artixhg.api.ConfigAPI;
import artix.artixhg.principal.Main;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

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

        public Map<Integer, List<Match>> getRounds() {
            return new HashMap<>(rounds);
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
            return player1 != null && player1.equals(uuid) || (player2 != null && player2.equals(uuid));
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
    
    private FileConfiguration getConfig() {
        FileConfiguration c = ConfigAPI.getInstance().getConfig("tournaments");
        if (c == null) {
            ConfigAPI.getInstance().loadConfig("tournaments");
            c = ConfigAPI.getInstance().getConfig("tournaments");
        }
        return c;
    }

    public void load() {
        tournaments.clear();
        FileConfiguration config = getConfig();
        if (config == null || !config.contains("tournaments")) return;
        for (String id : config.getConfigurationSection("tournaments").getKeys(false)) {
            String path = "tournaments." + id;
            String name = config.getString(path + ".name", id);
            long startTime = config.getLong(path + ".startTime", 0);
            long regEnd = config.getLong(path + ".registrationEndTime", 0);
            int max = config.getInt(path + ".maxParticipants", 16);
            List<UUID> participants = new ArrayList<>();
            for (String s : config.getStringList(path + ".participants")) {
                try {
                    participants.add(UUID.fromString(s));
                } catch (Exception ignored) { }
            }
            Tournament t = new Tournament(id, name, startTime, regEnd, max, new HashMap<>());
            for (UUID u : participants) t.addParticipant(u);
            tournaments.put(id, t);
        }
    }

    private void saveTournament(Tournament t) {
        FileConfiguration config = getConfig();
        if (config == null) return;
        String path = "tournaments." + t.getId();
        config.set(path + ".name", t.getName());
        config.set(path + ".startTime", t.getStartTime());
        config.set(path + ".registrationEndTime", t.getRegistrationEndTime());
        config.set(path + ".maxParticipants", t.getMaxParticipants());
        List<String> list = new ArrayList<>();
        for (UUID u : t.getParticipants()) list.add(u.toString());
        config.set(path + ".participants", list);
        ConfigAPI.getInstance().save("tournaments", config);
    }

    public void createTournament(String id, String name, long startTime, long registrationEndTime, 
                                int maxParticipants, Map<String, Object> rewards) {
        Tournament tournament = new Tournament(id, name, startTime, registrationEndTime, maxParticipants, rewards != null ? rewards : new HashMap<>());
        tournaments.put(id, tournament);
        saveTournament(tournament);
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
            saveTournament(tournament);
            String message = Main.getPlugin().getConfig().getString("tournaments.registered", 
                "&aVocê se inscreveu no torneio &e{tournament}&a!");
            message = message.replace("{tournament}", tournament.getName());
            player.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
            return true;
        }
        
        return false;
    }
    
    public boolean startTournament(String tournamentId) {
        Tournament tournament = tournaments.get(tournamentId);
        if (tournament == null) return false;
        if (tournament.getStatus() != TournamentStatus.REGISTRATION) return false;
        if (tournament.getParticipants().size() < 2) return false;

        tournament.setStatus(TournamentStatus.STARTING);
        generateBracket(tournament);
        tournament.setStatus(TournamentStatus.IN_PROGRESS);
        activeTournament = tournament;

        artix.artixhg.integration.DiscordIntegration.getInstance().onTournamentStart(tournament.getName(), tournament.getParticipants().size());
        String message = Main.getPlugin().getConfig().getString("tournaments.started", 
            "&a&lTORNEIO INICIADO: &e{tournament}");
        message = message.replace("{tournament}", tournament.getName());
        Bukkit.broadcastMessage(ChatColor.translateAlternateColorCodes('&', message));
        return true;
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
                currentRound.add(new Match(participants.get(i), null));
            }
        }
        
        for (Match m : currentRound) {
            tournament.addMatch(round, m);
        }
    }
    
    public void onPlayerWin(Player winner, Player loser) {
        if (activeTournament == null) {
            return;
        }
        
        checkTournamentProgress();
    }
    
    private void checkTournamentProgress() {
        if (activeTournament == null) {
            return;
        }
        
    }
    
    public Tournament getActiveTournament() {
        return activeTournament;
    }
    
    public Tournament getTournament(String id) {
        return tournaments.get(id);
    }

    public Collection<Tournament> getAllTournaments() {
        return new ArrayList<>(tournaments.values());
    }
}

