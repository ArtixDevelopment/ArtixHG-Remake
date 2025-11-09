package artix.artixhg.api;

import java.util.Map;
import java.util.concurrent.TimeUnit;
import com.google.common.collect.Maps;
import org.bukkit.entity.Player;

public class KitAPI {
   private static KitAPI instance = new KitAPI();
   private Map<String, String> kit = Maps.newHashMap();
   private Map<String, String> kit2 = Maps.newHashMap();
   private Map<Player, Long> cooldown = Maps.newHashMap();
   private Map<Player, Long> cooldown2 = Maps.newHashMap();

   public static KitAPI getInstance() {
      return instance;
   }

   public void setKit(Player p, String nome) {
      if (this.kit.containsKey(p.getName())) {
         this.kit.remove(p.getName());
      }

      this.kit.put(p.getName(), nome);
   }

   public void setKit2(Player p, String name) {
      if (this.kit2.containsKey(p.getName())) {
         this.kit2.remove(p.getName());
      }

      this.kit2.put(p.getName(), name);
   }

   public void removeKit(Player p) {
      if (this.kit.containsKey(p.getName())) {
         this.kit.remove(p.getName());
      }

   }

   public void removeKit2(Player p) {
      if (this.kit2.containsKey(p.getName())) {
         this.kit2.remove(p.getName());
      }

   }

   public boolean hasKit(Player p, String nome) {
      if (!this.kit.containsKey(p.getName())) {
         return false;
      } else {
         return this.getKit(p).equalsIgnoreCase(nome);
      }
   }

   public boolean hasKit2(Player p, String name) {
      if (!this.kit2.containsKey(p.getName())) {
         return false;
      } else {
         return this.getKit2(p).equalsIgnoreCase(name);
      }
   }

   public String getKit(Player p) {
      String kite;
      if (!this.kit.containsKey(p.getName())) {
         kite = "Nenhum";
      } else {
         kite = (String)this.kit.get(p.getName());
      }

      return kite;
   }

   public String getKit2(Player p) {
      String kite;
      if (!this.kit2.containsKey(p.getName())) {
         kite = "Nenhum";
      } else {
         kite = (String)this.kit2.get(p.getName());
      }

      return kite;
   }

   public void addCooldown(Player p, int tempo) {
      this.cooldown.put(p, System.currentTimeMillis() + TimeUnit.SECONDS.toMillis((long)tempo));
   }

   public void addCooldown2(Player p, int tempo) {
      this.cooldown2.put(p, System.currentTimeMillis() + TimeUnit.SECONDS.toMillis((long)tempo));
   }

   public void removeCooldown(Player p) {
      if (this.cooldown.containsKey(p)) {
         this.cooldown.remove(p);
      }

   }

   public void removeCooldown2(Player p) {
      if (this.cooldown2.containsKey(p)) {
         this.cooldown2.remove(p);
      }

   }

   public boolean hasCooldown(Player p) {
      return this.cooldown.containsKey(p) && Long.valueOf((Long)this.cooldown.get(p)) > System.currentTimeMillis();
   }

   public boolean hasCooldown2(Player p) {
      return this.cooldown2.containsKey(p) && Long.valueOf((Long)this.cooldown2.get(p)) > System.currentTimeMillis();
   }

   public void messageCooldown(Player p) {
      p.sendMessage("§cVocê está em cooldown, aguarde " + TimeUnit.MILLISECONDS.toSeconds(Long.valueOf((Long)this.cooldown.get(p)) - System.currentTimeMillis()) + " segundos para usar!");
   }

   public void messageCooldown2(Player p) {
      p.sendMessage("§cVocê está em cooldown, aguarde " + TimeUnit.MILLISECONDS.toSeconds(Long.valueOf((Long)this.cooldown2.get(p)) - System.currentTimeMillis()) + " segundos para usar!");
   }
}
