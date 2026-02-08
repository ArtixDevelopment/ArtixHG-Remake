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
                player.sendMessage("§cUtilize: /hg <join|leave|list|vote|top|private|friends|cosmetic|report|watch|crate|clan|tournament|roulette>");
                return true;
            }
            
            if (args[0].equalsIgnoreCase("private")) {
                artix.artixhg.manager.PrivateRoomManager pr = artix.artixhg.manager.PrivateRoomManager.getInstance();
                artix.artixhg.manager.LobbyManager lobbyManager = artix.artixhg.manager.LobbyManager.getInstance();
                if (args.length < 2) {
                    player.sendMessage("§e/hg private create [senha] §7- Criar sala privada");
                    player.sendMessage("§e/hg private invite <jogador> §7- Convidar");
                    player.sendMessage("§e/hg private join <dono> [senha] §7- Entrar na sala");
                    player.sendMessage("§e/hg private leave §7- Sair da sala");
                    player.sendMessage("§e/hg private start §7- Iniciar partida (só dono)");
                    player.sendMessage("§e/hg private disband §7- Encerrar sala (só dono)");
                    return true;
                }
                if (args[1].equalsIgnoreCase("create")) {
                    if (Main.state != StateEnum.LOBBY || !lobbyManager.isEnabled()) {
                        player.sendMessage("§cDisponível apenas no lobby!");
                        return true;
                    }
                    String password = args.length > 2 ? args[2] : null;
                    artix.artixhg.manager.PrivateRoomManager.PrivateRoom room = pr.createRoom(player);
                    if (room != null) {
                        if (password != null && !password.isEmpty()) room.setPassword(password);
                        player.sendMessage("§aSalas privada criada! Use §e/hg private invite <jogador> §apara convidar.");
                    }
                    return true;
                }
                if (args[1].equalsIgnoreCase("invite")) {
                    if (args.length < 3) {
                        player.sendMessage("§cUse: /hg private invite <jogador>");
                        return true;
                    }
                    Player target = Bukkit.getPlayerExact(args[2]);
                    if (target == null || !target.isOnline()) {
                        player.sendMessage("§cJogador não encontrado.");
                        return true;
                    }
                    if (pr.invite(player, target)) {
                        player.sendMessage("§aVocê convidou §f" + target.getName() + "§a. Ele pode entrar com §e/hg private join " + player.getName());
                        target.sendMessage("§e" + player.getName() + " §ate convidou para uma sala privada! Use §f/hg private join " + player.getName() + " [senha]");
                    } else {
                        player.sendMessage("§cCrie uma sala primeiro: /hg private create");
                    }
                    return true;
                }
                if (args[1].equalsIgnoreCase("join")) {
                    if (args.length < 3) {
                        player.sendMessage("§cUse: /hg private join <dono> [senha]");
                        return true;
                    }
                    String password = args.length > 3 ? args[3] : "";
                    if (pr.joinRoom(player, args[2], password)) {
                        player.sendMessage("§aVocê entrou na sala privada de §f" + args[2] + "§a!");
                    } else {
                        player.sendMessage("§cSenha incorreta ou sala não encontrada.");
                    }
                    return true;
                }
                if (args[1].equalsIgnoreCase("leave")) {
                    pr.leaveRoom(player);
                    player.sendMessage("§aVocê saiu da sala privada.");
                    return true;
                }
                if (args[1].equalsIgnoreCase("start")) {
                    if (Main.state != StateEnum.LOBBY || !lobbyManager.isEnabled()) {
                        player.sendMessage("§cDisponível apenas no lobby!");
                        return true;
                    }
                    artix.artixhg.manager.PrivateRoomManager.PrivateRoom room = pr.getRoom(player);
                    if (room == null) {
                        player.sendMessage("§cVocê não é dono de nenhuma sala. Crie com /hg private create");
                        return true;
                    }
                    java.util.List<Player> members = pr.getMembersOnline(player);
                    if (members.size() < 2) {
                        player.sendMessage("§cÉ necessário pelo menos 2 jogadores na sala para iniciar!");
                        return true;
                    }
                    player.performCommand("hgadmin start private " + player.getName());
                    return true;
                }
                if (args[1].equalsIgnoreCase("disband")) {
                    pr.disbandRoom(player);
                    player.sendMessage("§aSalas privada encerrada.");
                    return true;
                }
                return true;
            }
            
            if (args[0].equalsIgnoreCase("friends")) {
                artix.artixhg.manager.FriendsManager fm = artix.artixhg.manager.FriendsManager.getInstance();
                if (args.length < 2) {
                    player.sendMessage("§e/hg friends add <jogador> §7- Adicionar amigo");
                    player.sendMessage("§e/hg friends remove <jogador> §7- Remover amigo");
                    player.sendMessage("§e/hg friends list §7- Listar amigos");
                    return true;
                }
                if (args[1].equalsIgnoreCase("add")) {
                    if (args.length < 3) {
                        player.sendMessage("§cUse: /hg friends add <jogador>");
                        return true;
                    }
                    Player target = Bukkit.getPlayerExact(args[2]);
                    if (target == null || !target.isOnline()) {
                        player.sendMessage("§cJogador não encontrado ou offline.");
                        return true;
                    }
                    if (fm.addFriend(player, target)) {
                        player.sendMessage("§aVocê adicionou §f" + target.getName() + " §acomo amigo!");
                        target.sendMessage("§a" + player.getName() + " §aadicionou você como amigo!");
                    } else {
                        player.sendMessage("§cEsse jogador já é seu amigo ou é você mesmo.");
                    }
                    return true;
                }
                if (args[1].equalsIgnoreCase("remove")) {
                    if (args.length < 3) {
                        player.sendMessage("§cUse: /hg friends remove <jogador>");
                        return true;
                    }
                    if (fm.removeFriendByName(player, args[2])) {
                        player.sendMessage("§aVocê removeu §f" + args[2] + " §ada lista de amigos.");
                    } else {
                        player.sendMessage("§cEsse jogador não está na sua lista.");
                    }
                    return true;
                }
                if (args[1].equalsIgnoreCase("list")) {
                    java.util.List<String> names = fm.getFriendNames(player);
                    if (names.isEmpty()) {
                        player.sendMessage("§eVocê não tem amigos adicionados. Use §f/hg friends add <jogador>");
                    } else {
                        player.sendMessage("§7=== §bAmigos §7(" + names.size() + ") ===");
                        for (String n : names) player.sendMessage("§f- §e" + n);
                    }
                    return true;
                }
                return true;
            }
            
            if (args[0].equalsIgnoreCase("watch")) {
                if (!player.hasPermission("artixhg.spectate")) {
                    player.sendMessage("§cVocê não tem permissão para assistir partidas ao vivo.");
                    return true;
                }
                if (Main.state == StateEnum.LOBBY || Main.state == StateEnum.END) {
                    player.sendMessage("§cNão há partida em andamento. Use §e/hg list §cpara ver salas.");
                    return true;
                }
                if (artix.artixhg.api.PlayerAPI.getInstance().hasPlayer(player)) {
                    player.sendMessage("§cVocê já está na partida! Use §e/hg desistir §cpara virar espectador.");
                    return true;
                }
                artix.artixhg.manager.Manager.getInstance().setSpectador(player);
                org.bukkit.World world = Bukkit.getWorlds().isEmpty() ? null : Bukkit.getWorlds().get(0);
                if (world != null) {
                    org.bukkit.Location tp = null;
                    for (Player inGame : artix.artixhg.api.PlayerAPI.getInstance().getPlayers()) {
                        if (inGame != null && inGame.isOnline() && inGame.getWorld() != null) {
                            tp = inGame.getLocation().add(0, 3, 0);
                            break;
                        }
                    }
                    if (tp == null) tp = world.getSpawnLocation();
                    if (tp != null) player.teleport(tp);
                }
                player.sendMessage("§aVocê entrou como espectador. Partida ao vivo!");
                return true;
            }

            if (args[0].equalsIgnoreCase("report")) {
                artix.artixhg.manager.ReportManager rm = artix.artixhg.manager.ReportManager.getInstance();
                if (args.length < 3) {
                    player.sendMessage("§eUse: /hg report <jogador> <motivo>");
                    long cooldown = rm.getCooldownSecondsLeft(player);
                    if (cooldown > 0) player.sendMessage("§7Cooldown: " + cooldown + "s restantes.");
                    return true;
                }
                String reportedName = args[1];
                String reason = String.join(" ", java.util.Arrays.copyOfRange(args, 2, args.length));
                if (reportedName.equalsIgnoreCase(player.getName())) {
                    player.sendMessage("§cVocê não pode reportar a si mesmo.");
                    return true;
                }
                if (!rm.submitReport(player, reportedName, reason)) {
                    long cooldown = rm.getCooldownSecondsLeft(player);
                    if (cooldown > 0) {
                        player.sendMessage("§cAguarde " + cooldown + " segundos para reportar novamente.");
                    } else {
                        player.sendMessage("§cNão foi possível enviar o report. Tente novamente.");
                    }
                    return true;
                }
                player.sendMessage("§aReport enviado! A equipe foi notificada.");
                return true;
            }

            if (args[0].equalsIgnoreCase("cosmetic")) {
                artix.artixhg.manager.CosmeticManager cm = artix.artixhg.manager.CosmeticManager.getInstance();
                if (args.length < 2) {
                    player.sendMessage("§e/hg cosmetic particle <tipo|off> §7- Partícula ao redor do corpo");
                    player.sendMessage("§e/hg cosmetic title <título|off> §7- Título no chat (use & para cores)");
                    player.sendMessage("§eTipos de partícula: §f" + String.join("§7, §f", cm.getAvailableParticles()));
                    return true;
                }
                if (args[1].equalsIgnoreCase("particle")) {
                    if (args.length < 3) {
                        String current = cm.getParticle(player);
                        player.sendMessage("§ePartícula atual: §f" + (current != null ? current : "nenhuma"));
                        player.sendMessage("§eUse: /hg cosmetic particle <tipo|off>");
                        return true;
                    }
                    if ("off".equalsIgnoreCase(args[2])) {
                        cm.setParticle(player, null);
                        player.sendMessage("§aPartícula desativada.");
                    } else {
                        cm.setParticle(player, args[2]);
                        player.sendMessage("§aPartícula definida: §f" + args[2]);
                    }
                    return true;
                }
                if (args[1].equalsIgnoreCase("title")) {
                    if (args.length < 3) {
                        String current = cm.getTitle(player);
                        player.sendMessage("§eTítulo atual: " + (current.isEmpty() ? "§7nenhum" : current));
                        player.sendMessage("§eUse: /hg cosmetic title <título|off> §7(ex: &6[Campeão])");
                        return true;
                    }
                    if ("off".equalsIgnoreCase(args[2])) {
                        cm.setTitle(player, null);
                        player.sendMessage("§aTítulo desativado.");
                    } else {
                        String title = String.join(" ", java.util.Arrays.copyOfRange(args, 2, args.length));
                        cm.setTitle(player, title);
                        player.sendMessage("§aTítulo definido. No chat aparecerá: " + org.bukkit.ChatColor.translateAlternateColorCodes('&', title));
                    }
                    return true;
                }
                return true;
            }

            if (args[0].equalsIgnoreCase("crate")) {
                artix.artixhg.manager.CrateManager cm = artix.artixhg.manager.CrateManager.getInstance();
                if (args.length < 2) {
                    player.sendMessage("§e/hg crate list §7- Ver suas caixas");
                    player.sendMessage("§e/hg crate open [tipo] §7- Abrir uma caixa (tipo: common, rare, etc.)");
                    return true;
                }
                if (args[1].equalsIgnoreCase("list")) {
                    java.util.Map<String, Integer> map = cm.getPlayerCrates(player);
                    if (map.isEmpty()) {
                        player.sendMessage("§7Você não tem caixas.");
                    } else {
                        player.sendMessage("§eSuas caixas:");
                        for (java.util.Map.Entry<String, Integer> e : map.entrySet()) {
                            artix.artixhg.manager.CrateManager.Crate c = cm.getCrate(e.getKey());
                            String name = c != null ? org.bukkit.ChatColor.translateAlternateColorCodes('&', c.getDisplayName()) : e.getKey();
                            player.sendMessage("§7- " + name + " §fx" + e.getValue());
                        }
                    }
                    return true;
                }
                if (args[1].equalsIgnoreCase("open")) {
                    String crateId = args.length >= 3 ? args[2] : null;
                    if (crateId == null) {
                        java.util.Map<String, Integer> map = cm.getPlayerCrates(player);
                        if (map.isEmpty()) {
                            player.sendMessage("§cVocê não tem caixas. Use §e/hg crate open <tipo>");
                            return true;
                        }
                        crateId = map.keySet().iterator().next();
                    }
                    cm.openCrate(player, crateId);
                    return true;
                }
                return true;
            }

            if (args[0].equalsIgnoreCase("clan")) {
                artix.artixhg.manager.ClanManager cm = artix.artixhg.manager.ClanManager.getInstance();
                if (args.length < 2) {
                    player.sendMessage("§e/hg clan create <tag> <nome> §7- Criar clã (tag 2-5 letras)");
                    player.sendMessage("§e/hg clan invite <jogador> §7- Convidar");
                    player.sendMessage("§e/hg clan accept §7- Aceitar convite");
                    player.sendMessage("§e/hg clan leave §7- Sair do clã");
                    player.sendMessage("§e/hg clan disband §7- Dissolver (só líder)");
                    player.sendMessage("§e/hg clan bank §7- Ver banco");
                    player.sendMessage("§e/hg clan deposit <valor> §7- Depositar coins");
                    return true;
                }
                if (args[1].equalsIgnoreCase("create")) {
                    if (args.length < 4) {
                        player.sendMessage("§cUse: /hg clan create <tag> <nome> §7(ex: /hg clan create ARTX Artix)");
                        return true;
                    }
                    String err = cm.create(player, args[2], String.join(" ", java.util.Arrays.copyOfRange(args, 3, args.length)));
                    if (err != null) player.sendMessage(err);
                    else player.sendMessage("§aClã criado! Tag: §e[" + args[2].toUpperCase() + "] §aNome: §f" + String.join(" ", java.util.Arrays.copyOfRange(args, 3, args.length)));
                    return true;
                }
                if (args[1].equalsIgnoreCase("invite")) {
                    if (args.length < 3) {
                        player.sendMessage("§cUse: /hg clan invite <jogador>");
                        return true;
                    }
                    Player target = Bukkit.getPlayerExact(args[2]);
                    if (target == null || !target.isOnline()) {
                        player.sendMessage("§cJogador não encontrado.");
                        return true;
                    }
                    String err = cm.invite(player, target);
                    if (err != null) player.sendMessage(err);
                    else {
                        player.sendMessage("§aConvite enviado para §e" + target.getName());
                        target.sendMessage("§e" + player.getName() + " §7convidou você para o clã! Use §a/hg clan accept §7para entrar.");
                    }
                    return true;
                }
                if (args[1].equalsIgnoreCase("accept")) {
                    String err = cm.accept(player);
                    if (err != null) player.sendMessage(err);
                    else player.sendMessage("§aVocê entrou no clã!");
                    return true;
                }
                if (args[1].equalsIgnoreCase("leave")) {
                    String err = cm.leave(player);
                    if (err != null) player.sendMessage(err);
                    else player.sendMessage("§aVocê saiu do clã.");
                    return true;
                }
                if (args[1].equalsIgnoreCase("disband")) {
                    String err = cm.disband(player);
                    if (err != null) player.sendMessage(err);
                    else player.sendMessage("§aClã dissolvido.");
                    return true;
                }
                if (args[1].equalsIgnoreCase("bank")) {
                    artix.artixhg.manager.ClanManager.Clan clan = cm.getClan(player);
                    if (clan == null) {
                        player.sendMessage("§cVocê não está em um clã.");
                        return true;
                    }
                    player.sendMessage("§eBanco do clã §f" + clan.getName() + " §e[§f" + clan.getTag() + "§e]: §a" + clan.getBank() + " coins");
                    return true;
                }
                if (args[1].equalsIgnoreCase("deposit")) {
                    if (args.length < 3) {
                        player.sendMessage("§cUse: /hg clan deposit <valor>");
                        return true;
                    }
                    int amount;
                    try { amount = Integer.parseInt(args[2]); } catch (NumberFormatException e) { amount = 0; }
                    if (amount <= 0) {
                        player.sendMessage("§cValor inválido.");
                        return true;
                    }
                    String err = cm.deposit(player, amount);
                    if (err != null) player.sendMessage(err);
                    else player.sendMessage("§aVocê depositou §e" + amount + " coins §ano banco do clã.");
                    return true;
                }
                return true;
            }

            if (args[0].equalsIgnoreCase("roulette")) {
                artix.artixhg.manager.WeeklyRouletteManager wrm = artix.artixhg.manager.WeeklyRouletteManager.getInstance();
                if (!wrm.canSpin(player)) {
                    long ms = wrm.getNextSpinInMs(player);
                    long days = ms / (24 * 60 * 60 * 1000);
                    long hours = (ms % (24 * 60 * 60 * 1000)) / (60 * 60 * 1000);
                    player.sendMessage("§cRoleta semanal disponível em §e" + days + "d " + hours + "h§c. Use §e/hg roulette §cpara girar.");
                    return true;
                }
                if (wrm.spin(player)) {
                    // message sent inside spin()
                } else {
                    player.sendMessage("§cVocê já girou esta semana. Tente novamente mais tarde.");
                }
                return true;
            }

            if (args[0].equalsIgnoreCase("tournament")) {
                artix.artixhg.manager.TournamentManager tm = artix.artixhg.manager.TournamentManager.getInstance();
                if (args.length < 2) {
                    player.sendMessage("§e/hg tournament list §7- Listar torneios abertos");
                    player.sendMessage("§e/hg tournament register [id] §7- Inscrever-se");
                    return true;
                }
                if (args[1].equalsIgnoreCase("list")) {
                    java.util.Collection<artix.artixhg.manager.TournamentManager.Tournament> all = tm.getAllTournaments();
                    long now = System.currentTimeMillis();
                    int n = 0;
                    for (artix.artixhg.manager.TournamentManager.Tournament t : all) {
                        if (t.getStatus() != artix.artixhg.manager.TournamentManager.TournamentStatus.REGISTRATION) continue;
                        if (t.getRegistrationEndTime() < now) continue;
                        n++;
                        player.sendMessage("§e" + t.getId() + " §7- §f" + t.getName() + " §7(" + t.getParticipants().size() + "/" + t.getMaxParticipants() + ")");
                    }
                    if (n == 0) player.sendMessage("§7Nenhum torneio com inscrições abertas.");
                    return true;
                }
                if (args[1].equalsIgnoreCase("register")) {
                    String id = args.length >= 3 ? args[2] : null;
                    if (id == null) {
                        player.sendMessage("§cUse: /hg tournament register <id> §7(veja os IDs com /hg tournament list)");
                        return true;
                    }
                    if (tm.registerPlayer(player, id)) {
                        // message sent inside registerPlayer
                    } else {
                        player.sendMessage("§cNão foi possível se inscrever. Torneio cheio, já inscrito ou inscrições encerradas.");
                    }
                    return true;
                }
                return true;
            }

            if (args[0].equalsIgnoreCase("join")) {
                artix.artixhg.manager.LobbyManager lobbyManager = artix.artixhg.manager.LobbyManager.getInstance();
                artix.artixhg.manager.ArenaManager arenaManager = artix.artixhg.manager.ArenaManager.getInstance();

                if (Main.state == StateEnum.LOBBY && lobbyManager.isEnabled()) {
                    if (args.length < 2) {
                        player.sendMessage("§cUse: /hg join <sala>");
                        player.sendMessage("§eUse /hg list para ver as salas disponíveis.");
                        return true;
                    }
                    String arenaName = args[1];
                    if (!arenaManager.arenaExists(arenaName)) {
                        player.sendMessage(lobbyManager.getMessage("no-room"));
                        return true;
                    }
                    if (!lobbyManager.isRoomAvailable(arenaName)) {
                        player.sendMessage(lobbyManager.getMessage("no-room"));
                        return true;
                    }
                    if (lobbyManager.getPlayerArena(player) != null) {
                        player.sendMessage("§cVocê já está em uma sala! Use /hg leave para sair.");
                        return true;
                    }
                    artix.artixhg.manager.ArenaManager.Arena arena = arenaManager.getArena(arenaName);
                    if (lobbyManager.getPlayersInArena(arenaName).size() >= arena.getMaxPlayers()) {
                        player.sendMessage(lobbyManager.getMessage("room-full", "{max}", String.valueOf(arena.getMaxPlayers())));
                        return true;
                    }
                    if (lobbyManager.addToArena(player, arenaName)) {
                        player.sendMessage(lobbyManager.getMessage("join-room", "{arena}", arena.getDisplayName()));
                    }
                    return true;
                }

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
                    if (!arenaManager.arenaExists(arenaName)) {
                        player.sendMessage("§cArena '" + arenaName + "' não encontrada!");
                        player.sendMessage("§cUse /hg list para ver arenas disponíveis");
                        return true;
                    }
                    
                    artix.artixhg.manager.ArenaManager.Arena arena = arenaManager.getArena(arenaName);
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
                    
                    arenaManager.setCurrentArena(arenaName);
                }
                
                PlayerAPI.getInstance().addPlayer(player);
                player.sendMessage("§aVocê entrou na partida" + (arenaName != null ? " na arena " + arenaName : "") + "!");
                Bukkit.broadcastMessage("§a" + player.getName() + " entrou na partida!");
                return true;
            }
            
            if (args[0].equalsIgnoreCase("leave")) {
                artix.artixhg.manager.LobbyManager lobbyManager = artix.artixhg.manager.LobbyManager.getInstance();
                if (Main.state == StateEnum.LOBBY && lobbyManager.isEnabled()) {
                    if (lobbyManager.getPlayerArena(player) == null) {
                        player.sendMessage(lobbyManager.getMessage("not-in-room"));
                        return true;
                    }
                    lobbyManager.removeFromArena(player, true);
                    player.sendMessage(lobbyManager.getMessage("leave-room"));
                    return true;
                }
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
            
            if (args[0].equalsIgnoreCase("vote")) {
                artix.artixhg.manager.LobbyManager lobbyManager = artix.artixhg.manager.LobbyManager.getInstance();
                if (Main.state != StateEnum.LOBBY || !lobbyManager.isEnabled()) {
                    player.sendMessage("§cVocê só pode votar no lobby!");
                    return true;
                }
                if (args.length < 2) {
                    player.sendMessage("§cUse: /hg vote <mapa>");
                    player.sendMessage("§eUse /hg list para ver os mapas disponíveis.");
                    return true;
                }
                artix.artixhg.manager.MapVoteManager voteMgr = artix.artixhg.manager.MapVoteManager.getInstance();
                if (!voteMgr.isVoteEnabled()) {
                    player.sendMessage(lobbyManager.getMessage("vote-disabled"));
                    return true;
                }
                if (!voteMgr.vote(player, args[1])) {
                    if (artix.artixhg.manager.ArenaManager.getInstance().arenaExists(args[1])) {
                        player.sendMessage(lobbyManager.getMessage("vote-arena-unavailable"));
                    } else {
                        player.sendMessage(lobbyManager.getMessage("vote-invalid"));
                    }
                    return true;
                }
                artix.artixhg.manager.ArenaManager.Arena arena = artix.artixhg.manager.ArenaManager.getInstance().getArena(args[1]);
                String displayName = arena != null ? arena.getDisplayName() : args[1];
                player.sendMessage(lobbyManager.getMessage("vote-success", "{arena}", displayName));
                return true;
            }
            
            if (args[0].equalsIgnoreCase("list")) {
                artix.artixhg.manager.LobbyManager lobbyManager = artix.artixhg.manager.LobbyManager.getInstance();
                artix.artixhg.manager.ArenaManager arenaManager = artix.artixhg.manager.ArenaManager.getInstance();

                player.sendMessage("§7=== §bEstado §7===");
                player.sendMessage("§fEstado: §b" + Main.state.name());
                player.sendMessage("§fJogadores online: §b" + Bukkit.getOnlinePlayers().size());

                if (Main.state == StateEnum.LOBBY && lobbyManager.isEnabled()) {
                    player.sendMessage("");
                    player.sendMessage("§7=== §bSalas Disponíveis §7===");
                    java.util.Map<String, Integer> voteCounts = artix.artixhg.manager.MapVoteManager.getInstance().getVoteCounts();
                    for (String arenaId : lobbyManager.getAvailableRoomIds()) {
                        artix.artixhg.manager.ArenaManager.Arena arena = arenaManager.getArena(arenaId);
                        if (arena == null) continue;
                        int inRoom = lobbyManager.getPlayersInArena(arenaId).size();
                        int votes = voteCounts.getOrDefault(arenaId.toLowerCase(), 0);
                        String voteStr = votes > 0 ? " §8| §a" + votes + " voto(s)" : "";
                        player.sendMessage("§e" + arena.getName() + " §7- §b" + arena.getDisplayName() +
                            " §7(§f" + inRoom + "/" + arena.getMaxPlayers() + " jogadores§7)" + voteStr + " §8- §f/hg join " + arena.getName() + " §8| §f/hg vote " + arena.getName());
                    }
                    return true;
                }

                int playersInGame = 0;
                for (Player p : Bukkit.getOnlinePlayers()) {
                    if (PlayerAPI.getInstance().hasPlayer(p)) playersInGame++;
                }
                player.sendMessage("§fJogadores na partida: §b" + playersInGame);
                if (arenaManager.getCurrentArena() != null) {
                    player.sendMessage("§fArena atual: §b" + arenaManager.getCurrentArena());
                }
                player.sendMessage("");
                player.sendMessage("§7=== §bArenas Disponíveis §7===");
                for (artix.artixhg.manager.ArenaManager.Arena arena : arenaManager.getArenas()) {
                    int arenaPlayers = 0;
                    if (arena.getName().equals(arenaManager.getCurrentArena())) {
                        arenaPlayers = playersInGame;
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

