package artix.artixhg.cmds.staffcmds;

import artix.artixhg.manager.Manager;
import artix.artixhg.principal.Main;
import artix.artixhg.utils.Permission;
import artix.artixhg.utils.Schematic;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.util.ArrayList;

public class cmdMap implements CommandExecutor {
    
    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Este comando só pode ser usado por jogadores!");
            return true;
        }
        
        Player player = (Player) sender;
        
        if (!player.hasPermission(Permission.getInstance().ADMIN)) {
            player.sendMessage(ChatColor.RED + "Você não tem permissão para usar este comando!");
            return true;
        }
        
        if (args.length == 0) {
            sendHelp(player);
            return true;
        }
        
        String subCommand = args[0].toLowerCase();
        
        switch (subCommand) {
            case "set":
                handleSet(player, args);
                break;
            case "list":
                handleList(player);
                break;
            case "remove":
                handleRemove(player, args);
                break;
            case "generate":
                handleGenerate(player, args);
                break;
            case "reload":
                handleReload(player);
                break;
            default:
                sendHelp(player);
                break;
        }
        
        return true;
    }
    
    private void sendHelp(Player player) {
        player.sendMessage(ChatColor.GOLD + "=== Comandos de Map ===");
        player.sendMessage(ChatColor.YELLOW + "/map set <tipo> <schematic>");
        player.sendMessage(ChatColor.GRAY + "  Define a posição atual como spawn do schematic");
        player.sendMessage(ChatColor.YELLOW + "/map list");
        player.sendMessage(ChatColor.GRAY + "  Lista todos os schematics configurados");
        player.sendMessage(ChatColor.YELLOW + "/map remove <tipo>");
        player.sendMessage(ChatColor.GRAY + "  Remove uma configuração de schematic");
        player.sendMessage(ChatColor.YELLOW + "/map generate <tipo>");
        player.sendMessage(ChatColor.GRAY + "  Gera o schematic na posição configurada");
        player.sendMessage(ChatColor.YELLOW + "/map reload");
        player.sendMessage(ChatColor.GRAY + "  Recarrega as configurações de schematics");
        player.sendMessage("");
        player.sendMessage(ChatColor.GOLD + "Tipos disponíveis:");
        player.sendMessage(ChatColor.GRAY + "  - spawn (coliseu)");
        player.sendMessage(ChatColor.GRAY + "  - feast");
        player.sendMessage(ChatColor.GRAY + "  - minifeast");
        player.sendMessage(ChatColor.GRAY + "  - arena (pequena, media, grande, extrema)");
    }
    
    private void handleSet(Player player, String[] args) {
        if (args.length < 3) {
            player.sendMessage(ChatColor.RED + "Uso: /map set <tipo> <schematic>");
            player.sendMessage(ChatColor.RED + "Exemplo: /map set spawn coliseu");
            return;
        }
        
        String tipo = args[1].toLowerCase();
        String schematicName = args[2].toLowerCase();
        
        // Verifica se o schematic existe
        File schematicFile = new File(Main.getPlugin().getDataFolder(), "schematics/" + schematicName + ".schematic");
        if (!schematicFile.exists()) {
            player.sendMessage(ChatColor.RED + "Schematic '" + schematicName + ".schematic' não encontrado!");
            player.sendMessage(ChatColor.YELLOW + "Schematics disponíveis na pasta schematics/");
            return;
        }
        
        Location loc = player.getLocation();
        FileConfiguration config = Main.getPlugin().getConfig();
        
        // Salva a configuração
        String path = "schematics." + tipo;
        config.set(path + ".schematic", schematicName);
        config.set(path + ".world", loc.getWorld().getName());
        config.set(path + ".x", loc.getX());
        config.set(path + ".y", loc.getY());
        config.set(path + ".z", loc.getZ());
        config.set(path + ".yaw", loc.getYaw());
        config.set(path + ".pitch", loc.getPitch());
        
        Main.getPlugin().saveConfig();
        
        player.sendMessage(ChatColor.GREEN + "Schematic configurado com sucesso!");
        player.sendMessage(ChatColor.GRAY + "Tipo: " + tipo);
        player.sendMessage(ChatColor.GRAY + "Schematic: " + schematicName);
        player.sendMessage(ChatColor.GRAY + "Posição: " + 
            String.format("%.1f, %.1f, %.1f", loc.getX(), loc.getY(), loc.getZ()));
    }
    
    private void handleList(Player player) {
        FileConfiguration config = Main.getPlugin().getConfig();
        
        if (!config.contains("schematics")) {
            player.sendMessage(ChatColor.YELLOW + "Nenhum schematic configurado.");
            return;
        }
        
        player.sendMessage(ChatColor.GOLD + "=== Schematics Configurados ===");
        
        for (String tipo : config.getConfigurationSection("schematics").getKeys(false)) {
            String schematic = config.getString("schematics." + tipo + ".schematic", "N/A");
            String world = config.getString("schematics." + tipo + ".world", "N/A");
            double x = config.getDouble("schematics." + tipo + ".x", 0);
            double y = config.getDouble("schematics." + tipo + ".y", 0);
            double z = config.getDouble("schematics." + tipo + ".z", 0);
            
            player.sendMessage(ChatColor.YELLOW + tipo + ":");
            player.sendMessage(ChatColor.GRAY + "  Schematic: " + schematic);
            player.sendMessage(ChatColor.GRAY + "  Mundo: " + world);
            player.sendMessage(ChatColor.GRAY + "  Posição: " + 
                String.format("%.1f, %.1f, %.1f", x, y, z));
        }
    }
    
    private void handleRemove(Player player, String[] args) {
        if (args.length < 2) {
            player.sendMessage(ChatColor.RED + "Uso: /map remove <tipo>");
            return;
        }
        
        String tipo = args[1].toLowerCase();
        FileConfiguration config = Main.getPlugin().getConfig();
        
        if (!config.contains("schematics." + tipo)) {
            player.sendMessage(ChatColor.RED + "Tipo '" + tipo + "' não encontrado!");
            return;
        }
        
        config.set("schematics." + tipo, null);
        Main.getPlugin().saveConfig();
        
        player.sendMessage(ChatColor.GREEN + "Configuração removida: " + tipo);
    }
    
    private void handleGenerate(Player player, String[] args) {
        if (args.length < 2) {
            player.sendMessage(ChatColor.RED + "Uso: /map generate <tipo>");
            return;
        }
        
        String tipo = args[1].toLowerCase();
        FileConfiguration config = Main.getPlugin().getConfig();
        
        if (!config.contains("schematics." + tipo)) {
            player.sendMessage(ChatColor.RED + "Tipo '" + tipo + "' não está configurado!");
            player.sendMessage(ChatColor.YELLOW + "Use /map set <tipo> <schematic> primeiro.");
            return;
        }
        
        String schematicName = config.getString("schematics." + tipo + ".schematic");
        String worldName = config.getString("schematics." + tipo + ".world");
        double x = config.getDouble("schematics." + tipo + ".x");
        double y = config.getDouble("schematics." + tipo + ".y");
        double z = config.getDouble("schematics." + tipo + ".z");
        float yaw = (float) config.getDouble("schematics." + tipo + ".yaw", 0);
        float pitch = (float) config.getDouble("schematics." + tipo + ".pitch", 0);
        
        World world = Main.getPlugin().getServer().getWorld(worldName);
        if (world == null) {
            player.sendMessage(ChatColor.RED + "Mundo '" + worldName + "' não encontrado!");
            return;
        }
        
        File schematicFile = new File(Main.getPlugin().getDataFolder(), "schematics/" + schematicName + ".schematic");
        if (!schematicFile.exists()) {
            player.sendMessage(ChatColor.RED + "Schematic '" + schematicName + ".schematic' não encontrado!");
            return;
        }
        
        try {
            Location loc = new Location(world, x, y, z, yaw, pitch);
            Schematic schematic = Schematic.getInstance().carregarSchematics(schematicFile);
            
            // Determina qual lista usar baseado no tipo
            ArrayList<org.bukkit.block.Block> blockList = getBlockListForType(tipo);
            
            Schematic.getInstance().generateSchematic(world, loc, schematic, blockList);
            
            player.sendMessage(ChatColor.GREEN + "Schematic gerado com sucesso!");
            player.sendMessage(ChatColor.GRAY + "Tipo: " + tipo);
            player.sendMessage(ChatColor.GRAY + "Schematic: " + schematicName);
            player.sendMessage(ChatColor.GRAY + "Posição: " + 
                String.format("%.1f, %.1f, %.1f", x, y, z));
        } catch (Exception e) {
            player.sendMessage(ChatColor.RED + "Erro ao gerar schematic: " + e.getMessage());
            Main.getPlugin().getLogger().warning("Erro ao gerar schematic: " + e.getMessage());
        }
    }
    
    private void handleReload(Player player) {
        Main.getPlugin().reloadConfig();
        player.sendMessage(ChatColor.GREEN + "Configurações de schematics recarregadas!");
    }
    
    private ArrayList<org.bukkit.block.Block> getBlockListForType(String tipo) {
        Manager manager = Manager.getInstance();
        
        switch (tipo.toLowerCase()) {
            case "spawn":
            case "coliseu":
                return manager.coliseu;
            case "feast":
                return manager.feast;
            case "minifeast":
                // Minifeast pode usar uma lista temporária
                return new ArrayList<>();
            default:
                // Para outros tipos, retorna lista vazia ou cria nova
                return new ArrayList<>();
        }
    }
}
