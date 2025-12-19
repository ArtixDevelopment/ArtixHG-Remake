package artix.artixhg.manager;

import com.google.common.collect.Lists;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import artix.artixhg.jnbt.DataException;
import artix.artixhg.principal.Main;
import artix.artixhg.utils.Schematic;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.FallingBlock;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

public class FeastManager {
   private static FeastManager instance = new FeastManager();
   public boolean feastpronto = false;
   public boolean feastspawnado = false;
   public BukkitTask task = null;
   public int feasttime = 300;
   private List<Block> chests = Lists.newArrayList();
   private List<Block> enchants = Lists.newArrayList();
   public Location feast = null;

   public static FeastManager getInstance() {
      return instance;
   }

   public void initialiseFeast(Location location) {
      if (!this.feastpronto) {
         if (!this.feastspawnado) {
            int radius = 20;

            for(double d1 = (double)(-radius); d1 <= (double)radius; ++d1) {
               for(double d2 = (double)(-radius); d2 <= (double)radius; ++d2) {
                  java.util.List<World> worlds = Bukkit.getWorlds();
                  World world = (worlds != null && !worlds.isEmpty()) ? worlds.get(0) : null;
                  if (world == null) continue;
                  Location locationradius = new Location(world, location.getX() + d1, location.getY(), location.getZ() + d2);
                  if (locationradius.distance(location) <= (double)radius) {
                     this.removerEmbaixo(locationradius.getBlock());
                  }
               }
            }

            this.feastspawnado = true;
         }

         this.spawnarFeast(location);
         Iterator iterator = Manager.getInstance().feast.iterator();

         while(iterator.hasNext()) {
            Block block = (Block)iterator.next();
            if (block.getType() == Material.CHEST) {
               this.chests.add(block);
               block.setType(Material.AIR);
               block.getState().update();
            } else if (block.getType() == Material.ENCHANTMENT_TABLE) {
               this.enchants.add(block);
               block.setType(Material.AIR);
               block.getState().update();
               if (this.feast == null) {
                  this.feast = block.getLocation();
               }
            }
         }

         this.task = (new BukkitRunnable() {
            public void run() {
               if (FeastManager.this.feasttime % 60 == 0 && FeastManager.this.feasttime < 301 && FeastManager.this.feasttime > 60) {
                  Bukkit.broadcastMessage("§cO feast irá spawnar nas cordenadas " + FeastManager.this.feast.getBlockX() + ", " + FeastManager.this.feast.getBlockY() + ", " + FeastManager.this.feast.getBlockZ() + " em " + FeastManager.this.feasttime / 60 + " minutos.");
               }

               if (FeastManager.this.feasttime == 60) {
                  Bukkit.broadcastMessage("§cO feast irá spawnar nas cordenadas " + FeastManager.this.feast.getBlockX() + ", " + FeastManager.this.feast.getBlockY() + ", " + FeastManager.this.feast.getBlockZ() + " em " + FeastManager.this.feasttime / 60 + " minuto.");
               }

               if (FeastManager.this.feasttime % 15 == 0 && FeastManager.this.feasttime > 0 && FeastManager.this.feasttime < 60) {
                  Bukkit.broadcastMessage("§cO feast irá spawnar nas cordenadas " + FeastManager.this.feast.getBlockX() + ", " + FeastManager.this.feast.getBlockY() + ", " + FeastManager.this.feast.getBlockZ() + " em " + FeastManager.this.feasttime + " segundos.");
               }

               Block block;
               if (FeastManager.this.feasttime < 6 && FeastManager.this.feasttime > 0) {
                  String timee = FeastManager.this.feasttime + " segundos.";
                  if (FeastManager.this.feasttime == 1) {
                     timee = "1 segundo.";
                     Iterator var3 = FeastManager.this.chests.iterator();

                     while(var3.hasNext()) {
                        block = (Block)var3.next();
                        FallingBlock blockfall = block.getLocation().getWorld().spawnFallingBlock(block.getLocation().add(0.0D, 4.0D, 0.0D), Material.WOOD, (byte)0);
                        blockfall.setDropItem(false);
                     }
                  }

                  Bukkit.broadcastMessage("§cO feast irá spawnar nas cordenadas " + FeastManager.this.feast.getBlockX() + ", " + FeastManager.this.feast.getBlockY() + ", " + FeastManager.this.feast.getBlockZ() + " em " + timee);
               }

               if (FeastManager.this.feasttime > 0) {
                  --FeastManager.this.feasttime;
               } else {
                  Iterator var6 = FeastManager.this.enchants.iterator();

                  Block chestx;
                  while(var6.hasNext()) {
                     chestx = (Block)var6.next();
                     chestx.setType(Material.ENCHANTMENT_TABLE);
                     chestx.getState().update();
                  }

                  var6 = FeastManager.this.chests.iterator();

                  while(var6.hasNext()) {
                     chestx = (Block)var6.next();
                     chestx.setType(Material.CHEST);
                     chestx.getState().update();
                  }

                  Iterator iterator = Manager.getInstance().feast.iterator();

                  while(iterator.hasNext()) {
                     block = (Block)iterator.next();
                     if (block.getType() == Material.CHEST) {
                        Chest chest = (Chest)block.getState();
                        FeastManager.this.encherFeast(chest);
                     }
                  }

                  FeastManager.this.feastpronto = true;
                  Bukkit.broadcastMessage("§cO feast spawnou nas cordenadas " + FeastManager.this.feast.getBlockX() + ", " + FeastManager.this.feast.getBlockY() + ", " + FeastManager.this.feast.getBlockZ());
                  this.cancel();
               }
            }
         }).runTaskTimer(Main.getPlugin(), 0L, 40L); // Reduced frequency
      }
   }

