package artix.artixhg.scoreboard;

import com.google.common.base.Splitter;
import com.google.common.collect.Maps;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

public abstract class ScoreboardFast {
   Player player;
   Scoreboard scoreboard;
   Objective objective;
   Map<Player, ScoreboardFast> scoreboards = Maps.newHashMap();

   public ScoreboardFast(Player player, String display) {
      this.player = player;
      this.scoreboard = Bukkit.getServer().getScoreboardManager().getNewScoreboard();
      this.objective = this.scoreboard.registerNewObjective(player.getName().toUpperCase(), "dummy");
      this.objective.setDisplayName(display);
      this.objective.setDisplaySlot(DisplaySlot.SIDEBAR);
      this.scoreboards.put(player, this);
      player.setScoreboard(this.scoreboard);
   }

   public Objective getObjective() {
      return this.objective;
   }

   public Scoreboard getScoreboard() {
      return this.scoreboard;
   }

   public Player getPlayer() {
      return this.player;
   }

   public Map<Player, ScoreboardFast> getScoreboards() {
      return this.scoreboards;
   }

   public void setDisplayName(String display) {
      this.getObjective().setDisplayName(display);
   }

   public ScoreboardFast setText(String[] strings) {
      List<String> list = Arrays.asList(strings);
      Collections.reverse(list);

      for(int i = 0; i < list.size(); ++i) {
         this.setText((String)list.get(i), i);
      }

      return this;
   }

   public ScoreboardFast setText(String string, int score) {
      if (score > 15) {
         throw new Error("Os scores sao maiores que 15.");
      } else if (string.length() > 32) {
         throw new Error("O texto da linha " + score + " e maior que 32 chars.");
      } else {
         Iterator<String> iterator = Splitter.fixedLength(16).split(string).iterator();
         String name = this.getTeamName(score);
         String player = this.getScoreName(score);
         Team team;
         if (this.getScoreboard().getTeam(name) == null) {
            team = this.getScoreboard().registerNewTeam(name);
            if (!team.hasEntry(player)) {
               team.addEntry(player);
               team.setPrefix((String)iterator.next());
               if (string.length() > 16) {
                  team.setSuffix(ChatColor.getLastColors(string) + (String)iterator.next());
               }
            }

            return this;
         } else {
            this.getObjective().getScore(player).setScore(score);
            team = this.getScoreboard().getTeam(name);
            team.setPrefix((String)iterator.next());
            if (string.length() > 16) {
               team.setSuffix(ChatColor.getLastColors(string) + (String)iterator.next());
            }

            return this;
         }
      }
   }

   public abstract void update();

   public void removeText(int score) {
      String name = this.getTeamName(score);
      String player = this.getScoreName(score);
      this.getScoreboard().resetScores(player);
      if (this.getScoreboard().getTeam(name) != null) {
         this.getScoreboard().getTeam(name).unregister();
      }

   }

   public void removeScoreboard() {
      if (!this.getScoreboards().containsKey(this.getPlayer())) {
         throw new Error("O jogador nao possui scoreboard associada.");
      } else {
         ScoreboardFast scoreboard = (ScoreboardFast)this.getScoreboards().get(this.getPlayer());
         scoreboard.resetTeams();
         scoreboard.resetObjectives();
         this.getScoreboards().remove(this.getPlayer());
      }
   }

   public String getTeamName(int score) {
      return "[Team-" + score;
   }

   private String getScoreName(int i) {
      ChatColor color = ChatColor.values()[i];
      return String.format("%s" + color.getChar() + ChatColor.RESET, '§');
   }

   public void resetTeams() {
      Iterator var2 = this.getScoreboard().getTeams().iterator();

      while(var2.hasNext()) {
         Team team = (Team)var2.next();
         team.unregister();
      }

   }

   public void resetObjectives() {
      Iterator var2 = this.getScoreboard().getObjectives().iterator();

      while(var2.hasNext()) {
         Objective objective = (Objective)var2.next();
         objective.unregister();
      }

   }
}
