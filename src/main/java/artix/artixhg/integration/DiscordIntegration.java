package artix.artixhg.integration;

import artix.artixhg.principal.Main;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class DiscordIntegration {
    private static DiscordIntegration instance = new DiscordIntegration();
    private String webhookUrl = null;
    private boolean enabled = false;
    
    public static DiscordIntegration getInstance() {
        return instance;
    }
    
    public void initialize() {
        FileConfiguration config = Main.getPlugin().getConfig();
        enabled = config.getBoolean("discord.enabled", false);
        webhookUrl = config.getString("discord.webhook-url", "");
        
        if (enabled && (webhookUrl == null || webhookUrl.isEmpty())) {
            Main.getPlugin().getLogger().warning("Discord está habilitado mas webhook URL não está configurada!");
            enabled = false;
        }
    }
    
    public void sendWebhook(String title, String description, int color) {
        if (!enabled || webhookUrl == null || webhookUrl.isEmpty()) {
            return;
        }
        
        try {
            URL url = new URL(webhookUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setDoOutput(true);
            
            String json = String.format(
                "{\"embeds\":[{\"title\":\"%s\",\"description\":\"%s\",\"color\":%d,\"timestamp\":\"%s\"}]}",
                escapeJson(title),
                escapeJson(description),
                color,
                java.time.Instant.now().toString()
            );
            
            try (OutputStream os = connection.getOutputStream()) {
                byte[] input = json.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }
            
            connection.getResponseCode();
            connection.disconnect();
        } catch (Exception e) {
            Main.getPlugin().getLogger().warning("Erro ao enviar webhook do Discord: " + e.getMessage());
        }
    }
    
    public void onPlayerWin(String playerName, int kills, long gameTime) {
        if (!enabled) return;
        
        String description = String.format(
            "**%s** venceu a partida!\n" +
            "Kills: %d\n" +
            "Tempo: %s",
            playerName,
            kills,
            formatTime(gameTime)
        );
        
        sendWebhook("🏆 Vitória!", description, 0x00FF00);
    }
    
    public void onGameStart(int players) {
        if (!enabled) return;
        
        String description = String.format("Uma nova partida começou com **%d** jogadores!", players);
        sendWebhook("🎮 Partida Iniciada", description, 0x0099FF);
    }
    
    public void onAchievementUnlock(String playerName, String achievementName) {
        if (!enabled) return;
        
        String description = String.format("**%s** desbloqueou a conquista **%s**!", playerName, achievementName);
        sendWebhook("⭐ Conquista Desbloqueada", description, 0xFFD700);
    }
    
    public void onTournamentStart(String tournamentName, int participants) {
        if (!enabled) return;
        
        String description = String.format(
            "Torneio **%s** iniciou!\n" +
            "Participantes: %d",
            tournamentName,
            participants
        );
        sendWebhook("🏅 Torneio Iniciado", description, 0xFF6B6B);
    }
    
    private String escapeJson(String text) {
        return text.replace("\\", "\\\\")
                  .replace("\"", "\\\"")
                  .replace("\n", "\\n")
                  .replace("\r", "\\r")
                  .replace("\t", "\\t");
    }
    
    private String formatTime(long seconds) {
        long minutes = seconds / 60;
        long secs = seconds % 60;
        return String.format("%d:%02d", minutes, secs);
    }
}

