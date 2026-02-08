package artix.artixhg.manager;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import artix.artixhg.api.KitAPI;
import artix.artixhg.api.PlayerAPI;
import artix.artixhg.api.StatsAPI;
import artix.artixhg.events.ArtixHGPlayerWinEvent;
import artix.artixhg.jnbt.DataException;
import artix.artixhg.principal.Main;
import artix.artixhg.principal.StateEnum;
import artix.artixhg.utils.Countdown;
import artix.artixhg.utils.Permission;
import artix.artixhg.utils.Schematic;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.FireworkEffect.Type;
import org.bukkit.block.Block;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapelessRecipe;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

public class Manager {
   public ArrayList<Block> coliseu = new ArrayList<>();
   public ArrayList<Block> feast = new ArrayList<>();
   public ArrayList<Block> winner = new ArrayList<>();
   public ArrayList<Block> border = new ArrayList<>();
   public ArrayList<Player> antabuser = new ArrayList<>();
   private static Manager instance = new Manager();
   ArrayList<Location> locationsfirework = new ArrayList<>();

   public static Manager getInstance() {
      return instance;
   }

   public void sendWarn(Player player, String message) {
      if (player == null) {
         return;
      }
      
      artix.artixhg.api.MessagesAPI messages = artix.artixhg.api.MessagesAPI.getInstance();
      String warnMessage = messages.getMessage("admin.warn-format", false).replace("{message}", message);
      
      for (Player all : Bukkit.getOnlinePlayers()) {
         if (all != null && all.isOnline() && all.hasPermission(Permission.getInstance().ADMIN) 
             && !all.getName().equals(player.getName()) && !this.antabuser.contains(all)) {
            all.sendMessage(warnMessage);
         }
      }
   }

   public void initialiseAutobroadcast() {
      if (!Main.getPlugin().getConfig().getBoolean("autobroadcast.enabled", true)) {
         return;
      }
      
      int interval = Main.getPlugin().getConfig().getInt("autobroadcast.interval", 2600);
      java.util.List<String> messages = Main.getPlugin().getConfig().getStringList("autobroadcast.messages");
      
      if (messages.isEmpty()) {
         messages = new java.util.ArrayList<>();
         messages.add("§b§lARTIXHG §7» §aVisite nossa loja: " + Main.SITE);
         messages.add("§b§lARTIXHG §7» §aUse /kit para selecionar seu kit!");
      }
      
      final java.util.List<String> finalMessages = messages;
      
      new BukkitRunnable() {
         public void run() {
            if (finalMessages.isEmpty()) {
               return;
            }
            String message = finalMessages.get((new Random()).nextInt(finalMessages.size()));
            artix.artixhg.api.PlaceholderAPI placeholderAPI = artix.artixhg.api.PlaceholderAPI.getInstance();
            message = placeholderAPI.replacePlaceholders(message);
            if (!message.isEmpty()) {
               Bukkit.broadcastMessage(message);
            }
         }
      }.runTaskTimer(Main.getPlugin(), 20L, interval * 20L);
   }

   public void startingTime() {
      Countdown.getCountDown().startingTimer();
      Main plugin = Main.getPlugin();
      if (plugin != null && plugin.getConfig().getBoolean("coliseu.enabled", false)) {
         try {
            String worldName = plugin.getConfig().getString("coliseu.location.world", "world");
            double x = plugin.getConfig().getDouble("coliseu.location.x", -27.5);
            double y = plugin.getConfig().getDouble("coliseu.location.y", 200.0);
            double z = plugin.getConfig().getDouble("coliseu.location.z", -27.5);
            World world = Bukkit.getWorld(worldName);
            if (world == null) {
               java.util.List<World> worlds = plugin.getServer().getWorlds();
               if (worlds != null && !worlds.isEmpty()) {
                  world = worlds.get(0);
               } else {
                  plugin.getLogger().warning("Nenhum mundo disponivel para gerar coliseu!");
                  return;
               }
            }
            Schematic s = Schematic.getInstance().carregarSchematics(new File(plugin.getDataFolder(), "schematics/coliseu.schematic"));
            Schematic.getInstance().generateSchematic(world, new Location(world, x, y, z), s, this.coliseu);
         } catch (DataException | IOException var2) {
         }
      }

      java.util.List<World> worlds = Bukkit.getWorlds();
      if (worlds != null && !worlds.isEmpty()) {
         World world = worlds.get(0);
         if (world != null) {
            world.setTime(0L);
         }
      }
   }

