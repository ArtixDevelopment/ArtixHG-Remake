package artix.artixhg.cmds.kitcmds;

import artix.artixhg.api.KitAPI;
import artix.artixhg.inventorys.InventoryKit2;
import artix.artixhg.manager.Manager;
import artix.artixhg.principal.Main;
import artix.artixhg.principal.StateEnum;
import artix.artixhg.utils.Permission;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class cmdKit2 implements CommandExecutor {
   public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
      if (!(sender instanceof Player)) {
         return true;
      } else {
         Player p = (Player)sender;
         if (Main.state != StateEnum.STARTING) {
            if (Main.state != StateEnum.INVINCIBILITY) {
               return true;
            }

            if (!KitAPI.getInstance().hasKit2(p, "Nenhum")) {
               return true;
            }
         }

         if (args.length == 0) {
            if (Main.state == StateEnum.STARTING) {
               InventoryKit2.getInstance().kitSelector2(p);
            }

            return true;
         } else {
            if (args.length == 1 && !this.handle(p, args, "Achilles") && !this.handle(p, args, "Anchor") && !this.handle(p, args, "Fireman") && !this.handle(p, args, "Fisherman") && !this.handle(p, args, "Flash") && !this.handle(p, args, "Blink") && !this.handle(p, args, "Launcher") && !this.handle(p, args, "Grappler") && !this.handle(p, args, "Lumberjack") && !this.handle(p, args, "Endermage") && !this.handle(p, args, "Madman") && !this.handle(p, args, "Ninja") && !this.handle(p, args, "Phantom") && !this.handle(p, args, "Stomper") && !this.handle(p, args, "Deshfire") && !this.handle(p, args, "Sonic") && !this.handle(p, args, "Gladiator") && !this.handle(p, args, "Specialist") && !this.handle(p, args, "Snail") && !this.handle(p, args, "Poseidon") && !this.handle(p, args, "Viking") && !this.handle(p, args, "Vacuum") && !this.handle(p, args, "Tank") && !this.handle(p, args, "Viper") && !this.handle(p, args, "Thor") && !this.handle(p, args, "Hulk") && !this.handle(p, args, "Monk") && !this.handle(p, args, "Antitower") && !this.handle(p, args, "Boxer") && !this.handle(p, args, "Archer") && !this.handle(p, args, "Miner") && !this.handle(p, args, "Magma") && !this.handle(p, args, "Kangaroo") && !this.handle(p, args, "Copycat") && !this.handle(p, args, "Cultivator") && !this.handle(p, args, "Demoman") && !this.handle(p, args, "Forger") && !this.handle(p, args, "Urgal") && !this.handle(p, args, "Scout") && !this.handle(p, args, "Grandpa") && !this.handle(p, args, "Reaper") && !this.handle(p, args, "Timelord") && !this.handle(p, args, "Worm") && !this.handle(p, args, "Weakhand") && !this.handle(p, args, "Ajnin")) {
               p.sendMessage("§cEste kit não foi encontrado.");
            }

            return false;
         }
      }
   }

   public boolean handle(Player p, String[] args, String kit) {
      if (args[0].equalsIgnoreCase(kit)) {
         if (p.hasPermission(Permission.getInstance().KIT2 + kit)) {
            if (Main.getPlugin().kit2) {
               if (KitAPI.getInstance().hasKit(p, kit)) {
                  KitAPI.getInstance().setKit(p, "Nenhum");
               }

               KitAPI.getInstance().setKit2(p, kit);
               p.playSound(p.getLocation(), Sound.LEVEL_UP, 1.0F, 1.0F);
               p.sendMessage("§aVocê pegou o kit: " + KitAPI.getInstance().getKit2(p));
               if (Main.state == StateEnum.INVINCIBILITY) {
                  Manager.getInstance().checkKit(p);
               }
            } else {
               p.sendMessage("§cOs kits secundários estão desativados!");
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
