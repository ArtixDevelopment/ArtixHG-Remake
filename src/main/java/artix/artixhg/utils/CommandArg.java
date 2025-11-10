package artix.artixhg.utils;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandMap;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

public class CommandArg {
    private static CommandMap commandMap;
    
    static {
        try {
            Field commandMapField = Bukkit.getServer().getClass().getDeclaredField("commandMap");
            commandMapField.setAccessible(true);
            commandMap = (CommandMap) commandMapField.get(Bukkit.getServer());
        } catch (Exception e) {
            Bukkit.getLogger().severe("Failed to get CommandMap: " + e.getMessage());
        }
    }
    
    public static void registerCommand(JavaPlugin plugin, String name, CommandExecutor executor) {
        registerCommand(plugin, name, executor, new ArrayList<>());
    }
    
    public static void registerCommand(JavaPlugin plugin, String name, CommandExecutor executor, List<String> aliases) {
        if (commandMap == null) {
            plugin.getLogger().warning("CommandMap is null, cannot register command: " + name);
            return;
        }
        
        try {
            Constructor<PluginCommand> constructor = PluginCommand.class.getDeclaredConstructor(String.class, Plugin.class);
            constructor.setAccessible(true);
            
            PluginCommand command = constructor.newInstance(name, plugin);
            command.setExecutor(executor);
            if (aliases != null && !aliases.isEmpty()) {
                command.setAliases(aliases);
            }
            
            commandMap.register(plugin.getName().toLowerCase(), command);
        } catch (Exception e) {
            plugin.getLogger().severe("Failed to register command '" + name + "': " + e.getMessage());
        }
    }
    
    public static void unregisterCommand(String name) {
        if (commandMap == null) {
            return;
        }
        
        try {
            Command command = commandMap.getCommand(name);
            if (command != null) {
                command.unregister(commandMap);
            }
        } catch (Exception e) {
            Bukkit.getLogger().warning("Failed to unregister command '" + name + "': " + e.getMessage());
        }
    }
}

