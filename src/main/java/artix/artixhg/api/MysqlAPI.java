package artix.artixhg.api;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;
import org.bukkit.entity.Player;
import artix.artixhg.principal.Main;

public class MysqlAPI {
   private String url_base;
   private String host;
   private String name;
   private String username;
   private String password;
   private String table;
   private Connection connection;
   private static final String[] ALLOWED_TABLES = {"players", "stats", "artixhg_players"};

   public MysqlAPI(String url_base, String host, String name, String username, String password, String table) {
      this.url_base = url_base;
      this.host = host;
      this.name = name;
      this.username = username;
      this.password = password;
      this.table = validateTableName(table);
   }

   private String validateTableName(String tableName) {
      for (String allowed : ALLOWED_TABLES) {
         if (allowed.equalsIgnoreCase(tableName)) {
            return allowed;
         }
      }
      Main.getPlugin().getLogger().warning("Table name '" + tableName + "' not in whitelist, using default 'players'");
      return "players";
   }

   public void connection() {
      if (!this.isConnected()) {
         if (this.host == null || this.host.isEmpty() || this.name == null || this.name.isEmpty()) {
            Main.getPlugin().getLogger().severe("Database connection parameters are invalid!");
            return;
         }
         try {
            this.connection = DriverManager.getConnection(this.url_base + this.host + "/" + this.name, this.username, this.password);
            Main.getPlugin().getLogger().info("Database connection established successfully");
            createGamesTable();
         } catch (SQLException e) {
            Main.getPlugin().getLogger().severe("Failed to connect to database: " + e.getMessage());
            Main.getPlugin().getLogger().log(Level.SEVERE, "Database connection error", e);
         }
      }
   }
   
   private void createGamesTable() {
      try {
         java.sql.Statement stmt = this.connection.createStatement();
         String sql = "CREATE TABLE IF NOT EXISTS games (" +
            "id INT AUTO_INCREMENT PRIMARY KEY, " +
            "arena_name VARCHAR(100), " +
            "winner VARCHAR(100), " +
            "player_count INT, " +
            "duration BIGINT, " +
            "total_kills INT, " +
            "start_time BIGINT" +
            ")";
         stmt.executeUpdate(sql);
         stmt.close();
      } catch (SQLException e) {
         Main.getPlugin().getLogger().warning("Failed to create games table: " + e.getMessage());
      }
   }

   public void deconnection() {
      if (this.isConnected()) {
         try {
            this.connection.close();
            Main.getPlugin().getLogger().info("Database connection closed");
         } catch (SQLException e) {
            Main.getPlugin().getLogger().severe("Failed to close database connection: " + e.getMessage());
            Main.getPlugin().getLogger().log(Level.SEVERE, "Database disconnection error", e);
         }
      }
   }

   private boolean isConnected() {
      try {
         return this.connection != null && !this.connection.isClosed() && this.connection.isValid(5);
      } catch (SQLException e) {
         Main.getPlugin().getLogger().warning("Error checking database connection: " + e.getMessage());
         return false;
      }
   }


   public void createAccount(Player p, String rank) {
      if (p == null || rank == null || rank.isEmpty()) {
         Main.getPlugin().getLogger().warning("Invalid parameters for createAccount");
         return;
      }

      try (PreparedStatement sts = this.getConnection().prepareStatement("SELECT coins FROM " + this.table + " WHERE uuid = ?")) {
         sts.setString(1, p.getUniqueId().toString());
         try (ResultSet rs = sts.executeQuery()) {
            if (!rs.next()) {
               try (PreparedStatement sts2 = this.getConnection().prepareStatement("INSERT INTO " + this.table + "(uuid, kills, deaths, wins, coins, rank) VALUES (?, ?, ?, ?, ?, ?)")) {
                  sts2.setString(1, p.getUniqueId().toString());
                  sts2.setInt(2, 0);
                  sts2.setInt(3, 0);
                  sts2.setInt(4, 0);
                  sts2.setInt(5, 0);
                  sts2.setString(6, rank);
                  sts2.executeUpdate();
               }
            }
         }
      } catch (SQLException e) {
         Main.getPlugin().getLogger().severe("Failed to create account for " + p.getName() + ": " + e.getMessage());
         Main.getPlugin().getLogger().log(Level.SEVERE, "Account creation error", e);
      }
   }

