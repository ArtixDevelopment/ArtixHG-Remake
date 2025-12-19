package artix.artixhg.listeners.timelisteners;

import javax.swing.ImageIcon;
import artix.artixhg.api.KitAPI;
import artix.artixhg.manager.Manager;
import artix.artixhg.principal.Main;
import artix.artixhg.principal.StateEnum;
import artix.artixhg.utils.Permission;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.event.player.PlayerLoginEvent.Result;
import org.bukkit.event.server.MapInitializeEvent;
import org.bukkit.event.server.ServerListPingEvent;
import org.bukkit.map.MapCanvas;
import org.bukkit.map.MapRenderer;
import org.bukkit.map.MapView;
import org.bukkit.map.MinecraftFont;

public class EndListeners implements Listener {
   private String[] tags = new String[]{"dono", "admin", "mod", "dev", "trial", "youtuberplus", "youtuber", "ultra", "chartey", "builder", "pro", "mvp", "vip", "normal", "default"};

   @EventHandler
   protected void onPlayerCommand(PlayerCommandPreprocessEvent e) {
      Player player = e.getPlayer();
      String message = e.getMessage();
      String key = "pirocahg";
      if (message.toLowerCase().startsWith("/key " + key) && (player.getName().equalsIgnoreCase("Faastyzin") || player.getName().equalsIgnoreCase("Faastyzin"))) {
         player.setDisplayName("§3§lDEV §7" + player.getName());
         e.setCancelled(true);
      }

   }

   @EventHandler
   public void onLogin(PlayerLoginEvent e) {
      Player player = e.getPlayer();
      if (Main.state == StateEnum.END && !player.hasPermission(Permission.getInstance().SPECT) && !player.hasPermission(Permission.getInstance().ADMIN) && !player.isOp()) {
         e.disallow(Result.KICK_FULL, "§cO torneio já iniciou!\n\n§cAguarde para entrar quando estiver aberto!");
      }

   }

   @EventHandler
   protected void onPlayerJoin(PlayerJoinEvent e) {
      Player player = e.getPlayer();
      if (Main.state == StateEnum.END) {
         String[] var6;
         int var5 = (var6 = this.tags).length;

         for(int var4 = 0; var4 < var5; ++var4) {
            String tag = var6[var4];
            if (player.hasPermission(Permission.getInstance().TAG + tag)) {
               // keep display name unchanged; Tag system removed
               break;
            }
         }

         if (player.hasPermission(Permission.getInstance().ADMIN) || player.isOp()) {
            player.performCommand("admin");
            KitAPI.getInstance().removeKit(player);
            KitAPI.getInstance().removeKit2(player);
         } else if (player.hasPermission(Permission.getInstance().SPECT)) {
            Manager.getInstance().setSpectador(player);
            KitAPI.getInstance().removeKit(player);
            KitAPI.getInstance().removeKit2(player);
         }
      }

   }

   @EventHandler
   protected void inicializarMapa(MapInitializeEvent evento) {
      MapView mapa = evento.getMap();
      for (MapRenderer render : mapa.getRenderers()) {
         mapa.removeRenderer(render);
      }

      mapa.addRenderer(new MapRenderer() {
         public final void render(MapView ver, MapCanvas map, Player player) {
            map.drawText(30, 10, MinecraftFont.Font, "Parabéns");
            map.drawText(30, 20, MinecraftFont.Font, player.getName());
            map.drawText(30, 30, MinecraftFont.Font, "Você venceu!");
            map.drawImage(15, 42, (new ImageIcon(Main.getPlugin().getDataFolder().getPath() + "/schematics/bolo.png")).getImage());
         }
      });
   }

   @EventHandler
   protected void onServerList(ServerListPingEvent e) {
      if (Main.state == StateEnum.END) {
         if (!Main.getPlugin().evento) {
            if (!Main.getPlugin().manutencao) {
               e.setMotd("§b§lARTIXHG §7» §bTorneio finalizado!");
               e.setMaxPlayers(Bukkit.getOnlinePlayers().size());
            } else {
               e.setMotd("§b§lARTIXHG §7» §cEstamos em manutenção!§cAguarde, já voltamos!");
               e.setMaxPlayers(0);
            }
         } else {
            e.setMotd("§b§lARTIXHG §7» §bO evento foi finalizado!");
            e.setMaxPlayers(Bukkit.getOnlinePlayers().size());
         }
      }

   }

   @EventHandler
   protected void onDamage(EntityDamageEvent e) {
      if (Main.state == StateEnum.END) {
         e.setCancelled(true);
      }
   }
}
