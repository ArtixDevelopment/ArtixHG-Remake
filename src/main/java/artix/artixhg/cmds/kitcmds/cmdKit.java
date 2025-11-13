package artix.artixhg.cmds.kitcmds;

import artix.artixhg.api.KitAPI;
import artix.artixhg.inventorys.InventoryKit;
import artix.artixhg.manager.Manager;
import artix.artixhg.principal.Main;
import artix.artixhg.principal.StateEnum;
import artix.artixhg.utils.Permission;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class cmdKit implements CommandExecutor {
   public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
      if (!(sender instanceof Player)) {
         return true;
      } else {
         Player p = (Player)sender;
         if (Main.state != StateEnum.STARTING) {
            if (Main.state != StateEnum.INVINCIBILITY) {
               return true;
            }

            if (!KitAPI.getInstance().hasKit(p, "Nenhum")) {
               return true;
            }
         }

         if (args.length == 0) {
            if (Main.state == StateEnum.STARTING) {
               InventoryKit.getInstance().kitSelector1(p);
            }

            return true;
         } else {
            if (args.length >= 2 && args[0].equalsIgnoreCase("buy")) {
               String kitName = args[1];
               int price = Main.getPlugin().getConfig().getInt("kits.prices." + kitName.toLowerCase(), 0);
               
               if (price <= 0) {
                  p.sendMessage("§cEste kit não está disponível para compra!");
                  return true;
               }
               
               if (p.hasPermission(Permission.getInstance().KIT + kitName)) {
                  p.sendMessage("§cVocê já possui este kit!");
                  return true;
               }
               
               artix.artixhg.api.StatsAPI statsAPI = artix.artixhg.api.StatsAPI.getInstance();
               int coins = statsAPI.getCoins(p);
               
               if (coins < price) {
                  p.sendMessage("§cVocê não tem coins suficientes! Necessário: §e" + price + " §ccoins. Você tem: §e" + coins + " §ccoins.");
                  return true;
               }
               
               statsAPI.removeCoins(p, price);
               p.getServer().dispatchCommand(p.getServer().getConsoleSender(), "lp user " + p.getName() + " permission set " + Permission.getInstance().KIT + kitName);
               p.sendMessage("§aVocê comprou o kit §e" + kitName + " §apor §e" + price + " §acoins!");
               return true;
            }
            
            if (args.length == 1 && !this.handle(p, args, "Achilles") && !this.handle(p, args, "Anchor") && !this.handle(p, args, "Fireman") && !this.handle(p, args, "Fisherman") && !this.handle(p, args, "Flash") && !this.handle(p, args, "Blink") && !this.handle(p, args, "Launcher") && !this.handle(p, args, "Grappler") && !this.handle(p, args, "Lumberjack") && !this.handle(p, args, "Endermage") && !this.handle(p, args, "Madman") && !this.handle(p, args, "Ninja") && !this.handle(p, args, "Phantom") && !this.handle(p, args, "Stomper") && !this.handle(p, args, "Deshfire") && !this.handle(p, args, "Sonic") && !this.handle(p, args, "Gladiator") && !this.handle(p, args, "Specialist") && !this.handle(p, args, "Snail") && !this.handle(p, args, "Poseidon") && !this.handle(p, args, "Viking") && !this.handle(p, args, "Vacuum") && !this.handle(p, args, "Tank") && !this.handle(p, args, "Viper") && !this.handle(p, args, "Thor") && !this.handle(p, args, "Hulk") && !this.handle(p, args, "Monk") && !this.handle(p, args, "Antitower") && !this.handle(p, args, "Boxer") && !this.handle(p, args, "Archer") && !this.handle(p, args, "Magma") && !this.handle(p, args, "Miner") && !this.handle(p, args, "Kangaroo") && !this.handle(p, args, "Copycat") && !this.handle(p, args, "Cultivator") && !this.handle(p, args, "Demoman") && !this.handle(p, args, "Forger") && !this.handle(p, args, "Urgal") && !this.handle(p, args, "Scout") && !this.handle(p, args, "Grandpa") && !this.handle(p, args, "Reaper") && !this.handle(p, args, "Timelord") && !this.handle(p, args, "Worm") && !this.handle(p, args, "Weakhand") && !this.handle(p, args, "Ajnin")) {
               p.sendMessage("§cEste kit não foi encontrado.");
            }

            return false;
         }
      }
   }

   public boolean handle(Player p, String[] args, String kit) {
      if (args[0].equalsIgnoreCase(kit)) {
         if (p.hasPermission(Permission.getInstance().KIT + kit)) {
            if (Main.getPlugin().kit) {
               if (KitAPI.getInstance().hasKit2(p, kit)) {
                  KitAPI.getInstance().setKit2(p, "Nenhum");
               }

               KitAPI.getInstance().setKit(p, kit);
               p.playSound(p.getLocation(), Sound.LEVEL_UP, 1.0F, 1.0F);
               p.sendMessage("§aVocê pegou o kit: " + KitAPI.getInstance().getKit(p));
               if (Main.state == StateEnum.INVINCIBILITY) {
                  Manager.getInstance().checkKit(p);
               }
            } else {
               p.sendMessage("§cOs kits primários estão desativados!");
            }
         } else {
            p.sendMessage("§cVocê não tem este kit.");
         }

         return true;
      } else {
         return false;
      }
   }
}
