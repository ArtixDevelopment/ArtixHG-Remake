package artix.artixhg.cmds.allatorycmds;

import artix.artixhg.manager.LeaderboardManager;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

import java.util.List;

public class cmdTop implements CommandExecutor {
    
    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        LeaderboardManager.LeaderboardType type = LeaderboardManager.LeaderboardType.KILLS;
        int limit = 10;
        
        if (args.length > 0) {
            String typeStr = args[0].toLowerCase();
            try {
                type = LeaderboardManager.LeaderboardType.valueOf(typeStr.toUpperCase());
            } catch (IllegalArgumentException e) {
                // Tentar mapear nomes alternativos
                switch (typeStr) {
                    case "kills":
                    case "kill":
                        type = LeaderboardManager.LeaderboardType.KILLS;
                        break;
                    case "wins":
                    case "win":
                    case "victories":
                        type = LeaderboardManager.LeaderboardType.WINS;
                        break;
                    case "kd":
                    case "kdr":
                    case "k/d":
                        type = LeaderboardManager.LeaderboardType.KDR;
                        break;
                    case "coins":
                    case "coin":
                        type = LeaderboardManager.LeaderboardType.COINS;
                        break;
                    case "killstreak":
                    case "ks":
                        type = LeaderboardManager.LeaderboardType.KILL_STREAK;
                        break;
                    case "winstreak":
                    case "ws":
                        type = LeaderboardManager.LeaderboardType.WIN_STREAK;
                        break;
                    case "winrate":
                    case "wr":
                        type = LeaderboardManager.LeaderboardType.WIN_RATE;
                        break;
                    default:
                        sender.sendMessage(ChatColor.RED + "Tipo inválido! Use: kills, wins, kd, coins, killstreak, winstreak, winrate");
                        return true;
                }
            }
        }
        
        if (args.length > 1) {
            try {
                limit = Integer.parseInt(args[1]);
                if (limit < 1 || limit > 100) {
                    limit = 10;
                }
            } catch (NumberFormatException e) {
                sender.sendMessage(ChatColor.RED + "Número inválido! Use um número entre 1 e 100.");
                return true;
            }
        }
        
        displayLeaderboard(sender, type, limit);
        return true;
    }
    
    private void displayLeaderboard(CommandSender sender, LeaderboardManager.LeaderboardType type, int limit) {
        LeaderboardManager manager = LeaderboardManager.getInstance();
        List<LeaderboardManager.LeaderboardEntry> top = manager.getTopPlayers(type, limit);
        
        sender.sendMessage(ChatColor.GOLD + "=== Top " + limit + " - " + manager.getLeaderboardTypeName(type) + " ===");
        
        if (top.isEmpty()) {
            sender.sendMessage(ChatColor.YELLOW + "Nenhum jogador encontrado no ranking.");
            return;
        }
        
        for (int i = 0; i < top.size(); i++) {
            LeaderboardManager.LeaderboardEntry entry = top.get(i);
            String position = getPositionColor(i + 1) + "#" + (i + 1);
            String value = manager.formatLeaderboardValue(type, entry.getValue());
            
            sender.sendMessage(position + " " + ChatColor.WHITE + entry.getPlayerName() + 
                             ChatColor.GRAY + " - " + ChatColor.YELLOW + value);
        }
    }
    
    private String getPositionColor(int position) {
        if (position == 1) {
            return ChatColor.GOLD.toString();
        } else if (position == 2) {
            return ChatColor.GRAY.toString();
        } else if (position == 3) {
            return ChatColor.DARK_GRAY.toString();
        } else {
            return ChatColor.WHITE.toString();
        }
    }
}

