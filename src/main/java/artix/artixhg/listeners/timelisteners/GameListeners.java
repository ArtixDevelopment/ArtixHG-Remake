package artix.artixhg.listeners.timelisteners;

import java.util.Random;
import artix.artixhg.api.BarAPI;
import artix.artixhg.api.KitAPI;
import artix.artixhg.api.PlayerAPI;
import artix.artixhg.api.StatsAPI;
import artix.artixhg.events.ArtixHGPlayerKillEvent;
import artix.artixhg.manager.FeastManager;
import artix.artixhg.manager.Manager;
import artix.artixhg.principal.Main;
import artix.artixhg.principal.StateEnum;
import artix.artixhg.utils.Countdown;
import artix.artixhg.utils.Permission;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockBurnEvent;
import org.bukkit.event.block.BlockIgniteEvent;
import org.bukkit.event.block.LeavesDecayEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerLoginEvent.Result;
import org.bukkit.event.server.ServerListPingEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

public class GameListeners implements Listener {
   private String[] tags = new String[]{"dono", "admin", "mod", "dev", "trial", "youtuberplus", "youtuber", "ultra", "chartey", "builder", "pro", "mvp", "vip", "normal", "default"};

   @EventHandler
   public void onLogin(PlayerLoginEvent e) {
      Player player = e.getPlayer();
      if (Main.state == StateEnum.GAME && !player.hasPermission(Permission.getInstance().SPECT) && !player.hasPermission(Permission.getInstance().ADMIN) && !player.isOp()) {
         e.disallow(Result.KICK_FULL, "§cO torneio já iniciou!\n\n§cAguarde para entrar quando estiver aberto!");
      }

   }

   @EventHandler
   protected void onPlayerJoin(PlayerJoinEvent e) {
      Player player = e.getPlayer();
      if (Main.state == StateEnum.GAME) {
         String[] var6;
         int var5 = (var6 = this.tags).length;

         for(int var4 = 0; var4 < var5; ++var4) {
            String tag = var6[var4];
            if (player.hasPermission(Permission.getInstance().TAG + tag)) {
               // keep display name unchanged; Tag system removed
               break;
            }
         }

         KitAPI.getInstance().removeKit(player);
         KitAPI.getInstance().removeKit2(player);
         if (player.hasPermission(Permission.getInstance().ADMIN) || player.isOp()) {
            player.performCommand("admin");
         } else if (player.hasPermission(Permission.getInstance().SPECT)) {
            Manager.getInstance().setSpectador(player);
         }
      }

   }

   @EventHandler
   protected void onPlayerQuit(PlayerQuitEvent e) {
      Player player = e.getPlayer();
      if (Main.state == StateEnum.GAME) {
         PlayerAPI.getInstance().removePlayer(player);
         Manager.getInstance().checkWin();
         String player_name = player.getName();
         String kit_name = null;
         if (!Main.getPlugin().duoKit()) {
            kit_name = KitAPI.getInstance().getKit(player);
         } else {
            kit_name = KitAPI.getInstance().getKit(player) + " e " + KitAPI.getInstance().getKit2(player);
         }

         Bukkit.broadcastMessage("§c" + player_name + "§l(" + kit_name + ") §cfugiu da partida e foi desclassificado.");
      }

   }

   @EventHandler
   protected void onServerList(ServerListPingEvent e) {
      if (Main.state == StateEnum.GAME) {
         if (!Main.getPlugin().evento) {
            if (!Main.getPlugin().manutencao) {
               e.setMotd("§b§lARTIXHG §bTorneio em andamento!§bTempo de partida: §f" + Countdown.getCountDown().Timer(Countdown.getCountDown().getTime()));
               e.setMaxPlayers(Bukkit.getOnlinePlayers().size());
            } else {
               e.setMotd("§b§lARTIXHG §7» §cEstamos em manutenção!§cAguarde, já voltamos!");
               e.setMaxPlayers(0);
            }
         } else {
            e.setMotd("§b§lARTIXHG §7» §bUm evento está ocorrendo!§bTempo de partida: §f" + Countdown.getCountDown().Timer(Countdown.getCountDown().getTime()));
            e.setMaxPlayers(Bukkit.getOnlinePlayers().size());
         }
      }

   }