   public void invincibilityTime() {
      Main.getPlugin().registerHabilitys();
      Countdown.getCountDown().invincibilityTimer();
      if (Main.getPlugin().getConfig().getBoolean("coliseu.enabled", false)) {
         Iterator<Block> i = this.coliseu.iterator();

         while(i.hasNext()) {
            Block b = i.next();
            List<Integer> blocksToRemove = Main.getPlugin().getConfig().getIntegerList("coliseu.blocks-to-remove");
            if (blocksToRemove == null || blocksToRemove.isEmpty()) {
               blocksToRemove = Main.getPlugin().getConfig().getIntegerList("ColiseuBlocks");
            }
            Iterator<Integer> var4 = blocksToRemove.iterator();

            while(var4.hasNext()) {
               Integer id = (Integer)var4.next();
               if (b.getType() == Material.getMaterial(id)) {
                  b.setType(Material.AIR);
               }
            }
         }
      }

      for(Player p : Bukkit.getOnlinePlayers()) {
         this.checkKit(p);
      }

      java.util.List<World> worlds = Bukkit.getWorlds();
      if (worlds != null && !worlds.isEmpty()) {
         World world = worlds.get(0);
         if (world != null) {
            world.setTime(0L);
         }
      }
   }

   public void gameTime() {
      Schematic.getInstance().removeColiseu();
      Countdown.getCountDown().cancel();
      Countdown.getCountDown().gameTimer();
      artix.artixhg.manager.WorldBorderManager.getInstance().startBorderShrink();
      int inGameCount = artix.artixhg.api.PlayerAPI.getInstance().getPlayers().length;
      artix.artixhg.integration.DiscordIntegration.getInstance().onGameStart(inGameCount);
      
      // Iniciar rastreamento de jogo para todos os jogadores
      for (Player player : Bukkit.getOnlinePlayers()) {
         if (player != null && player.isOnline() && 
             artix.artixhg.api.PlayerAPI.getInstance().hasPlayer(player) &&
             !player.hasPermission(artix.artixhg.utils.Permission.getInstance().SPECT)) {
            artix.artixhg.api.AdvancedStatsAPI.getInstance().startGameTracking(player);
         }
      }
      if (Main.getPlugin().getConfig().getBoolean("events.random-events-enabled", true)) {
         artix.artixhg.manager.EventManager.getInstance().startRandomEventScheduler();
      }
   }

   public void endTimer() {
      Countdown.getCountDown().cancel();
      Countdown.getCountDown().endTimer();
      artix.artixhg.manager.WorldBorderManager.getInstance().stopBorderShrink();
      artix.artixhg.manager.WorldBorderManager.getInstance().resetBorder();
      artix.artixhg.manager.EventManager.getInstance().stopAllEvents();
      
      // Finalizar rastreamento de jogo e limpar dados temporários
      for (Player player : Bukkit.getOnlinePlayers()) {
         if (player != null && player.isOnline()) {
            artix.artixhg.api.AdvancedStatsAPI.getInstance().clearTemporaryData(player);
         }
      }
      
      // Limpar bounties
      artix.artixhg.manager.BountyManager.getInstance().clearAllBounties();
      
      Main.state = StateEnum.END;

      artix.artixhg.manager.LobbyManager lobbyMgr = artix.artixhg.manager.LobbyManager.getInstance();
      int returnSec = lobbyMgr.getReturnAfterEndSeconds();
      if (lobbyMgr.isEnabled() && returnSec > 0) {
         Bukkit.getScheduler().runTaskLater(Main.getPlugin(), () -> goToLobby(), returnSec * 20L);
      }
   }

   /**
    * Volta todos ao lobby e limpa estado da partida (quando lobby está ativo).
    */
   public void goToLobby() {
      if (Main.state != StateEnum.END && Main.state != StateEnum.LOBBY) return;
      artix.artixhg.manager.LobbyManager lobbyMgr = artix.artixhg.manager.LobbyManager.getInstance();
      if (!lobbyMgr.isEnabled()) return;

      Main.state = StateEnum.LOBBY;
      lobbyMgr.clearAll();
      org.bukkit.Location lobbySpawn = lobbyMgr.getLobbySpawn();

      for (Player p : Bukkit.getOnlinePlayers()) {
         if (p == null || !p.isOnline()) continue;
         if (artix.artixhg.api.PlayerAPI.getInstance().hasPlayer(p)) {
            artix.artixhg.api.PlayerAPI.getInstance().removePlayer(p);
         }
         if (lobbySpawn != null) p.teleport(lobbySpawn);
         p.getInventory().clear();
         p.getInventory().setArmorContents(null);
         HotbarManager.getInstance().applyHotbar(p, StateEnum.LOBBY);
         artix.artixhg.scoreboard.Scoreboarding.getInstance().setScoreboard(p);
         p.updateInventory();
      }
      Bukkit.broadcastMessage("§eTodos foram enviados ao lobby. Use §b/hg join <sala> §epara entrar numa partida!");
   }

