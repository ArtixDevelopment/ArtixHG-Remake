package artix.artixhg.integration;

import artix.artixhg.api.StatsAPI;
import artix.artixhg.principal.Main;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

public class BuycraftIntegration {
    private static BuycraftIntegration instance = new BuycraftIntegration();
    private boolean enabled = false;
    
    public static BuycraftIntegration getInstance() {
        return instance;
    }
    
    public void initialize() {
        if (!Main.getPlugin().buycraft) {
            return;
        }
        
        try {
            Plugin buycraftPlugin = Bukkit.getPluginManager().getPlugin("BuycraftX");
            if (buycraftPlugin == null) {
                buycraftPlugin = Bukkit.getPluginManager().getPlugin("Buycraft");
            }
            
            if (buycraftPlugin != null && buycraftPlugin.isEnabled()) {
                enabled = true;
                Main.getPlugin().getLogger().info(" [OK] Integração com Buycraft habilitada!");
            }
        } catch (Exception e) {
            Main.getPlugin().getLogger().warning("Erro ao inicializar Buycraft: " + e.getMessage());
        }
    }
    
    public boolean isEnabled() {
        return enabled;
    }
    
    public void giveReward(Player player, String packageName, int coins) {
        if (!enabled) {
            return;
        }
        
        try {
            StatsAPI.getInstance().addCoins(player, coins);
            player.sendMessage("§aVocê recebeu §e" + coins + " §acoins da compra: §e" + packageName);
            Main.getPlugin().getLogger().info("Recompensa dada a " + player.getName() + ": " + coins + " coins (pacote: " + packageName + ")");
        } catch (Exception e) {
            Main.getPlugin().getLogger().warning("Erro ao dar recompensa Buycraft: " + e.getMessage());
        }
    }
}

