package artix.artixhg.cmds.allatorycmds;

import artix.artixhg.manager.BountyManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.UUID;

public class cmdBounty implements CommandExecutor {
    
    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Apenas jogadores podem usar este comando!");
            return true;
        }
        
        Player player = (Player) sender;
        BountyManager bountyManager = BountyManager.getInstance();
        
        if (args.length == 0) {
            sendHelp(player);
            return true;
        }
        
        String subCommand = args[0].toLowerCase();
        
        if (subCommand.equals("place") || subCommand.equals("put")) {
            if (args.length < 3) {
                player.sendMessage(ChatColor.RED + "Use: /bounty place <jogador> <quantia>");
                return true;
            }
            
            Player target = Bukkit.getPlayer(args[1]);
            if (target == null) {
                player.sendMessage(ChatColor.RED + "Jogador não encontrado!");
                return true;
            }
            
            if (target.equals(player)) {
                player.sendMessage(ChatColor.RED + "Você não pode colocar recompensa em si mesmo!");
                return true;
            }
            
            try {
                int amount = Integer.parseInt(args[2]);
                if (amount <= 0) {
                    player.sendMessage(ChatColor.RED + "A quantia deve ser maior que 0!");
                    return true;
                }
                
                if (bountyManager.placeBounty(player, target, amount)) {
                    player.sendMessage(ChatColor.GREEN + "Recompensa de " + amount + " coins colocada em " + target.getName() + "!");
                } else {
                    player.sendMessage(ChatColor.RED + "Você não tem coins suficientes!");
                }
            } catch (NumberFormatException e) {
                player.sendMessage(ChatColor.RED + "Quantia inválida!");
            }
            
        } else if (subCommand.equals("list") || subCommand.equals("show")) {
            Map<UUID, Integer> bounties = bountyManager.getActiveBounties();
            
            if (bounties.isEmpty()) {
                player.sendMessage(ChatColor.YELLOW + "Não há recompensas ativas no momento.");
                return true;
            }
            
            player.sendMessage(ChatColor.GOLD + "=== Recompensas Ativas ===");
            for (Map.Entry<UUID, Integer> entry : bounties.entrySet()) {
                Player target = Bukkit.getPlayer(entry.getKey());
                if (target != null && target.isOnline()) {
                    player.sendMessage(ChatColor.YELLOW + target.getName() + ChatColor.GRAY + " - " + 
                                     ChatColor.GREEN + entry.getValue() + " coins");
                } else {
                    String name = org.bukkit.Bukkit.getOfflinePlayer(entry.getKey()).getName();
                    if (name != null) {
                        player.sendMessage(ChatColor.YELLOW + name + ChatColor.GRAY + " - " + 
                                         ChatColor.GREEN + entry.getValue() + " coins");
                    }
                }
            }
            
        } else if (subCommand.equals("check") || subCommand.equals("info")) {
            Player target = player;
            if (args.length > 1) {
                target = Bukkit.getPlayer(args[1]);
                if (target == null) {
                    player.sendMessage(ChatColor.RED + "Jogador não encontrado!");
                    return true;
                }
            }
            
            if (bountyManager.hasBounty(target)) {
                int amount = bountyManager.getBountyAmount(target);
                player.sendMessage(ChatColor.GOLD + target.getName() + " tem " + 
                                 ChatColor.GREEN + amount + " coins " + 
                                 ChatColor.GOLD + "na cabeça!");
            } else {
                player.sendMessage(ChatColor.YELLOW + target.getName() + " não tem recompensa.");
            }
            
        } else if (subCommand.equals("remove")) {
            if (!player.hasPermission("artixhg.bounty.remove")) {
                player.sendMessage(ChatColor.RED + "Você não tem permissão para remover recompensas!");
                return true;
            }
            
            if (args.length < 2) {
                player.sendMessage(ChatColor.RED + "Use: /bounty remove <jogador>");
                return true;
            }
            
            Player target = Bukkit.getPlayer(args[1]);
            if (target == null) {
                player.sendMessage(ChatColor.RED + "Jogador não encontrado!");
                return true;
            }
            
            bountyManager.removeBounty(target);
            player.sendMessage(ChatColor.GREEN + "Recompensa removida de " + target.getName() + "!");
            
        } else {
            sendHelp(player);
        }
        
        return true;
    }
    
    private void sendHelp(Player player) {
        player.sendMessage(ChatColor.GOLD + "=== Comandos de Recompensa ===");
        player.sendMessage(ChatColor.YELLOW + "/bounty place <jogador> <quantia> - Colocar recompensa");
        player.sendMessage(ChatColor.YELLOW + "/bounty list - Listar recompensas ativas");
        player.sendMessage(ChatColor.YELLOW + "/bounty check [jogador] - Verificar recompensa");
        if (player.hasPermission("artixhg.bounty.remove")) {
            player.sendMessage(ChatColor.YELLOW + "/bounty remove <jogador> - Remover recompensa (Admin)");
        }
    }
}