   public synchronized void checkWin() {
      if (Main.state != StateEnum.GAME) {
         return;
      }
      
      java.util.List<Player> alivePlayers = new java.util.ArrayList<>();
      java.util.List<Player> allPlayers = new java.util.ArrayList<>();
      for (Player player : Bukkit.getOnlinePlayers()) {
         if (PlayerAPI.getInstance().hasPlayer(player) && !player.hasPermission(Permission.getInstance().SPECT)) {
            allPlayers.add(player);
            if (player.isOnline() && !player.isDead()) {
               alivePlayers.add(player);
            }
         }
      }
      
      if (alivePlayers.size() == 1) {
         Player winner = alivePlayers.get(0);
         if (winner == null || !winner.isOnline()) {
            return;
         }
         String arenaName = artix.artixhg.manager.ArenaManager.getInstance().getCurrentArena();
         if (arenaName == null) arenaName = "default";
         giveWinRewards(winner);
         StatsAPI.getInstance().addWins(winner, 1);
         
         long gameDuration = artix.artixhg.utils.Countdown.getCountDown() != null ? artix.artixhg.utils.Countdown.getCountDown().getGameTime() : 0;
         Bukkit.getPluginManager().callEvent(new ArtixHGPlayerWinEvent(winner, allPlayers, arenaName, gameDuration));
         artix.artixhg.integration.DiscordIntegration.getInstance().onPlayerWin(winner.getName(), StatsAPI.getInstance().getKills(winner), gameDuration);
         
         if (artix.artixhg.manager.MatchmakingManager.getInstance().isEnabled()) {
            int winnerKills = StatsAPI.getInstance().getKills(winner);
            artix.artixhg.manager.MatchmakingManager.getInstance().updateMMR(winner, true, winnerKills, 0);
            for (Player loser : allPlayers) {
               if (loser != null && !loser.equals(winner)) {
                  int loserKills = StatsAPI.getInstance().getKills(loser);
                  artix.artixhg.manager.MatchmakingManager.getInstance().updateMMR(loser, false, loserKills, 1);
               }
            }
         }
         
         // Estatísticas avançadas
         artix.artixhg.api.AdvancedStatsAPI.getInstance().endGameTracking(winner, true);
         String kitWinner = artix.artixhg.api.KitAPI.getInstance().getKit(winner);
         if (kitWinner != null && !kitWinner.equals("Nenhum")) {
            artix.artixhg.api.AdvancedStatsAPI.getInstance().addWinWithKit(winner, kitWinner);
         }
         if (!arenaName.equals("default")) {
            artix.artixhg.api.AdvancedStatsAPI.getInstance().addWinInArena(winner, arenaName);
         }
         
         updateRank(winner);
         
         java.util.List<String> playerNames = new java.util.ArrayList<>();
         for (Player p : allPlayers) {
            playerNames.add(p.getName());
         }
         
         int totalKills = 0;
         for (Player p : allPlayers) {
            totalKills += StatsAPI.getInstance().getKills(p);
         }
         
         artix.artixhg.manager.GameHistoryManager.getInstance().saveGame(
            arenaName, winner.getName(), playerNames, gameDuration, totalKills
         );
         if (artix.artixhg.manager.ActionLogManager.getInstance().isEnabled()) {
            artix.artixhg.manager.ActionLogManager.getInstance().logWin(winner, arenaName, (int)(gameDuration / 1000));
         }
         giveParticipationRewards(allPlayers, winner);
         if (artix.artixhg.manager.BattlePassManager.getInstance().isEnabled()) {
            for (Player p : allPlayers) {
               if (p != null && p.isOnline()) {
                  artix.artixhg.manager.BattlePassManager.getInstance().onGameEnd(p, p.equals(winner), StatsAPI.getInstance().getKills(p));
               }
            }
         }
         Bukkit.broadcastMessage("§a§l" + winner.getName() + " §a§lGANHOU A PARTIDA!");
         endTimer();
      } else if (alivePlayers.size() == 0) {
         java.util.List<String> playerNames = new java.util.ArrayList<>();
         for (Player p : allPlayers) {
            playerNames.add(p.getName());
         }
         
         long gameDuration = artix.artixhg.utils.Countdown.getCountDown().getGameTime();
         int totalKills = 0;
         for (Player p : allPlayers) {
            totalKills += StatsAPI.getInstance().getKills(p);
         }
         
         String arenaName = artix.artixhg.manager.ArenaManager.getInstance().getCurrentArena();
         if (arenaName == null) arenaName = "default";
         
         artix.artixhg.manager.GameHistoryManager.getInstance().saveGame(
            arenaName, "Ninguém", playerNames, gameDuration, totalKills
         );
         
         giveParticipationRewards(allPlayers, null);
         if (artix.artixhg.manager.BattlePassManager.getInstance().isEnabled()) {
            for (Player p : allPlayers) {
               if (p != null && p.isOnline()) {
                  artix.artixhg.manager.BattlePassManager.getInstance().onGameEnd(p, false, StatsAPI.getInstance().getKills(p));
               }
            }
         }
         endTimer();
      }
   }
   
   private void giveWinRewards(Player winner) {
      org.bukkit.configuration.file.FileConfiguration config = Main.getPlugin().getConfig();
      int coins = config.getInt("ranks.rewards.win.coins", 100);
      int exp = config.getInt("ranks.rewards.win.exp", 0);
      
      StatsAPI.getInstance().addCoins(winner, coins);
      if (exp > 0) {
         winner.giveExp(exp);
      }
      
      String message = config.getString("ranks.rewards.win.message", "&aVocê ganhou a partida! &e+{coins} coins");
      message = message.replace("{coins}", String.valueOf(coins));
      if (exp > 0) {
         message += " &e+{exp} XP";
         message = message.replace("{exp}", String.valueOf(exp));
      }
      winner.sendMessage(org.bukkit.ChatColor.translateAlternateColorCodes('&', message));
   }
   
