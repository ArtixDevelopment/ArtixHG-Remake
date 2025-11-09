package artix.artixhg.cmds.allatorycmds;

import java.util.ArrayList;
import java.util.HashMap;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class cmdTell implements CommandExecutor {
   public static HashMap<Player, Player> getTell = new HashMap<>();
   static ArrayList<Player> TellOff = new ArrayList<>();

   public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
      Player p = (Player)sender;
      Player target;
      StringBuilder sb;
      int i;
      String allArgs;
      if (label.equalsIgnoreCase("tell")) {
         if (args.length == 0) {
            p.sendMessage("§cUtilize: /tell (nick) (mensagem) ou /tell (on|off)");
            return true;
         }

         target = Bukkit.getPlayer(args[0]);
         if (args[0].toLowerCase().equalsIgnoreCase("on")) {
            if (!TellOff.contains(p)) {
               p.sendMessage("§cSeu tell já está ativado!");
            } else {
               TellOff.remove(p);
               p.sendMessage("§aSeu tell foi ativado!");
            }
         } else if (args[0].toLowerCase().equalsIgnoreCase("off")) {
            if (TellOff.contains(p)) {
               p.sendMessage("§cSeu tell já está desativado!");
            } else {
               TellOff.add(p);
               p.sendMessage("§cSeu tell foi desativado!");
            }
         }

         if (args.length > 1) {
            if (target == null) {
               p.sendMessage("§cO jogador não foi encontrado!");
               return true;
            }

            if (TellOff.contains(target)) {
               p.sendMessage("§cO tell deste jogador está desativado!");
               return true;
            }

            sb = new StringBuilder();

            for(i = 1; i < args.length; ++i) {
               sb.append(args[i]).append(" ");
            }

            allArgs = sb.toString().trim();
            p.sendMessage("§7[Para " + target.getName() + " » " + allArgs + "§7]");
            target.sendMessage("§7[Dê " + p.getName() + " » " + allArgs + "§7]");
            getTell.put(p, target);
            getTell.put(target, p);
         }
      } else if (label.equalsIgnoreCase("r")) {
         if (args.length == 0) {
            p.sendMessage("§cUtilize: /r (mensagem)");
            return true;
         }

         if (!getTell.containsKey(p)) {
            p.sendMessage("§cVocê não tem ninguém para responder!");
            return true;
         }

         target = (Player)getTell.get(p);
         if (target == null) {
            p.sendMessage("§cO jogador não foi encontrado!");
            return true;
         }

         if (TellOff.contains(target)) {
            p.sendMessage("§cO tell deste jogador está desativado!");
            return true;
         }

         sb = new StringBuilder();

         for(i = 0; i < args.length; ++i) {
            sb.append(args[i]).append(" ");
         }

         allArgs = sb.toString().trim();
         p.sendMessage("§7[Para " + target.getName() + " » " + allArgs + "§7]");
         target.sendMessage("§7[Dê " + p.getName() + " » " + allArgs + "§7]");
      }

      return false;
   }
}
