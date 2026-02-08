package artix.artixhg.cmds.allatorycmds;

import java.util.Arrays;
import artix.artixhg.api.MenusAPI;
import artix.artixhg.api.StatsAPI;
import artix.artixhg.principal.Main;
import artix.artixhg.principal.StateEnum;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class cmdStats implements CommandExecutor {
   public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
      if (!(sender instanceof Player)) {
         return true;
      } else {
         Player player = (Player)sender;
         if (label.equalsIgnoreCase("status")) {
            if (Main.state != StateEnum.STARTING) {
               player.sendMessage("§cUtilize isso apenas durante o pregame!");
               return true;
            }

            Integer kills;
            Integer deaths;
            Integer wins;
            Integer coins;
            String rank;
            if (args.length == 0) {
               String statsTitle = MenusAPI.getInstance().getTitle("stats");
               int statsSize = MenusAPI.getInstance().getSize("stats");
               Inventory inventory = Bukkit.createInventory(player, statsSize, statsTitle);
               kills = StatsAPI.getInstance().getKills(player);
               deaths = StatsAPI.getInstance().getDeaths(player);
               wins = StatsAPI.getInstance().getWins(player);
               coins = StatsAPI.getInstance().getCoins(player);
               rank = StatsAPI.getInstance().getRank(player);
               ItemStack k = new ItemStack(Material.DIAMOND_SWORD);
               ItemMeta km = k.getItemMeta();
               km.setDisplayName("§b§lINFORMAÇÕES DE: §e" + player.getName());
               km.setLore(Arrays.asList("§fKills §a" + kills + " §fDeaths §c" + deaths + " §fWins §b" + wins + " §fCoins §e" + coins + " §aRank" + rank));
               k.setItemMeta(km);
               inventory.setItem(4, k);
               player.openInventory(inventory);
               return true;
            }

            if (args.length >= 1) {
               Player target = Bukkit.getPlayerExact(args[0]);
               if (target != null) {
                  kills = StatsAPI.getInstance().getKills(target);
                  deaths = StatsAPI.getInstance().getDeaths(target);
                  wins = StatsAPI.getInstance().getWins(target);
                  coins = StatsAPI.getInstance().getCoins(target);
                  rank = StatsAPI.getInstance().getRank(target);
                  String statsTitle = MenusAPI.getInstance().getTitle("stats");
                  int statsSize = MenusAPI.getInstance().getSize("stats");
                  Inventory inventory = Bukkit.createInventory(player, statsSize, statsTitle);
                  ItemStack k = new ItemStack(Material.DIAMOND_SWORD);
                  ItemMeta km = k.getItemMeta();
                  km.setDisplayName("§b§lINFORMAÇÕES DE: §e" + player.getName());
                  km.setLore(Arrays.asList("§fKills §a" + kills + " §fDeaths §c" + deaths + " §fWins §b" + wins + " §fCoins §e" + coins + " §fRank " + rank));
                  k.setItemMeta(km);
                  inventory.setItem(4, k);
                  player.openInventory(inventory);
               } else {
                  player.sendMessage("§cO jogador não foi encontrado!");
               }

               return true;
            }
         }

         return false;
      }
   }
}