   public void giveKillReward(Player killer) {
      org.bukkit.configuration.file.FileConfiguration config = Main.getPlugin().getConfig();
      int coins = config.getInt("ranks.rewards.kill.coins", 5);
      int exp = config.getInt("ranks.rewards.kill.exp", 0);
      
      StatsAPI.getInstance().addCoins(killer, coins);
      if (exp > 0) {
         killer.giveExp(exp);
      }
      
      String message = config.getString("ranks.rewards.kill.message", "&aKill! &e+{coins} coins");
      message = message.replace("{coins}", String.valueOf(coins));
      if (exp > 0) {
         message += " &e+{exp} XP";
         message = message.replace("{exp}", String.valueOf(exp));
      }
      killer.sendMessage(org.bukkit.ChatColor.translateAlternateColorCodes('&', message));
   }
   
   private void giveParticipationRewards(java.util.List<Player> players, Player winner) {
      org.bukkit.configuration.file.FileConfiguration config = Main.getPlugin().getConfig();
      int coins = config.getInt("ranks.rewards.participation.coins", 10);
      int exp = config.getInt("ranks.rewards.participation.exp", 0);
      
      for (Player player : players) {
         if (player == null || !player.isOnline()) continue;
         if (player.equals(winner)) continue;
         
         StatsAPI.getInstance().addCoins(player, coins);
         if (exp > 0) {
            player.giveExp(exp);
         }
         
         String message = config.getString("ranks.rewards.participation.message", "&aVocê participou da partida! &e+{coins} coins");
         message = message.replace("{coins}", String.valueOf(coins));
         if (exp > 0) {
            message += " &e+{exp} XP";
            message = message.replace("{exp}", String.valueOf(exp));
         }
         player.sendMessage(org.bukkit.ChatColor.translateAlternateColorCodes('&', message));
      }
   }

   public void setupConfigs() {
      File schematicsFolder = new File(Main.getPlugin().getDataFolder(), "schematics");
      if (!schematicsFolder.exists()) {
         schematicsFolder.mkdirs();
      }

      File file = new File(schematicsFolder, "coliseu.schematic");
      if (!file.exists()) {
         this.copiarConfig(Main.getPlugin().getResource("schematics/coliseu.schematic"), file);
      }

      file = new File(schematicsFolder, "feast.schematic");
      if (!file.exists()) {
         this.copiarConfig(Main.getPlugin().getResource("schematics/feast.schematic"), file);
      }

      file = new File(schematicsFolder, "minifeast.schematic");
      if (!file.exists()) {
         this.copiarConfig(Main.getPlugin().getResource("schematics/minifeast.schematic"), file);
      }

      File boloFolder = new File(Main.getPlugin().getDataFolder(), "bolo");
      if (!boloFolder.exists()) {
         boloFolder.mkdirs();
      }
      
      file = new File(boloFolder, "bolo.png");
      if (!file.exists()) {
         this.copiarConfig(Main.getPlugin().getResource("bolo/bolo.png"), file);
      }

      file = new File(schematicsFolder, "arenapequena.schematic");
      if (!file.exists()) {
         this.copiarConfig(Main.getPlugin().getResource("schematics/arenapequena.schematic"), file);
      }

      file = new File(schematicsFolder, "arenamedia.schematic");
      if (!file.exists()) {
         this.copiarConfig(Main.getPlugin().getResource("schematics/arenamedia.schematic"), file);
      }

      file = new File(schematicsFolder, "arenagrande.schematic");
      if (!file.exists()) {
         this.copiarConfig(Main.getPlugin().getResource("schematics/arenagrande.schematic"), file);
      }

      file = new File(schematicsFolder, "arenaextrema.schematic");
      if (!file.exists()) {
         this.copiarConfig(Main.getPlugin().getResource("schematics/arenaextrema.schematic"), file);
      }

   }

   protected void copiarConfig(InputStream i, File config) {
      if (i == null) {
         return;
      }
      
      try (InputStream input = i; OutputStream out = new FileOutputStream(config)) {
         byte[] buf = new byte[710];
         int len;
         while((len = input.read(buf)) > 0) {
            out.write(buf, 0, len);
         }
      } catch (IOException e) {
         Main.getPlugin().getLogger().severe("Failed to copy config file: " + e.getMessage());
         Main.getPlugin().getLogger().log(java.util.logging.Level.SEVERE, "Config copy error", e);
      }
   }

