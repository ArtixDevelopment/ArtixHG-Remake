package artix.artixhg.cmds.staffcmds;

import java.util.HashMap;
import artix.artixhg.api.PlayerAPI;
import artix.artixhg.manager.Manager;
import artix.artixhg.principal.Main;
import artix.artixhg.utils.Permission;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerPickupItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;

public class cmdAdmin implements CommandExecutor, Listener {
   private HashMap<Player, ItemStack[]> player_items = new HashMap<>();
   private HashMap<Player, ItemStack[]> player_armor = new HashMap<>();

   public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
      if (!(sender instanceof Player)) {
         return true;
      } else {
         Player player = (Player)sender;
         if (label.equalsIgnoreCase("admin")) {
            if (player.hasPermission(Permission.getInstance().ADMIN)) {
               Player all;
               int var7;
               int var8;
               Player[] var9;
               if (!PlayerAPI.getInstance().hasAdmin(player)) {
                  var8 = (var9 = Bukkit.getOnlinePlayers().toArray(new Player[0])).length;

                  for(var7 = 0; var7 < var8; ++var7) {
                     all = var9[var7];
                     if (!all.hasPermission(Permission.getInstance().ADMIN)) {
                        all.hidePlayer(player);
                     }
                  }

                  PlayerAPI.getInstance().hasAdmin(player);
                  PlayerAPI.getInstance().removePlayer(player);
                  this.player_items.put(player, player.getInventory().getContents());
                  this.player_armor.put(player, player.getInventory().getArmorContents());
                  player.getInventory().clear();
                  player.getInventory().setArmorContents((ItemStack[])null);
                  ItemStack a = new ItemStack(Material.BEDROCK);
                  ItemMeta am = a.getItemMeta();
                  am.setDisplayName("§aPrisão");
                  a.setItemMeta(am);
                  ItemStack f = new ItemStack(Material.SLIME_BALL);
                  ItemMeta fm = f.getItemMeta();
                  fm.setDisplayName("§aQuick");
                  f.setItemMeta(fm);
                  player.getInventory().setItem(3, a);
                  player.getInventory().setItem(5, f);
                  player.setGameMode(GameMode.CREATIVE);
                  player.sendMessage("§aVocê entrou no modo ADMIN!");
                  Manager.getInstance().sendWarn(player, "O " + player.getName() + " entrou no modo admin!");
               } else {
                  var8 = (var9 = Bukkit.getOnlinePlayers().toArray(new Player[0])).length;

                  for(var7 = 0; var7 < var8; ++var7) {
                     all = var9[var7];
                     player.showPlayer(all);
                  }

                  PlayerAPI.getInstance().addPlayer(player);
                  PlayerAPI.getInstance().removeSc(player);
                  player.setGameMode(GameMode.SURVIVAL);
                  player.getInventory().setContents((ItemStack[])this.player_items.get(player));
                  player.getInventory().setArmorContents((ItemStack[])this.player_armor.get(player));
                  this.player_items.remove(player);
                  this.player_armor.remove(player);
                  player.sendMessage("§cVocê saiu do modo ADMIN!");
                  Manager.getInstance().sendWarn(player, "O " + player.getName() + " saiu do modo admin!");
               }
            } else {
               player.sendMessage("§cSem permissão!");
            }
         }

         return false;
      }
   }

   @EventHandler
   private void onPlayerInteract(PlayerInteractEvent e) {
      final Player player = e.getPlayer();
      if (PlayerAPI.getInstance().hasAdmin(player)) {
         ItemStack item = player.getItemInHand();
         if (item == null || !item.hasItemMeta()) {
            return;
         }

         if (item.getItemMeta().getDisplayName().equalsIgnoreCase("§aQuick") && item.getType() == Material.SLIME_BALL) {
            player.performCommand("admin");
            (new BukkitRunnable() {
               public void run() {
                  player.performCommand("admin");
               }
            }).runTaskLater(Main.getPlugin(), 7L);
            e.setCancelled(true);
            return;
         }
      }

   }

   @EventHandler
   private void onPlayerInteractEntity(PlayerInteractEntityEvent e) {
      if (e.getRightClicked() instanceof Player) {
         Player player = e.getPlayer();
         Player clicked = (Player)e.getRightClicked();
         if (PlayerAPI.getInstance().hasAdmin(player)) {
            ItemStack item = player.getItemInHand();
            if (item.getType() == Material.AIR) {
               player.openInventory(clicked.getInventory());
               e.setCancelled(true);
               return;
            }

            if (item.getType() == Material.BEDROCK && item.hasItemMeta() && item.getItemMeta().getDisplayName().equalsIgnoreCase("§aPrisão")) {
               player.performCommand("prision " + clicked.getName());
               e.setCancelled(true);
               return;
            }
         }

      }
   }

   @EventHandler
   private void onPlayerPickUpItem(PlayerPickupItemEvent e) {
      Player player = e.getPlayer();
      if (PlayerAPI.getInstance().hasAdmin(player)) {
         e.setCancelled(true);
      }

   }
}