   @EventHandler
   protected void onPlayerDeath(PlayerDeathEvent e) {
      final Player p = e.getEntity();
      if (Main.state != StateEnum.GAME) {
         e.setDeathMessage((String)null);
      } else {
         String mensagem = null;
         String kit = null;
         if (!Main.getPlugin().duoKit()) {
            kit = KitAPI.getInstance().getKit(p);
         } else {
            kit = KitAPI.getInstance().getKit(p) + " e " + KitAPI.getInstance().getKit2(p);
         }

         String name = p.getName();
         StatsAPI.getInstance().addDeaths(p, 1);
         
         // Estatísticas avançadas - resetar kill streak ao morrer
         artix.artixhg.api.AdvancedStatsAPI.getInstance().resetKillStreak(p);
         
         // Finalizar rastreamento de jogo
         artix.artixhg.api.AdvancedStatsAPI.getInstance().endGameTracking(p, false);
         if (p.getKiller() instanceof Player) {
            Player k = p.getKiller();
            PlayerAPI.getInstance().addKills(k, 1);
            StatsAPI.getInstance().addKills(k, 1);
            
            // Estatísticas avançadas
            artix.artixhg.api.AdvancedStatsAPI.getInstance().incrementKillStreak(k);
            String kitKiller = KitAPI.getInstance().getKit(k);
            if (kitKiller != null && !kitKiller.equals("Nenhum")) {
               artix.artixhg.api.AdvancedStatsAPI.getInstance().addKillWithKit(k, kitKiller);
            }
            String arenaName = artix.artixhg.manager.ArenaManager.getInstance().getCurrentArena();
            if (arenaName != null) {
               artix.artixhg.api.AdvancedStatsAPI.getInstance().addKillInArena(k, arenaName);
            }
            
            // Sistema de bounties
            artix.artixhg.manager.BountyManager.getInstance().claimBounty(k, p);
            artix.artixhg.manager.BountyManager.getInstance().checkAutoBounties(k);
            
            Manager.getInstance().giveKillReward(k);
            Manager.getInstance().updateRank(k);
            Bukkit.getPluginManager().callEvent(new ArtixHGPlayerKillEvent(k, p));
            if (artix.artixhg.manager.ActionLogManager.getInstance().isEnabled()) {
               artix.artixhg.manager.ActionLogManager.getInstance().logKill(k, p);
               artix.artixhg.manager.ActionLogManager.getInstance().logDeath(p, "killed by " + k.getName());
            }
            Bukkit.getWorld("world").strikeLightningEffect(k.getLocation());
            String kit2 = "";
            if (!Main.getPlugin().duoKit()) {
               kit2 = KitAPI.getInstance().getKit(k);
            } else {
               kit2 = KitAPI.getInstance().getKit(k) + " e " + KitAPI.getInstance().getKit2(k);
            }

            String kname = k.getName();
            mensagem = "§c" + p.getName() + "§l(" + kit + ") §cmorreu para " + kname + "§l(" + kit2 + ") §cutilizando um(a) §l" + this.name(k.getItemInHand()) + "§c.";
         } else if (p.getKiller() instanceof Monster) {
            Monster m = (Monster)p.getKiller();
            mensagem = "§c" + name + "§l(" + kit + ") §cmorreu para um §l" + m.getType().toString() + "§c.";
         } else if (p.getLastDamageCause().equals(DamageCause.BLOCK_EXPLOSION)) {
            mensagem = "§c" + name + "§l(" + kit + ") §cficou muito perto de uma tnt.";
         } else if (p.getLastDamageCause().equals(DamageCause.DROWNING)) {
            mensagem = "§c" + name + "§l(" + kit + ") §ctentou nadar e acabou morrendo.";
         } else if (p.getLastDamageCause().equals(DamageCause.ENTITY_EXPLOSION)) {
            mensagem = "§c" + name + "§l(" + kit + ") §cficou muito perto de um creeper.";
         } else if (p.getLastDamageCause().equals(DamageCause.FALL)) {
            mensagem = "§c" + name + "§l(" + kit + ") §cachou que era o superman.";
         } else if (p.getLastDamageCause().equals(DamageCause.FALLING_BLOCK)) {
            mensagem = "§c" + name + "§l(" + kit + ") §cmorreu para um bloco voador.";
         } else if (p.getLastDamageCause().equals(DamageCause.FIRE)) {
            mensagem = "§c" + name + "§l(" + kit + ") §ctentou brincar com o fogo.";
         } else if (p.getLastDamageCause().equals(DamageCause.FIRE_TICK)) {
            mensagem = "§c" + name + "§l(" + kit + ") §ctentou brincar com o fogo.";
         } else if (p.getLastDamageCause().equals(DamageCause.LAVA)) {
            mensagem = "§c" + name + "§l(" + kit + ") §ctentou nadar na lava.";
         } else if (p.getLastDamageCause().equals(DamageCause.LIGHTNING)) {
            mensagem = "§c" + name + "§l(" + kit + ") §cmorreu pelo machado do thor.";
         } else if (p.getLastDamageCause().equals(DamageCause.MAGIC)) {
            mensagem = "§c" + name + "§l(" + kit + ") §cmorreu para a magia.";
         } else if (p.getLastDamageCause().equals(DamageCause.POISON)) {
            mensagem = "§c" + name + "§l(" + kit + ") §cmorreu envenenado.";
         } else if (p.getLastDamageCause().equals(DamageCause.PROJECTILE)) {
            mensagem = "§c" + name + "§l(" + kit + ") §cfoi acertado por um projétil.";
         } else if (p.getLastDamageCause().equals(DamageCause.SUFFOCATION)) {
            mensagem = "§c" + name + "§l(" + kit + ") §cmorreu sufocado.";
         } else if (p.getLastDamageCause().equals(DamageCause.THORNS)) {
            mensagem = "§c" + name + "§l(" + kit + ") §cficou muito perto do cacto.";
         } else if (p.getLastDamageCause().equals(DamageCause.WITHER)) {
            mensagem = "§c" + name + "§l(" + kit + ") §cmorreu em decomposição.";
         } else if (p.getLastDamageCause().equals(DamageCause.VOID)) {
            mensagem = "§c" + name + "§l(" + kit + ") §cmorreu para o void.";
         } else if (p.getLastDamageCause().equals(DamageCause.SUICIDE)) {
            mensagem = "§c" + name + "§l(" + kit + ") §cachou difícil de mais e se matou.";
         } else {
            mensagem = "§c" + name + "§l(" + kit + ") §cmorreu de uma forma desconheçida.";
         }

         if (p.hasPermission(Permission.getInstance().RESPAWN)) {
            if (Countdown.getCountDown().getTime() > 300) {
               (new BukkitRunnable() {
                  public void run() {
                     if (!p.hasPermission(Permission.getInstance().SPECT)) {
                        (new BukkitRunnable() {
                           public void run() {
                              p.kickPlayer("§cVocê morreu para " + p.getKiller().getName() + "!\n\n§cCompre VIP para poder espectar a partida!\n§cMais informações em: " + Main.SITE);
                           }
                        }).runTaskLater(Main.getPlugin(), 4L);
                     } else if (p.hasPermission(Permission.getInstance().ADMIN)) {
                        p.performCommand("admin");
                        KitAPI.getInstance().removeKit(p);
                        KitAPI.getInstance().removeKit2(p);
                     } else if (p.hasPermission(Permission.getInstance().SPECT)) {
                        Manager.getInstance().setSpectador(p);
                        KitAPI.getInstance().removeKit(p);
                        KitAPI.getInstance().removeKit2(p);
                     }

                  }
               }).runTaskLater(Main.getPlugin(), 3L);
               e.setDeathMessage(mensagem);
            }

            e.setDeathMessage(mensagem);
         } else {
            e.setDeathMessage(mensagem);
         }

         (new BukkitRunnable() {
            public void run() {
               p.spigot().respawn();
            }
         }).runTaskLater(Main.getPlugin(), 1L);
      }
   }

