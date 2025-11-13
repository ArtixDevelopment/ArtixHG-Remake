package artix.artixhg.listeners.timelisteners;

import java.util.List;
import artix.artixhg.api.KitAPI;
import artix.artixhg.api.StatsAPI;
import artix.artixhg.manager.Manager;
import artix.artixhg.principal.Main;
import artix.artixhg.principal.StateEnum;
import artix.artixhg.utils.Countdown;
import artix.artixhg.utils.Permission;
import net.minecraft.server.v1_8_R3.IChatBaseComponent;
import net.minecraft.server.v1_8_R3.PlayerConnection;
import net.minecraft.server.v1_8_R3.PacketPlayOutPlayerListHeaderFooter;
import com.google.common.collect.Lists;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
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
      if (Main.getPlugin().manutencao && !player.hasPermission(Permission.getInstance().ADMIN)) {
         e.disallow(Result.KICK_FULL, "§cO servidor entrou em manutenção!§cVoltarmos mais tarde, aguarde!§cPara ficar por dentro de nossas atualizações siga-nos no twitter: @brxwk");
      }

   }

   @EventHandler
   protected void onPlayerJoin(PlayerJoinEvent e) {
      Player p = e.getPlayer();
      e.setJoinMessage("§a" + p.getName() + " entrou na partida!");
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
         double x = Main.getPlugin().getConfig().getDouble("Spawn.x");
         double y = Main.getPlugin().getConfig().getDouble("Spawn.y");
         double z = Main.getPlugin().getConfig().getDouble("Spawn.z");
         p.teleport(new Location(p.getWorld(), x, y, z));
         KitAPI.getInstance().setKit(p, "Nenhum");
         if (Main.getPlugin().duoKit()) {
            KitAPI.getInstance().setKit2(p, "Nenhum");
         }

         Manager.getInstance().updatePlayerSuffix(p);

         p.getInventory().clear();
         ItemStack chest = new ItemStack(Material.CHEST);
         org.bukkit.inventory.meta.ItemMeta chestMeta = chest.getItemMeta();
         chestMeta.setDisplayName("§aSelecionar kit");
         chest.setItemMeta(chestMeta);
         p.getInventory().setItem(0, chest);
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
      if (Main.state == StateEnum.STARTING && player.getLocation().getY() < 120.0D && Main.getPlugin().getConfig().getBoolean("Coliseu")) {
         double x = Main.getPlugin().getConfig().getDouble("Spawn.x");
         double y = Main.getPlugin().getConfig().getDouble("Spawn.y");
         double z = Main.getPlugin().getConfig().getDouble("Spawn.z");
         player.teleport(new Location(player.getWorld(), x, y, z));
         player.setFallDistance(0.0F);
         player.sendMessage("§cVocê não pode sair do coliseu!");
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
         if (i != null && e.getInventory().getTitle().equals("§cStatus")) {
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
      
      String headerJson = convertToJson(headerText);
      String footerJson = convertToJson(footerText);
      
      PlayerConnection connect = ((CraftPlayer)p).getHandle().playerConnection;
      IChatBaseComponent top = net.minecraft.server.v1_8_R3.IChatBaseComponent.ChatSerializer.a(headerJson);
      IChatBaseComponent bottom = net.minecraft.server.v1_8_R3.IChatBaseComponent.ChatSerializer.a(footerJson);
      PacketPlayOutPlayerListHeaderFooter packet = new PacketPlayOutPlayerListHeaderFooter(top);
      try {
         java.lang.reflect.Field footerField = packet.getClass().getDeclaredField("b");
         footerField.setAccessible(true);
         footerField.set(packet, bottom);
      } catch (Exception ex) {
         Main.getPlugin().getLogger().warning("Failed to set packet footer via reflection: " + ex.getMessage());
         Main.getPlugin().getLogger().log(java.util.logging.Level.WARNING, "Packet reflection error", ex);
      }
      connect.sendPacket(packet);
   }
   
   private String replacePlaceholders(String text, Player player) {
      text = text.replace("{player}", player.getName());
      text = text.replace("{site}", Main.getPlugin().getConfig().getString("settings.site", "loja.artixdevelopment.com"));
      text = text.replace("{online}", String.valueOf(Bukkit.getOnlinePlayers().size()));
      text = text.replace("{max}", String.valueOf(Bukkit.getMaxPlayers()));
      return text;
   }
   
   private String convertToJson(String text) {
      if (text == null || text.isEmpty()) {
         return "{'text': ''}";
      }
      
      text = text.replace("'", "\\'");
      text = text.replace("\\", "\\\\");
      
      return "{'text': '" + text + "'}";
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
