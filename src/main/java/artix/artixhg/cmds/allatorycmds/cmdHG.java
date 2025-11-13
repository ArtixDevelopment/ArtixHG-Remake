package artix.artixhg.cmds.allatorycmds;

import artix.artixhg.api.PlayerAPI;
import artix.artixhg.principal.Main;
import artix.artixhg.principal.StateEnum;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class cmdHG implements CommandExecutor {
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player)) {
            return true;
        }
        
        Player player = (Player) sender;
        
        if (label.equalsIgnoreCase("hg")) {
            if (args.length == 0) {
                player.sendMessage("§cUtilize: /hg <join|leave|list|top>");
                return true;
            }
            
            if (args[0].equalsIgnoreCase("join")) {
                if (Main.state != StateEnum.STARTING) {
                    player.sendMessage("§cNão há partidas disponíveis no momento!");
                    return true;
                }
                
                if (PlayerAPI.getInstance().hasPlayer(player)) {
                    player.sendMessage("§cVocê já está em uma partida!");
                    return true;
                }
                
                String arenaName = args.length > 1 ? args[1] : null;
                
                if (arenaName != null) {
                    if (!artix.artixhg.manager.ArenaManager.getInstance().arenaExists(arenaName)) {
                        player.sendMessage("§cArena '" + arenaName + "' não encontrada!");
                        player.sendMessage("§cUse /hg list para ver arenas disponíveis");
                        return true;
                    }
                    
                    artix.artixhg.manager.ArenaManager.Arena arena = artix.artixhg.manager.ArenaManager.getInstance().getArena(arenaName);
                    int playersInArena = 0;
                    for (Player p : Bukkit.getOnlinePlayers()) {
                        if (PlayerAPI.getInstance().hasPlayer(p)) {
                            playersInArena++;
                        }
                    }
                    
                    if (playersInArena >= arena.getMaxPlayers()) {
                        player.sendMessage("§cA arena '" + arenaName + "' está cheia! (Max: " + arena.getMaxPlayers() + ")");
                        return true;
                    }
                    
                    artix.artixhg.manager.ArenaManager.getInstance().setCurrentArena(arenaName);
                }
                
                PlayerAPI.getInstance().addPlayer(player);
                player.sendMessage("§aVocê entrou na partida" + (arenaName != null ? " na arena " + arenaName : "") + "!");
                Bukkit.broadcastMessage("§a" + player.getName() + " entrou na partida!");
                return true;
            }
            
            if (args[0].equalsIgnoreCase("leave")) {
                if (!PlayerAPI.getInstance().hasPlayer(player)) {
                    player.sendMessage("§cVocê não está em uma partida!");
                    return true;
                }
                
                if (Main.state == StateEnum.GAME) {
                    player.sendMessage("§cVocê não pode sair durante a partida! Use /desistir");
                    return true;
                }
                
                PlayerAPI.getInstance().removePlayer(player);
                player.sendMessage("§aVocê saiu da partida!");
                return true;
            }
            
            if (args[0].equalsIgnoreCase("list")) {
                int playersInGame = 0;
                for (Player p : Bukkit.getOnlinePlayers()) {
                    if (PlayerAPI.getInstance().hasPlayer(p)) {
                        playersInGame++;
                    }
                }
                
                player.sendMessage("§7=== §bPartida Atual §7===");
                player.sendMessage("§fEstado: §b" + Main.state.name());
                player.sendMessage("§fJogadores na partida: §b" + playersInGame);
                player.sendMessage("§fJogadores online: §b" + Bukkit.getOnlinePlayers().size());
                
                if (artix.artixhg.manager.ArenaManager.getInstance().getCurrentArena() != null) {
                    player.sendMessage("§fArena atual: §b" + artix.artixhg.manager.ArenaManager.getInstance().getCurrentArena());
                }
                
                player.sendMessage("");
                player.sendMessage("§7=== §bArenas Disponíveis §7===");
                for (artix.artixhg.manager.ArenaManager.Arena arena : artix.artixhg.manager.ArenaManager.getInstance().getArenas()) {
                    int arenaPlayers = 0;
                    for (Player p : Bukkit.getOnlinePlayers()) {
                        if (PlayerAPI.getInstance().hasPlayer(p) && 
                            arena.getName().equals(artix.artixhg.manager.ArenaManager.getInstance().getCurrentArena())) {
                            arenaPlayers++;
                        }
                    }
                    player.sendMessage("§e" + arena.getName() + " §7- §b" + arena.getDisplayName() + 
                        " §7(§f" + arenaPlayers + "/" + arena.getMaxPlayers() + " jogadores§7)");
                }
                return true;
            }
            
            if (args[0].equalsIgnoreCase("top")) {
                if (args.length < 2) {
                    player.sendMessage("§cUtilize: /hg top <kills|wins>");
                    return true;
                }
                
                artix.artixhg.api.StatsAPI statsAPI = artix.artixhg.api.StatsAPI.getInstance();
                
                if (args[1].equalsIgnoreCase("kills")) {
                    player.sendMessage("§7=== §bTop 10 Kills §7===");
                    java.util.List<java.util.Map.Entry<String, Integer>> topKills = statsAPI.getTopKills(10);
                    if (topKills.isEmpty()) {
                        player.sendMessage("§cNenhum jogador encontrado!");
                    } else {
                        int position = 1;
                        for (java.util.Map.Entry<String, Integer> entry : topKills) {
                            String playerName = statsAPI.getPlayerName(entry.getKey());
                            if (playerName == null) playerName = "Desconhecido";
                            player.sendMessage("§e" + position + "º §7- §b" + playerName + " §7- §a" + entry.getValue() + " kills");
                            position++;
                        }
                    }
                } else if (args[1].equalsIgnoreCase("wins")) {
                    player.sendMessage("§7=== §bTop 10 Vitórias §7===");
                    java.util.List<java.util.Map.Entry<String, Integer>> topWins = statsAPI.getTopWins(10);
                    if (topWins.isEmpty()) {
                        player.sendMessage("§cNenhum jogador encontrado!");
                    } else {
                        int position = 1;
                        for (java.util.Map.Entry<String, Integer> entry : topWins) {
                            String playerName = statsAPI.getPlayerName(entry.getKey());
                            if (playerName == null) playerName = "Desconhecido";
                            player.sendMessage("§e" + position + "º §7- §b" + playerName + " §7- §a" + entry.getValue() + " vitórias");
                            position++;
                        }
                    }
                } else {
                    player.sendMessage("§cUtilize: /hg top <kills|wins>");
                }
                return true;
            }
        }
        
        return false;
    }
}

