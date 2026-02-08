package artix.artixhg.api;

import artix.artixhg.manager.*;
import artix.artixhg.principal.Main;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.text.DecimalFormat;

// Placeholders estilo REMAKE: {elo}, {league}, {position} (equivalente a %artixhg_elo%, %artixhg_league%, %artixhg_position%)

public class PlaceholderAPI {
    private static PlaceholderAPI instance = new PlaceholderAPI();
    private static final DecimalFormat df = new DecimalFormat("#.##");
    
    public static PlaceholderAPI getInstance() {
        return instance;
    }
    
    public String replacePlaceholders(String text, Player player) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        
        FileConfiguration config = Main.getPlugin().getConfig();
        String site = config.getString("settings.site", "loja.artixdevelopment.com");
        int online = Bukkit.getOnlinePlayers().size();
        int max = Bukkit.getMaxPlayers();
        
        String result = text;
        
        if (player != null) {
            result = Manager.getInstance().replaceRankPlaceholders(result, player);
            result = result.replace("{player}", player.getName());
            result = result.replace("{displayname}", player.getDisplayName());
            
            // Stats placeholders
            StatsAPI stats = StatsAPI.getInstance();
            result = result.replace("{kills}", String.valueOf(stats.getKills(player)));
            result = result.replace("{deaths}", String.valueOf(stats.getDeaths(player)));
            result = result.replace("{wins}", String.valueOf(stats.getWins(player)));
            result = result.replace("{coins}", String.valueOf(stats.getCoins(player)));
            String rank = stats.getRank(player);
            result = result.replace("{rank}", rank != null ? rank : "Unranked");
            
            // Advanced stats
            AdvancedStatsAPI advancedStats = AdvancedStatsAPI.getInstance();
            double kdr = advancedStats.getKDRatio(player);
            double winRate = advancedStats.getWinRate(player);
            result = result.replace("{kdr}", df.format(kdr));
            result = result.replace("{win_rate}", df.format(winRate));
            result = result.replace("{kill_streak}", String.valueOf(advancedStats.getCurrentKillStreak(player)));
            result = result.replace("{win_streak}", String.valueOf(advancedStats.getCurrentWinStreak(player)));
            
            // Kit placeholders
            KitAPI kitAPI = KitAPI.getInstance();
            String kit = kitAPI.getKit(player);
            String kit2 = kitAPI.getKit2(player);
            result = result.replace("{kit}", kit != null ? kit : "Nenhum");
            result = result.replace("{kit2}", kit2 != null ? kit2 : "Nenhum");
            
            // Team placeholders
            try {
                TeamManager teamManager = TeamManager.getInstance();
                if (teamManager != null && teamManager.hasTeam(player)) {
                    TeamManager.Team team = teamManager.getTeam(player);
                    if (team != null) {
                        result = result.replace("{team_kills}", String.valueOf(team.getKills()));
                        result = result.replace("{team_members}", String.valueOf(team.getMembers().size()));
                    } else {
                        result = result.replace("{team_kills}", "0");
                        result = result.replace("{team_members}", "0");
                    }
                } else {
                    result = result.replace("{team_kills}", "0");
                    result = result.replace("{team_members}", "0");
                }
            } catch (Exception e) {
                result = result.replace("{team_kills}", "0");
                result = result.replace("{team_members}", "0");
            }
            
            // Matchmaking placeholders + API (elo, league, position)
            try {
                MatchmakingManager mmManager = MatchmakingManager.getInstance();
                if (mmManager != null) {
                    result = result.replace("{mmr}", String.valueOf(mmManager.getMMR(player)));
                    result = result.replace("{elo}", String.valueOf(mmManager.getMMR(player)));
                    result = result.replace("{skill_level}", mmManager.getSkillName(mmManager.getSkillLevel(player)));
                    result = result.replace("{league}", mmManager.getLeague(player));
                } else {
                    result = result.replace("{mmr}", "1000");
                    result = result.replace("{elo}", "1000");
                    result = result.replace("{skill_level}", "Unranked");
                    result = result.replace("{league}", "Unranked");
                }
                int pos = artix.artixhg.manager.GlobalRankingManager.getInstance().getPlayerPosition(player);
                result = result.replace("{position}", pos > 0 ? String.valueOf(pos) : "0");
            } catch (Exception e) {
                result = result.replace("{mmr}", "1000");
                result = result.replace("{elo}", "1000");
                result = result.replace("{skill_level}", "Unranked");
                result = result.replace("{league}", "Unranked");
                result = result.replace("{position}", "0");
            }
            
            // Achievement placeholders
            try {
                AchievementManager achievementManager = AchievementManager.getInstance();
                if (achievementManager != null) {
                    result = result.replace("{achievements}", String.valueOf(achievementManager.getPlayerAchievements(player).size()));
                } else {
                    result = result.replace("{achievements}", "0");
                }
            } catch (Exception e) {
                result = result.replace("{achievements}", "0");
            }
            
            // Daily challenge placeholders
            try {
                DailyChallengeManager challengeManager = DailyChallengeManager.getInstance();
                if (challengeManager != null) {
                    int completedChallenges = challengeManager.getCompletedChallenges(player).size();
                    result = result.replace("{completed_challenges}", String.valueOf(completedChallenges));
                } else {
                    result = result.replace("{completed_challenges}", "0");
                }
            } catch (Exception e) {
                result = result.replace("{completed_challenges}", "0");
            }
            
            // Battle pass placeholders
            try {
                artix.artixhg.manager.BattlePassManager bp = artix.artixhg.manager.BattlePassManager.getInstance();
                if (bp != null && bp.isEnabled()) {
                    result = result.replace("{battlepass_level}", String.valueOf(bp.getLevel(player)));
                    result = result.replace("{battlepass_xp}", String.valueOf(bp.getXp(player)));
                } else {
                    result = result.replace("{battlepass_level}", "0");
                    result = result.replace("{battlepass_xp}", "0");
                }
            } catch (Exception e) {
                result = result.replace("{battlepass_level}", "0");
                result = result.replace("{battlepass_xp}", "0");
            }
            
            // Daily reward placeholders
            try {
                DailyRewardManager rewardManager = DailyRewardManager.getInstance();
                if (rewardManager != null) {
                    DailyRewardManager.DailyRewardData rewardData = rewardManager.getData(player);
                    if (rewardData != null) {
                        result = result.replace("{reward_streak}", String.valueOf(rewardData.getStreak()));
                        result = result.replace("{reward_day}", String.valueOf(rewardData.getCurrentDay()));
                    } else {
                        result = result.replace("{reward_streak}", "0");
                        result = result.replace("{reward_day}", "1");
                    }
                } else {
                    result = result.replace("{reward_streak}", "0");
                    result = result.replace("{reward_day}", "1");
                }
            } catch (Exception e) {
                result = result.replace("{reward_streak}", "0");
                result = result.replace("{reward_day}", "1");
            }
        }
        
