package artix.artixhg.utils;

import java.io.File;
import java.util.ArrayList;
import java.util.Random;
import artix.artixhg.events.ArtixHGGameStartEvent;
import artix.artixhg.manager.FeastManager;
import artix.artixhg.manager.Manager;
import artix.artixhg.principal.Main;
import artix.artixhg.principal.StateEnum;
import artix.artixhg.scoreboard.Scoreboarding;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

public class Countdown {
   private static Countdown c = new Countdown();
   private static BukkitTask task = null;
   private static int tempo;
   private static int temporestart;
   private static long gameStartTime = 0;
   private static int gameTimerSecondCount = 0;

   public static Countdown getCountDown() {
      return c;
   }

   public void startingTimer() {
      Main.state = StateEnum.STARTING;
      this.cancel();
      artix.artixhg.manager.GameModeManager.GameModeConfig modeConfig = artix.artixhg.manager.GameModeManager.getInstance().getCurrentModeConfig();
      tempo = (modeConfig != null ? modeConfig.getStartingTime() : 300);
      temporestart = Math.max(60, tempo / 2);
      task = (new BukkitRunnable() {
         public void run() {
            // Update all online players
            for (Player players : Bukkit.getOnlinePlayers()) {
               if (players != null) {
                  Scoreboarding.getInstance().setScoreboard(players);
               }
            }

            if (Countdown.tempo <= 300 && Countdown.tempo > 60 && Countdown.tempo % 60 == 0) {
               Bukkit.broadcastMessage("§eA partida irá iniciar em §b" + Countdown.tempo / 60 + " minutos");
            } else if (Countdown.tempo == 60) {
               Bukkit.broadcastMessage("§eA partida irá iniciar em §b" + Countdown.tempo / 60 + " minuto.");
            } else if (Countdown.tempo == 15) {
               Bukkit.broadcastMessage("§eA partida irá iniciar em §b" + Countdown.tempo + " segundos.");
            } else if (Countdown.tempo < 6 && Countdown.tempo > 1) {
               Player[] var4 = Bukkit.getOnlinePlayers().toArray(new Player[0]);
               int var3 = var4.length;

               for(int var2 = 0; var2 < var3; ++var2) {
                  Player players = var4[var2];
                  Countdown.this.sound(players, Sound.CLICK);
               }

               Bukkit.broadcastMessage("§eA partida irá iniciar em §b" + Countdown.tempo + " segundos.");
            } else if (Countdown.tempo == 1) {
               Player[] var4 = Bukkit.getOnlinePlayers().toArray(new Player[0]);
               int var3 = var4.length;

               for(int var2 = 0; var2 < var3; ++var2) {
                  Player players = var4[var2];
                  Countdown.this.sound(players, Sound.CLICK);
               }

               Bukkit.broadcastMessage("§eA partida irá iniciar em §b" + Countdown.tempo + " segundo.");
            } else if (Countdown.tempo == 0) {
               if (Bukkit.getOnlinePlayers().size() < 3) {
                  Countdown.tempo = Countdown.temporestart + 1;
                  Player[] var4 = Bukkit.getOnlinePlayers().toArray(new Player[0]);
                  int var3 = var4.length;

                  for(int var2 = 0; var2 < var3; ++var2) {
                     Player players = var4[var2];
                     if (players.getInventory().contains(Material.COMPASS)) {
                        players.getInventory().clear();
                        artix.artixhg.manager.HotbarManager.getInstance().applyHotbar(players, artix.artixhg.principal.StateEnum.STARTING);
                        players.updateInventory();
                        Countdown.this.sound(players, Sound.BURP);
                     }
                  }

                  Bukkit.broadcastMessage("§cO timer foi reiniciado por falta de jogadores.");
               } else {
                  Player[] var4 = Bukkit.getOnlinePlayers().toArray(new Player[0]);
                  int var3 = var4.length;

                  for(int var2 = 0; var2 < var3; ++var2) {
                     Player players = var4[var2];
                     Countdown.this.sound(players, Sound.BURP);
                     players.closeInventory();
                  }

                  Bukkit.broadcastMessage("§aO torneio inciou.");
                  Manager.getInstance().invincibilityTime();
               }
            }

            Countdown.tempo = Countdown.tempo - 1;
         }
      }).runTaskTimer(Main.getPlugin() != null ? Main.getPlugin() : Bukkit.getPluginManager().getPlugin("ArtixHG"), 0L, 20L);
   }

