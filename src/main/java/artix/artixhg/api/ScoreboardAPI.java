package artix.artixhg.api;

import com.google.common.base.Preconditions;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.AbstractMap.SimpleEntry;
import java.util.Map.Entry;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

public class ScoreboardAPI {
   private Scoreboard scoreboard = Bukkit.getScoreboardManager().getNewScoreboard();
   private String title;
   private Map<String, Integer> scores;
   private List<Team> teams;

   public ScoreboardAPI(String title) {
      this.title = title;
      this.scores = Maps.newLinkedHashMap();
      this.teams = Lists.newArrayList();
   }

   public void setLine(String text) {
      this.add(text, (Integer)null);
   }

   public void add(String text, Integer score) {
      Preconditions.checkArgument(text.length() < 500, "text cannot be over 500 characters in length");
      text = this.fixDuplicates(text);
      this.scores.put(text, score);
   }

   private String fixDuplicates(String text) {
      while(this.scores.containsKey(text)) {
         text = text + "§r";
      }

      if (text.length() > 500) {
         text = text.substring(0, 499);
      }

      return text;
   }

   private Entry<Team, String> createTeam(String text) {
      String result = "";
      if (text.length() <= 16) {
         return new SimpleEntry<Team, String>(null, text);
      } else {
         Team team = this.scoreboard.registerNewTeam("text-" + this.scoreboard.getTeams().size());
         Iterator<String> iterator = Splitter.fixedLength(16).split(text).iterator();
         team.setPrefix(iterator.next());
         result = iterator.next();
         if (text.length() > 32) {
            team.setSuffix(iterator.next());
         }

         this.teams.add(team);
         return new SimpleEntry<Team, String>(team, result);
      }
   }

   public void build() {
      Objective obj = this.scoreboard.registerNewObjective(this.title.length() > 16 ? this.title.substring(0, 15) : this.title, "dummy");
      obj.setDisplayName(this.title);
      obj.setDisplaySlot(DisplaySlot.SIDEBAR);
      int index = this.scores.size();

      for(Iterator<Entry<String, Integer>> var4 = this.scores.entrySet().iterator(); var4.hasNext(); --index) {
         Entry<String, Integer> text = var4.next();
         final Entry<Team, String> team = this.createTeam((String)text.getKey());
         Integer score = text.getValue() != null ? (Integer)text.getValue() : index;
         OfflinePlayer player = new OfflinePlayer() {
            public void setOp(boolean arg0) {
            }

            public void setWhitelisted(boolean arg0) {
            }

            public void setBanned(boolean arg0) {
            }

            public Map<String, Object> serialize() {
               return null;
            }

            public boolean isOp() {
               return false;
            }

            public boolean isWhitelisted() {
               return false;
            }

            public boolean isOnline() {
               return false;
            }

            public boolean isBanned() {
               return false;
            }

            public boolean hasPlayedBefore() {
               return false;
            }

            public UUID getUniqueId() {
               return null;
            }

            public Player getPlayer() {
               return null;
            }

            public String getName() {
               return (String)team.getValue();
            }

            public long getLastPlayed() {
               return 0L;
            }

            public long getFirstPlayed() {
               return 0L;
            }

            public Location getBedSpawnLocation() {
               return null;
            }
         };
         if (team.getKey() != null) {
            team.getKey().addEntry(player.getName());
         }

         obj.getScore(player.getName()).setScore(score);
      }

   }

   public Team registerNewTeam(String team) {
      return this.scoreboard.registerNewTeam(team);
   }

   public Objective registerNewObjective(String a1, String a2) {
      return this.scoreboard.registerNewObjective(a1, a2);
   }

   public void reset() {
      this.title = null;
      this.scores.clear();
      Iterator<Team> var2 = this.teams.iterator();

      while(var2.hasNext()) {
         Team t = (Team)var2.next();
         t.unregister();
      }

      this.teams.clear();
   }

   public void clearScore() {
      this.getScoreboard().clearSlot(DisplaySlot.SIDEBAR);
   }

   public Scoreboard getScoreboard() {
      return this.scoreboard;
   }

   public void send(Player... players) {
      Player[] var5 = players;
      int var4 = players.length;

      for(int var3 = 0; var3 < var4; ++var3) {
         Player p = var5[var3];
         p.setScoreboard(this.scoreboard);
      }

   }
}
