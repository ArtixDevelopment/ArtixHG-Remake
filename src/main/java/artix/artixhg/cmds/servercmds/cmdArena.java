package artix.artixhg.cmds.servercmds;

import java.io.File;
import java.util.ArrayList;
import artix.artixhg.manager.Manager;
import artix.artixhg.principal.Main;
import artix.artixhg.utils.Permission;
import artix.artixhg.utils.Schematic;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class cmdArena implements CommandExecutor {
   ArrayList<Block> arenapequena = new ArrayList<>();
   ArrayList<Block> arenamedia = new ArrayList<>();
   ArrayList<Block> arenagrande = new ArrayList<>();
   ArrayList<Block> arenaextrema = new ArrayList<>();

   public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
      if (!(sender instanceof Player)) {
         return true;
      } else {
         Player player = (Player)sender;
         if (label.equalsIgnoreCase("createarena")) {
            if (player.hasPermission(Permission.getInstance().ARENAS)) {
               if (args.length == 0) {
                  player.sendMessage("§cUtilize: /createarena (pequena|media|grande|extrema)");
                  return true;
               }

               Schematic schematic;
               if (args[0].equalsIgnoreCase("pequena")) {
                  try {
                     schematic = Schematic.getInstance().carregarSchematics(new File(Main.getPlugin().getDataFolder(), "schematics/arenapequena.schematic"));
                     java.util.List<World> worlds = Bukkit.getWorlds();
                     if (worlds != null && !worlds.isEmpty()) {
                        World world = worlds.get(0);
                        if (world != null) {
                           Schematic.getInstance().generateSchematic(world, player.getLocation(), schematic, this.arenapequena);
                        }
                     }
                     player.sendMessage("§aVocê spawnou a arena pequena!");
                     Manager.getInstance().sendWarn(player, "O " + player.getName() + " criou a arena pequena!");
                  } catch (Exception var10) {
                     player.sendMessage("§cOcorreu um erro ao tentar spawnar a arena pequena!");
                  }
               }

               if (args[0].equalsIgnoreCase("media")) {
                  try {
                     schematic = Schematic.getInstance().carregarSchematics(new File(Main.getPlugin().getDataFolder(), "schematics/arenamedia.schematic"));
                     java.util.List<World> worlds = Bukkit.getWorlds();
                     if (worlds != null && !worlds.isEmpty()) {
                        World world = worlds.get(0);
                        if (world != null) {
                           Schematic.getInstance().generateSchematic(world, player.getLocation(), schematic, this.arenamedia);
                        }
                     }
                     player.sendMessage("§aVocê spawnou a arena média!");
                     Manager.getInstance().sendWarn(player, "O " + player.getName() + " criou a arena média!");
                  } catch (Exception var9) {
                     player.sendMessage("§cOcorreu um erro ao tentar spawnar a arena pequena!");
                  }
               }

               if (args[0].equalsIgnoreCase("grande")) {
                  try {
                     schematic = Schematic.getInstance().carregarSchematics(new File(Main.getPlugin().getDataFolder(), "schematics/arenagrande.schematic"));
                     java.util.List<World> worlds = Bukkit.getWorlds();
                     if (worlds != null && !worlds.isEmpty()) {
                        World world = worlds.get(0);
                        if (world != null) {
                           Schematic.getInstance().generateSchematic(world, player.getLocation(), schematic, this.arenagrande);
                        }
                     }
                     player.sendMessage("§aVocê spawnou a arena grande!");
                     Manager.getInstance().sendWarn(player, "O " + player.getName() + " criou a arena grande!");
                  } catch (Exception var8) {
                     player.sendMessage("§cOcorreu um erro ao tentar spawnar a arena pequena!");
                  }
               }

               if (args[0].equalsIgnoreCase("extrema")) {
                  try {
                     schematic = Schematic.getInstance().carregarSchematics(new File(Main.getPlugin().getDataFolder(), "schematics/arenaextrema.schematic"));
                     java.util.List<World> worlds = Bukkit.getWorlds();
                     if (worlds != null && !worlds.isEmpty()) {
                        World world = worlds.get(0);
                        if (world != null) {
                           Schematic.getInstance().generateSchematic(world, player.getLocation(), schematic, this.arenaextrema);
                        }
                     }
                     player.sendMessage("§aVocê spawnou a arena extrema!");
                     Manager.getInstance().sendWarn(player, "O " + player.getName() + " criou a arena extrema!");
                  } catch (Exception var7) {
                     player.sendMessage("§cOcorreu um erro ao tentar spawnar a arena pequena!");
                  }
               }
            } else {
               player.sendMessage("§cSem permissão!");
            }
         }

         return false;
      }
   }
}