   public void invincibilityTimer() {
      Main.state = StateEnum.INVINCIBILITY;
      this.cancel();
      artix.artixhg.manager.GameModeManager.GameModeConfig modeConfig = artix.artixhg.manager.GameModeManager.getInstance().getCurrentModeConfig();
      tempo = (modeConfig != null ? modeConfig.getInvincibilityTime() : 120);
      task = (new BukkitRunnable() {
         public void run() {
            Player[] var4 = Bukkit.getOnlinePlayers().toArray(new Player[0]);
            int var3 = var4.length;

               for(int var2 = 0; var2 < var3; ++var2) {
                  Player ps = var4[var2];
                  if (ps != null) {
                     Scoreboarding.getInstance().setScoreboard(ps);
                  }
               }

            if (Countdown.tempo == 120) {
               Bukkit.broadcastMessage("§cA Invencibilidade irá acabar em " + Countdown.tempo / 60 + " minutos.");
            } else if (Countdown.tempo == 60) {
               Bukkit.broadcastMessage("§cA Invencibilidade irá acabar em " + Countdown.tempo / 60 + " minuto.");
            } else if (Countdown.tempo == 30) {
               Bukkit.broadcastMessage("§cA Invencibilidade irá acabar em " + Countdown.tempo + " segundos.");
            } else if (Countdown.tempo == 15) {
               Bukkit.broadcastMessage("§cA Invencibilidade irá acabar em " + Countdown.tempo + " segundos.");
            } else if (Countdown.tempo < 6 && Countdown.tempo > 1) {
               Player[] players = Bukkit.getOnlinePlayers().toArray(new Player[0]);
               int playerCount = players.length;

               for(int i = 0; i < playerCount; ++i) {
                  Player ps = players[i];
                  Countdown.this.sound(ps, Sound.CLICK);
               }

               Bukkit.broadcastMessage("§cA Invencibilidade irá acabar em " + Countdown.tempo + " segundos.");
            } else if (Countdown.tempo == 1) {
               Player[] players = Bukkit.getOnlinePlayers().toArray(new Player[0]);
               int playerCount = players.length;

               for(int i = 0; i < playerCount; ++i) {
                  Player ps = players[i];
                  Countdown.this.sound(ps, Sound.CLICK);
               }

               Bukkit.broadcastMessage("§cA Invencibilidade irá acabar em " + Countdown.tempo + " segundo.");
            } else if (Countdown.tempo == 0) {
               Player[] players = Bukkit.getOnlinePlayers().toArray(new Player[0]);
               int playerCount = players.length;

               for(int i = 0; i < playerCount; ++i) {
                  Player ps = players[i];
                  Countdown.this.sound(ps, Sound.BURP);
               }

               Bukkit.broadcastMessage("§cA Invencibilidade acabou!");
               Manager.getInstance().gameTime();
            }

            Countdown.tempo = Countdown.tempo - 1;
         }
      }).runTaskTimer(Main.getPlugin() != null ? Main.getPlugin() : Bukkit.getPluginManager().getPlugin("ArtixHG"), 0L, 20L);
   }