   public void firework(Player p) {
      Location loc = p.getLocation();
      final Firework f = (Firework)loc.getWorld().spawnEntity(loc, EntityType.FIREWORK);
      FireworkMeta fm = f.getFireworkMeta();
      Type t = Type.BALL_LARGE;
      Color c1 = Color.ORANGE;
      Color c2 = Color.ORANGE;
      Color c3 = Color.ORANGE;
      FireworkEffect effect = FireworkEffect.builder().flicker((new Random()).nextBoolean()).withColor(c1).withColor(c2).withFade(c3).with(t).trail((new Random()).nextBoolean()).build();
      fm.addEffect(effect);
      fm.setPower(0);
      f.setFireworkMeta(fm);
      (new BukkitRunnable() {
         public void run() {
            f.detonate();
         }
      }).runTaskLater(Main.getPlugin(), 4L);
   }

   public void checkKit(Player p) {
      if (p == null || !p.isOnline()) {
         return;
      }
      
      p.closeInventory();
      p.setAllowFlight(false);
      
      if (Main.state == StateEnum.STARTING) {
         HotbarManager.getInstance().applyHotbar(p, StateEnum.STARTING);
      } else if (Main.state == StateEnum.GAME || Main.state == StateEnum.INVINCIBILITY) {
         if (!p.getInventory().contains(Material.COMPASS)) {
            p.getInventory().clear();
            p.getInventory().setArmorContents(null);
         }
         HotbarManager.getInstance().applyHotbar(p, Main.state);
      }

      artix.artixhg.manager.GameModeManager gmm = artix.artixhg.manager.GameModeManager.getInstance();
      if (gmm != null && !gmm.areKitsEnabled()) {
         KitAPI.getInstance().setKit(p, "Nenhum");
         KitAPI.getInstance().setKit2(p, "Nenhum");
      } else if (gmm != null && gmm.shouldUseRandomKits()) {
         java.util.List<String> names = getRandomKitNames();
         if (!names.isEmpty()) {
            String k1 = names.get(new java.util.Random().nextInt(names.size()));
            KitAPI.getInstance().setKit(p, k1);
            if (Main.getPlugin().duoKit()) {
               String k2 = names.get(new java.util.Random().nextInt(names.size()));
               KitAPI.getInstance().setKit2(p, k2);
            } else {
               KitAPI.getInstance().setKit2(p, "Nenhum");
            }
         }
      }

      giveKitItems(p, false);
      
      if (Main.getPlugin().duoKit()) {
         giveKitItems(p, true);
      }

      p.updateInventory();
   }

   private java.util.List<String> getRandomKitNames() {
      java.util.List<String> list = Main.getPlugin().getConfig().getStringList("game-modes.random-kit-names");
      if (list != null && !list.isEmpty()) return list;
      return java.util.Arrays.asList("Fireman", "Fisherman", "Flash", "Blink", "Grappler", "Launcher", "Lumberjack", "Endermage", "Phantom", "Kangaroo", "Gladiator", "Specialist", "Archer", "Miner", "Demoman", "Timelord", "Thor", "Monk", "Vacuum");
   }

   private void giveKitItems(Player p, boolean isKit2) {
      KitAPI kitAPI = KitAPI.getInstance();
      String kitName = isKit2 ? kitAPI.getKit2(p) : kitAPI.getKit(p);
      
      if (kitName == null || kitName.equals("Nenhum")) {
         return;
      }
      
      String displayName = "§a" + kitName;
      
      switch (kitName) {
         case "Fireman":
            p.getInventory().addItem(itemKit(Material.WATER_BUCKET, displayName));
            break;
         case "Fisherman":
            p.getInventory().addItem(itemKit(Material.FISHING_ROD, displayName));
            break;
         case "Flash":
            p.getInventory().addItem(itemKit(Material.REDSTONE_TORCH_ON, displayName));
            break;
         case "Blink":
            p.getInventory().addItem(itemKit(Material.NETHER_STAR, displayName));
            break;
         case "Grappler":
            p.getInventory().addItem(itemKit(Material.LEASH, displayName));
            break;
         case "Launcher":
            p.getInventory().addItem(itemKit(Material.SPONGE, displayName, 15));
            break;
         case "Lumberjack":
            p.getInventory().addItem(itemKit(Material.WOOD_AXE, displayName));
            break;
         case "Endermage":
            p.getInventory().addItem(itemKit(Material.PORTAL, displayName));
            break;
         case "Phantom":
            p.getInventory().addItem(itemKit(Material.FEATHER, displayName));
            break;
         case "Deshfire":
            p.getInventory().addItem(itemKit(Material.REDSTONE_BLOCK, displayName));
            break;
         case "Sonic":
            p.getInventory().addItem(itemKit(Material.LAPIS_BLOCK, displayName));
            break;
         case "Gladiator":
            p.getInventory().addItem(itemKit(Material.IRON_FENCE, displayName));
            break;
         case "Specialist":
            p.getInventory().addItem(itemKit(Material.BOOK, displayName));
            break;
         case "Vacuum":
            p.getInventory().addItem(itemKit(Material.EYE_OF_ENDER, displayName));
            break;
         case "Thor":
            p.getInventory().addItem(itemKit(Material.WOOD_AXE, displayName));
            break;
         case "Monk":
            p.getInventory().addItem(itemKit(Material.BLAZE_ROD, displayName));
            break;
         case "Archer":
            p.getInventory().addItem(itemKit(Material.BOW, displayName, 1, Enchantment.ARROW_DAMAGE, 1));
            p.getInventory().addItem(itemKit(Material.ARROW, displayName, 25));
            break;
         case "Miner":
            p.getInventory().addItem(itemKit(Material.STONE_PICKAXE, displayName, 1, Enchantment.DURABILITY, 1));
            break;
         case "Kangaroo":
            p.getInventory().addItem(itemKit(Material.FIREWORK, displayName));
            break;
         case "Jackhammer":
            p.getInventory().addItem(itemKit(Material.STONE_AXE, displayName));
            break;
         case "Demoman":
            p.getInventory().addItem(itemKit(Material.STONE_PLATE, displayName, 6));
            p.getInventory().addItem(itemKit(Material.GRAVEL, displayName, 6));
            break;
         case "Timelord":
            p.getInventory().addItem(itemKit(Material.WATCH, displayName));
            break;
         case "Forger":
            p.getInventory().addItem(itemKit(Material.COAL, displayName, 3));
            break;
         case "Urgal":
            Material urgalMat = Material.getMaterial(373);
            if (urgalMat != null) {
               p.getInventory().addItem(itemKit(urgalMat, displayName, 3, 8201));
            }
            break;
         case "Scout":
            Material scoutMat = Material.getMaterial(373);
            if (scoutMat != null) {
               p.getInventory().addItem(itemKit(scoutMat, displayName, 2, 8194));
            }
            break;
         case "Grandpa":
            if (isKit2) {
               p.getInventory().addItem(itemKit(Material.STICK, displayName, 1, Enchantment.KNOCKBACK, 2));
            }
            break;
      }
   }

