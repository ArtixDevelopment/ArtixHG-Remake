package artix.artixhg.cmds.staffcmds;

import artix.artixhg.manager.HologramManager;
import artix.artixhg.manager.RankLeaderboardManager;
import artix.artixhg.principal.Main;
import artix.artixhg.utils.Permission;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class cmdRankLeaderboard implements CommandExecutor {
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission(Permission.getInstance().ADMIN)) {
            sender.sendMessage(ChatColor.RED + "Você não tem permissão para usar este comando!");
            return true;
        }
        
        if (args.length == 0) {
            sender.sendMessage(ChatColor.RED + "Uso: /rankleaderboard <create|update|delete|reload> [id] [limit]");
            return true;
        }
        
        String action = args[0].toLowerCase();
        RankLeaderboardManager manager = RankLeaderboardManager.getInstance();
        
        switch (action) {
            case "create":
                if (!(sender instanceof Player)) {
                    sender.sendMessage(ChatColor.RED + "Este comando só pode ser usado por jogadores!");
                    return true;
                }
                
                if (args.length < 2) {
                    sender.sendMessage(ChatColor.RED + "Uso: /rankleaderboard create <id> [limit]");
                    return true;
                }
                
                String id = args[1];
                int limit = args.length >= 3 ? Integer.parseInt(args[2]) : 10;
                
                Player player = (Player) sender;
                Location location = player.getLocation();
                
                manager.createHologram(id, location, limit);
                sender.sendMessage(ChatColor.GREEN + "Holograma de rank leaderboard criado com ID: " + id);
                break;
                
            case "update":
                if (args.length < 2) {
                    sender.sendMessage(ChatColor.RED + "Uso: /rankleaderboard update <id> [limit]");
                    return true;
                }
                
                id = args[1];
                limit = args.length >= 3 ? Integer.parseInt(args[2]) : 10;
                
                manager.updateHologram(id, limit);
                sender.sendMessage(ChatColor.GREEN + "Holograma atualizado!");
                break;
                
            case "delete":
                if (args.length < 2) {
                    sender.sendMessage(ChatColor.RED + "Uso: /rankleaderboard delete <id>");
                    return true;
                }
                
                id = args[1];
                HologramManager.getInstance().deleteHologram(id);
                sender.sendMessage(ChatColor.GREEN + "Holograma deletado!");
                break;
                
            case "reload":
                manager.updateLeaderboard();
                sender.sendMessage(ChatColor.GREEN + "Leaderboard recarregado!");
                break;
                
            default:
                sender.sendMessage(ChatColor.RED + "Ação inválida! Use: create, update, delete ou reload");
                break;
        }
        
        return true;
    }
}