        // Server placeholders
        result = result.replace("{site}", site);
        result = result.replace("{online}", String.valueOf(online));
        result = result.replace("{max}", String.valueOf(max));
        
        // Game mode placeholders
        try {
            GameModeManager gameModeManager = GameModeManager.getInstance();
            if (gameModeManager != null) {
                GameModeManager.GameModeConfig modeConfig = gameModeManager.getCurrentModeConfig();
                if (modeConfig != null) {
                    result = result.replace("{game_mode}", modeConfig.getName());
                } else {
                    result = result.replace("{game_mode}", "Normal");
                }
            } else {
                result = result.replace("{game_mode}", "Normal");
            }
        } catch (Exception e) {
            result = result.replace("{game_mode}", "Normal");
        }
        
        // Tournament placeholders
        try {
            TournamentManager tournamentManager = TournamentManager.getInstance();
            if (tournamentManager != null) {
                TournamentManager.Tournament activeTournament = tournamentManager.getActiveTournament();
                if (activeTournament != null) {
                    result = result.replace("{tournament}", activeTournament.getName());
                    result = result.replace("{tournament_participants}", String.valueOf(activeTournament.getParticipants().size()));
                } else {
                    result = result.replace("{tournament}", "Nenhum");
                    result = result.replace("{tournament_participants}", "0");
                }
            } else {
                result = result.replace("{tournament}", "Nenhum");
                result = result.replace("{tournament_participants}", "0");
            }
        } catch (Exception e) {
            result = result.replace("{tournament}", "Nenhum");
            result = result.replace("{tournament_participants}", "0");
        }
        
        // Time placeholders
        long currentTime = System.currentTimeMillis();
        result = result.replace("{time}", String.valueOf(currentTime));
        result = result.replace("{date}", new java.text.SimpleDateFormat("dd/MM/yyyy").format(new java.util.Date()));
        result = result.replace("{time_formatted}", new java.text.SimpleDateFormat("HH:mm:ss").format(new java.util.Date()));
        
        return result;
    }
    
    public String replacePlaceholders(String text) {
        return replacePlaceholders(text, null);
    }
}

