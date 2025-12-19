package artix.artixhg.kits;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import artix.artixhg.api.KitAPI;
import artix.artixhg.principal.Main;
import artix.artixhg.principal.StateEnum;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class GladiatorKit implements Listener {
   public static boolean generateGlass = true;
   public static HashMap<String, Location> oldl = new HashMap();
   public static HashMap<String, String> fighting = new HashMap();
   public static HashMap<Player, Location> localizacao = new HashMap();
   public static HashMap<Location, Block> bloco = new HashMap();
   public static HashMap<Integer, String[]> players = new HashMap();
   public static HashMap<String, Integer> tasks = new HashMap();
   public static List<BlockState> blockplaced = new ArrayList();
   public static int nextID = 0;
   public static int id1;
   public static int id2;

   @EventHandler
   public void onPlace2(BlockPlaceEvent e) {
      Player player = e.getPlayer();
      if (fighting.containsKey(player.getName())) {
         blockplaced.add(e.getBlockReplacedState());
      }

   }

   @EventHandler
   public void onBreak(BlockBreakEvent e) {
      Block block = e.getBlock();
      if (block == bloco) {
         e.setCancelled(true);
      }

   }

   @EventHandler(
      priority = EventPriority.HIGHEST
   )
   public void onPlace(BlockPlaceEvent e) {
      Player p = e.getPlayer();
      if ((KitAPI.getInstance().hasKit(p, "Gladiator") || KitAPI.getInstance().hasKit2(p, "Gladiator")) && e.getItemInHand().getType() == Material.IRON_FENCE) {
         e.setCancelled(true);
      }

   }

   @EventHandler
   public void OnGladiatorKit(PlayerInteractEntityEvent event) {
      final Player p = event.getPlayer();
      if (event.getRightClicked() instanceof Player) {
         if (Main.state == StateEnum.GAME) {
            final Player r = (Player)event.getRightClicked();
            if (p.getItemInHand().getType() == Material.IRON_FENCE && (KitAPI.getInstance().hasKit(p, "Gladiator") || KitAPI.getInstance().hasKit2(p, "Gladiator"))) {
               event.setCancelled(true);
               Location loc = new Location(p.getWorld(), (double)p.getLocation().getBlockX(), (double)(p.getLocation().getBlockY() + 70), (double)p.getLocation().getBlockZ());
               localizacao.put(p, loc);
               localizacao.put(r, loc);
               Location loc2 = new Location(p.getWorld(), (double)(p.getLocation().getBlockX() + 8), (double)(p.getLocation().getBlockY() + 73), (double)(p.getLocation().getBlockZ() + 8));
               Location loc3 = new Location(p.getWorld(), (double)(p.getLocation().getBlockX() - 8), (double)(p.getLocation().getBlockY() + 73), (double)(p.getLocation().getBlockZ() - 8));
               if (fighting.containsKey(p.getName()) || fighting.containsKey(r.getName())) {
                  event.setCancelled(true);
                  p.sendMessage("§cVocê já está em um gladiator!");
                  return;
               }

               Integer currentID = nextID;
               ++nextID;
               ArrayList<String> list = new ArrayList();
               list.add(p.getName());
               list.add(r.getName());
               players.put(currentID, (String[])list.toArray(new String[1]));
               oldl.put(p.getName(), p.getLocation());
               oldl.put(r.getName(), r.getLocation());
               if (generateGlass) {
                  List<Location> cuboid = new ArrayList();
                  cuboid.clear();

                  for(int bX = -10; bX <= 10; ++bX) {
                     for(int bZ = -10; bZ <= 10; ++bZ) {
                        for(int bY = -1; bY <= 10; ++bY) {
                           Block b = loc.clone().add((double)bX, (double)bY, (double)bZ).getBlock();
                           if (!b.isEmpty()) {
                              event.setCancelled(true);
                              p.sendMessage("§cJá possui uma arena aqui em cima!");
                              return;
                           }

                           if (bY == 10) {
                              cuboid.add(loc.clone().add((double)bX, (double)bY, (double)bZ));
                           } else if (bY == -1) {
                              cuboid.add(loc.clone().add((double)bX, (double)bY, (double)bZ));
                           } else if (bX == -10 || bZ == -10 || bX == 10 || bZ == 10) {
                              cuboid.add(loc.clone().add((double)bX, (double)bY, (double)bZ));
                           }
                        }
                     }
                  }

                  Iterator var15 = cuboid.iterator();

                  while(var15.hasNext()) {
                     Location loc1 = (Location)var15.next();
                     loc1.getBlock().setType(Material.GLASS);
                     bloco.put(loc1, loc1.getBlock());
                  }

                  loc2.setYaw(135.0F);
                  p.teleport(loc2);
                  loc3.setYaw(-45.0F);
                  r.teleport(loc3);
                  p.addPotionEffect(new PotionEffect(PotionEffectType.DAMAGE_RESISTANCE, 110, 5));
                  r.addPotionEffect(new PotionEffect(PotionEffectType.DAMAGE_RESISTANCE, 110, 5));
                  p.sendMessage("§aVocê desafiou " + r.getName() + " para um 1v1!");
                  r.sendMessage("§aVocê foi desafiado por " + p.getName() + " para um 1v1!");
                  fighting.put(p.getName(), r.getName());
                  fighting.put(r.getName(), p.getName());
                  id2 = Bukkit.getScheduler().scheduleSyncDelayedTask(Main.getPlugin(), new Runnable() {
                     public void run() {
                        if (GladiatorKit.fighting.containsKey(p.getName()) && ((String)GladiatorKit.fighting.get(p.getName())).equalsIgnoreCase(r.getName()) && GladiatorKit.fighting.containsKey(r.getName()) && ((String)GladiatorKit.fighting.get(r.getName())).equalsIgnoreCase(p.getName())) {
                           p.addPotionEffect(new PotionEffect(PotionEffectType.WITHER, 2400, 0));
                           r.addPotionEffect(new PotionEffect(PotionEffectType.WITHER, 2400, 0));
                        }

                     }
                  }, 2400L);
                  id1 = Bukkit.getScheduler().scheduleSyncDelayedTask(Main.getPlugin(), new Runnable() {
                     public void run() {
                        if (GladiatorKit.fighting.containsKey(p.getName()) && ((String)GladiatorKit.fighting.get(p.getName())).equalsIgnoreCase(r.getName()) && GladiatorKit.fighting.containsKey(r.getName()) && ((String)GladiatorKit.fighting.get(r.getName())).equalsIgnoreCase(p.getName())) {
                           GladiatorKit.fighting.remove(p.getName());
                           GladiatorKit.fighting.remove(r.getName());
                           p.teleport((Location)GladiatorKit.oldl.get(p.getName()));
                           r.teleport((Location)GladiatorKit.oldl.get(r.getName()));
                           GladiatorKit.oldl.remove(p.getName());
                           GladiatorKit.oldl.remove(r.getName());
                           p.sendMessage("§cNinguém venceu, voltando ao local de origem!");
                           r.sendMessage("§cNinguém venceu, voltando ao local de origem!");
                           Location loc = (Location)GladiatorKit.localizacao.get(p);
                           List<Location> cuboid = new ArrayList();

                           for(int bX = -10; bX <= 10; ++bX) {
                              for(int bZ = -10; bZ <= 10; ++bZ) {
                                 for(int bY = -1; bY <= 10; ++bY) {
                                    if (bY == 10) {
                                       cuboid.add(loc.clone().add((double)bX, (double)bY, (double)bZ));
                                    } else if (bY == -1) {
                                       cuboid.add(loc.clone().add((double)bX, (double)bY, (double)bZ));
                                    } else if (bX == -10 || bZ == -10 || bX == 10 || bZ == 10) {
                                       cuboid.add(loc.clone().add((double)bX, (double)bY, (double)bZ));
                                    }
                                 }
                              }
                           }

                           Iterator var9 = cuboid.iterator();

                           while(var9.hasNext()) {
                              Location loc1 = (Location)var9.next();
                              if (loc1.getBlock().getType() != Material.GLASS) {
                                 loc1.getBlock().setType(Material.AIR);
                              }

                              ((Block)GladiatorKit.bloco.get(loc1)).setType(Material.AIR);
                              Iterator var7 = GladiatorKit.blockplaced.iterator();

                              while(var7.hasNext()) {
                                 BlockState block = (BlockState)var7.next();
                                 block.setType(block.getType());
                              }

                              GladiatorKit.blockplaced.clear();
                           }
                        }

                     }
                  }, 4800L);
               }
            }
         }

      }
   }

   @EventHandler
   public void onPlayerInteractGlad(PlayerInteractEvent e) {
      Player p = e.getPlayer();
      if (p.getItemInHand().getType() == Material.IRON_FENCE && (KitAPI.getInstance().hasKit(p, "Gladiator") || KitAPI.getInstance().hasKit2(p, "Gladiator"))) {
         e.setCancelled(true);
         p.updateInventory();
      }
   }

   @EventHandler(
      priority = EventPriority.MONITOR
   )
   public void onPlyaerInteract(final PlayerInteractEvent e) {
      if (e.getAction() == Action.LEFT_CLICK_BLOCK && e.getClickedBlock().getType() == Material.GLASS && e.getPlayer().getGameMode() != GameMode.CREATIVE && fighting.containsKey(e.getPlayer().getName())) {
         e.setCancelled(true);
         e.getClickedBlock().setType(Material.BEDROCK);
         Bukkit.getServer().getScheduler().scheduleSyncDelayedTask(Main.getPlugin(), new Runnable() {
            public void run() {
               if (GladiatorKit.fighting.containsKey(e.getPlayer().getName())) {
                  e.getClickedBlock().setType(Material.GLASS);
               }

            }
         }, 100L);
      }

   }

   @EventHandler(
      priority = EventPriority.MONITOR
   )
   public void onPlayerLeft(PlayerQuitEvent e) {
      Player p = e.getPlayer();
      if (fighting.containsKey(p.getName())) {
         Player t = Bukkit.getServer().getPlayer((String)fighting.get(p.getName()));
         fighting.remove(t.getName());
         fighting.remove(p.getName());
         Location old = (Location)oldl.get(t.getName());
         t.teleport(old);
         t.sendMessage("§cO jogador " + p.getName() + " deslogou!");
         Bukkit.getScheduler().cancelTask(id1);
         Bukkit.getScheduler().cancelTask(id2);
         t.removePotionEffect(PotionEffectType.WITHER);
         Location loc = (Location)localizacao.get(p);
         List<Location> cuboid = new ArrayList();

         for(int bX = -10; bX <= 10; ++bX) {
            for(int bZ = -10; bZ <= 10; ++bZ) {
               for(int bY = -1; bY <= 10; ++bY) {
                  if (bY == 10) {
                     cuboid.add(loc.clone().add((double)bX, (double)bY, (double)bZ));
                  } else if (bY == -1) {
                     cuboid.add(loc.clone().add((double)bX, (double)bY, (double)bZ));
                  } else if (bX == -10 || bZ == -10 || bX == 10 || bZ == 10) {
                     cuboid.add(loc.clone().add((double)bX, (double)bY, (double)bZ));
                  }
               }
            }
         }

         Iterator var13 = cuboid.iterator();

         while(var13.hasNext()) {
            Location loc1 = (Location)var13.next();
            Iterator var11 = blockplaced.iterator();

            while(var11.hasNext()) {
               BlockState block = (BlockState)var11.next();
               block.setType(block.getType());
            }

            loc1.getBlock().setType(Material.AIR);
            ((Block)bloco.get(loc1)).setType(Material.AIR);
            blockplaced.clear();
         }
      }

   }

   @EventHandler(
      priority = EventPriority.HIGHEST
   )
   public void onDeathGladiator(PlayerDeathEvent e) {
      Player p = e.getEntity();
      if (fighting.containsKey(p.getName())) {
         Player k = Bukkit.getServer().getPlayer((String)fighting.get(p.getName()));
         Iterator var5 = e.getDrops().iterator();

         while(var5.hasNext()) {
            ItemStack items = (ItemStack)var5.next();
            if (items.getType() != Material.AIR && items.getType() != null && items.getTypeId() != 0) {
               Bukkit.getWorld("world").dropItemNaturally((Location)oldl.get(k.getName()), items.clone());
            }
         }

         e.getDrops().clear();
         Location old = (Location)oldl.get(p.getName());
         k.teleport(old);
         p.getInventory().clear();
         k.sendMessage("§aVocê venceu o 1v1 contra " + p.getName());
         Bukkit.getScheduler().cancelTask(id1);
         Bukkit.getScheduler().cancelTask(id2);
         k.removePotionEffect(PotionEffectType.WITHER);
         k.addPotionEffect(new PotionEffect(PotionEffectType.DAMAGE_RESISTANCE, 100, 10));
         fighting.remove(k.getName());
         fighting.remove(p.getName());
         Location loc = (Location)localizacao.get(p);
         List<Location> cuboid = new ArrayList();
         cuboid.clear();

         for(int bX = -10; bX <= 10; ++bX) {
            for(int bZ = -10; bZ <= 10; ++bZ) {
               for(int bY = -1; bY <= 10; ++bY) {
                  if (bY == 10) {
                     cuboid.add(loc.clone().add((double)bX, (double)bY, (double)bZ));
                  } else if (bY == -1) {
                     cuboid.add(loc.clone().add((double)bX, (double)bY, (double)bZ));
                  } else if (bX == -10 || bZ == -10 || bX == 10 || bZ == 10) {
                     cuboid.add(loc.clone().add((double)bX, (double)bY, (double)bZ));
                  }
               }
            }
         }

         Iterator var15 = cuboid.iterator();

         while(var15.hasNext()) {
            Location loc1 = (Location)var15.next();
            Iterator var11 = blockplaced.iterator();

            while(var11.hasNext()) {
               BlockState block = (BlockState)var11.next();
               block.setType(block.getType());
            }

            loc1.getBlock().setType(Material.AIR);
            ((Block)bloco.get(loc1)).setType(Material.AIR);
            blockplaced.clear();
         }

      }
   }
}
