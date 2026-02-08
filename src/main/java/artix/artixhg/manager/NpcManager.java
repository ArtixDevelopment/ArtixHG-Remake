package artix.artixhg.manager;

import artix.artixhg.api.ConfigAPI;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

/**
 * Carrega a configuração de NPCs de npc.yml.
 * Não spawna NPCs (para uso futuro com Citizens ou implementação própria).
 */
public class NpcManager {
    private static final NpcManager instance = new NpcManager();

    public static NpcManager getInstance() {
        return instance;
    }

    private NpcManager() {
    }

    private FileConfiguration getConfig() {
        return ConfigAPI.getInstance().getConfig("npc");
    }

    /**
     * Retorna se o sistema de NPCs está ativo no config.
     */
    public boolean isEnabled() {
        return getConfig().getBoolean("enabled", false);
    }

    /**
     * Entrada de um NPC no config.
     */
    public static class NpcEntry {
        private final String id;
        private final String worldName;
        private final double x, y, z;
        private final float yaw, pitch;
        private final String displayName;
        private final String hologramTitle;
        private final String entityType;
        private final String rightClickCommand;
        private final String skinOwner;

        public NpcEntry(String id, String worldName, double x, double y, double z, float yaw, float pitch,
                        String displayName, String hologramTitle, String entityType, String rightClickCommand, String skinOwner) {
            this.id = id;
            this.worldName = worldName;
            this.x = x;
            this.y = y;
            this.z = z;
            this.yaw = yaw;
            this.pitch = pitch;
            this.displayName = displayName;
            this.hologramTitle = hologramTitle != null && !hologramTitle.isEmpty() ? hologramTitle : displayName;
            this.entityType = entityType;
            this.rightClickCommand = rightClickCommand;
            this.skinOwner = skinOwner;
        }

        public String getId() { return id; }
        public String getWorldName() { return worldName; }
        public double getX() { return x; }
        public double getY() { return y; }
        public double getZ() { return z; }
        public float getYaw() { return yaw; }
        public float getPitch() { return pitch; }
        public String getDisplayName() { return displayName; }
        /** Nome exibido no holograma acima do NPC (ex.: &b&lQUARTER-QUELL). */
        public String getHologramTitle() { return hologramTitle; }
        public String getEntityType() { return entityType; }
        public String getRightClickCommand() { return rightClickCommand; }
        public String getSkinOwner() { return skinOwner; }

        /**
         * Cria a Location para este NPC (requer mundo carregado).
         */
        public Location toLocation(World world) {
            return world != null ? new Location(world, x, y, z, yaw, pitch) : null;
        }
    }

    /**
     * Retorna a lista de NPCs configurados em npc.yml.
     */
    public List<NpcEntry> getNpcs() {
        List<NpcEntry> list = new ArrayList<>();
        FileConfiguration config = getConfig();
        List<?> npcs = config.getList("npcs");
        if (npcs == null) return list;

        for (int i = 0; i < npcs.size(); i++) {
            String path = "npcs." + i + ".";
            String id = config.getString(path + "id", "npc_" + i);
            String worldName = config.getString(path + "world", "world");
            double x = config.getDouble(path + "x", 0);
            double y = config.getDouble(path + "y", 100);
            double z = config.getDouble(path + "z", 0);
            float yaw = (float) config.getDouble(path + "yaw", 0);
            float pitch = (float) config.getDouble(path + "pitch", 0);
            String displayName = config.getString(path + "display_name", "NPC");
            String hologramTitle = config.getString(path + "hologram_title", displayName);
            String entityType = config.getString(path + "entity_type", "PLAYER");
            String rightClickCommand = config.getString(path + "right_click_command", "");
            String skinOwner = config.getString(path + "skin_owner", "");

            list.add(new NpcEntry(id, worldName, x, y, z, yaw, pitch, displayName, hologramTitle, entityType, rightClickCommand, skinOwner));
        }
        return list;
    }

    /**
     * Define a posição de um NPC pelo id (salva no npc.yml).
     * Retorna true se o id existir e foi atualizado.
     */
    public boolean setNpcLocation(String id, Location loc) {
        if (id == null || loc == null || loc.getWorld() == null) return false;
        FileConfiguration config = getConfig();
        List<?> npcs = config.getList("npcs");
        if (npcs == null) return false;

        for (int i = 0; i < npcs.size(); i++) {
            String path = "npcs." + i + ".";
            if (id.equals(config.getString(path + "id"))) {
                config.set(path + "world", loc.getWorld().getName());
                config.set(path + "x", loc.getX());
                config.set(path + "y", loc.getY());
                config.set(path + "z", loc.getZ());
                config.set(path + "yaw", (double) loc.getYaw());
                config.set(path + "pitch", (double) loc.getPitch());
                ConfigAPI.getInstance().saveConfig("npc");
                return true;
            }
        }
        return false;
    }

    /**
     * Retorna se existe um NPC com o id dado no config.
     */
    public boolean hasNpcId(String id) {
        FileConfiguration config = getConfig();
        List<?> npcs = config.getList("npcs");
        if (npcs == null) return false;
        for (int i = 0; i < npcs.size(); i++) {
            if (id.equals(config.getString("npcs." + i + ".id"))) return true;
        }
        return false;
    }

    /**
     * Lista os ids dos NPCs configurados.
     */
    public List<String> getNpcIds() {
        List<String> ids = new ArrayList<>();
        FileConfiguration config = getConfig();
        List<?> npcs = config.getList("npcs");
        if (npcs == null) return ids;
        for (int i = 0; i < npcs.size(); i++) {
            String id = config.getString("npcs." + i + ".id");
            if (id != null && !id.isEmpty()) ids.add(id);
        }
        return ids;
    }

    /**
     * Executa o comando configurado para right_click_command de um NPC.
     * Se o comando for "mode <id>", coloca o jogador na fila daquele modo (não executa comando no servidor).
     */
    public void runNpcCommand(Player player, String command) {
        if (player == null || command == null || command.isEmpty()) return;
        String cmd = command.trim().replace("%player%", player.getName()).replace("{player}", player.getName());
        if (cmd.startsWith("/")) cmd = cmd.substring(1).trim();

        if (cmd.toLowerCase().startsWith("mode ")) {
            String modeId = cmd.substring(5).trim();
            if (modeId.isEmpty()) return;
            GameModeQueueManager.getInstance().joinMode(player, modeId);
            String prettyName = ChatColor.translateAlternateColorCodes('&', getModeDisplayName(modeId));
            player.sendMessage(ChatColor.GREEN + "Você entrou na fila: " + prettyName);
            return;
        }

        player.performCommand(cmd);
    }

    private String getModeDisplayName(String modeId) {
        for (NpcEntry entry : getNpcs()) {
            if (entry.getId().equalsIgnoreCase(modeId)) return entry.getHologramTitle();
        }
        return modeId;
    }
}