   private void updateField(String uuid, String field, int value) {
      if (uuid == null || uuid.isEmpty() || field == null || field.isEmpty()) {
         Main.getPlugin().getLogger().warning("Invalid parameters for updateField");
         return;
      }

      try (PreparedStatement sts = this.getConnection().prepareStatement("UPDATE " + this.table + " SET " + field + " = " + field + " + ? WHERE uuid = ?")) {
         sts.setInt(1, value);
         sts.setString(2, uuid);
         sts.executeUpdate();
      } catch (SQLException e) {
         Main.getPlugin().getLogger().severe("Failed to update field " + field + " for " + uuid + ": " + e.getMessage());
         Main.getPlugin().getLogger().log(Level.SEVERE, "Field update error", e);
      }
   }

   public void addKills(String uuid, int kills) {
      updateField(uuid, "kills", kills);
   }

   public void addDeaths(String uuid, int deaths) {
      updateField(uuid, "deaths", deaths);
   }

   public void addWins(String uuid, int wins) {
      updateField(uuid, "wins", wins);
   }

   public void addCoins(String uuid, int coins) {
      updateField(uuid, "coins", coins);
   }

   public void removeCoins(String uuid, int coins) {
      if (uuid == null || uuid.isEmpty()) {
         Main.getPlugin().getLogger().warning("Invalid UUID for removeCoins");
         return;
      }

      try (PreparedStatement sts = this.getConnection().prepareStatement("UPDATE " + this.table + " SET coins = coins - ? WHERE uuid = ?")) {
         sts.setInt(1, coins);
         sts.setString(2, uuid);
         sts.executeUpdate();
      } catch (SQLException e) {
         Main.getPlugin().getLogger().severe("Failed to remove coins for " + uuid + ": " + e.getMessage());
         Main.getPlugin().getLogger().log(Level.SEVERE, "Remove coins error", e);
      }
   }

   public void setRank(String uuid, String rank) {
      if (uuid == null || uuid.isEmpty() || rank == null || rank.isEmpty()) {
         Main.getPlugin().getLogger().warning("Invalid parameters for setRank");
         return;
      }

      try (PreparedStatement sts = this.getConnection().prepareStatement("UPDATE " + this.table + " SET rank = ? WHERE uuid = ?")) {
         sts.setString(1, rank);
         sts.setString(2, uuid);
         sts.executeUpdate();
      } catch (SQLException e) {
         Main.getPlugin().getLogger().severe("Failed to set rank for " + uuid + ": " + e.getMessage());
         Main.getPlugin().getLogger().log(Level.SEVERE, "Set rank error", e);
      }
   }

   private Integer getField(String uuid, String field, int defaultValue) {
      if (uuid == null || uuid.isEmpty() || field == null || field.isEmpty()) {
         return defaultValue;
      }

      try (PreparedStatement sts = this.getConnection().prepareStatement("SELECT " + field + " FROM " + this.table + " WHERE uuid = ?")) {
         sts.setString(1, uuid);
         try (ResultSet rs = sts.executeQuery()) {
            if (rs.next()) {
               return rs.getInt(field);
            }
         }
      } catch (SQLException e) {
         Main.getPlugin().getLogger().severe("Failed to get field " + field + " for " + uuid + ": " + e.getMessage());
         Main.getPlugin().getLogger().log(Level.SEVERE, "Get field error", e);
      }

      return defaultValue;
   }

   public Integer getKills(String uuid) {
      return getField(uuid, "kills", 0);
   }

   public Integer getDeaths(String uuid) {
      return getField(uuid, "deaths", 0);
   }

   public Integer getWins(String uuid) {
      return getField(uuid, "wins", 0);
   }

   public Integer getCoins(String uuid) {
      return getField(uuid, "coins", 0);
   }

   public String getRank(String uuid) {
      if (uuid == null || uuid.isEmpty()) {
         return "S/ Rank";
      }

      try (PreparedStatement sts = this.getConnection().prepareStatement("SELECT rank FROM " + this.table + " WHERE uuid = ?")) {
         sts.setString(1, uuid);
         try (ResultSet rs = sts.executeQuery()) {
            if (rs.next()) {
               return rs.getString("rank");
            }
         }
      } catch (SQLException e) {
         Main.getPlugin().getLogger().severe("Failed to get rank for " + uuid + ": " + e.getMessage());
         Main.getPlugin().getLogger().log(Level.SEVERE, "Get rank error", e);
      }

      return "S/ Rank";
   }
   
   public Connection getConnection() {
      if (!isConnected()) {
         connection();
      }
      return this.connection;
   }
   
   public String getTable() {
      return this.table;
   }
}