   @EventHandler
   protected void onPlayerRespawn(PlayerRespawnEvent e) {
      final Player p = e.getPlayer();
      if (Main.state == StateEnum.GAME) {
         if (p.hasPermission(Permission.getInstance().SPECT)) {
            if (Countdown.getCountDown().getTime() > 300) {
               PlayerAPI.getInstance().removePlayer(p);
               Manager.getInstance().checkWin();
               if (!p.hasPermission(Permission.getInstance().SPECT)) {
                  (new BukkitRunnable() {
                     public void run() {
                        if (p.isOnline()) {
                           p.kickPlayer("§cVocê morreu!\n\n§cCompre VIP para poder espectar a partida!\n§cMais informações em: " + Main.SITE);
                        }

                     }
                  }).runTaskLater(Main.getPlugin(), 4L);
               }
            } else {
               int x = (new Random()).nextInt(300);
               int z = (new Random()).nextInt(300);
               int y = Bukkit.getWorld("world").getHighestBlockYAt(x, z);
               java.util.List<World> worlds = Bukkit.getWorlds();
               if (worlds != null && !worlds.isEmpty()) {
                  World world = worlds.get(0);
                  if (world != null) {
                     e.setRespawnLocation(new Location(world, (double)x, (double)y, (double)z));
                  }
               }
               String kit1 = KitAPI.getInstance().getKit(p);
               String kit2 = KitAPI.getInstance().getKit2(p);
               KitAPI.getInstance().setKit(p, kit1);
               KitAPI.getInstance().setKit2(p, kit2);
               Manager.getInstance().checkKit(p);
               Manager.getInstance().checkWin();
            }
         } else {
            PlayerAPI.getInstance().removePlayer(p);
            Manager.getInstance().checkWin();
            if (!p.hasPermission(Permission.getInstance().SPECT)) {
               (new BukkitRunnable() {
                  public void run() {
                     p.kickPlayer("§cVocê morreu!\n\n§cCompre VIP para poder espectar a partida!\n§cMais informações em: " + Main.SITE);
                  }
               }).runTaskLater(Main.getPlugin(), 4L);
            } else if (p.hasPermission(Permission.getInstance().ADMIN)) {
               p.performCommand("admin");
            } else if (p.hasPermission(Permission.getInstance().SPECT)) {
               Manager.getInstance().setSpectador(p);
            }
         }
      }

   }