   public void createMinifeast() {
      int x = (new Random()).nextInt(300);
      int z = (new Random()).nextInt(300);
      ArrayList array = Lists.newArrayList();

      try {
         Schematic sch = Schematic.getInstance().carregarSchematics(new File(Main.getPlugin().getDataFolder(), "schematics/minifeast.schematic"));
         Schematic.getInstance().generateSchematic(Bukkit.getWorld("world"), new Location(Bukkit.getWorld("world"), (double)x, (double)Bukkit.getWorld("world").getHighestBlockAt(x, z).getY(), (double)z), sch, array);
      } catch (Exception var11) {
         return;
      }

      int xM = x + 50;
      int xN = x - 50;
      int zM = z + 50;
      int zN = z - 50;
      Iterator iterator = array.iterator();

      while(iterator.hasNext()) {
         Block block = (Block)iterator.next();
         if (block.getType() == Material.CHEST) {
            Chest chest = (Chest)block.getState();
            this.encherMinifeast(chest);
         }
      }

      Bukkit.broadcastMessage("§cUm minifeast irá spawnar entre " + xM + ", " + xN + " e " + zM + ", " + zN + "!");
   }

   private void encherFeast(Chest chest) {
      List<String> items = Main.getPlugin().getConfig().getStringList("feast.items");
      if (items == null || items.isEmpty()) {
         items = Main.getPlugin().getConfig().getStringList("feast");
      }
      Iterator iterator = items.iterator();

      while(iterator.hasNext()) {
         String spliter = (String)iterator.next();
         String[] split = spliter.split(",");
         Random random = new Random();
         String itemid = split[0];
         int minamount = Integer.valueOf(split[1]);
         int maxamount = Integer.valueOf(split[2]);
         boolean force = Boolean.valueOf(split[3]);
         short durability = 9999;
         boolean next = force;
         int id = 0;
         int amount = 0;
         if (!force) {
            next = random.nextBoolean();
         }

         if (next) {
            if (spliter.contains(";")) {
               String[] Split = itemid.split(";");
               id = Integer.valueOf(Split[0]);
               durability = Short.valueOf(Split[1]);
            } else {
               id = Integer.valueOf(itemid);
            }

            ItemStack item_add = new ItemStack(id, 1);
            if (durability != 9999) {
               item_add.setDurability(durability);
            }

            if (split.length == 6) {
               item_add.addUnsafeEnchantment(Enchantment.getById(Integer.valueOf(split[4])), Integer.valueOf(split[5]));
            }

            if (maxamount == minamount) {
               amount = maxamount;
            } else {
               amount = random.nextInt(maxamount - minamount + 1);
            }

            item_add.setAmount(amount);
            int slot = chest.getInventory().firstEmpty();
            int chance = Main.getPlugin().getConfig().getInt("feast.chance", 21);
            if (chance == 0) {
               chance = Main.getPlugin().getConfig().getInt("chancefeast", 21);
            }
            if (random.nextInt(100) < chance) {
               chest.getInventory().setItem(slot, item_add);
            }

            chest.update();
         }
      }

   }

