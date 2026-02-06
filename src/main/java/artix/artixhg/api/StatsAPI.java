package artix.artixhg.api;

import artix.artixhg.principal.Main;
import org.bukkit.entity.Player;

public class StatsAPI {
   private static StatsAPI instance = new StatsAPI();

   public static StatsAPI getInstance() {
      return instance;
   }

   private String getDatabaseType() {
      String type = Main.getPlugin().getConfig().getString("database.type", "flatfile").toLowerCase();
      if (type.equals("mongodb") && MongoDBAPI.getInstance().isConnected()) {
         return "mongodb";
      } else if (Main.getPlugin().getConfig().getBoolean("Mysql.ativar") && Main.getPlugin().mysql != null) {
         return "mysql";
      }
      return "flatfile";
   }
   
   public void createAccount(Player p, String rank) {
      String dbType = getDatabaseType();
      String uuid = p.getUniqueId().toString();
      
      if (dbType.equals("mongodb")) {
         MongoDBAPI.getInstance().createAccount(uuid, p.getName(), rank);
      } else if (dbType.equals("mysql")) {
         Main.getPlugin().mysql.createAccount(p, rank);
      } else {
         if (!ConfigAPI.getInstance().getStats().contains("jogadores." + uuid)) {
            ConfigAPI.getInstance().getStats().set("jogadores." + uuid + ".nick", p.getName());
            ConfigAPI.getInstance().getStats().set("jogadores." + uuid + ".kills", 0);
            ConfigAPI.getInstance().getStats().set("jogadores." + uuid + ".deaths", 0);
            ConfigAPI.getInstance().getStats().set("jogadores." + uuid + ".wins", 0);
            ConfigAPI.getInstance().getStats().set("jogadores." + uuid + ".coins", 0);
            ConfigAPI.getInstance().getStats().set("jogadores." + uuid + ".rank", rank);
            ConfigAPI.getInstance().save("status", ConfigAPI.getInstance().getStats());
         }
      }
   }

   public void addKills(Player p, int kills) {
      String dbType = getDatabaseType();
      String uuid = p.getUniqueId().toString();
      
      if (dbType.equals("mongodb")) {
         MongoDBAPI.getInstance().addKills(uuid, kills);
      } else if (dbType.equals("mysql")) {
         Main.getPlugin().mysql.addKills(uuid, kills);
      } else {
         ConfigAPI.getInstance().getStats().set("jogadores." + uuid + ".kills", this.getKills(p) + kills);
         ConfigAPI.getInstance().save("status", ConfigAPI.getInstance().getStats());
      }
      
      // Atualiza cache do ranking global
      if (kills > 0) {
         artix.artixhg.manager.GlobalRankingManager.getInstance().invalidatePlayerCache(p);
      }
   }

   public void addDeaths(Player p, int mortes) {
      String dbType = getDatabaseType();
      String uuid = p.getUniqueId().toString();
      
      if (dbType.equals("mongodb")) {
         MongoDBAPI.getInstance().addDeaths(uuid, mortes);
      } else if (dbType.equals("mysql")) {
         Main.getPlugin().mysql.addDeaths(uuid, mortes);
      } else {
         ConfigAPI.getInstance().getStats().set("jogadores." + uuid + ".deaths", this.getDeaths(p) + mortes);
         ConfigAPI.getInstance().save("status", ConfigAPI.getInstance().getStats());
      }
   }

   public void addWins(Player player, int wins) {
      String dbType = getDatabaseType();
      String uuid = player.getUniqueId().toString();
      
      if (dbType.equals("mongodb")) {
         MongoDBAPI.getInstance().addWins(uuid, wins);
      } else if (dbType.equals("mysql")) {
         Main.getPlugin().mysql.addWins(uuid, wins);
      } else {
         ConfigAPI.getInstance().getStats().set("jogadores." + uuid + ".wins", this.getWins(player) + wins);
         ConfigAPI.getInstance().save("status", ConfigAPI.getInstance().getStats());
      }
      
      // Atualiza cache do ranking global
      if (wins > 0) {
         artix.artixhg.manager.GlobalRankingManager.getInstance().invalidatePlayerCache(player);
      }
   }