   @EventHandler
   protected void PlayerInteractMushroomSoup(PlayerInteractEvent e) {
      Player player = e.getPlayer();
      ItemStack item = player.getItemInHand();
      if (item.getType() == Material.MUSHROOM_SOUP && (e.getAction() == Action.RIGHT_CLICK_AIR || e.getAction() == Action.RIGHT_CLICK_BLOCK)) {
         e.setCancelled(true);
         int food = player.getFoodLevel();
         if (player.getHealth() < 20.0D) {
            if (player.getHealth() + 7.0D <= 20.0D) {
               player.setHealth(player.getHealth() + 7.0D);
            } else {
               player.setHealth(player.getMaxHealth());
            }

            player.setSaturation(800.0F);
            player.setExhaustion(0.0F);
            player.setItemInHand(new ItemStack(Material.BOWL));
         } else if (food < 20) {
            if (food + 7 <= 20) {
               player.setFoodLevel(food + 7);
            } else {
               player.setFoodLevel(20);
            }

            player.setSaturation(1500.0F);
            player.setExhaustion(0.0F);
            player.setItemInHand(new ItemStack(Material.BOWL));
         }

         player.updateInventory();
      }

   }

   @EventHandler
   protected void onEntityDamageByEntityNerf(EntityDamageByEntityEvent e) {
      if (e.getDamager() instanceof Player) {
         Player player = (Player)e.getDamager();
         if (e.getDamage() > 1.0D) {
            e.setDamage(e.getDamage() - 1.0D);
         }

         if (e.getDamager() instanceof Player) {
            if (player.getFallDistance() > 0.0F && !player.getLocation().getBlock().getRelative(0, -1, 0).getType().isSolid() && !player.hasPotionEffect(PotionEffectType.BLINDNESS)) {
               double NewDamage = e.getDamage() * 1.5D - e.getDamage();
               if (e.getDamage() > 1.0D) {
                  e.setDamage(e.getDamage() - NewDamage);
               }
            }

            if (player.hasPotionEffect(PotionEffectType.INCREASE_DAMAGE)) {
               PotionEffect strengthEffect = null;
               for (PotionEffect effect : player.getActivePotionEffects()) {
                  if (effect.getType().equals(PotionEffectType.INCREASE_DAMAGE)) {
                     strengthEffect = effect;
                     break;
                  }
               }
               
               if (strengthEffect != null) {
                  double division = (double)(strengthEffect.getAmplifier() + 2) * 1.3D + 1.0D;
                  double damage;
                  if (e.getDamage() / division <= 1.0D) {
                     damage = (double)((strengthEffect.getAmplifier() + 2) * 3 + 3);
                  } else {
                     damage = e.getDamage() / division;
                  }
                  e.setDamage(damage);
               }
            }

            if (player.getItemInHand().getType() == Material.AIR) {
               e.setDamage(0.5D);
            } else if (player.getItemInHand().getType() == Material.WOOD_SWORD) {
               e.setDamage(2.0D);
            } else if (player.getItemInHand().getType() == Material.STONE_SWORD) {
               e.setDamage(3.0D);
            } else if (player.getItemInHand().getType() == Material.GOLD_SWORD) {
               e.setDamage(4.0D);
            } else if (player.getItemInHand().getType() == Material.IRON_SWORD) {
               e.setDamage(4.0D);
            } else if (player.getItemInHand().getType() == Material.DIAMOND_SWORD) {
               e.setDamage(5.0D);
            }

            if (player.getItemInHand() != null && player.getItemInHand().getType().name().contains("SWORD")) {
               for (PotionEffect effect : player.getActivePotionEffects()) {
                  if (effect.getType().equals(PotionEffectType.INCREASE_DAMAGE)) {
                     Random r = new Random();
                     if (r.nextInt(3) == 0) {
                        e.setDamage(e.getDamage() + 2.0D);
                     } else {
                        e.setDamage(e.getDamage() + 1.5D);
                     }
                     break;
                  }
               }
            }

            if (player.getFallDistance() > 0.0F && !player.getLocation().getBlock().getRelative(0, -1, 0).getType().isSolid() && !player.hasPotionEffect(PotionEffectType.BLINDNESS)) {
               if (player.getItemInHand().getType() == Material.AIR) {
                  e.setDamage(0.5D);
               }

               if (player.getItemInHand().getType() == Material.WOOD_SWORD) {
                  e.setDamage(e.getDamage() + 1.0D);
               }

               if (player.getItemInHand().getType() == Material.STONE_SWORD) {
                  e.setDamage(e.getDamage() + 1.0D);
               }

               if (player.getItemInHand().getType() == Material.GOLD_SWORD) {
                  e.setDamage(e.getDamage() + 1.5D);
               }

               if (player.getItemInHand().getType() == Material.IRON_SWORD) {
                  e.setDamage(e.getDamage() + 1.0D);
               }

               if (player.getItemInHand().getType() == Material.DIAMOND_SWORD) {
                  e.setDamage(e.getDamage() + 1.0D);
               }
            }
         }
      }

   }

