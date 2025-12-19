package artix.artixhg.cmds.servercmds;

import artix.artixhg.principal.Main;
import artix.artixhg.principal.StateEnum;
import artix.artixhg.utils.Permission;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import artix.artixhg.utils.Schematic;

public class cmdFinalbattle implements CommandExecutor {
   public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
      if (!(sender instanceof Player)) {
         return true;
      } else {
         Player player = (Player)sender;
         if (label.equalsIgnoreCase("finalbattle")) {
            if (player.hasPermission(Permission.getInstance().FINALBATTLE)) {
               if (Main.state != StateEnum.GAME) {
                  player.sendMessage("§cA arena final só pode ser gerada durante o jogo!");
                  return true;
               }
               
               FileConfiguration config = Main.getPlugin().getConfig();
               String worldName = config.getString("final-arena.location.world", "world");
               double x = config.getDouble("final-arena.location.x", 0.0);
               double y = config.getDouble("final-arena.location.y", 80.0);
               double z = config.getDouble("final-arena.location.z", 0.0);
               String schematicName = config.getString("final-arena.schematic", "arenagrande.schematic");
               
               World world = Bukkit.getWorld(worldName);
               if (world == null) {
                  java.util.List<World> worlds = Bukkit.getWorlds();
                  if (worlds != null && !worlds.isEmpty()) {
                     world = worlds.get(0);
                  }
               }
               
               if (world == null) {
                  player.sendMessage("§cNenhum mundo disponivel!");
                  return true;
               }
               
               Location location = new Location(world, x, y, z);
               java.util.ArrayList<org.bukkit.block.Block> arenagrande = new java.util.ArrayList<>();
               
               try {
                  Schematic schematic = Schematic.getInstance().carregarSchematics(new File(Main.getPlugin().getDataFolder(), "schematics/" + schematicName));
                  Schematic.getInstance().generateSchematic(world, location, schematic, arenagrande);
                  
                  for (Player all : Bukkit.getOnlinePlayers()) {
                     Location teleportLoc = new Location(world, x, y + 2.0, z);
                     all.teleport(teleportLoc);
                  }
                  
                  Bukkit.broadcastMessage("§aA arena final foi gerada por " + player.getName() + "!");
                  player.sendMessage("§aArena final gerada com sucesso!");
               } catch (Exception e) {
                  player.sendMessage("§cErro ao gerar arena final: " + e.getMessage());
                  Main.getPlugin().getLogger().warning("Erro ao gerar arena final: " + e.getMessage());
               }
            } else {
               player.sendMessage("§cSem permissão!");
            }
         }

         return false;
      }
   }
}
