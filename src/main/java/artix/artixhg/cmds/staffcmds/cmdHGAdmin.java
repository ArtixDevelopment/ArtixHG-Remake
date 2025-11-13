package artix.artixhg.cmds.staffcmds;

import artix.artixhg.manager.ArenaManager;
import artix.artixhg.manager.Manager;
import artix.artixhg.principal.Main;
import artix.artixhg.principal.StateEnum;
import artix.artixhg.utils.Permission;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class cmdHGAdmin implements CommandExecutor {
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player)) {
            return true;
        }
        
        Player player = (Player) sender;
        
        if (label.equalsIgnoreCase("hgadmin")) {
            if (!player.hasPermission(Permission.getInstance().ADMIN)) {
                player.sendMessage("§cVocê não tem permissão para usar este comando!");
                return true;
            }
            
            if (args.length == 0) {
                player.sendMessage("§cUtilize: /hgadmin <reload|start|stop|force> [arena]");
                return true;
            }
            
            if (args[0].equalsIgnoreCase("reload")) {
                Main.getPlugin().reloadConfigs();
                ArenaManager.getInstance().loadArenas();
                player.sendMessage("§aConfigurações recarregadas com sucesso!");
                return true;
            }
            
            if (args[0].equalsIgnoreCase("start")) {
                String arenaName = args.length > 1 ? args[1] : null;
                
                if (arenaName != null && !ArenaManager.getInstance().arenaExists(arenaName)) {
                    player.sendMessage("§cArena '" + arenaName + "' não encontrada!");
                    return true;
                }
                
                if (arenaName != null) {
                    ArenaManager.getInstance().setCurrentArena(arenaName);
                }
                
                if (Main.state == StateEnum.STARTING) {
                    Manager.getInstance().invincibilityTime();
                    player.sendMessage("§aVocê iniciou a partida" + (arenaName != null ? " na arena " + arenaName : "") + "!");
                    Manager.getInstance().sendWarn(player, "O " + player.getName() + " iniciou a partida!");
                } else {
                    player.sendMessage("§cA partida já iniciou.");
                }
                return true;
            }
            
            if (args[0].equalsIgnoreCase("stop")) {
                if (Main.state == StateEnum.STARTING) {
                    player.sendMessage("§cA partida ainda não iniciou!");
                    return true;
                }
                
                for (Player p : Bukkit.getOnlinePlayers()) {
                    if (artix.artixhg.api.PlayerAPI.getInstance().hasPlayer(p)) {
                        artix.artixhg.api.PlayerAPI.getInstance().removePlayer(p);
                        if (ArenaManager.getInstance().getCurrentArenaObject() != null && 
                            ArenaManager.getInstance().getCurrentArenaObject().getLobby() != null) {
                            p.teleport(ArenaManager.getInstance().getCurrentArenaObject().getLobby());
                        } else {
                            org.bukkit.Location spawn = Main.getPlugin().getServer().getWorlds().get(0).getSpawnLocation();
                            p.teleport(spawn);
                        }
                    }
                }
                
                Main.state = StateEnum.STARTING;
                artix.artixhg.utils.Countdown.getCountDown().cancel();
                Manager.getInstance().startingTime();
                
                Bukkit.broadcastMessage("§cA partida foi interrompida por um administrador!");
                Manager.getInstance().sendWarn(player, "O " + player.getName() + " parou a partida!");
                return true;
            }
            
            if (args[0].equalsIgnoreCase("force")) {
                String arenaName = args.length > 1 ? args[1] : null;
                
                if (arenaName != null && !ArenaManager.getInstance().arenaExists(arenaName)) {
                    player.sendMessage("§cArena '" + arenaName + "' não encontrada!");
                    return true;
                }
                
                if (arenaName != null) {
                    ArenaManager.getInstance().setCurrentArena(arenaName);
                }
                
                if (Main.state == StateEnum.STARTING) {
                    int minPlayers = Main.getPlugin().getConfig().getInt("timers.starting.min-players", 3);
                    int currentPlayers = 0;
                    for (Player p : Bukkit.getOnlinePlayers()) {
                        if (artix.artixhg.api.PlayerAPI.getInstance().hasPlayer(p)) {
                            currentPlayers++;
                        }
                    }
                    
                    if (currentPlayers < minPlayers) {
                        player.sendMessage("§cForçando início com apenas " + currentPlayers + " jogadores (mínimo: " + minPlayers + ")");
                    }
                    
                    Manager.getInstance().invincibilityTime();
                    player.sendMessage("§aVocê forçou o início da partida" + (arenaName != null ? " na arena " + arenaName : "") + "!");
                    Manager.getInstance().sendWarn(player, "O " + player.getName() + " forçou o início da partida!");
                } else {
                    player.sendMessage("§cA partida já iniciou.");
                }
                return true;
            }
        }
        
        return false;
    }
}