   @EventHandler
   protected void onInteractCompass(PlayerInteractEvent e) {
      Player p = e.getPlayer();
      if (Main.state != StateEnum.STARTING) {
         Player c = null;
         if (p.getItemInHand().getType().equals(Material.COMPASS)) {
            for (Entity et : p.getNearbyEntities(500.0D, 256.0D, 500.0D)) {
               if (et instanceof Player && et.getLocation().distance(p.getLocation()) > 30.0D && !PlayerAPI.getInstance().hasAdmin((Player)et) && !PlayerAPI.getInstance().hasEspectator((Player)et)) {
                  c = (Player)et;
                  break;
               }
            }

            if (c == null) {
               p.sendMessage("§cNenhum jogador foi encontrado, bússola apontando para o spawn.");
               p.setCompassTarget(new Location(p.getWorld(), 0.0D, 256.0D, 0.0D));
            } else {
               p.sendMessage("§aBússola apontando diretamente para: " + c.getName() + "§a.");
               p.setCompassTarget(c.getLocation());
            }
         }

      }
   }
   
   @EventHandler
   protected void onInteractItems(PlayerInteractEvent e) {
      Player p = e.getPlayer();
      
      if (e.getAction() != Action.RIGHT_CLICK_AIR && e.getAction() != Action.RIGHT_CLICK_BLOCK) {
         return;
      }
      
      ItemStack item = p.getItemInHand();
      if (item == null || !item.hasItemMeta() || !item.getItemMeta().hasDisplayName()) {
         return;
      }
      
      String displayName = item.getItemMeta().getDisplayName();
      String action = artix.artixhg.manager.HotbarManager.getInstance().getActionForDisplayName(Main.state, displayName);

      if (Main.state == StateEnum.STARTING && action != null) {
         if ("open_kit1".equals(action)) {
            e.setCancelled(true);
            org.bukkit.Bukkit.dispatchCommand(p, "kit");
         } else if ("open_kit2".equals(action)) {
            e.setCancelled(true);
            if (Main.getPlugin().duoKit() && Main.getPlugin().kit2) {
               org.bukkit.Bukkit.dispatchCommand(p, "kit2");
            }
         }
      }
   }

