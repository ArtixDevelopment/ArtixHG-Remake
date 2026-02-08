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
                player.sendMessage("§cUtilize: /hgadmin <reload|start|stop|force|npc> [arena]");
                return true;
            }

            if (args[0].equalsIgnoreCase("npc")) {
                artix.artixhg.manager.NpcManager npcManager = artix.artixhg.manager.NpcManager.getInstance();
                if (!npcManager.isEnabled()) {
                    player.sendMessage("§cNPCs estão desativados no npc.yml (enabled: true para ativar).");
                    return true;
                }
                if (args.length < 2) {
                    player.sendMessage("§e/hgadmin npc set <id> §7- Define a posição do NPC no lobby (onde você está)");
                    player.sendMessage("§e/hgadmin npc list §7- Lista os IDs dos NPCs configurados");
                    return true;
                }
                if (args[1].equalsIgnoreCase("list")) {
                    java.util.List<String> ids = npcManager.getNpcIds();
                    if (ids.isEmpty()) {
                        player.sendMessage("§cNenhum NPC configurado em npc.yml.");
                        return true;
                    }
                    player.sendMessage("§7NPCs: §b" + String.join("§7, §b", ids));
                    return true;
                }
                if (args[1].equalsIgnoreCase("set")) {
                    if (args.length < 3) {
                        player.sendMessage("§cUse: /hgadmin npc set <id>");
                        player.sendMessage("§7Ex.: /hgadmin npc set kit_selector");
                        return true;
                    }
                    String id = args[2];
                    if (!npcManager.hasNpcId(id)) {
                        player.sendMessage("§cNPC com id '" + id + "' não encontrado no npc.yml. Use /hgadmin npc list.");
                        return true;
                    }
                    org.bukkit.Location loc = player.getLocation();
                    if (npcManager.setNpcLocation(id, loc)) {
                        player.sendMessage("§aPosição do NPC §b" + id + " §adefinida no lobby!");
                        if (artix.artixhg.integration.CitizensNpcIntegration.isLoaded()) {
                            artix.artixhg.integration.CitizensNpcIntegration.updateNpcLocation(id, loc);
                            player.sendMessage("§7NPC movido para sua posição.");
                        }
                    } else {
                        player.sendMessage("§cErro ao salvar posição do NPC.");
                    }
                    return true;
                }
                return true;
            }
            
            if (args[0].equalsIgnoreCase("reload")) {
                Main.getPlugin().reloadConfigs();
                ArenaManager.getInstance().loadArenas();
                artix.artixhg.manager.TournamentManager.getInstance().load();
                artix.artixhg.manager.WeeklyRouletteManager.getInstance().load();
                player.sendMessage("§aConfigurações recarregadas com sucesso!");
                return true;
            }

            if (args[0].equalsIgnoreCase("tournament")) {
                artix.artixhg.manager.TournamentManager tm = artix.artixhg.manager.TournamentManager.getInstance();
                if (args.length < 2) {
                    player.sendMessage("§e/hgadmin tournament create <id> <nome> <max> <minutos_inscricao>");
                    player.sendMessage("§e/hgadmin tournament start <id>");
                    return true;
                }
                if (args[1].equalsIgnoreCase("create")) {
                    if (args.length < 6) {
                        player.sendMessage("§cUse: /hgadmin tournament create <id> <nome> <max> <minutos_inscricao>");
                        return true;
                    }
                    String id = args[2];
                    String name = args.length > 6 ? String.join(" ", java.util.Arrays.copyOfRange(args, 3, args.length - 2)) : args[3];
                    int max;
                    int regMin;
                    try {
                        max = Integer.parseInt(args[args.length - 2]);
                        regMin = Integer.parseInt(args[args.length - 1]);
                    } catch (NumberFormatException e) {
                        player.sendMessage("§cMax e minutos devem ser números.");
                        return true;
                    }
                    if (max < 2 || regMin < 1) {
                        player.sendMessage("§cMax >= 2 e minutos >= 1.");
                        return true;
                    }
                    long now = System.currentTimeMillis();
                    long regEnd = now + regMin * 60L * 1000L;
                    long startTime = regEnd;
                    tm.createTournament(id, name, startTime, regEnd, max, new java.util.HashMap<>());
                    player.sendMessage("§aTorneio §e" + id + " §acriado! Nome: §f" + name + "§a. Inscrições por §e" + regMin + "§a min. Jogadores usam §e/hg tournament register " + id);
                    return true;
                }
                if (args[1].equalsIgnoreCase("start")) {
                    if (args.length < 3) {
                        player.sendMessage("§cUse: /hgadmin tournament start <id>");
                        return true;
                    }
                    if (tm.startTournament(args[2])) {
                        player.sendMessage("§aTorneio iniciado!");
                    } else {
                        player.sendMessage("§cTorneio não encontrado, já iniciado ou com menos de 2 inscritos.");
                    }
                    return true;
                }
                return true;
            }
            
            if (args[0].equalsIgnoreCase("start")) {
                String arenaName = args.length > 1 ? args[1] : null;
                String privateOwnerName = args.length > 2 ? args[2] : null;
                artix.artixhg.manager.LobbyManager lobbyManager = artix.artixhg.manager.LobbyManager.getInstance();
                ArenaManager arenaManager = ArenaManager.getInstance();

                if (Main.state == StateEnum.LOBBY && "mode".equalsIgnoreCase(arenaName) && args.length >= 3) {
                    String modeId = args[2];
                    String arenaForMode = args.length >= 4 ? args[3] : null;
                    java.util.List<Player> inMode = artix.artixhg.manager.GameModeQueueManager.getInstance().getPlayersInMode(modeId);
                    int minPlayers = Main.getPlugin().getConfig().getInt("game-modes.min-players-per-mode", 2);
                    if (inMode.size() < minPlayers) {
                        player.sendMessage("§cModo §e" + modeId + "§c precisa de pelo menos §e" + minPlayers + "§c jogadores na fila. Atual: §e" + inMode.size());
                        return true;
                    }
                    if (arenaForMode == null) {
                        arenaForMode = artix.artixhg.manager.MapVoteManager.getInstance().getWinningArena();
                        if (arenaForMode == null && lobbyManager.isEnabled()) {
                            for (String id : lobbyManager.getAvailableRoomIds()) {
                                arenaForMode = id;
                                break;
                            }
                        }
                        if (arenaForMode == null) {
                            for (String id : arenaManager.getArenas().stream().map(ArenaManager.Arena::getName).collect(java.util.stream.Collectors.toList())) {
                                arenaForMode = id;
                                break;
                            }
                        }
                    }
                    if (arenaForMode == null || !arenaManager.arenaExists(arenaForMode)) {
                        player.sendMessage("§cNenhuma arena disponível. Use: /hgadmin start mode <modo> [arena]");
                        return true;
                    }
                    ArenaManager.Arena arena = arenaManager.getArena(arenaForMode);
                    arenaManager.setCurrentArena(arenaForMode);
                    artix.artixhg.manager.MapVoteManager.getInstance().clearVotes();
                    java.util.List<org.bukkit.Location> spawns = arena.getSpawns();
                    int spawnIndex = 0;
                    for (Player p : inMode) {
                        artix.artixhg.api.PlayerAPI.getInstance().addPlayer(p);
                        if (spawns != null && !spawns.isEmpty()) {
                            org.bukkit.Location loc = spawns.get(spawnIndex % spawns.size());
                            if (loc != null && loc.getWorld() != null) p.teleport(loc);
                            spawnIndex++;
                        }
                    }
                    int teamSize = artix.artixhg.manager.GameModeQueueManager.getTeamSizeForMode(modeId);
                    artix.artixhg.manager.TeamManager.getInstance().createTeamsFromList(inMode, teamSize);
                    artix.artixhg.manager.GameModeManager.getInstance().setCurrentModeByQueueId(modeId);
                    Manager.getInstance().startingTime();
                    player.sendMessage("§aPartida modo §e" + modeId + "§a iniciada na arena §b" + arenaForMode + "§a com §e" + inMode.size() + "§a jogador(es)!");
                    return true;
                }

                if (Main.state == StateEnum.LOBBY && lobbyManager.isEnabled() && "private".equalsIgnoreCase(arenaName) && privateOwnerName != null) {
                    Player owner = Bukkit.getPlayerExact(privateOwnerName);
                    if (owner == null || !owner.isOnline()) {
                        player.sendMessage("§cJogador '" + privateOwnerName + "' não encontrado!");
                        return true;
                    }
                    java.util.List<Player> inArena = artix.artixhg.manager.PrivateRoomManager.getInstance().getMembersOnline(owner);
                    if (inArena.size() < 2) {
                        player.sendMessage("§cSalas privada precisa de pelo menos 2 jogadores!");
                        return true;
                    }
                    String chosenArena = artix.artixhg.manager.MapVoteManager.getInstance().getWinningArena();
                    if (chosenArena == null) {
                        for (String id : lobbyManager.getAvailableRoomIds()) {
                            chosenArena = id;
                            break;
                        }
                    }
                    if (chosenArena == null || !arenaManager.arenaExists(chosenArena)) {
                        player.sendMessage("§cNenhuma arena disponível. Configure arenas no config.");
                        return true;
                    }
                    ArenaManager.Arena arena = arenaManager.getArena(chosenArena);
                    arenaManager.setCurrentArena(chosenArena);
                    artix.artixhg.manager.MapVoteManager.getInstance().clearVotes();
                    java.util.List<org.bukkit.Location> spawns = arena.getSpawns();
                    int spawnIndex = 0;
                    for (Player p : inArena) {
                        artix.artixhg.api.PlayerAPI.getInstance().addPlayer(p);
                        if (spawns != null && !spawns.isEmpty()) {
                            org.bukkit.Location loc = spawns.get(spawnIndex % spawns.size());
                            if (loc != null && loc.getWorld() != null) p.teleport(loc);
                            spawnIndex++;
                        }
                    }
                    artix.artixhg.manager.GameModeManager.getInstance().resetToNormal();
                    Manager.getInstance().startingTime();
                    player.sendMessage("§aPartida privada iniciada na arena " + chosenArena + " com " + inArena.size() + " jogador(es)!");
                    return true;
                }

                if (Main.state == StateEnum.LOBBY && lobbyManager.isEnabled()) {
                    if (arenaName == null || arenaName.isEmpty()) {
                        arenaName = artix.artixhg.manager.MapVoteManager.getInstance().getWinningArena();
                        if (arenaName == null) {
                            for (String id : lobbyManager.getAvailableRoomIds()) {
                                if (!lobbyManager.getPlayersInArena(id).isEmpty()) {
                                    arenaName = id;
                                    break;
                                }
                            }
                        }
                        if (arenaName == null) {
                            player.sendMessage("§cUse: /hgadmin start <arena> ou peça que jogadores votem com /hg vote <arena>");
                            return true;
                        }
                        player.sendMessage("§eUsando arena: §b" + arenaName + (artix.artixhg.manager.MapVoteManager.getInstance().getWinningArena() != null ? " §7(votação)" : ""));
                    }
                    if (!arenaManager.arenaExists(arenaName)) {
                        player.sendMessage("§cArena '" + arenaName + "' não encontrada!");
                        return true;
                    }
                    java.util.List<Player> inArena = lobbyManager.getPlayersInArena(arenaName);
                    if (inArena.isEmpty()) {
                        player.sendMessage("§cNenhum jogador na sala " + arenaName + "! Peça que usem /hg join " + arenaName);
                        return true;
                    }
                    ArenaManager.Arena arena = arenaManager.getArena(arenaName);
                    arenaManager.setCurrentArena(arenaName);
                    artix.artixhg.manager.MapVoteManager.getInstance().clearVotes();
                    java.util.List<org.bukkit.Location> spawns = arena.getSpawns();
                    int spawnIndex = 0;
                    for (Player p : inArena) {
                        artix.artixhg.api.PlayerAPI.getInstance().addPlayer(p);
                        if (spawns != null && !spawns.isEmpty()) {
                            org.bukkit.Location loc = spawns.get(spawnIndex % spawns.size());
                            if (loc != null && loc.getWorld() != null) p.teleport(loc);
                            spawnIndex++;
                        }
                    }
                    artix.artixhg.manager.GameModeManager.getInstance().resetToNormal();
                    Manager.getInstance().startingTime();
                    player.sendMessage("§aPartida iniciada na arena " + arenaName + " com " + inArena.size() + " jogador(es)!");
                    Manager.getInstance().sendWarn(player, "A partida na arena " + arenaName + " foi iniciada por " + player.getName() + "!");
                    return true;
                }

                if (arenaName != null && !arenaManager.arenaExists(arenaName)) {
                    player.sendMessage("§cArena '" + arenaName + "' não encontrada!");
                    return true;
                }
                if (arenaName != null) {
                    arenaManager.setCurrentArena(arenaName);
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

