package artix.artixhg.cmds.servercmds;

import artix.artixhg.manager.ArenaManager;
import artix.artixhg.manager.Manager;
import artix.artixhg.utils.Permission;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class cmdArenaConfig implements CommandExecutor {
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player)) {
            return true;
        }
        
        Player player = (Player) sender;
        
        if (!player.hasPermission(Permission.getInstance().ARENAS)) {
            player.sendMessage("§cVocê não tem permissão para usar este comando!");
            return true;
        }
        
        if (args.length < 2) {
            player.sendMessage("§cUtilize:");
            player.sendMessage("§c/arena create <nome> <display> <mundo> <max> <min> <borda> <minborda>");
            player.sendMessage("§c/arena setspawn <nome> [número] §7- Número = índice do spawn (0, 1, 2...)");
            player.sendMessage("§c/arena removespawn <nome> <número>");
            player.sendMessage("§c/arena setlobby <nome>");
            player.sendMessage("§c/arena addchest <nome>");
            player.sendMessage("§c/arena list");
            return true;
        }
        
        String subCommand = args[0].toLowerCase();
        String arenaName = args[1];
        
        if (subCommand.equals("create")) {
            if (args.length < 8) {
                player.sendMessage("§cUtilize: /arena create <nome> <display> <mundo> <max> <min> <borda> <minborda>");
                return true;
            }
            
            String display = args[2];
            String world = args[3];
            int max = Integer.parseInt(args[4]);
            int min = Integer.parseInt(args[5]);
            int border = Integer.parseInt(args[6]);
            int minBorder = Integer.parseInt(args[7]);
            
            ArenaManager.getInstance().createArena(arenaName, display, world, max, min, border, minBorder);
            player.sendMessage("§aArena '" + arenaName + "' criada com sucesso!");
            Manager.getInstance().sendWarn(player, "O " + player.getName() + " criou a arena " + arenaName + "!");
            return true;
        }
        
        if (subCommand.equals("setspawn")) {
            ArenaManager.Arena arena = ArenaManager.getInstance().getArena(arenaName);
            if (arena == null) {
                player.sendMessage("§cArena '" + arenaName + "' não encontrada!");
                return true;
            }
            if (args.length >= 3) {
                try {
                    int index = Integer.parseInt(args[2]);
                    if (index < 0) {
                        player.sendMessage("§cO número do spawn deve ser >= 0.");
                        return true;
                    }
                    arena.setSpawnAt(index, player.getLocation().clone());
                    ArenaManager.getInstance().saveArenas();
                    player.sendMessage("§aSpawn §f#" + index + " §adefinido na arena '" + arenaName + "'! (Total: " + arena.getSpawns().size() + " spawns)");
                } catch (NumberFormatException e) {
                    player.sendMessage("§cNúmero inválido. Use: /arena setspawn <nome> <número>");
                }
            } else {
                arena.addSpawn(player.getLocation().clone());
                ArenaManager.getInstance().saveArenas();
                player.sendMessage("§aSpawn adicionado à arena '" + arenaName + "'! (Total: " + arena.getSpawns().size() + " spawns)");
            }
            return true;
        }
        if (subCommand.equals("removespawn")) {
            if (args.length < 3) {
                player.sendMessage("§cUse: /arena removespawn <nome> <número>");
                return true;
            }
            ArenaManager.Arena arena = ArenaManager.getInstance().getArena(arenaName);
            if (arena == null) {
                player.sendMessage("§cArena '" + arenaName + "' não encontrada!");
                return true;
            }
            try {
                int index = Integer.parseInt(args[2]);
                arena.removeSpawnAt(index);
                ArenaManager.getInstance().saveArenas();
                player.sendMessage("§aSpawn §f#" + index + " §aremovido da arena '" + arenaName + "'.");
            } catch (NumberFormatException e) {
                player.sendMessage("§cNúmero inválido.");
            }
            return true;
        }
        
        if (subCommand.equals("setlobby")) {
            ArenaManager.Arena arena = ArenaManager.getInstance().getArena(arenaName);
            if (arena == null) {
                player.sendMessage("§cArena '" + arenaName + "' não encontrada!");
                return true;
            }
            
            arena.setLobby(player.getLocation());
            ArenaManager.getInstance().saveArenas();
            player.sendMessage("§aLobby da arena '" + arenaName + "' definido!");
            return true;
        }
        
        if (subCommand.equals("addchest")) {
            ArenaManager.Arena arena = ArenaManager.getInstance().getArena(arenaName);
            if (arena == null) {
                player.sendMessage("§cArena '" + arenaName + "' não encontrada!");
                return true;
            }
            
            org.bukkit.util.BlockIterator iterator = new org.bukkit.util.BlockIterator(player, 10);
            Block block = null;
            while (iterator.hasNext()) {
                Block b = iterator.next();
                if (b.getType() == org.bukkit.Material.CHEST || b.getType() == org.bukkit.Material.TRAPPED_CHEST) {
                    block = b;
                    break;
                }
                if (b.getType() != org.bukkit.Material.AIR) {
                    break;
                }
            }
            
            if (block == null) {
                player.sendMessage("§cVocê precisa estar olhando para um baú!");
                return true;
            }
            
            arena.addChest(block.getLocation());
            ArenaManager.getInstance().saveArenas();
            player.sendMessage("§aBaú adicionado à arena '" + arenaName + "'!");
            return true;
        }
        
        if (subCommand.equals("list")) {
            player.sendMessage("§7=== §bArenas Disponíveis §7===");
            for (ArenaManager.Arena arena : ArenaManager.getInstance().getArenas()) {
                player.sendMessage("§e" + arena.getName() + " §7- §b" + arena.getDisplayName() + 
                    " §7(§f" + arena.getSpawns().size() + " spawns, " + arena.getChests().size() + " baús§7)");
            }
            return true;
        }
        
        return false;
    }
}

