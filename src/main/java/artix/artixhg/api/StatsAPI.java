package artix.artixhg.api;

import artix.artixhg.principal.Main;
import org.bukkit.entity.Player;

public class StatsAPI {
   private static StatsAPI instance = new StatsAPI();

   public static StatsAPI getInstance() {
      return instance;
   }

   public void createAccount(Player p, String rank) {
      if (Main.getPlugin().getConfig().getBoolean("Mysql.ativar")) {
         Main.getPlugin().mysql.createAccount(p, rank);
      } else {
         if (!ConfigAPI.getInstance().getStats().contains("jogadores." + p.getUniqueId().toString())) {
            ConfigAPI.getInstance().getStats().set("jogadores." + p.getUniqueId().toString() + ".nick", p.getName());
            ConfigAPI.getInstance().getStats().set("jogadores." + p.getUniqueId().toString() + ".kills", 0);
            ConfigAPI.getInstance().getStats().set("jogadores." + p.getUniqueId().toString() + ".deaths", 0);
            ConfigAPI.getInstance().getStats().set("jogadores." + p.getUniqueId().toString() + ".wins", 0);
            ConfigAPI.getInstance().getStats().set("jogadores." + p.getUniqueId().toString() + ".coins", 0);
            ConfigAPI.getInstance().getStats().set("jogadores." + p.getUniqueId().toString() + ".rank", rank);
            ConfigAPI.getInstance().setConfig("status", ConfigAPI.getInstance().getStats());
         }

      }
   }

   public void addKills(Player p, int kills) {
      if (Main.getPlugin().getConfig().getBoolean("Mysql.ativar")) {
         Main.getPlugin().mysql.addKills(p.getUniqueId().toString(), kills);
      } else {
         ConfigAPI.getInstance().getStats().set("jogadores." + p.getUniqueId().toString() + ".kills", this.getKills(p) + kills);
         ConfigAPI.getInstance().save("status", ConfigAPI.getInstance().getStats());
      }
   }

   public void addDeaths(Player p, int mortes) {
      if (Main.getPlugin().getConfig().getBoolean("Mysql.ativar")) {
         Main.getPlugin().mysql.addDeaths(p.getUniqueId().toString(), mortes);
      } else {
         ConfigAPI.getInstance().getStats().set("jogadores." + p.getUniqueId().toString() + ".deaths", this.getDeaths(p) + mortes);
         ConfigAPI.getInstance().save("status", ConfigAPI.getInstance().getStats());
      }
   }

   public void addWins(Player player, int wins) {
      if (Main.getPlugin().getConfig().getBoolean("Mysql.ativar")) {
         Main.getPlugin().mysql.addWins(player.getUniqueId().toString(), wins);
      } else {
         ConfigAPI.getInstance().getStats().set("jogadores." + player.getUniqueId().toString() + ".wins", this.getWins(player) + wins);
         ConfigAPI.getInstance().save("status", ConfigAPI.getInstance().getStats());
      }
   }

   public void addCoins(Player p, int coins) {
      if (Main.getPlugin().getConfig().getBoolean("Mysql.ativar")) {
         Main.getPlugin().mysql.addCoins(p.getUniqueId().toString(), coins);
      } else {
         ConfigAPI.getInstance().getStats().set("jogadores." + p.getUniqueId().toString() + ".coins", this.getCoins(p) + coins);
         ConfigAPI.getInstance().save("status", ConfigAPI.getInstance().getStats());
      }
   }

   public void removeKills(Player p, int kills) {
      ConfigAPI.getInstance().getStats().set("jogadores." + p.getUniqueId().toString() + ".kills", this.getKills(p) - kills);
      ConfigAPI.getInstance().save("status", ConfigAPI.getInstance().getStats());
   }

   public void removeDeaths(Player p, int mortes) {
      ConfigAPI.getInstance().getStats().set("jogadores." + p.getUniqueId().toString() + ".deaths", this.getDeaths(p) - mortes);
      ConfigAPI.getInstance().save("status", ConfigAPI.getInstance().getStats());
   }

   public void removeCoins(Player p, int coins) {
      if (Main.getPlugin().getConfig().getBoolean("Mysql.ativar")) {
         Main.getPlugin().mysql.removeCoins(p.getUniqueId().toString(), coins);
      } else {
         ConfigAPI.getInstance().getStats().set("jogadores." + p.getUniqueId().toString() + ".coins", this.getCoins(p) - coins);
         ConfigAPI.getInstance().save("status", ConfigAPI.getInstance().getStats());
      }
   }

   public void setRank(Player p, String rank) {
      if (Main.getPlugin().getConfig().getBoolean("Mysql.ativar")) {
         Main.getPlugin().mysql.setRank(p.getUniqueId().toString(), rank);
      } else {
         ConfigAPI.getInstance().getStats().set("jogadores." + p.getUniqueId().toString() + ".rank", rank);
         ConfigAPI.getInstance().save("status", ConfigAPI.getInstance().getStats());
      }
   }

   public Integer getKills(Player p) {
      return Main.getPlugin().getConfig().getBoolean("Mysql.ativar") ? Main.getPlugin().mysql.getKills(p.getUniqueId().toString()) : ConfigAPI.getInstance().getStats().get("jogadores." + p.getUniqueId().toString() + ".kills") != null ? ConfigAPI.getInstance().getStats().getInt("jogadores." + p.getUniqueId().toString() + ".kills") : 0;
   }

   public Integer getDeaths(Player p) {
      return Main.getPlugin().getConfig().getBoolean("Mysql.ativar") ? Main.getPlugin().mysql.getDeaths(p.getUniqueId().toString()) : ConfigAPI.getInstance().getStats().get("jogadores." + p.getUniqueId().toString() + ".deaths") != null ? ConfigAPI.getInstance().getStats().getInt("jogadores." + p.getUniqueId().toString() + ".deaths") : 0;
   }

   public Integer getWins(Player player) {
      return Main.getPlugin().getConfig().getBoolean("Mysql.ativar") ? Main.getPlugin().mysql.getWins(player.getUniqueId().toString()) : ConfigAPI.getInstance().getStats().get("jogadores." + player.getUniqueId().toString() + ".wins") != null ? ConfigAPI.getInstance().getStats().getInt("jogadores." + player.getUniqueId().toString() + ".wins") : 0;
   }

   public Integer getCoins(Player p) {
      return Main.getPlugin().getConfig().getBoolean("Mysql.ativar") ? Main.getPlugin().mysql.getCoins(p.getUniqueId().toString()) : ConfigAPI.getInstance().getStats().get("jogadores." + p.getUniqueId().toString() + ".coins") != null ? ConfigAPI.getInstance().getStats().getInt("jogadores." + p.getUniqueId().toString() + ".coins") : 0;
   }

   public String getRank(Player p) {
      if (Main.getPlugin().getConfig().getBoolean("Mysql.ativar")) {
         return Main.getPlugin().mysql.getRank(p.getUniqueId().toString());
      } else {
         return ConfigAPI.getInstance().getStats().get("jogadores." + p.getUniqueId().toString() + ".rank") != null ? ConfigAPI.getInstance().getStats().getString("jogadores." + p.getUniqueId().toString() + ".rank").replace("&", "§") : "Unranked";
      }
   }
}
