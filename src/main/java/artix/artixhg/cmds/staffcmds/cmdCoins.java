package artix.artixhg.cmds.staffcmds;

import artix.artixhg.api.StatsAPI;
import artix.artixhg.manager.Manager;
import artix.artixhg.utils.Permission;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class cmdCoins implements CommandExecutor {
   public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
      if (!(sender instanceof Player)) {
         return true;
      } else {
         Player player = (Player)sender;
         if (label.equalsIgnoreCase("coins")) {
            if (args.length == 0) {
               player.sendMessage("§aSeus coins: " + StatsAPI.getInstance().getCoins(player));
               return true;
            }

            if (args.length == 1) {
               if (player.hasPermission(Permission.getInstance().COINS)) {
                  player.sendMessage("§cUtilize: /coins set (nick) (quantidade)");
               }

               player.sendMessage("§cUtilize: /coins donate (nick) (quantidade)");
               return true;
            }

            if (args.length == 2) {
               if (args[0].equalsIgnoreCase("set")) {
                  if (player.hasPermission(Permission.getInstance().COINS)) {
                     player.sendMessage("§cUtilize: /coins set (nick) (quantidade)");
                  }
               } else if (args[0].equalsIgnoreCase("donate")) {
                  player.sendMessage("§cUtilize: /coins donate (nick) (quantidade)");
               } else {
                  if (player.hasPermission(Permission.getInstance().COINS)) {
                     player.sendMessage("§cUtilize: /coins set (nick) (quantidade)");
                  }

                  player.sendMessage("§cUtilize: /coins donate (nick) (quantidade)");
               }

               return true;
            }

            if (args.length == 3) {
               int coins;
               Player target_player;
               if (args[0].equalsIgnoreCase("set")) {
                  if (player.hasPermission(Permission.getInstance().COINS)) {
                     try {
                        coins = Integer.valueOf(args[2]);
                        target_player = Bukkit.getPlayerExact(args[1]);
                        if (target_player != null) {
                           if (args[2].contains("-")) {
                              player.sendMessage("§cUtilize apenas números!");
                              return true;
                           }

                           StatsAPI.getInstance().addCoins(target_player, coins);
                           player.sendMessage("§cVocê deu: " + coins + " coins para: " + target_player.getName() + ".");
                           target_player.sendMessage("§aVocê recebeu: " + coins + " coins de: " + player.getName());
                           Manager.getInstance().sendWarn(player, "O " + player.getName() + " setou coins na conta de " + target_player.getName() + "!");
                        } else {
                           player.sendMessage("§cO jogador não foi encontrado!");
                        }
                     } catch (Exception var9) {
                        player.sendMessage("§cUtilize apenas números!");
                     }
                  } else {
                     player.sendMessage("§cSem permissão!");
                  }
               } else if (args[0].equalsIgnoreCase("donate")) {
                  try {
                     coins = Integer.valueOf(args[2]);
                     target_player = Bukkit.getPlayerExact(args[1]);
                     if (target_player != null) {
                        if (target_player == player) {
                           player.sendMessage("§cVocê não pode donate coins para si mesmo!");
                           return true;
                        }

                        if (args[2].contains("-")) {
                           player.sendMessage("§cUtilize apenas números!");
                           return true;
                        }

                        if (StatsAPI.getInstance().getCoins(player) >= coins) {
                           StatsAPI.getInstance().addCoins(target_player, coins);
                           StatsAPI.getInstance().removeCoins(player, coins);
                           player.sendMessage("§cVocê deu: " + coins + " coins para: " + target_player.getName() + ".");
                           target_player.sendMessage("§aVocê recebeu: " + coins + " coins de: " + player.getName());
                        } else {
                           player.sendMessage("§cVocê não tem coins suficientes!");
                        }
                     } else {
                        player.sendMessage("§cO jogador não foi encontrado!");
                     }
                  } catch (Exception var8) {
                     player.sendMessage("§cUtilize apenas números!");
                  }
               } else {
                  if (player.hasPermission(Permission.getInstance().COINS)) {
                     player.sendMessage("§cUtilize: /coins set (nick) (quantidade)");
                  }

                  player.sendMessage("§cUtilize: /coins donate (nick) (quantidade)");
               }

               return true;
            }

            if (player.hasPermission(Permission.getInstance().COINS)) {
               player.sendMessage("§cUtilize: /coins set (nick) (quantidade)");
            }

            player.sendMessage("§cUtilize: /coins donate (nick) (quantidade)");
         }

         return false;
      }
   }
}