   public void initialiseRecipes() {
      ItemStack a = new ItemStack(Material.MUSHROOM_SOUP);
      ItemMeta am = a.getItemMeta();
      am.setDisplayName("Ensopado de chocolate");
      a.setItemMeta(am);
      ItemStack b = new ItemStack(Material.MUSHROOM_SOUP);
      ItemMeta bm = b.getItemMeta();
      bm.setDisplayName("Ensopado de cacto");
      b.setItemMeta(bm);
      ItemStack c = new ItemStack(Material.MUSHROOM_SOUP);
      ItemMeta cm = c.getItemMeta();
      cm.setDisplayName("Ensopado de flores");
      c.setItemMeta(cm);
      ItemStack d = new ItemStack(Material.MUSHROOM_SOUP);
      ItemMeta dm = d.getItemMeta();
      dm.setDisplayName("Ensopado de abobora");
      d.setItemMeta(dm);
      ItemStack e = new ItemStack(Material.MUSHROOM_SOUP);
      ItemMeta em = e.getItemMeta();
      em.setDisplayName("Ensopado de melancia");
      e.setItemMeta(em);
      ItemStack f = new ItemStack(Material.MUSHROOM_SOUP);
      ItemMeta fm = f.getItemMeta();
      fm.setDisplayName("Ensopado de nether");
      f.setItemMeta(fm);
      ShapelessRecipe a1 = new ShapelessRecipe(a);
      a1.addIngredient(1, Material.INK_SACK, 3);
      a1.addIngredient(1, Material.BOWL);
      ShapelessRecipe a2 = new ShapelessRecipe(b);
      a2.addIngredient(1, Material.CACTUS);
      a2.addIngredient(1, Material.BOWL);
      ShapelessRecipe a3 = new ShapelessRecipe(c);
      a3.addIngredient(1, Material.RED_ROSE);
      a3.addIngredient(1, Material.YELLOW_FLOWER);
      a3.addIngredient(1, Material.BOWL);
      ShapelessRecipe a4 = new ShapelessRecipe(d);
      a4.addIngredient(1, Material.PUMPKIN_SEEDS);
      a4.addIngredient(1, Material.BOWL);
      ShapelessRecipe a5 = new ShapelessRecipe(e);
      a5.addIngredient(1, Material.MELON_SEEDS);
      a5.addIngredient(1, Material.BOWL);
      ShapelessRecipe a6 = new ShapelessRecipe(f);
      a6.addIngredient(1, Material.NETHER_STALK);
      a6.addIngredient(1, Material.BOWL);
      Bukkit.getServer().addRecipe(a1);
      Bukkit.getServer().addRecipe(a2);
      Bukkit.getServer().addRecipe(a3);
      Bukkit.getServer().addRecipe(a4);
      Bukkit.getServer().addRecipe(a5);
      Bukkit.getServer().addRecipe(a6);
   }

   protected ItemStack itemKit(Material material, String display) {
      ItemStack stack = new ItemStack(material);
      ItemMeta stackmeta = stack.getItemMeta();
      stackmeta.setDisplayName(display);
      stack.setItemMeta(stackmeta);
      return stack;
   }

