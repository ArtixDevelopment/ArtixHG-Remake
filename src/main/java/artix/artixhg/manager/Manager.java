package artix.artixhg.manager;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Random;
import artix.artixhg.api.KitAPI;
import artix.artixhg.api.StatsAPI;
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
      // Temporarily disabled to reduce server load
      // Bukkit.getServer().getScheduler().scheduleSyncRepeatingTask(Main.getPlugin(), new Runnable() {
      //    public void run() {
      //       String[] messages = new String[]{"§b§lARTIXHG §7» §aVisite nossa loja: " + Main.SITE, "§b§lARTIXHG §7» §aUse /kit para selecionar seu kit!"};
      //       String message = messages[(new Random()).nextInt(messages.length)];
      //       if (!message.isEmpty()) {
      //          Bukkit.broadcastMessage(message);
      //       }
      //    }
      // }, 20L, 2600L);
   }

   public void startingTime() {
      Countdown.getCountDown().startingTimer();
      Main plugin = Main.getPlugin();
      if (plugin != null && plugin.getConfig().getBoolean("Coliseu")) {
         try {
            Schematic s = Schematic.getInstance().carregarSchematics(new File(plugin.getDataFolder(), "coliseu.schematic"));
            Schematic.getInstance().generateSchematic((World)plugin.getServer().getWorlds().get(0), new Location((World)plugin.getServer().getWorlds().get(0), -27.5D, 200.0D, -27.5D), s, this.coliseu);
         } catch (DataException | IOException var2) {
         }
      }

      ((World)Bukkit.getWorlds().get(0)).setTime(0L);
   }

   public void invincibilityTime() {
      Main.getPlugin().registerHabilitys();
      Countdown.getCountDown().invincibilityTimer();
      if (Main.getPlugin().getConfig().getBoolean("Coliseu")) {
         Iterator<Block> i = this.coliseu.iterator();

         while(i.hasNext()) {
            Block b = i.next();
            Iterator<Integer> var4 = Main.getPlugin().getConfig().getIntegerList("ColiseuBlocks").iterator();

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

      ((World)Bukkit.getWorlds().get(0)).setTime(0L);
   }

   public void gameTime() {
      Schematic.getInstance().removeColiseu();
      Countdown.getCountDown().cancel();
      Countdown.getCountDown().gameTimer();
   }

   public void endTimer() {
      Countdown.getCountDown().cancel();
      Countdown.getCountDown().endTimer();
      Main.state = StateEnum.END;
   }

   public void checkWin() {
      // Win check removed - simplified
   }

   public void setupConfigs() {
      File file = new File(Main.getPlugin().getDataFolder(), "coliseu.schematic");
      if (!file.exists()) {
         file.getParentFile().mkdirs();
         this.copiarConfig(Main.getPlugin().getResource("coliseu.schematic"), file);
      }

      file = new File(Main.getPlugin().getDataFolder(), "feast.schematic");
      if (!file.exists()) {
         file.getParentFile().mkdirs();
         this.copiarConfig(Main.getPlugin().getResource("feast.schematic"), file);
      }

      file = new File(Main.getPlugin().getDataFolder(), "minifeast.schematic");
      if (!file.exists()) {
         file.getParentFile().mkdirs();
         this.copiarConfig(Main.getPlugin().getResource("minifeast.schematic"), file);
      }

      file = new File(Main.getPlugin().getDataFolder(), "bolo.png");
      if (!file.exists()) {
         file.getParentFile().mkdirs();
         this.copiarConfig(Main.getPlugin().getResource("bolo.png"), file);
      }

      file = new File(Main.getPlugin().getDataFolder(), "arenapequena.schematic");
      if (!file.exists()) {
         file.getParentFile().mkdirs();
         this.copiarConfig(Main.getPlugin().getResource("arenapequena.schematic"), file);
      }

      file = new File(Main.getPlugin().getDataFolder(), "arenamedia.schematic");
      if (!file.exists()) {
         file.getParentFile().mkdirs();
         this.copiarConfig(Main.getPlugin().getResource("arenamedia.schematic"), file);
      }

      file = new File(Main.getPlugin().getDataFolder(), "arenagrande.schematic");
      if (!file.exists()) {
         file.getParentFile().mkdirs();
         this.copiarConfig(Main.getPlugin().getResource("arenagrande.schematic"), file);
      }

      file = new File(Main.getPlugin().getDataFolder(), "arenaextrema.schematic");
      if (!file.exists()) {
         file.getParentFile().mkdirs();
         this.copiarConfig(Main.getPlugin().getResource("arenaextrema.schematic"), file);
      }

   }

   protected void copiarConfig(InputStream i, File config) {
      if (i == null) {
         return; // Skip if resource doesn't exist
      }
      
      try {
         OutputStream out = new FileOutputStream(config);
         byte[] buf = new byte[710];

         int len;
         while((len = i.read(buf)) > 0) {
            out.write(buf, 0, len);
         }

         out.close();
         i.close();
      } catch (Exception var6) {
         var6.printStackTrace();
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
      if (!p.getInventory().contains(Material.COMPASS)) {
         p.getInventory().clear();
         p.getInventory().setArmorContents(null);
         p.getInventory().addItem(new ItemStack(Material.COMPASS));
      }

      giveKitItems(p, false);
      
      if (Main.getPlugin().duoKit()) {
         giveKitItems(p, true);
      }

      p.updateInventory();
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
      String ranking = statsAPI.getRank(player);
      int kills = statsAPI.getKills(player);
      
      artix.artixhg.api.MessagesAPI messages = artix.artixhg.api.MessagesAPI.getInstance();
      
      if (kills >= 1000 && "Master".equals(ranking)) {
         statsAPI.setRank(player, "Legendary");
         messages.sendMessage(player, "rank.upgraded", "{rank}", "Legendary");
      } else if (kills >= 600 && "Elite".equals(ranking)) {
         statsAPI.setRank(player, "Master");
         messages.sendMessage(player, "rank.upgraded", "{rank}", "Master");
      } else if (kills >= 500 && "Diamond".equals(ranking)) {
         statsAPI.setRank(player, "Elite");
         messages.sendMessage(player, "rank.upgraded", "{rank}", "Elite");
      } else if (kills >= 400 && "Gold".equals(ranking)) {
         statsAPI.setRank(player, "Diamond");
         messages.sendMessage(player, "rank.upgraded", "{rank}", "Diamond");
      } else if (kills >= 300 && "Silver".equals(ranking)) {
         statsAPI.setRank(player, "Gold");
         messages.sendMessage(player, "rank.upgraded", "{rank}", "Gold");
      } else if (kills >= 200 && "Expert".equals(ranking)) {
         statsAPI.setRank(player, "Silver");
         messages.sendMessage(player, "rank.upgraded", "{rank}", "Silver");
      } else if (kills >= 150 && "Advanced".equals(ranking)) {
         statsAPI.setRank(player, "Expert");
         messages.sendMessage(player, "rank.upgraded", "{rank}", "Expert");
      } else if (kills >= 100 && "Primary".equals(ranking)) {
         statsAPI.setRank(player, "Advanced");
         messages.sendMessage(player, "rank.upgraded", "{rank}", "Advanced");
      } else if (kills >= 50 && "Unranked".equals(ranking)) {
         statsAPI.setRank(player, "Primary");
         messages.sendMessage(player, "rank.upgraded", "{rank}", "Primary");
      }
   }

   public String getSimbolRanking(Player player) {
      if (player == null) {
         return "§f-";
      }
      
      String ranking = StatsAPI.getInstance().getRank(player);
      artix.artixhg.api.MessagesAPI messages = artix.artixhg.api.MessagesAPI.getInstance();
      
      if ("Unranked".equals(ranking)) {
         return messages.getMessage("rank.symbols.unranked", false);
      } else if ("Primary".equals(ranking)) {
         return messages.getMessage("rank.symbols.primary", false);
      } else if ("Advanced".equals(ranking)) {
         return messages.getMessage("rank.symbols.advanced", false);
      } else if ("Expert".equals(ranking)) {
         return messages.getMessage("rank.symbols.expert", false);
      } else if ("Silver".equals(ranking)) {
         return messages.getMessage("rank.symbols.silver", false);
      } else if ("Gold".equals(ranking)) {
         return messages.getMessage("rank.symbols.gold", false);
      } else if ("Diamond".equals(ranking)) {
         return messages.getMessage("rank.symbols.diamond", false);
      } else if ("Elite".equals(ranking)) {
         return messages.getMessage("rank.symbols.elite", false);
      } else if ("Master".equals(ranking)) {
         return messages.getMessage("rank.symbols.master", false);
      } else if ("Legendary".equals(ranking)) {
         return messages.getMessage("rank.symbols.legendary", false);
      }
      
      return messages.getMessage("rank.symbols.unranked", false);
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
      
      artix.artixhg.api.MessagesAPI messages = artix.artixhg.api.MessagesAPI.getInstance();
      String displayName = messages.getMessage("spectator.players-menu", false);
      player.getInventory().addItem(itemKit(Material.CHEST, displayName));
      
      for (Player all : Bukkit.getOnlinePlayers()) {
         if (all != null && all.isOnline() && !all.hasPermission("artixhg.spectate")) {
            all.hidePlayer(player);
         }
      }
   }
}
