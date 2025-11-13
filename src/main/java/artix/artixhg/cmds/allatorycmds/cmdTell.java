package artix.artixhg.cmds.allatorycmds;

import artix.artixhg.api.MessagesAPI;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class cmdTell implements CommandExecutor {
    private static Map<UUID, Boolean> tellEnabled = new HashMap<>();
    
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player)) {
            return true;
        }
        
        Player player = (Player) sender;
        MessagesAPI messages = MessagesAPI.getInstance();
        
        if (args.length == 0) {
            player.sendMessage(messages.getMessage("tell.usage", false));
            return true;
        }
        
        if (args[0].equalsIgnoreCase("on")) {
            if (tellEnabled.getOrDefault(player.getUniqueId(), false)) {
                player.sendMessage(messages.getMessage("tell.already-enabled", false));
            } else {
                tellEnabled.put(player.getUniqueId(), true);
                player.sendMessage(messages.getMessage("tell.enabled", false));
            }
            return true;
        }
        
        if (args[0].equalsIgnoreCase("off")) {
            if (!tellEnabled.getOrDefault(player.getUniqueId(), false)) {
                player.sendMessage(messages.getMessage("tell.already-disabled", false));
            } else {
                tellEnabled.put(player.getUniqueId(), false);
                player.sendMessage(messages.getMessage("tell.disabled", false));
            }
            return true;
        }
        
        if (args.length < 2) {
            player.sendMessage(messages.getMessage("tell.usage", false));
            return true;
        }
        
        Player target = Bukkit.getPlayer(args[0]);
        if (target == null || !target.isOnline()) {
            player.sendMessage(messages.getMessage("tell.offline", false));
            return true;
        }
        
        if (!tellEnabled.getOrDefault(target.getUniqueId(), true)) {
            player.sendMessage("§cEste jogador desabilitou mensagens privadas!");
            return true;
        }
        
        StringBuilder message = new StringBuilder();
        for (int i = 1; i < args.length; i++) {
            message.append(args[i]).append(" ");
        }
        
        String sentMsg = messages.getMessage("tell.sent", false)
            .replace("{player}", target.getName())
            .replace("{message}", message.toString().trim());
        String receivedMsg = messages.getMessage("tell.received", false)
            .replace("{player}", player.getName())
            .replace("{message}", message.toString().trim());
        
        player.sendMessage(sentMsg);
        target.sendMessage(receivedMsg);
        
        return true;
    }
    
    public static boolean isTellEnabled(Player player) {
        return tellEnabled.getOrDefault(player.getUniqueId(), true);
    }
}