   protected ItemStack itemKit(Material material, String display, int amount, int id) {
      ItemStack stack = new ItemStack(material, amount, (byte)id);
      ItemMeta stackmeta = stack.getItemMeta();
      stackmeta.setDisplayName(display);
      stack.setItemMeta(stackmeta);
      return stack;
   }

   protected ItemStack itemKit(Material material, String display, int amount) {
      ItemStack stack = new ItemStack(material);
      ItemMeta stackmeta = stack.getItemMeta();
      stackmeta.setDisplayName(display);
      stack.setItemMeta(stackmeta);
      stack.setAmount(amount);
      return stack;
   }

   protected ItemStack itemKit(Material material, String display, int amount, Enchantment enchant, int level) {
      ItemStack stack = new ItemStack(material);
      ItemMeta stackmeta = stack.getItemMeta();
      stackmeta.addEnchant(enchant, level, true);
      stackmeta.setDisplayName(display);
      stack.setItemMeta(stackmeta);
      stack.setAmount(amount);
      return stack;
   }

   public void deleteFile(File file) {
      if (file == null || !file.exists()) {
         return;
      }
      
      if (file.isDirectory()) {
         File[] files = file.listFiles();
         if (files != null) {
            for (File child : files) {
               deleteFile(child);
            }
         }
      }
      
      try {
         file.delete();
      } catch (Exception e) {
         Main.getPlugin().getLogger().warning("Failed to delete file: " + file.getName() + " - " + e.getMessage());
      }
   }

   public void updateRank(Player player) {
      if (player == null || !player.isOnline()) {
         return;
      }
      
      StatsAPI statsAPI = StatsAPI.getInstance();
      String currentRank = statsAPI.getRank(player);
      int kills = statsAPI.getKills(player);
      int wins = statsAPI.getWins(player);
      
      org.bukkit.configuration.file.FileConfiguration config = Main.getPlugin().getConfig();
      
      String[] ranks = {"Unranked", "Primary", "Advanced", "Expert", "Silver", "Gold", "Diamond", "Elite", "Master", "Legendary"};
      
      for (int i = ranks.length - 1; i > 0; i--) {
         String rank = ranks[i];
         String previousRank = ranks[i - 1];
         
         if (currentRank.equals(previousRank)) {
            int requiredKills = config.getInt("ranks.requirements." + rank.toLowerCase() + ".kills", 0);
            int requiredWins = config.getInt("ranks.requirements." + rank.toLowerCase() + ".wins", 0);
            
            if (kills >= requiredKills && wins >= requiredWins) {
               statsAPI.setRank(player, rank);
               int rewardCoins = config.getInt("ranks.rewards.rank-upgrade.coins", 50);
               statsAPI.addCoins(player, rewardCoins);
               String message = config.getString("ranks.rewards.rank-upgrade.message", "&aVocê subiu de rank! &e+{coins} coins");
               message = message.replace("{rank}", rank).replace("{coins}", String.valueOf(rewardCoins));
               player.sendMessage(org.bukkit.ChatColor.translateAlternateColorCodes('&', message));
               org.bukkit.configuration.file.FileConfiguration ligas = artix.artixhg.api.ConfigAPI.getInstance().getLigas();
               String upgradedMessage = ligas.getString("rank.upgraded", "&cVocê upou para o rank: {rank}");
               upgradedMessage = upgradedMessage.replace("{rank}", rank);
               player.sendMessage(org.bukkit.ChatColor.translateAlternateColorCodes('&', upgradedMessage));
               updatePlayerSuffix(player);
               break;
            }
         }
      }
   }
   
   public void updatePlayerSuffix(Player player) {
      if (player == null || !player.isOnline()) {
         return;
      }
      
      Scoreboard scoreboard = player.getScoreboard();
      if (scoreboard == null) {
         scoreboard = Bukkit.getScoreboardManager().getMainScoreboard();
      }
      
      String teamName = "rank_" + player.getName();
      if (teamName.length() > 16) {
         teamName = teamName.substring(0, 16);
      }
      
      Team existingTeam = null;
      for (Team team : scoreboard.getTeams()) {
         if (team.hasEntry(player.getName())) {
            existingTeam = team;
            break;
         }
      }
      
      if (existingTeam != null && !existingTeam.getName().equals(teamName)) {
         existingTeam.removeEntry(player.getName());
      }
      
      Team team = scoreboard.getTeam(teamName);
      if (team == null) {
         team = scoreboard.registerNewTeam(teamName);
      }
      
      if (!team.hasEntry(player.getName())) {
         team.addEntry(player.getName());
      }
      
      String rankSymbol = getSimbolRanking(player);
      team.setSuffix(rankSymbol);
      
      player.setScoreboard(scoreboard);
      
      for (Player online : Bukkit.getOnlinePlayers()) {
         if (online != player && online.isOnline()) {
            Scoreboard onlineScoreboard = online.getScoreboard();
            if (onlineScoreboard == null || onlineScoreboard == Bukkit.getScoreboardManager().getMainScoreboard()) {
               online.setScoreboard(scoreboard);
            } else if (onlineScoreboard == scoreboard) {
               Team onlineTeam = onlineScoreboard.getTeam(teamName);
               if (onlineTeam == null) {
                  onlineTeam = onlineScoreboard.registerNewTeam(teamName);
               }
               if (!onlineTeam.hasEntry(player.getName())) {
                  onlineTeam.addEntry(player.getName());
               }
               onlineTeam.setSuffix(rankSymbol);
            }
         }
      }
   }

