package artix.artixhg.utils;

import java.util.Iterator;
import net.minecraft.server.v1_8_R3.EntityFishingHook;
import net.minecraft.server.v1_8_R3.EntityHuman;
import net.minecraft.server.v1_8_R3.EntitySnowball;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftSnowball;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.entity.Snowball;

public class CopyOfFishingHook extends EntityFishingHook {
   private Snowball sb;
   private EntitySnowball controller;
   public int a;
   public EntityHuman owner;
   public Entity hooked;
   public boolean lastControllerDead;
   public boolean isHooked;

   public CopyOfFishingHook(World world, EntityHuman entityhuman) {
      super(((CraftWorld)world).getHandle(), entityhuman);
      this.owner = entityhuman;
   }

   protected void c() {
   }

   public void h() {
      this.lastControllerDead = this.controller.dead;
      Iterator var2 = this.controller.world.getWorld().getEntities().iterator();

      while(true) {
         Entity entity;
         do {
            do {
               do {
                  do {
                     do {
                        if (!var2.hasNext()) {
                           try {
                              this.locX = this.hooked.getLocation().getX();
                              this.locY = this.hooked.getLocation().getY();
                              this.locZ = this.hooked.getLocation().getZ();
                              this.motX = 0.0D;
                              this.motY = 0.03D;
                              this.motZ = 0.0D;
                              this.isHooked = true;
                           } catch (Exception var3) {
                              if (this.controller.dead) {
                                 this.isHooked = true;
                              }

                              this.locX = this.controller.locX;
                              this.locY = this.controller.locY;
                              this.locZ = this.controller.locZ;
                           }

                           return;
                        }

                        entity = (Entity)var2.next();
                     } while(entity instanceof Firework);
                  } while(entity.getEntityId() == this.getBukkitEntity().getEntityId());
               } while(entity.getEntityId() == this.owner.getBukkitEntity().getEntityId());
            } while(entity.getEntityId() == this.controller.getBukkitEntity().getEntityId());
         } while(!(entity.getLocation().distance(this.controller.getBukkitEntity().getLocation()) < 2.0D) && (!(entity instanceof Player) || !(((Player)entity).getEyeLocation().distance(this.controller.getBukkitEntity().getLocation()) < 2.0D)));

         this.controller.die();
         this.hooked = entity;
         this.isHooked = true;
         this.locX = entity.getLocation().getX();
         this.locY = entity.getLocation().getY();
         this.locZ = entity.getLocation().getZ();
         this.motX = 0.0D;
         this.motY = 0.03D;
         this.motZ = 0.0D;
      }
   }

   public void die() {
   }

   public void remove() {
      super.die();
   }

   public void spawn(Location location) {
      this.sb = (Snowball)this.owner.getBukkitEntity().launchProjectile(Snowball.class);
      this.controller = ((CraftSnowball)this.sb).getHandle();
      this.sb.setVelocity(this.owner.getBukkitEntity().getEyeLocation().getDirection().multiply(2));
      ((CraftWorld)location.getWorld()).getHandle().addEntity(this);
   }

   public boolean isHooked() {
      return this.isHooked;
   }

   public void setHookedEntity(Entity damaged) {
      this.hooked = damaged;
   }
}
