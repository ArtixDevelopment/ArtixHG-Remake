package artix.artixhg.listeners.timelisteners;

import java.util.List;
import artix.artixhg.api.KitAPI;
import artix.artixhg.api.StatsAPI;
import artix.artixhg.manager.Manager;
import artix.artixhg.principal.Main;
import artix.artixhg.principal.StateEnum;
import artix.artixhg.utils.Countdown;
import artix.artixhg.utils.Permission;
import com.google.common.collect.Lists;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockBurnEvent;
import org.bukkit.event.block.BlockDamageEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.block.LeavesDecayEvent;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.entity.ItemSpawnEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerPickupItemEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerLoginEvent.Result;
import org.bukkit.event.server.ServerListPingEvent;
import org.bukkit.event.weather.WeatherChangeEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.scheduler.BukkitRunnable;

public class StartingListeners implements Listener {
   String[] block = new String[]{"/me", "/bukkit:me", "/help", "/bukkit:help"};
   private List<String> delay = Lists.newArrayList();
   private String[] tags = new String[]{"dono", "admin", "mod", "dev", "trial", "youtuberplus", "youtuber", "ultra", "chartey", "builder", "pro", "mvp", "vip", "normal", "default"};

   @EventHandler
   public void onLoginManutence(PlayerLoginEvent e) {
      Player player = e.getPlayer();
      if (Main.getPlugin().manutencao && !player.hasPermission(Permission.getInstance().ADMIN) && !player.isOp()) {
         e.disallow(Result.KICK_FULL, "§cO servidor entrou em manutenção!§cVoltarmos mais tarde, aguarde!§cPara ficar por dentro de nossas atualizações siga-nos no twitter: @brxwk");
      }

   }

   @EventHandler
   protected void onPlayerJoin(PlayerJoinEvent e) {
      Player p = e.getPlayer();
      e.setJoinMessage("§a" + p.getName() + " entrou na partida!");
      if (Main.state == StateEnum.LOBBY && artix.artixhg.manager.LobbyManager.getInstance().isEnabled()) {
         org.bukkit.Location lobbySpawn = artix.artixhg.manager.LobbyManager.getInstance().getLobbySpawn();
         if (lobbySpawn != null) p.teleport(lobbySpawn);
         p.getInventory().clear();
         p.getInventory().setArmorContents(null);
         artix.artixhg.manager.HotbarManager.getInstance().applyHotbar(p, StateEnum.LOBBY);
         artix.artixhg.scoreboard.Scoreboarding.getInstance().setScoreboard(p);
         p.updateInventory();
         return;
      }
      if (Main.state == StateEnum.STARTING) {
         for (PotionEffect effect : p.getActivePotionEffects()) {
            p.removePotionEffect(effect.getType());
         }

         if (p.getGameMode() != GameMode.SURVIVAL) {
            p.setGameMode(GameMode.SURVIVAL);
         }

         String[] var6;
         int var13 = (var6 = this.tags).length;

         int var12;
         for(var12 = 0; var12 < var13; ++var12) {
            String tag = var6[var12];
            if (p.hasPermission(Permission.getInstance().TAG + tag)) {
               // keep display name unchanged; Tag system removed
               break;
            }
         }

         p.setExp(0.0F);
         p.setFoodLevel(20);
         p.setLevel(0);
         Player[] var15;
         var13 = (var15 = Bukkit.getOnlinePlayers().toArray(new Player[0])).length;

         for(var12 = 0; var12 < var13; ++var12) {
            Player all = var15[var12];
            if (all.hasPermission("artixhg.cmd.admin") && !p.hasPermission(Permission.getInstance().ADMIN)) {
               p.hidePlayer(all);
            }
         }

         if (Main.state != StateEnum.STARTING) {
            return;
         }

         // Player tracking removed - simplified

         StatsAPI.getInstance().createAccount(p, "Unranked");
         String worldName = Main.getPlugin().getConfig().getString("spawn.world", "world");
         World spawnWorld = Bukkit.getWorld(worldName);
         if (spawnWorld == null) {
            spawnWorld = Bukkit.getWorlds().isEmpty() ? null : Bukkit.getWorlds().get(0);
         }
         
         if (spawnWorld != null) {
            double x = Main.getPlugin().getConfig().getDouble("spawn.x", 0.0);
            double y = Main.getPlugin().getConfig().getDouble("spawn.y", 100.0);
            double z = Main.getPlugin().getConfig().getDouble("spawn.z", 0.0);
            float yaw = (float) Main.getPlugin().getConfig().getDouble("spawn.yaw", 0.0);
            float pitch = (float) Main.getPlugin().getConfig().getDouble("spawn.pitch", 0.0);
            
            Location spawnLoc = new Location(spawnWorld, x, y, z, yaw, pitch);
            
            if (spawnLoc.getBlock().getType() == Material.AIR || spawnLoc.getY() < 0) {
               int safeY = spawnWorld.getHighestBlockYAt((int) x, (int) z);
               if (safeY < 0) {
                  safeY = 100;
               }
               spawnLoc.setY(safeY + 1);
            }
            
            p.teleport(spawnLoc);
         }
         KitAPI.getInstance().setKit(p, "Nenhum");
         if (Main.getPlugin().duoKit()) {
            KitAPI.getInstance().setKit2(p, "Nenhum");
         }

         Manager.getInstance().updatePlayerSuffix(p);

         p.getInventory().clear();
         artix.artixhg.manager.HotbarManager.getInstance().applyHotbar(p, StateEnum.STARTING);
         p.updateInventory();
      }

   }

