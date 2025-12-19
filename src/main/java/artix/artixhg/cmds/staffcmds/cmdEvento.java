package artix.artixhg.cmds.staffcmds;

import artix.artixhg.manager.EventManager;
import artix.artixhg.manager.Manager;
import artix.artixhg.principal.Main;
import artix.artixhg.principal.StateEnum;
import artix.artixhg.utils.Permission;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

public class cmdEvento implements CommandExecutor {
   public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
      if (!(sender instanceof Player)) {
         return true;
      }
      
      Player player = (Player) sender;
      
      if (!player.hasPermission(Permission.getInstance().EVENT)) {
         player.sendMessage(ChatColor.RED + "Você não tem permissão para usar este comando!");
         return true;
      }
      
      if (label.equalsIgnoreCase("evento")) {
         if (args.length == 0) {
            sendHelp(player);
            return true;
         }
         
         String subCommand = args[0].toLowerCase();
         
         // Comandos antigos (on/off) - manter compatibilidade
         if (subCommand.equals("on") || subCommand.equals("off")) {
            if (Main.state != StateEnum.STARTING) {
               player.sendMessage(ChatColor.RED + "Você só pode ativar/desativar o modo evento durante a fase de espera!");
               return true;
            }
            
            if (subCommand.equals("on")) {
               if (!Main.getPlugin().evento) {
                  Main.getPlugin().evento = true;
                  Bukkit.broadcastMessage("§aO modo evento foi ativado!");
                  Manager.getInstance().sendWarn(player, "O " + player.getName() + " ativou o modo evento!");
               } else {
                  player.sendMessage("§cO modo evento já está ativado!");
               }
            } else {
               if (Main.getPlugin().evento) {
                  Main.getPlugin().evento = false;
                  Bukkit.broadcastMessage("§cO modo evento foi desativado!");
                  Manager.getInstance().sendWarn(player, "O " + player.getName() + " desativou o modo evento!");
               } else {
                  player.sendMessage("§cO modo evento já está desativado!");
               }
            }
            return true;
         }
         
         // Novo sistema de eventos especiais
         if (subCommand.equals("list")) {
            listActiveEvents(player);
            return true;
         }
         
         if (subCommand.equals("stop")) {
            if (args.length < 2) {
               player.sendMessage(ChatColor.RED + "Utilize: /evento stop <tipo> ou /evento stop all");
               return true;
            }
            
            if (args[1].equalsIgnoreCase("all")) {
               EventManager.getInstance().stopAllEvents();
               player.sendMessage(ChatColor.GREEN + "Todos os eventos foram parados!");
               Manager.getInstance().sendWarn(player, player.getName() + " parou todos os eventos!");
               return true;
            }
            
            try {
               EventManager.EventType type = EventManager.EventType.valueOf(args[1].toUpperCase());
               EventManager.getInstance().stopEvent(type);
               player.sendMessage(ChatColor.GREEN + "Evento " + type.getDisplayName() + " foi parado!");
               Manager.getInstance().sendWarn(player, player.getName() + " parou o evento " + type.getDisplayName() + "!");
            } catch (IllegalArgumentException e) {
               player.sendMessage(ChatColor.RED + "Tipo de evento inválido! Use /evento list para ver os tipos disponíveis.");
            }
            return true;
         }
         
         // Ativar evento
         if (Main.state != StateEnum.GAME) {
            player.sendMessage(ChatColor.RED + "Você só pode ativar eventos especiais durante o jogo!");
            return true;
         }
         
         if (args.length < 2) {
            player.sendMessage(ChatColor.RED + "Utilize: /evento <tipo> <duração>");
            player.sendMessage(ChatColor.YELLOW + "Tipos disponíveis: itemrain, speed, invisibility, regeneration, strength, suddendeath, duplication, forcedpvp");
            return true;
         }
         
         try {
            EventManager.EventType type = EventManager.EventType.valueOf(args[1].toUpperCase());
            int duration = 60; // Padrão: 60 segundos
            
            if (args.length >= 3) {
               try {
                  duration = Integer.parseInt(args[2]);
                  if (duration < 10 || duration > 300) {
                     player.sendMessage(ChatColor.RED + "Duração deve estar entre 10 e 300 segundos!");
                     return true;
                  }
               } catch (NumberFormatException e) {
                  player.sendMessage(ChatColor.RED + "Duração inválida! Use um número entre 10 e 300.");
                  return true;
               }
            }
            
            EventManager.getInstance().startEvent(type, duration);
            player.sendMessage(ChatColor.GREEN + "Evento " + type.getDisplayName() + " ativado por " + duration + " segundos!");
            Manager.getInstance().sendWarn(player, player.getName() + " ativou o evento " + type.getDisplayName() + " por " + duration + " segundos!");
            
         } catch (IllegalArgumentException e) {
            player.sendMessage(ChatColor.RED + "Tipo de evento inválido!");
            sendHelp(player);
         }
         
         return true;
      }
      
      return false;
   }
   
   private void sendHelp(Player player) {
      player.sendMessage(ChatColor.GOLD + "=== Comandos de Evento ===");
      player.sendMessage(ChatColor.YELLOW + "/evento <tipo> <duração> - Ativar evento especial");
      player.sendMessage(ChatColor.YELLOW + "/evento list - Listar eventos ativos");
      player.sendMessage(ChatColor.YELLOW + "/evento stop <tipo|all> - Parar evento");
      player.sendMessage(ChatColor.YELLOW + "/evento on/off - Ativar/desativar modo evento (antigo)");
      player.sendMessage(ChatColor.GRAY + "Tipos: itemrain, speed, invisibility, regeneration, strength, suddendeath, duplication, forcedpvp");
   }
   
   private void listActiveEvents(Player player) {
      List<EventManager.EventType> activeEvents = EventManager.getInstance().getActiveEvents();
      
      if (activeEvents.isEmpty()) {
         player.sendMessage(ChatColor.YELLOW + "Nenhum evento especial está ativo no momento.");
         return;
      }
      
      player.sendMessage(ChatColor.GOLD + "=== Eventos Ativos ===");
      for (EventManager.EventType type : activeEvents) {
         long remaining = EventManager.getInstance().getEventRemainingTime(type);
         player.sendMessage(ChatColor.GREEN + "- " + type.getDisplayName() + ChatColor.GRAY + " (" + remaining + "s restantes)");
      }
   }
}