   public void gameTimer() {
      gameStartTime = System.currentTimeMillis();
      Main.state = StateEnum.GAME;
      // Garantir que o dano está habilitado quando o jogo começa
      Main.getPlugin().dano = true;
      this.cancel();
      tempo = 0;
      Manager.getInstance().checkWin();
      
      java.util.List<Player> inGame = new ArrayList<>();
      for (Player p : Bukkit.getOnlinePlayers()) {
         if (p != null && artix.artixhg.api.PlayerAPI.getInstance().hasPlayer(p)) {
            inGame.add(p);
         }
      }
      String arenaName = artix.artixhg.manager.ArenaManager.getInstance().getCurrentArena();
      Bukkit.getPluginManager().callEvent(new ArtixHGGameStartEvent(inGame, arenaName));
      
      for (Player player : org.bukkit.Bukkit.getOnlinePlayers()) {
         if (player != null && player.isOnline() && artix.artixhg.api.PlayerAPI.getInstance().hasPlayer(player)) {
            Manager.getInstance().checkKit(player);
         }
      }
      task = (new BukkitRunnable() {
         public void run() {
            gameTimerSecondCount++;
            int scoreboardInterval = Main.getPlugin().getConfig().getInt("performance.scoreboard-update-interval", 1);
            if (scoreboardInterval < 1) scoreboardInterval = 1;
            if (gameTimerSecondCount % scoreboardInterval == 0) {
               Player[] var4 = Bukkit.getOnlinePlayers().toArray(new Player[0]);
               int y = var4.length;
               for (int z = 0; z < y; ++z) {
                  Player players = var4[z];
                  if (players != null) {
                     Scoreboarding.getInstance().setScoreboard(players);
                  }
               }
            }

            int minifeastInterval = Main.getPlugin().getConfig().getInt("timers.game.minifeast-interval", 300);
            if (minifeastInterval > 0 && Countdown.tempo % minifeastInterval == 0 && Countdown.tempo > (minifeastInterval - 1)) {
               FeastManager.getInstance().createMinifeast();
            }

            if (Countdown.tempo == 900) {
               int x = (new Random()).nextInt(80);
               int z = (new Random()).nextInt(80);
               y = 100;
               boolean stop = false;

               Location location;
               do {
                  location = new Location(Bukkit.getWorld("world"), (double)x, (double)y, (double)z);
                  if (location.getBlock().getType() == Material.AIR) {
                     --y;
                  } else {
                     location = new Location(Bukkit.getWorld("world"), (double)x, (double)y, (double)z);
                     stop = true;
                  }
               } while(!stop);

               FeastManager.getInstance().initialiseFeast(location);
            }

            int finalArenaWarning = Main.getPlugin().getConfig().getInt("timers.game.final-arena-warning", 2700);
            if (Countdown.tempo == finalArenaWarning) {
               Bukkit.broadcastMessage("§cArena final gerada em 5 minutos!");
            }

            if (Countdown.tempo == 3000) {
               org.bukkit.configuration.file.FileConfiguration config = Main.getPlugin().getConfig();
               int finalArenaTime = config.getInt("timers.game.final-arena-time", 3000);
               if (Countdown.tempo == finalArenaTime) {
                  Bukkit.broadcastMessage("§aA arena final foi gerada!");
                  String worldName = config.getString("final-arena.location.world", "world");
                  double xx = config.getDouble("final-arena.location.x", 0.0);
                  double yx = config.getDouble("final-arena.location.y", 80.0);
                  double zx = config.getDouble("final-arena.location.z", 0.0);
                  String schematicName = config.getString("final-arena.schematic", "arenagrande.schematic");
                  World world = Bukkit.getWorld(worldName);
                  if (world == null && Bukkit.getWorlds() != null && !Bukkit.getWorlds().isEmpty()) {
                     world = Bukkit.getWorlds().get(0);
                  }
                  artix.artixhg.manager.ArenaManager.Arena currentArena = artix.artixhg.manager.ArenaManager.getInstance().getCurrentArenaObject();
                  if (currentArena != null && currentArena.getFinalSchematic() != null && !currentArena.getFinalSchematic().isEmpty()) {
                     schematicName = currentArena.getFinalSchematic().endsWith(".schematic") ? currentArena.getFinalSchematic() : currentArena.getFinalSchematic() + ".schematic";
                     if (currentArena.getFinalArenaLocation() != null && currentArena.getFinalArenaLocation().getWorld() != null) {
                        world = currentArena.getFinalArenaLocation().getWorld();
                        xx = currentArena.getFinalArenaLocation().getX();
                        yx = currentArena.getFinalArenaLocation().getY();
                        zx = currentArena.getFinalArenaLocation().getZ();
                     }
                  }
                  if (world == null) {
                     java.util.List<World> worlds = Bukkit.getWorlds();
                     if (worlds != null && !worlds.isEmpty()) world = worlds.get(0);
                  }
                  if (world != null) {
                     Location locationx = new Location(world, xx, yx, zx);
                     ArrayList arenagrande = new ArrayList();
                     try {
                        Main plugin = Main.getPlugin();
                        if (plugin != null) {
                           Schematic schematic = Schematic.getInstance().carregarSchematics(new File(plugin.getDataFolder(), "schematics/" + schematicName));
                           Schematic.getInstance().generateSchematic(world, locationx, schematic, arenagrande);
                           for (Player all : Bukkit.getOnlinePlayers()) {
                              if (all != null && all.isOnline()) {
                                 all.teleport(new Location(world, xx, yx + 2.0D, zx));
                              }
                           }
                        }
                     } catch (Exception var15) {
                        Main.getPlugin().getLogger().warning("Erro ao gerar arena final: " + var15.getMessage());
                     }
                  }
               }
            }

            Countdown.tempo = Countdown.tempo + 1;
         }
      }).runTaskTimer(Main.getPlugin() != null ? Main.getPlugin() : Bukkit.getPluginManager().getPlugin("ArtixHG"), 0L, 20L);
   }

   public void endTimer() {
      task = (new BukkitRunnable() {
         public void run() {
            Player[] var4 = Bukkit.getOnlinePlayers().toArray(new Player[0]);
            int var3 = var4.length;

            for(int var2 = 0; var2 < var3; ++var2) {
               Player players = var4[var2];
               if (players != null) {
                  Scoreboarding.getInstance().setScoreboard(players);
               }
            }

         }
      }).runTaskTimer(Main.getPlugin() != null ? Main.getPlugin() : Bukkit.getPluginManager().getPlugin("ArtixHG"), 0L, 20L);
   }

   public void cancel() {
      if (task != null) {
         task.cancel();
      }

   }

   public void changeTime(int time) {
      tempo = time;
   }

   public Integer getTime() {
      return tempo;
   }
   
   public long getGameTime() {
      if (gameStartTime == 0) {
         return 0;
      }
      return (System.currentTimeMillis() - gameStartTime) / 1000;
   }

   public String Timer(int i) {
      String m = (i / 60 < 10 ? "" : "") + i / 60;
      String s = (i % 60 < 10 ? "0" : "") + i % 60;
      return i / 60 < 1 ? s + "s" : m + "m " + s + "s";
   }

   public void updateTeam(String teamName, String value, Scoreboard sb) {
      Team team = null;
      if (sb.getTeam(teamName) == null) {
         team = sb.registerNewTeam(teamName);
      } else {
         team = sb.getTeam(teamName);
      }

      team.setSuffix(value);
   }

   protected void sound(Player ps, Sound sound) {
      ps.playSound(ps.getLocation(), sound, 1.0F, 1.0F);
   }
}
