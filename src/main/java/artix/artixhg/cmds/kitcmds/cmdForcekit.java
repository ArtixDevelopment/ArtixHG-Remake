package artix.artixhg.cmds.kitcmds;

import artix.artixhg.api.KitAPI;
import artix.artixhg.api.PlayerAPI;
import artix.artixhg.manager.Manager;
import artix.artixhg.utils.Permission;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class cmdForcekit implements CommandExecutor {
   String[] kits = new String[]{"Achilles", "Ajnin", "Boxer", "Archer", "Anchor", "Deshfire", "Sonic", "Fireman", "Fisherman", "Flash", "Blink", "Gladiator", "Hulk", "Monk", "Kangaroo", "Jackhammer", "Launcher", "Grappler", "Lumberjack", "Endermage", "Madmam", "Ninja", "Magma", "Miner", "Phantom", "Stomper", "Poseidon", "Viking", "Specialist", "Snail", "Vacuum", "Weakhand", "Tank", "Viper", "Thor"};

   public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
      if (!(sender instanceof Player)) {
         return true;
      } else {
         Player player = (Player)sender;
         int var8;
         if (label.equalsIgnoreCase("forcekit")) {
            if (player.hasPermission(Permission.getInstance().FORCEKIT)) {
               if (args.length == 0 || args.length == 1 || args.length == 2) {
                  player.sendMessage("§cUtilize: /forcekit (pri|sec) (nick) (kit)");
                  return true;
               }

               Player target;
               String kit;
               int var9;
               String[] var10;
               if (args[0].equalsIgnoreCase("pri")) {
                  target = Bukkit.getPlayerExact(args[1]);
                  if (target != null) {
                     if (PlayerAPI.getInstance().hasPlayer(target)) {
                        var9 = (var10 = this.kits).length;

                        for(var8 = 0; var8 < var9; ++var8) {
                           kit = var10[var8];
                           if (args[2].equalsIgnoreCase(kit)) {
                              KitAPI.getInstance().setKit(target, kit);
                              player.sendMessage("§cVocê setou o kit: " + kit + " para: " + target.getName() + " como primário!");
                              target.sendMessage("§a" + player.getName() + " forçou o kit: " + kit + " como primário para você!");
                              Manager.getInstance().sendWarn(player, "O " + player.getName() + " forçou o kit " + kit + " como primário para " + target.getName());
                           }
                        }
                     } else {
                        player.sendMessage("§cEste jogador não está jogando!");
                     }
                  } else {
                     player.sendMessage("§cO jogador não foi encontrado!");
                  }
               }

               if (args[0].equalsIgnoreCase("sec")) {
                  target = Bukkit.getPlayerExact(args[1]);
                  if (target != null) {
                     if (PlayerAPI.getInstance().hasPlayer(target)) {
                        var9 = (var10 = this.kits).length;

                        for(var8 = 0; var8 < var9; ++var8) {
                           kit = var10[var8];
                           if (args[2].equalsIgnoreCase(kit)) {
                              KitAPI.getInstance().setKit2(target, kit);
                              player.sendMessage("§cVocê setou o kit: " + kit + " para: " + target.getName() + " como secundário!");
                              target.sendMessage("§a" + player.getName() + " forçou o kit: " + kit + " como secundário para você!");
                              Manager.getInstance().sendWarn(player, "O " + player.getName() + " forçou o kit " + kit + " como secundário para " + target.getName());
                           }
                        }
                     } else {
                        player.sendMessage("§cEste jogador não está jogando!");
                     }
                  } else {
                     player.sendMessage("§cO jogador não foi encontrado!");
                  }
               }
            } else {
               player.sendMessage("§cSem permissão!");
            }
         } else if (label.equalsIgnoreCase("forcekitall")) {
            if (player.hasPermission(Permission.getInstance().FORCEKIT)) {
               if (args.length == 0) {
                  player.sendMessage("§cUtilize: /forcekitall (pri|sec) (kit)");
                  return true;
               }

               int var11;
               int var12;
               Player[] var13;
               String kit;
               int var15;
               String[] var16;
               Player all;
               if (args[0].equalsIgnoreCase("pri")) {
                  var8 = (var16 = this.kits).length;
                  var15 = 0;

                  while(true) {
                     if (var15 >= var8) {
                        Bukkit.broadcastMessage("§a" + player.getName() + " forçado um kit como primário para todos!");
                        Manager.getInstance().sendWarn(player, "O " + player.getName() + " forçou um kit como primário para todos online!");
                        break;
                     }

                     kit = var16[var15];
                     var12 = (var13 = Bukkit.getOnlinePlayers().toArray(new Player[0])).length;

                     for(var11 = 0; var11 < var12; ++var11) {
                        all = var13[var11];
                        if (args[1].equalsIgnoreCase(kit) && PlayerAPI.getInstance().hasPlayer(all)) {
                           KitAPI.getInstance().setKit(all, kit);
                        }
                     }

                     ++var15;
                  }
               }

               if (args[0].equalsIgnoreCase("sec")) {
                  var8 = (var16 = this.kits).length;

                  for(var15 = 0; var15 < var8; ++var15) {
                     kit = var16[var15];
                     var12 = (var13 = Bukkit.getOnlinePlayers().toArray(new Player[0])).length;

                     for(var11 = 0; var11 < var12; ++var11) {
                        all = var13[var11];
                        if (args[1].equalsIgnoreCase(kit) && PlayerAPI.getInstance().hasPlayer(all)) {
                           KitAPI.getInstance().setKit2(all, kit);
                        }
                     }
                  }

                  Bukkit.broadcastMessage("§a" + player.getName() + " forçado um kit como secundário para todos!");
                  Manager.getInstance().sendWarn(player, "O " + player.getName() + " forçou um kit como secundário para todos online!");
               }
            } else {
               player.sendMessage("§cSem permissão!");
            }
         }

         return false;
      }
   }
}