   public String getSimbolRanking(Player player) {
      if (player == null) {
         return "§f-";
      }
      
      String ranking = StatsAPI.getInstance().getRank(player);
      org.bukkit.configuration.file.FileConfiguration ligas = artix.artixhg.api.ConfigAPI.getInstance().getLigas();
      
      if ("Unranked".equals(ranking)) {
         return org.bukkit.ChatColor.translateAlternateColorCodes('&', ligas.getString("rank.symbols.unranked", "&f-"));
      } else if ("Primary".equals(ranking)) {
         return org.bukkit.ChatColor.translateAlternateColorCodes('&', ligas.getString("rank.symbols.primary", "&a☰"));
      } else if ("Advanced".equals(ranking)) {
         return org.bukkit.ChatColor.translateAlternateColorCodes('&', ligas.getString("rank.symbols.advanced", "&e☲"));
      } else if ("Expert".equals(ranking)) {
         return org.bukkit.ChatColor.translateAlternateColorCodes('&', ligas.getString("rank.symbols.expert", "&1☷"));
      } else if ("Silver".equals(ranking)) {
         return org.bukkit.ChatColor.translateAlternateColorCodes('&', ligas.getString("rank.symbols.silver", "&7✶"));
      } else if ("Gold".equals(ranking)) {
         return org.bukkit.ChatColor.translateAlternateColorCodes('&', ligas.getString("rank.symbols.gold", "&e✶"));
      } else if ("Diamond".equals(ranking)) {
         return org.bukkit.ChatColor.translateAlternateColorCodes('&', ligas.getString("rank.symbols.diamond", "&b✦"));
      } else if ("Elite".equals(ranking)) {
         return org.bukkit.ChatColor.translateAlternateColorCodes('&', ligas.getString("rank.symbols.elite", "&5✹"));
      } else if ("Master".equals(ranking)) {
         return org.bukkit.ChatColor.translateAlternateColorCodes('&', ligas.getString("rank.symbols.master", "&6✫"));
      } else if ("Legendary".equals(ranking)) {
         return org.bukkit.ChatColor.translateAlternateColorCodes('&', ligas.getString("rank.symbols.legendary", "&4✪"));
      }
      
      return org.bukkit.ChatColor.translateAlternateColorCodes('&', ligas.getString("rank.symbols.unranked", "&f-"));
   }
   
   public String getRankName(Player player) {
      if (player == null) {
         return "Unranked";
      }
      
      return StatsAPI.getInstance().getRank(player);
   }
   
   public String replaceRankPlaceholders(String message, Player player) {
      if (message == null || player == null) {
         return message;
      }
      
      String rankSymbol = getSimbolRanking(player);
      String rankName = getRankName(player);
      String rankWithPosition = getRankWithPosition(player);
      String rankPosition = GlobalRankingManager.getInstance().getFormattedPosition(player);
      
      String cosmeticTitle = artix.artixhg.manager.CosmeticManager.getInstance().getTitle(player);
      return message
         .replace("{rank}", rankWithPosition) // Por padrão, usa rank com posição
         .replace("{rank_symbol}", rankSymbol)
         .replace("{rank_name}", rankName)
         .replace("{rank_position}", rankPosition)
         .replace("{rank_with_position}", rankWithPosition)
         .replace("{title}", cosmeticTitle)
         .replace("{cosmetic_title}", cosmeticTitle)
         .replace("{player}", player.getName())
         .replace("{displayname}", player.getDisplayName());
   }
   
   /**
    * Retorna o rank com posição no formato "RankName (Positionº)"
    */
   public String getRankWithPosition(Player player) {
      if (player == null) {
         return "Unranked";
      }
      
      String rankName = getRankName(player);
      String position = GlobalRankingManager.getInstance().getFormattedPosition(player);
      
      if (position.equals("Unranked")) {
         return rankName;
      }
      
      return rankName + " (" + position + ")";
   }

   public void setSpectador(Player player) {
      if (player == null || !player.isOnline()) {
         return;
      }
      
      KitAPI.getInstance().removeKit(player);
      KitAPI.getInstance().removeKit2(player);
      player.getInventory().clear();
      player.getInventory().setArmorContents(null);
      player.setGameMode(GameMode.SURVIVAL);
      player.setMaxHealth(20.0D);
      player.setFoodLevel(20);
      player.setHealth(20.0D);
      player.setAllowFlight(true);
      
      HotbarManager.getInstance().applySpectatorHotbar(player);
      player.updateInventory();
      
      for (Player all : Bukkit.getOnlinePlayers()) {
         if (all != null && all.isOnline() && !all.hasPermission("artixhg.spectate")) {
            all.hidePlayer(player);
         }
      }
   }
}