   private void encherMinifeast(Chest chest) {
      List<String> items = Main.getPlugin().getConfig().getStringList("minifeast.items");
      if (items == null || items.isEmpty()) {
         items = Main.getPlugin().getConfig().getStringList("minifeast");
      }
      Iterator iterator = items.iterator();

      while(iterator.hasNext()) {
         String spliter = (String)iterator.next();
         String[] split = spliter.split(",");
         Random random = new Random();
         String itemid = split[0];
         int minamount = Integer.valueOf(split[1]);
         int maxamount = Integer.valueOf(split[2]);
         boolean force = Boolean.valueOf(split[3]);
         short durability = 9999;
         boolean next = force;
         int id = 0;
         int amount = 0;
         if (!force) {
            next = random.nextBoolean();
         }

         if (next) {
            if (spliter.contains(";")) {
               String[] Split = itemid.split(";");
               id = Integer.valueOf(Split[0]);
               durability = Short.valueOf(Split[1]);
            } else {
               id = Integer.valueOf(itemid);
            }

            ItemStack item_add = new ItemStack(id, 1);
            if (durability != 9999) {
               item_add.setDurability(durability);
            }

            if (split.length == 6) {
               item_add.addUnsafeEnchantment(Enchantment.getById(Integer.valueOf(split[4])), Integer.valueOf(split[5]));
            }

            if (maxamount == minamount) {
               amount = maxamount;
            } else {
               amount = random.nextInt(maxamount - minamount + 1);
            }

            item_add.setAmount(amount);
            int slot = chest.getInventory().firstEmpty();
            int chance = Main.getPlugin().getConfig().getInt("minifeast.chance", 65);
            if (chance == 0) {
               chance = Main.getPlugin().getConfig().getInt("chanceminifeast", 65);
            }
            if (random.nextInt(100) < chance) {
               chest.getInventory().setItem(slot, item_add);
            }

            chest.update();
         }
      }

   }

   private void spawnarFeast(Location location) {
      try {
         Schematic sch = Schematic.getInstance().carregarSchematics(new File(Main.getPlugin().getDataFolder(), "schematics/feast.schematic"));
         java.util.List<World> worlds = Bukkit.getWorlds();
         if (worlds != null && !worlds.isEmpty()) {
            World world = worlds.get(0);
            if (world != null) {
               Schematic.getInstance().generateSchematic(world, location, sch, Manager.getInstance().feast);
            }
         }
      } catch (DataException | IOException var3) {
         Bukkit.getLogger().info("ERRO: " + var3.getMessage());
      }

   }

   private void removerEmbaixo(Block bloco) {
      Location location = bloco.getLocation();
      location.setY(location.getY() + 1.0D);

      java.util.List<World> worlds = Bukkit.getWorlds();
      if (worlds == null || worlds.isEmpty()) return;
      World world = worlds.get(0);
      if (world == null) return;
      for(Block noBlock = world.getBlockAt(location); location.getY() < (double)world.getMaxHeight(); noBlock = world.getBlockAt(location)) {
         noBlock.setType(Material.AIR);
         location.setY(location.getY() + 1.0D);
      }

   }
}
