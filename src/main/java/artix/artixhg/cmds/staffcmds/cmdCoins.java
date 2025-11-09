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
                        coins = Integer.parseInt(args[2]);
                        if (coins < 0) {
                           player.sendMessage("§cA quantidade deve ser um número positivo!");
                           return true;
                        }
                        if (coins > 1000000) {
                           player.sendMessage("§cA quantidade máxima é 1.000.000!");
                           return true;
                        }
                        target_player = Bukkit.getPlayerExact(args[1]);
                        if (target_player == null) {
                           player.sendMessage("§cO jogador não foi encontrado!");
                           return true;
                        }
                        if (args[1] == null || args[1].isEmpty() || args[1].length() > 16) {
                           player.sendMessage("§cNome de jogador inválido!");
                           return true;
                        }

                        StatsAPI.getInstance().addCoins(target_player, coins);
                        player.sendMessage("§cVocê deu: " + coins + " coins para: " + target_player.getName() + ".");
                        target_player.sendMessage("§aVocê recebeu: " + coins + " coins de: " + player.getName());
                        Manager.getInstance().sendWarn(player, "O " + player.getName() + " setou coins na conta de " + target_player.getName() + "!");
                     } catch (NumberFormatException e) {
                        player.sendMessage("§cUtilize apenas números válidos!");
                     } catch (Exception e) {
                        player.sendMessage("§cOcorreu um erro: " + e.getMessage());
                     }
                  } else {
                     player.sendMessage("§cSem permissão!");
                  }
               } else if (args[0].equalsIgnoreCase("donate")) {
                  try {
                     coins = Integer.parseInt(args[2]);
                     if (coins <= 0) {
                        player.sendMessage("§cA quantidade deve ser um número positivo!");
                        return true;
                     }
                     if (coins > 1000000) {
                        player.sendMessage("§cA quantidade máxima é 1.000.000!");
                        return true;
                     }
                     target_player = Bukkit.getPlayerExact(args[1]);
                     if (target_player == null) {
                        player.sendMessage("§cO jogador não foi encontrado!");
                        return true;
                     }
                     if (target_player == player) {
                        player.sendMessage("§cVocê não pode doar coins para si mesmo!");
                        return true;
                     }
                     if (args[1] == null || args[1].isEmpty() || args[1].length() > 16) {
                        player.sendMessage("§cNome de jogador inválido!");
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
                  } catch (NumberFormatException e) {
                     player.sendMessage("§cUtilize apenas números válidos!");
                  } catch (Exception e) {
                     player.sendMessage("§cOcorreu um erro: " + e.getMessage());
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
