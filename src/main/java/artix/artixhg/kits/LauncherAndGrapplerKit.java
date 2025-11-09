package artix.artixhg.kits;

import java.util.List;
import java.util.Map;
import artix.artixhg.api.KitAPI;
import artix.artixhg.principal.Main;
import artix.artixhg.utils.CopyOfFishingHook;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerLeashEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

public class LauncherAndGrapplerKit implements Listener {
   private List<Player> launcher = Lists.newArrayList();
   private List<Player> nerf = Lists.newArrayList();
   private Map<Player, CopyOfFishingHook> hook = Maps.newHashMap();

   @EventHandler
   private void onPlayerInteractGrappler(PlayerInteractEvent e) {
      Player player = e.getPlayer();
      if (player.getItemInHand().getType() == Material.LEASH) {
         if (this.nerf.contains(player)) {
            e.setCancelled(true);
            player.updateInventory();
            player.sendMessage("§cVocê está em pvp, aguarde para usa-lo!");
            return;
         }

         if (KitAPI.getInstance().hasKit(player, "Grappler") || KitAPI.getInstance().hasKit2(player, "Grappler")) {
            e.setCancelled(true);
            if (player.getLocation().getY() >= 128.0D) {
               player.updateInventory();
               player.sendMessage("§cVocê está acima da borda!");
               Vector velocity = player.getLocation().getDirection().multiply(0).setY(-3);
               player.setVelocity(velocity);
               if (this.hook.containsKey(player)) {
                  ((CopyOfFishingHook)this.hook.get(player)).remove();
               }

               return;
            }

            if (e.getAction() != Action.LEFT_CLICK_AIR && e.getAction() != Action.LEFT_CLICK_BLOCK) {
               if (this.hook.containsKey(player)) {
                  if (((CopyOfFishingHook)this.hook.get(player)).isHooked()) {
                     double d = ((CopyOfFishingHook)this.hook.get(player)).getBukkitEntity().getLocation().distance(player.getLocation());
                     double v_x = (0.5D + 0.06000000000000001D * d) * (((CopyOfFishingHook)this.hook.get(player)).getBukkitEntity().getLocation().getX() - player.getLocation().getX()) / d;
                     double v_y = (0.5D + 0.04D * d) * (((CopyOfFishingHook)this.hook.get(player)).getBukkitEntity().getLocation().getY() - player.getLocation().getY()) / d;
                     double v_z = (0.5D + 0.06000000000000001D * d) * (((CopyOfFishingHook)this.hook.get(player)).getBukkitEntity().getLocation().getZ() - player.getLocation().getZ()) / d;
                     player.setFallDistance(-5.0F);
                     Vector v = player.getVelocity();
                     v.setX(v_x);
                     v.setY(v_y);
                     v.setZ(v_z);
                     player.setVelocity(v);
                     player.getWorld().playSound(player.getLocation(), Sound.STEP_GRAVEL, 4.0F, 4.0F);
                  } else {
                     player.sendMessage("§cO gancho não está preso!");
                  }
               }
            } else {
               if (this.hook.containsKey(player)) {
                  ((CopyOfFishingHook)this.hook.get(player)).remove();
               }

               CopyOfFishingHook nmsHook = new CopyOfFishingHook(player.getWorld(), ((CraftPlayer)player).getHandle());
               nmsHook.spawn(player.getEyeLocation().add(player.getLocation().getDirection().getX(), player.getLocation().getDirection().getY(), player.getLocation().getDirection().getZ()));
               nmsHook.move(player.getLocation().getDirection().getX() * 5.0D, player.getLocation().getDirection().getY() * 5.0D, player.getLocation().getDirection().getZ() * 5.0D);
               this.hook.put(player, nmsHook);
            }
         }
      }

   }

   @EventHandler
   private void onPlayerLeashGrappler(PlayerLeashEntityEvent e) {
      Player player = e.getPlayer();
      if (player.getItemInHand().getType() == Material.LEASH && (KitAPI.getInstance().hasKit(player, "Grappler") || KitAPI.getInstance().hasKit2(player, "Grappler"))) {
         player.updateInventory();
         e.setCancelled(true);
         if (this.hook.containsKey(player) && ((CopyOfFishingHook)this.hook.get(player)).isHooked()) {
            double d = ((CopyOfFishingHook)this.hook.get(player)).getBukkitEntity().getLocation().distance(player.getLocation());
            double v_x = (1.0D + 0.07D * d) * ((CopyOfFishingHook)this.hook.get(player)).getBukkitEntity().getLocation().getX() - player.getLocation().getX() / d;
            double v_y = (1.0D + 0.03D * d) * ((CopyOfFishingHook)this.hook.get(player)).getBukkitEntity().getLocation().getY() - player.getLocation().getY() / d;
            double v_z = (1.0D + 0.07D * d) * ((CopyOfFishingHook)this.hook.get(player)).getBukkitEntity().getLocation().getZ() - player.getLocation().getZ() / d;
            Vector v = player.getVelocity();
            v.setX(v_x);
            v.setY(v_y);
            v.setZ(v_z);
            player.setVelocity(v);
         }
      }

   }

   @EventHandler
   private void onEntityDamageGrappler(EntityDamageByEntityEvent e) {
      if (e.getEntity() instanceof Player) {
         if (e.getDamager() instanceof Player) {
            final Player player = (Player)e.getEntity();
            if (KitAPI.getInstance().hasKit(player, "Grappler") || KitAPI.getInstance().hasKit2(player, "Grappler")) {
               this.nerf.add(player);
            }

            if (this.nerf.contains(player)) {
               (new BukkitRunnable() {
                  public void run() {
                     LauncherAndGrapplerKit.this.nerf.remove(player);
                  }
               }).runTaskLater(Main.getPlugin(), 150L);
            }

         }
      }
   }

   @EventHandler
   private void onPlayerHeldGrappler(PlayerItemHeldEvent e) {
      Player player = e.getPlayer();
      if (this.hook.containsKey(player)) {
         ((CopyOfFishingHook)this.hook.get(player)).remove();
         this.hook.remove(player);
      }

   }

   @EventHandler
   private void onPlayerMoveGrappler(PlayerMoveEvent e) {
      Player player = e.getPlayer();
      if (this.hook.containsKey(player) && player.getItemInHand().getType() != Material.LEASH) {
         ((CopyOfFishingHook)this.hook.get(player)).remove();
         this.hook.remove(player);
      }

   }

   @EventHandler
   private void onPlayerMoveLauncher(PlayerMoveEvent e) {
      Player player = e.getPlayer();
      Location player_location = player.getLocation();
      if (player_location.add(0.0D, -0.08D, 0.0D).getBlock().getType() == Material.SPONGE) {
         player.setVelocity(new Vector(0, 7, 0));
         if (!this.launcher.contains(player)) {
            this.launcher.add(player);
         }
      }

   }

   @EventHandler
   private void onPlayerDamageLauncher(EntityDamageEvent e) {
      if (e.getEntity() instanceof Player) {
         Player player = (Player)e.getEntity();
         if (e.getCause() == DamageCause.FALL && this.launcher.contains(player)) {
            this.launcher.remove(player);
            e.setCancelled(true);
         }

      }
   }
}
