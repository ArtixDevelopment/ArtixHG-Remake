package artix.artixhg.manager;

import artix.artixhg.api.StatsAPI;
import artix.artixhg.principal.Main;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class GlobalRankingManager {
    private static GlobalRankingManager instance = new GlobalRankingManager();
    
    // Cache do ranking: UUID -> posição no ranking
    private Map<String, Integer> rankingCache = new ConcurrentHashMap<>();
    
    // Cache de scores: UUID -> score calculado
    private Map<String, Integer> scoreCache = new ConcurrentHashMap<>();
    
    // Lista ordenada de UUIDs por score (do maior para o menor)
    private List<String> sortedPlayers = new ArrayList<>();
    
    private BukkitTask updateTask = null;
    private boolean isUpdating = false;
    
    // Pesos para cálculo do score (configurável)
    private int killsWeight = 1;
    private int winsWeight = 100; // Wins valem mais que kills
    
    private GlobalRankingManager() {
    }
    
    public static GlobalRankingManager getInstance() {
        return instance;
    }
    
    public void initialize() {
        loadConfig();
        startAutoUpdate();
        // Carrega ranking inicial em background
        Bukkit.getScheduler().runTaskAsynchronously(Main.getPlugin(), this::updateRanking);
    }
    
    private void loadConfig() {
        FileConfiguration config = Main.getPlugin().getConfig();
        killsWeight = config.getInt("ranking.kills-weight", 1);
        winsWeight = config.getInt("ranking.wins-weight", 100);
    }
    
    /**
     * Calcula o score de um jogador baseado em kills e wins
     */
    private int calculateScore(Player player) {
        if (player == null) return 0;
        
        String uuid = player.getUniqueId().toString();
        
        // Verifica cache primeiro
        if (scoreCache.containsKey(uuid)) {
            return scoreCache.get(uuid);
        }
        
        StatsAPI statsAPI = StatsAPI.getInstance();
        int kills = statsAPI.getKills(player);
        int wins = statsAPI.getWins(player);
        
        int score = (kills * killsWeight) + (wins * winsWeight);
        scoreCache.put(uuid, score);
        
        return score;
    }
    
    
    /**
     * Atualiza o ranking completo (deve ser executado assincronamente)
     */
    public void updateRanking() {
        if (isUpdating) {
            return; // Evita múltiplas atualizações simultâneas
        }
        
        isUpdating = true;
        
        try {
            Map<String, Integer> playerScores = new HashMap<>();
            
            String dbType = Main.getPlugin().getConfig().getString("database.type", "flatfile").toLowerCase();
            
            if (dbType.equals("mongodb")) {
                // Busca todos os jogadores do MongoDB
                List<org.bson.Document> players = artix.artixhg.api.MongoDBAPI.getInstance().getAllPlayers();
                for (org.bson.Document doc : players) {
                    String uuid = doc.getString("uuid");
                    int kills = doc.getInteger("kills", 0);
                    int wins = doc.getInteger("wins", 0);
                    int score = (kills * killsWeight) + (wins * winsWeight);
                    if (score > 0) {
                        playerScores.put(uuid, score);
                    }
                }
            } else if (dbType.equals("mysql")) {
                // Busca todos os jogadores do MySQL
                try {
                    java.sql.Connection conn = Main.getPlugin().mysql.getConnection();
                    if (conn != null) {
                        java.sql.PreparedStatement sts = conn.prepareStatement("SELECT uuid, kills, wins FROM " + Main.getPlugin().mysql.getTable());
                        java.sql.ResultSet rs = sts.executeQuery();
                        while (rs.next()) {
                            String uuid = rs.getString("uuid");
                            int kills = rs.getInt("kills");
                            int wins = rs.getInt("wins");
                            int score = (kills * killsWeight) + (wins * winsWeight);
                            if (score > 0) {
                                playerScores.put(uuid, score);
                            }
                        }
                        rs.close();
                        sts.close();
                    }
                } catch (Exception e) {
                    Main.getPlugin().getLogger().warning("Erro ao buscar ranking do MySQL: " + e.getMessage());
                }
            } else {
                // Busca do arquivo de configuração
                org.bukkit.configuration.file.FileConfiguration stats = artix.artixhg.api.ConfigAPI.getInstance().getStats();
                if (stats.contains("jogadores")) {
                    for (String uuid : stats.getConfigurationSection("jogadores").getKeys(false)) {
                        int kills = stats.getInt("jogadores." + uuid + ".kills", 0);
                        int wins = stats.getInt("jogadores." + uuid + ".wins", 0);
                        int score = (kills * killsWeight) + (wins * winsWeight);
                        if (score > 0) {
                            playerScores.put(uuid, score);
                        }
                    }
                }
            }
            
            // Ordena por score (maior para menor)
            List<Map.Entry<String, Integer>> sorted = new ArrayList<>(playerScores.entrySet());
            sorted.sort((a, b) -> {
                int scoreCompare = b.getValue().compareTo(a.getValue());
                if (scoreCompare != 0) return scoreCompare;
                // Em caso de empate, ordena por UUID para consistência
                return a.getKey().compareTo(b.getKey());
            });
            
            // Atualiza caches
            synchronized (this) {
                rankingCache.clear();
                scoreCache.clear();
                sortedPlayers.clear();
                
                int position = 1;
                for (Map.Entry<String, Integer> entry : sorted) {
                    String uuid = entry.getKey();
                    rankingCache.put(uuid, position);
                    scoreCache.put(uuid, entry.getValue());
                    sortedPlayers.add(uuid);
                    position++;
                }
            }
            
        } catch (Exception e) {
            Main.getPlugin().getLogger().warning("Erro ao atualizar ranking global: " + e.getMessage());
        } finally {
            isUpdating = false;
        }
    }
    
    /**
     * Obtém a posição do jogador no ranking global
     * @return posição (1 = primeiro lugar) ou -1 se não encontrado
     */
    public int getPlayerPosition(Player player) {
        if (player == null) return -1;
        
        String uuid = player.getUniqueId().toString();
        
        // Verifica cache
        synchronized (this) {
            if (rankingCache.containsKey(uuid)) {
                return rankingCache.get(uuid);
            }
        }
        
        // Se não está no cache, atualiza o score do jogador e recalcula se necessário
        // Para performance, só atualiza a posição deste jogador específico
        int currentScore = calculateScore(player);
        
        // Se o ranking está vazio ou desatualizado, força atualização
        if (rankingCache.isEmpty()) {
            Bukkit.getScheduler().runTaskAsynchronously(Main.getPlugin(), this::updateRanking);
            return -1; // Retorna -1 temporariamente
        }
        
        // Busca posição aproximada baseada no score
        synchronized (this) {
            int position = 1;
            for (String cachedUuid : sortedPlayers) {
                int cachedScore = scoreCache.getOrDefault(cachedUuid, 0);
                if (currentScore > cachedScore) {
                    // Encontrou a posição correta
                    rankingCache.put(uuid, position);
                    scoreCache.put(uuid, currentScore);
                    // Insere na lista ordenada (simplificado - em produção, seria melhor recalcular tudo)
                    return position;
                } else if (uuid.equals(cachedUuid)) {
                    // Jogador já está no ranking
                    return position;
                }
                position++;
            }
            
            // Se chegou aqui, o jogador não está no ranking (score muito baixo ou 0)
            return -1;
        }
    }
    
    /**
     * Obtém a posição formatada (ex: "1545º")
     */
    public String getFormattedPosition(Player player) {
        int position = getPlayerPosition(player);
        if (position <= 0) {
            return "Unranked";
        }
        return formatOrdinal(position);
    }
    
    /**
     * Formata número como ordinal (1º, 2º, 3º, etc.)
     */
    private String formatOrdinal(int number) {
        return number + "º";
    }
    
    /**
     * Invalida o cache de um jogador específico (chamado quando kills/wins mudam)
     */
    public void invalidatePlayerCache(Player player) {
        if (player == null) return;
        
        String uuid = player.getUniqueId().toString();
        scoreCache.remove(uuid);
        rankingCache.remove(uuid);
        
        // Agenda atualização do ranking em background
        Bukkit.getScheduler().runTaskAsynchronously(Main.getPlugin(), () -> {
            // Atualiza apenas este jogador no cache local primeiro
            calculateScore(player);
            // Depois atualiza o ranking completo (pode ser otimizado para atualizar só a posição deste jogador)
            updateRanking();
        });
    }
    
    /**
     * Inicia atualização automática periódica do ranking
     */
    private void startAutoUpdate() {
        if (updateTask != null) {
            try {
                updateTask.cancel();
            } catch (Exception e) {
                // Ignora erros ao cancelar task
            }
        }
        
        FileConfiguration config = Main.getPlugin().getConfig();
        int updateInterval = config.getInt("ranking.update-interval", 300); // Default: 5 minutos
        
        updateTask = new BukkitRunnable() {
            @Override
            public void run() {
                updateRanking();
            }
        }.runTaskTimerAsynchronously(Main.getPlugin(), 20L * 60, 20L * updateInterval); // Primeira atualização após 1 minuto
    }
    
    public void reload() {
        loadConfig();
        if (updateTask != null) {
            try {
                updateTask.cancel();
            } catch (Exception e) {
                // Ignora erros ao cancelar task
            }
        }
        startAutoUpdate();
        Bukkit.getScheduler().runTaskAsynchronously(Main.getPlugin(), this::updateRanking);
    }
    
    public void shutdown() {
        if (updateTask != null) {
            try {
                updateTask.cancel();
            } catch (Exception e) {
                // Ignora erros ao cancelar task
            }
        }
    }
}
