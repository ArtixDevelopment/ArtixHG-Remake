package artix.artixhg.cmds.allatorycmds;

import artix.artixhg.manager.GameHistoryManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class cmdHistory implements CommandExecutor {
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player)) {
            return true;
        }
        
        Player player = (Player) sender;
        
        if (label.equalsIgnoreCase("history") || label.equalsIgnoreCase("historico")) {
            int limit = 10;
            if (args.length > 0) {
                try {
                    limit = Integer.parseInt(args[0]);
                    if (limit > 20) limit = 20;
                    if (limit < 1) limit = 1;
                } catch (NumberFormatException e) {
                    player.sendMessage("§cNúmero inválido! Use: /history [número]");
                    return true;
                }
            }
            
            java.util.List<GameHistoryManager.GameHistory> games = GameHistoryManager.getInstance().getRecentGames(limit);
            
            if (games.isEmpty()) {
                player.sendMessage("§cNenhum histórico de jogos encontrado!");
                return true;
            }
            
            player.sendMessage("§7=== §bHistórico de Jogos §7===");
            int position = 1;
            for (GameHistoryManager.GameHistory game : games) {
                long minutes = game.duration / 60;
                long seconds = game.duration % 60;
                String timeStr = minutes + "m " + seconds + "s";
                
                player.sendMessage("§e" + position + "º §7- Arena: §b" + game.arena);
                player.sendMessage("  §7Vencedor: §a" + game.winner);
                player.sendMessage("  §7Duração: §f" + timeStr);
                player.sendMessage("  §7Jogadores: §f" + game.players.size());
                player.sendMessage("  §7Kills totais: §f" + game.totalKills);
                position++;
            }
            return true;
        }
        
        return false;
    }
}