   @EventHandler
   protected void onPlayerQuit(PlayerQuitEvent e) {
      Player p = e.getPlayer();
      e.setQuitMessage("§c" + p.getName() + " saiu da partida!");
      // Player tracking removed - simplified

   }

   @EventHandler
   protected void onPlayerChat(AsyncPlayerChatEvent e) {
      final Player p = e.getPlayer();
      if (!Main.getPlugin().chat && !p.hasPermission(Permission.getInstance().ADMIN)) {
         p.sendMessage("§cO bete-papo está desabilitado!");
         e.setCancelled(true);
      } else {
         if (!p.hasPermission(Permission.getInstance().ADMIN)) {
            if (this.delay.contains(p.getName())) {
               p.sendMessage("§cEstá pensando que é o Eminem?");
               e.setCancelled(true);
               return;
            }

            this.delay.add(p.getName());
            (new BukkitRunnable() {
               public void run() {
                  StartingListeners.this.delay.remove(p.getName());
               }
            }).runTaskLater(Main.getPlugin(), 80L);
         }
         
         String format = Main.getPlugin().getConfig().getString("chat.format", "{rank} &7{player}&7: &f{message}");
         String formattedMessage = Manager.getInstance().replaceRankPlaceholders(format, p);
         formattedMessage = formattedMessage.replace("{message}", e.getMessage());
         formattedMessage = org.bukkit.ChatColor.translateAlternateColorCodes('&', formattedMessage);
         e.setFormat(formattedMessage);
      }
   }

   @EventHandler
   protected void onPlayerLeaveColiseu(PlayerMoveEvent e) {
      Player player = e.getPlayer();
      if (Main.state == StateEnum.STARTING && player.getLocation().getY() < 120.0D && Main.getPlugin().getConfig().getBoolean("coliseu.enabled", false)) {
         String worldName = Main.getPlugin().getConfig().getString("spawn.world", "world");
         World spawnWorld = Bukkit.getWorld(worldName);
         if (spawnWorld == null) {
            spawnWorld = Bukkit.getWorlds().isEmpty() ? null : Bukkit.getWorlds().get(0);
         }
         
         if (spawnWorld != null) {
            double x = Main.getPlugin().getConfig().getDouble("spawn.x", 0.0);
            double y = Main.getPlugin().getConfig().getDouble("spawn.y", 100.0);
            double z = Main.getPlugin().getConfig().getDouble("spawn.z", 0.0);
            float yaw = (float) Main.getPlugin().getConfig().getDouble("spawn.yaw", 0.0);
            float pitch = (float) Main.getPlugin().getConfig().getDouble("spawn.pitch", 0.0);
            
            Location spawnLoc = new Location(spawnWorld, x, y, z, yaw, pitch);
            
            if (spawnLoc.getBlock().getType() == Material.AIR || spawnLoc.getY() < 0) {
               int safeY = spawnWorld.getHighestBlockYAt((int) x, (int) z);
               if (safeY < 0) {
                  safeY = 100;
               }
               spawnLoc.setY(safeY + 1);
            }
            
            player.teleport(spawnLoc);
            player.setFallDistance(0.0F);
            player.sendMessage("§cVocê não pode sair do coliseu!");
         }
      }

   }

   @EventHandler
   protected void onServerList(ServerListPingEvent e) {
      if (Main.state == StateEnum.STARTING) {
         if (!Main.getPlugin().evento) {
            if (!Main.getPlugin().manutencao) {
               e.setMotd("§b§lARTIXHG §7» §bAguardando jogadores!§bTempo para iniciar: §f" + Countdown.getCountDown().Timer(Countdown.getCountDown().getTime()));
               e.setMaxPlayers(Bukkit.getOnlinePlayers().size());
            } else {
               e.setMotd("§b§lARTIXHG §7» §cEstamos em manutenção!§cAguarde, já voltamos!");
               e.setMaxPlayers(0);
            }
         } else {
            e.setMotd("§b§lARTIXHG §7» §bUm evento será iniciado!!§bTempo para iniciar: §f" + Countdown.getCountDown().Timer(Countdown.getCountDown().getTime()));
            e.setMaxPlayers(Bukkit.getOnlinePlayers().size());
         }
      }

   }

   @EventHandler
   protected void onPlayerDrop(PlayerDropItemEvent e) {
      Player player = e.getPlayer();
      if (Main.state == StateEnum.STARTING) {
         e.setCancelled(true);
         player.updateInventory();
      }

   }

   @EventHandler
   protected void onItemSpawn(ItemSpawnEvent e) {
      if (Main.state == StateEnum.STARTING) {
         e.setCancelled(true);
      }

   }

