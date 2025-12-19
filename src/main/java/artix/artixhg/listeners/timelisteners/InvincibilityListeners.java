package artix.artixhg.listeners.timelisteners;

import artix.artixhg.api.KitAPI;
import artix.artixhg.api.PlayerAPI;
import artix.artixhg.manager.Manager;
import artix.artixhg.principal.Main;
import artix.artixhg.principal.StateEnum;
import artix.artixhg.utils.Countdown;
import artix.artixhg.utils.Permission;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerLoginEvent.Result;
import org.bukkit.event.server.ServerListPingEvent;
import org.bukkit.inventory.ItemStack;

public class InvincibilityListeners implements Listener {
   private String[] tags = new String[]{"dono", "admin", "mod", "dev", "trial", "youtuberplus", "youtuber", "ultra", "chartey", "builder", "pro", "mvp", "vip", "normal", "default"};

   @EventHandler
   public void onLogin(PlayerLoginEvent e) {
      Player player = e.getPlayer();
      if (Main.state == StateEnum.INVINCIBILITY && !player.hasPermission(Permission.getInstance().SPECT) && !player.hasPermission(Permission.getInstance().ADMIN) && !player.isOp()) {
         e.disallow(Result.KICK_FULL, "§cO torneio já iniciou!\n\n§cAguarde para entrar quando estiver aberto!");
      }

   }

   @EventHandler
   protected void onPlayerJoin(PlayerJoinEvent e) {
      Player player = e.getPlayer();
      if (Main.state == StateEnum.INVINCIBILITY) {
         String[] var6;
         int var5 = (var6 = this.tags).length;

         for(int var4 = 0; var4 < var5; ++var4) {
            String tag = var6[var4];
            if (player.hasPermission(Permission.getInstance().TAG + tag)) {
               // keep display name unchanged; Tag system removed
               break;
            }
         }

         e.setJoinMessage("§a" + player.getName() + " entrou na partida!");
         player.getInventory().clear();
         player.getInventory().setArmorContents((ItemStack[])null);
         if (!PlayerAPI.getInstance().hasPlayer(player)) {
            PlayerAPI.getInstance().addPlayer(player);
         }

         KitAPI.getInstance().setKit(player, "Nenhum");
         if (Main.getPlugin().duoKit()) {
            KitAPI.getInstance().setKit2(player, "Nenhum");
         }

         Manager.getInstance().checkKit(player);
      }

   }

   @EventHandler
   protected void onPlayerQuit(PlayerQuitEvent e) {
      Player player = e.getPlayer();
      if (Main.state == StateEnum.INVINCIBILITY) {
         String player_name = player.getName();
         String kit_name = null;
         if (!Main.getPlugin().duoKit()) {
            kit_name = KitAPI.getInstance().getKit(player);
         } else {
            kit_name = KitAPI.getInstance().getKit(player) + " e " + KitAPI.getInstance().getKit2(player);
         }

         Bukkit.broadcastMessage("§c" + player_name + "§l(" + kit_name + ") §cfugiu da partida e foi desclassificado.");
         PlayerAPI.getInstance().removePlayer(player);
         Manager.getInstance().checkWin();
      }

   }

   @EventHandler
   protected void onServerList(ServerListPingEvent e) {
      if (Main.state == StateEnum.INVINCIBILITY) {
         if (!Main.getPlugin().evento) {
            if (!Main.getPlugin().manutencao) {
               e.setMotd("§b§lARTIXHG §7» §bTorneio na invencibilidade!§bTempo de invencibilidade: §f" + Countdown.getCountDown().Timer(Countdown.getCountDown().getTime()));
               e.setMaxPlayers(Bukkit.getOnlinePlayers().size());
            } else {
               e.setMotd("§b§lARTIXHG §7» §cEstamos em manutenção!§cAguarde, já voltamos!");
               e.setMaxPlayers(0);
            }
         } else {
            e.setMotd("§b§lARTIXHG §7» §bUm evento está ocorrendo!§bTempo de invenciblidade: §f" + Countdown.getCountDown().Timer(Countdown.getCountDown().getTime()));
            e.setMaxPlayers(Bukkit.getOnlinePlayers().size());
         }
      }

   }

   @EventHandler
   protected void onDamage(EntityDamageEvent e) {
      if (Main.state == StateEnum.INVINCIBILITY) {
         // Permitir dano se evento de PvP Forçado estiver ativo
         if (e instanceof org.bukkit.event.entity.EntityDamageByEntityEvent) {
            org.bukkit.event.entity.EntityDamageByEntityEvent damageEvent = (org.bukkit.event.entity.EntityDamageByEntityEvent) e;
            if (damageEvent.getDamager() instanceof Player && e.getEntity() instanceof Player) {
               if (artix.artixhg.manager.EventManager.getInstance().isEventActive(artix.artixhg.manager.EventManager.EventType.FORCED_PVP)) {
                  // Não cancelar - permitir PvP durante invencibilidade
                  return;
               }
            }
         }
         e.setCancelled(true);
      }

   }

   @EventHandler
   protected void onFood(FoodLevelChangeEvent e) {
      if (Main.state == StateEnum.INVINCIBILITY) {
         e.setCancelled(true);
      }

   }
}