   private String name(ItemStack i) {
      String nome = null;
      if (i.getType() == Material.AIR) {
         nome = "o soco";
      } else if (i.getType() == Material.WOOD_SWORD) {
         nome = "uma espada de madeira";
      } else if (i.getType() == Material.STONE_SWORD) {
         nome = "uma espada de pedra";
      } else if (i.getType() == Material.IRON_SWORD) {
         nome = "uma espada de ferro";
      } else if (i.getType() == Material.DIAMOND_SWORD) {
         nome = "uma espada de diamante";
      } else if (i.getType() == Material.GOLD_SWORD) {
         nome = "uma espada de ouro";
      } else if (i.getType() == Material.WOOD_AXE) {
         nome = "um machado de madeira";
      } else if (i.getType() == Material.STONE_AXE) {
         nome = "um machado de pedra";
      } else if (i.getType() == Material.IRON_AXE) {
         nome = "um machado de ferro";
      } else if (i.getType() == Material.DIAMOND_AXE) {
         nome = "um machado de diamante";
      } else if (i.getType() == Material.GOLD_AXE) {
         nome = "um machado de ouro";
      } else if (i.getType() == Material.WOOD_SPADE) {
         nome = "uma pá de madeira";
      } else if (i.getType() == Material.STONE_SPADE) {
         nome = "uma pá de pedra";
      } else if (i.getType() == Material.IRON_SPADE) {
         nome = "uma pá de ferro";
      } else if (i.getType() == Material.DIAMOND_SPADE) {
         nome = "uma pá de diamante";
      } else if (i.getType() == Material.GOLD_SPADE) {
         nome = "uma pá de ouro";
      } else if (i.getType() == Material.WOOD_PICKAXE) {
         nome = "uma picareta de madeira";
      } else if (i.getType() == Material.STONE_PICKAXE) {
         nome = "uma picareta de pedra";
      } else if (i.getType() == Material.IRON_PICKAXE) {
         nome = "uma picareta de ferro";
      } else if (i.getType() == Material.DIAMOND_PICKAXE) {
         nome = "uma picareta de diamante";
      } else if (i.getType() == Material.GOLD_PICKAXE) {
         nome = "uma picareta de ouro";
      } else if (i.getType() == Material.STICK) {
         nome = "um graveto";
      } else if (i.getType() == Material.MAP) {
         nome = "um mapa";
      } else if (i.getType() == Material.MUSHROOM_SOUP) {
         nome = "uma sopa";
      } else if (i.getType() == Material.RED_MUSHROOM) {
         nome = "um cogumelo";
      } else if (i.getType() == Material.BROWN_MUSHROOM) {
         nome = "um cogumelo";
      } else if (i.getType() == Material.BOWL) {
         nome = "uma tigela";
      } else if (i.getType() == Material.COMPASS) {
         nome = "uma bússola";
      } else {
         nome = i.getType().toString();
      }

      return nome;
   }

   @EventHandler
   protected void onBlockBreakFeast(BlockBreakEvent e) {
      Block block = e.getBlock();
      if (Manager.getInstance().feast.contains(block) && !FeastManager.getInstance().feastpronto) {
         e.setCancelled(true);
      }

   }

   @EventHandler
   protected void onInteractBlockFeast(PlayerInteractEvent e) {
      if (e.getClickedBlock() != null && Manager.getInstance().feast.contains(e.getClickedBlock()) && !FeastManager.getInstance().feastpronto) {
         e.setCancelled(true);
      }

   }

   @EventHandler
   protected void onBlockIgniteFeast(BlockIgniteEvent e) {
      if (Manager.getInstance().feast.contains(e.getBlock()) && !FeastManager.getInstance().feastpronto) {
         e.setCancelled(true);
      }

   }

   @EventHandler
   protected void onBlockBurnFeast(BlockBurnEvent e) {
      if (Manager.getInstance().feast.contains(e.getBlock()) && !FeastManager.getInstance().feastpronto) {
         e.setCancelled(true);
      }

   }

   @EventHandler
   protected void onLeavesDecayFeast(LeavesDecayEvent e) {
      if (Manager.getInstance().feast.contains(e.getBlock())) {
         e.setCancelled(true);
      }

   }

   @EventHandler
   protected void onBlockExplodeFeast(EntityExplodeEvent e) {
      for (Block block : e.blockList()) {
         if (Manager.getInstance().feast.contains(block) && !FeastManager.getInstance().feastpronto) {
            e.setCancelled(true);
            break;
         }
      }

   }

   @EventHandler
   protected void onBarKit(EntityDamageByEntityEvent e) {
      if (e.getEntity() instanceof Player) {
         if (e.getDamager() instanceof Player) {
            if (Main.state == StateEnum.GAME) {
               Player player = (Player)e.getEntity();
               Player target = (Player)e.getDamager();
               String kit = KitAPI.getInstance().getKit(player);
               String kit2 = KitAPI.getInstance().getKit2(player);
               BarAPI.getInstance().setName(target, "§e" + player.getName() + " §c(" + kit + " e " + kit2 + ")", 10.0F);
            }

         }
      }
   }
}