   @EventHandler
   protected void onClickInventory(InventoryClickEvent e) {
      if (e.getWhoClicked() instanceof Player) {
         ItemStack i = e.getCurrentItem();
         if (i != null && e.getInventory().getTitle().equals(artix.artixhg.api.MenusAPI.getInstance().getTitle("stats"))) {
            e.setCancelled(true);
         }

      }
   }

   @EventHandler
   protected void onBreakBlock(BlockBreakEvent e) {
      Block block = e.getBlock();
      if (Manager.getInstance().border.contains(block)) {
         e.setCancelled(true);
      }

      if (Main.state == StateEnum.STARTING) {
         e.setCancelled(true);
      }

   }

   @EventHandler
   protected void onBreakPlace(BlockPlaceEvent e) {
      if (Main.state == StateEnum.STARTING) {
         e.setCancelled(true);
      }

   }

   @EventHandler
   protected void onBreakBurn(BlockBurnEvent e) {
      if (Main.state == StateEnum.STARTING) {
         e.setCancelled(true);
      }

   }

   @EventHandler
   protected void onLeaveDecay(LeavesDecayEvent e) {
      if (Main.state == StateEnum.STARTING) {
         e.setCancelled(true);
      }

   }

   @EventHandler
   protected void onEntityDamageByEntity(EntityDamageByEntityEvent e) {
      if (e.getEntity() instanceof Player) {
         if (e.getDamager() instanceof Player) {
            if (Main.state == StateEnum.STARTING) {
               e.setCancelled(true);
            }

         }
      }
   }

   @EventHandler
   public void onDamage(EntityDamageEvent e) {
      if (e.getEntity() instanceof Player) {
         if (Main.state == StateEnum.STARTING) {
            e.setCancelled(true);
         }

      }
   }

   @EventHandler
   protected void onEntityExplode(EntityExplodeEvent e) {
      if (Main.state == StateEnum.STARTING) {
         e.setCancelled(true);
      }

   }

   @EventHandler
   protected void onFoodChange(FoodLevelChangeEvent e) {
      if (Main.state == StateEnum.STARTING) {
         e.setCancelled(true);
         e.setFoodLevel(20);
      }

   }

   @EventHandler
   protected void onWeatherChange(WeatherChangeEvent e) {
      e.setCancelled(true);
   }

   @EventHandler
   protected void onCreatureSpawn(CreatureSpawnEvent e) {
      if (Main.state != StateEnum.GAME) {
         e.setCancelled(true);
      }

   }

   @EventHandler
   protected void onPickup(PlayerPickupItemEvent e) {
      if (Main.state == StateEnum.STARTING) {
         e.setCancelled(true);
      }

   }

   @EventHandler
   protected void onBreak(BlockDamageEvent e) {
      Block b = e.getBlock();
      if (b.getType() == Material.CACTUS) {
         b.breakNaturally();
      }

   }

   @EventHandler
   public void onPlayerConnect(PlayerJoinEvent e) {
      Player p = e.getPlayer();
      
      if (!Main.getPlugin().getConfig().getBoolean("tablist.enabled", true)) {
         return;
      }
      
      String headerText = Main.getPlugin().getConfig().getString("tablist.header", "&b&lARTIXHG &fSeja bem vindo ao servidor!");
      String footerText = Main.getPlugin().getConfig().getString("tablist.footer", "&f &a{site}");
      
      headerText = replacePlaceholders(headerText, p);
      footerText = replacePlaceholders(footerText, p);
      
      headerText = org.bukkit.ChatColor.translateAlternateColorCodes('&', headerText);
      footerText = org.bukkit.ChatColor.translateAlternateColorCodes('&', footerText);
      
      artix.artixhg.api.PlaceholderAPI placeholderAPI = artix.artixhg.api.PlaceholderAPI.getInstance();
      String headerReplaced = placeholderAPI.replacePlaceholders(headerText, p);
      String footerReplaced = placeholderAPI.replacePlaceholders(footerText, p);
      artix.artixhg.api.PacketAPI.getInstance().sendTabList(p, headerReplaced, footerReplaced);
   }
   
   private String replacePlaceholders(String text, Player player) {
      text = text.replace("{player}", player.getName());
      text = text.replace("{site}", Main.getPlugin().getConfig().getString("settings.site", "loja.artixdevelopment.com"));
      text = text.replace("{online}", String.valueOf(Bukkit.getOnlinePlayers().size()));
      text = text.replace("{max}", String.valueOf(Bukkit.getMaxPlayers()));
      return text;
   }

   @EventHandler
   public void onMessage(PlayerCommandPreprocessEvent e) {
      Player player = e.getPlayer();
      String[] var6;
      int var5 = (var6 = this.block).length;

      for(int var4 = 0; var4 < var5; ++var4) {
         String commands = var6[var4];
         if (e.getMessage().equalsIgnoreCase(commands)) {
            player.sendMessage("§cEste comando está bloqueado!");
            e.setCancelled(true);
         }
      }

   }
}