   public void addCoins(Player p, int coins) {
      String dbType = getDatabaseType();
      String uuid = p.getUniqueId().toString();
      
      if (dbType.equals("mongodb")) {
         MongoDBAPI.getInstance().addCoins(uuid, coins);
      } else if (dbType.equals("mysql")) {
         Main.getPlugin().mysql.addCoins(uuid, coins);
      } else {
         ConfigAPI.getInstance().getStats().set("jogadores." + uuid + ".coins", this.getCoins(p) + coins);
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
      String dbType = getDatabaseType();
      String uuid = p.getUniqueId().toString();
      
      if (dbType.equals("mongodb")) {
         MongoDBAPI.getInstance().removeCoins(uuid, coins);
      } else if (dbType.equals("mysql")) {
         Main.getPlugin().mysql.removeCoins(uuid, coins);
      } else {
         ConfigAPI.getInstance().getStats().set("jogadores." + uuid + ".coins", this.getCoins(p) - coins);
         ConfigAPI.getInstance().save("status", ConfigAPI.getInstance().getStats());
      }
   }

   public void setRank(Player p, String rank) {
      String dbType = getDatabaseType();
      String uuid = p.getUniqueId().toString();
      
      if (dbType.equals("mongodb")) {
         MongoDBAPI.getInstance().setRank(uuid, rank);
      } else if (dbType.equals("mysql")) {
         Main.getPlugin().mysql.setRank(uuid, rank);
      } else {
         ConfigAPI.getInstance().getStats().set("jogadores." + uuid + ".rank", rank);
         ConfigAPI.getInstance().save("status", ConfigAPI.getInstance().getStats());
      }
   }

   public Integer getKills(Player p) {
      String dbType = getDatabaseType();
      String uuid = p.getUniqueId().toString();
      
      if (dbType.equals("mongodb")) {
         return MongoDBAPI.getInstance().getKills(uuid);
      } else if (dbType.equals("mysql")) {
         return Main.getPlugin().mysql.getKills(uuid);
      } else {
         return ConfigAPI.getInstance().getStats().get("jogadores." + uuid + ".kills") != null ? 
            ConfigAPI.getInstance().getStats().getInt("jogadores." + uuid + ".kills") : 0;
      }
   }

   public Integer getDeaths(Player p) {
      String dbType = getDatabaseType();
      String uuid = p.getUniqueId().toString();
      
      if (dbType.equals("mongodb")) {
         return MongoDBAPI.getInstance().getDeaths(uuid);
      } else if (dbType.equals("mysql")) {
         return Main.getPlugin().mysql.getDeaths(uuid);
      } else {
         return ConfigAPI.getInstance().getStats().get("jogadores." + uuid + ".deaths") != null ? 
            ConfigAPI.getInstance().getStats().getInt("jogadores." + uuid + ".deaths") : 0;
      }
   }

   public Integer getWins(Player player) {
      String dbType = getDatabaseType();
      String uuid = player.getUniqueId().toString();
      
      if (dbType.equals("mongodb")) {
         return MongoDBAPI.getInstance().getWins(uuid);
      } else if (dbType.equals("mysql")) {
         return Main.getPlugin().mysql.getWins(uuid);
      } else {
         return ConfigAPI.getInstance().getStats().get("jogadores." + uuid + ".wins") != null ? 
            ConfigAPI.getInstance().getStats().getInt("jogadores." + uuid + ".wins") : 0;
      }
   }

   public Integer getCoins(Player p) {
      String dbType = getDatabaseType();
      String uuid = p.getUniqueId().toString();
      
      if (dbType.equals("mongodb")) {
         return MongoDBAPI.getInstance().getCoins(uuid);
      } else if (dbType.equals("mysql")) {
         return Main.getPlugin().mysql.getCoins(uuid);
      } else {
         return ConfigAPI.getInstance().getStats().get("jogadores." + uuid + ".coins") != null ? 
            ConfigAPI.getInstance().getStats().getInt("jogadores." + uuid + ".coins") : 0;
      }
   }

   public String getRank(Player p) {
      String dbType = getDatabaseType();
      String uuid = p.getUniqueId().toString();
      
      if (dbType.equals("mongodb")) {
         return MongoDBAPI.getInstance().getRank(uuid);
      } else if (dbType.equals("mysql")) {
         return Main.getPlugin().mysql.getRank(uuid);
      } else {
         return ConfigAPI.getInstance().getStats().get("jogadores." + uuid + ".rank") != null ? 
            ConfigAPI.getInstance().getStats().getString("jogadores." + uuid + ".rank").replace("&", "§") : "Unranked";
      }
   }
   
   public java.util.List<java.util.Map.Entry<String, Integer>> getTopKills(int limit) {
      String dbType = getDatabaseType();
      java.util.Map<String, Integer> killsMap = new java.util.HashMap<>();
      
      if (dbType.equals("mongodb")) {
         java.util.List<org.bson.Document> results = MongoDBAPI.getInstance().getTopKills(limit);
         for (org.bson.Document doc : results) {
            killsMap.put(doc.getString("uuid"), doc.getInteger("kills", 0));
         }
      } else if (dbType.equals("mysql")) {
         try {
            java.sql.Connection conn = Main.getPlugin().mysql.getConnection();
            if (conn != null) {
               java.sql.PreparedStatement sts = conn.prepareStatement("SELECT uuid, kills FROM " + Main.getPlugin().mysql.getTable() + " ORDER BY kills DESC LIMIT ?");
               sts.setInt(1, limit);
               java.sql.ResultSet rs = sts.executeQuery();
               while (rs.next()) {
                  killsMap.put(rs.getString("uuid"), rs.getInt("kills"));
               }
               rs.close();
               sts.close();
            }
         } catch (Exception e) {
            Main.getPlugin().getLogger().warning("Erro ao buscar top kills: " + e.getMessage());
         }
      } else {
         org.bukkit.configuration.file.FileConfiguration stats = ConfigAPI.getInstance().getStats();
         if (stats.contains("jogadores")) {
            for (String uuid : stats.getConfigurationSection("jogadores").getKeys(false)) {
               int kills = stats.getInt("jogadores." + uuid + ".kills", 0);
               if (kills > 0) {
                  killsMap.put(uuid, kills);
               }
            }
         }
      }
      
      java.util.List<java.util.Map.Entry<String, Integer>> sorted = new java.util.ArrayList<>(killsMap.entrySet());
      sorted.sort((a, b) -> b.getValue().compareTo(a.getValue()));
      
      return sorted.subList(0, Math.min(limit, sorted.size()));
   }
   
   public java.util.List<java.util.Map.Entry<String, Integer>> getTopWins(int limit) {
      String dbType = getDatabaseType();
      java.util.Map<String, Integer> winsMap = new java.util.HashMap<>();
      
      if (dbType.equals("mongodb")) {
         java.util.List<org.bson.Document> results = MongoDBAPI.getInstance().getTopWins(limit);
         for (org.bson.Document doc : results) {
            winsMap.put(doc.getString("uuid"), doc.getInteger("wins", 0));
         }
      } else if (dbType.equals("mysql")) {
         try {
            java.sql.Connection conn = Main.getPlugin().mysql.getConnection();
            if (conn != null) {
               java.sql.PreparedStatement sts = conn.prepareStatement("SELECT uuid, wins FROM " + Main.getPlugin().mysql.getTable() + " ORDER BY wins DESC LIMIT ?");
               sts.setInt(1, limit);
               java.sql.ResultSet rs = sts.executeQuery();
               while (rs.next()) {
                  winsMap.put(rs.getString("uuid"), rs.getInt("wins"));
               }
               rs.close();
               sts.close();
            }
         } catch (Exception e) {
            Main.getPlugin().getLogger().warning("Erro ao buscar top wins: " + e.getMessage());
         }
      } else {
         org.bukkit.configuration.file.FileConfiguration stats = ConfigAPI.getInstance().getStats();
         if (stats.contains("jogadores")) {
            for (String uuid : stats.getConfigurationSection("jogadores").getKeys(false)) {
               int wins = stats.getInt("jogadores." + uuid + ".wins", 0);
               if (wins > 0) {
                  winsMap.put(uuid, wins);
               }
            }
         }
      }
      
      java.util.List<java.util.Map.Entry<String, Integer>> sorted = new java.util.ArrayList<>(winsMap.entrySet());
      sorted.sort((a, b) -> b.getValue().compareTo(a.getValue()));
      
      return sorted.subList(0, Math.min(limit, sorted.size()));
   }
   
   public String getPlayerName(String uuid) {
      String dbType = getDatabaseType();
      
      if (dbType.equals("mongodb")) {
         String name = MongoDBAPI.getInstance().getPlayerName(uuid);
         if (name != null) return name;
      } else if (dbType.equals("mysql")) {
         return org.bukkit.Bukkit.getOfflinePlayer(java.util.UUID.fromString(uuid)).getName();
      } else {
         org.bukkit.configuration.file.FileConfiguration stats = ConfigAPI.getInstance().getStats();
         String name = stats.getString("jogadores." + uuid + ".nick");
         if (name != null) {
            return name;
         }
      }
      
      return org.bukkit.Bukkit.getOfflinePlayer(java.util.UUID.fromString(uuid)).getName();
   }
}
