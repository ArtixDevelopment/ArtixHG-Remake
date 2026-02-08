package artix.artixhg.integration;

import artix.artixhg.manager.GameModeQueueManager;
import artix.artixhg.manager.HologramManager;
import artix.artixhg.manager.LobbyManager;
import artix.artixhg.manager.NpcManager;
import artix.artixhg.manager.NpcManager.NpcEntry;
import net.citizensnpcs.api.CitizensAPI;
import net.citizensnpcs.api.npc.NPC;
import net.citizensnpcs.api.npc.NPCRegistry;
import net.citizensnpcs.trait.SkinTrait;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Spawna NPCs no estilo Citizens (aparência de jogador) apenas no LOBBY.
 * Só ativo quando Citizens está instalado, npc.enabled=true e lobby.enabled=true.
 */
public class CitizensNpcIntegration implements Listener {
    private static final Map<Integer, String> npcIdToCommand = new HashMap<>();
    private static final Map<String, NPC> ourIdToNpc = new HashMap<>();
    private static boolean loaded = false;

    public static boolean isLoaded() {
        return loaded;
    }

    /**
     * Inicializa NPCs apenas quando o lobby está ativo (NPCs só aparecem no lobby).
     */
    public static void init(Plugin plugin) {
        if (loaded) return;
        if (Bukkit.getPluginManager().getPlugin("Citizens") == null) {
            plugin.getLogger().info("Citizens não encontrado. NPCs desativados.");
            return;
        }
        if (!NpcManager.getInstance().isEnabled()) return;
        if (!LobbyManager.getInstance().isEnabled()) {
            plugin.getLogger().info("Lobby desativado. NPCs só aparecem com lobby ativo.");
            return;
        }

        try {
            NPCRegistry registry = CitizensAPI.getNPCRegistry();
            List<NpcEntry> entries = NpcManager.getInstance().getNpcs();
            for (NpcEntry entry : entries) {
                if (!"PLAYER".equalsIgnoreCase(entry.getEntityType())) continue;

                World world = Bukkit.getWorld(entry.getWorldName());
                if (world == null) world = Bukkit.getWorlds().isEmpty() ? null : Bukkit.getWorlds().get(0);
                if (world == null) continue;

                Location loc = entry.toLocation(world);
                if (loc == null) continue;

                String name = ChatColor.translateAlternateColorCodes('&', entry.getDisplayName());
                if (name.length() > 16) name = name.substring(0, 16);

                NPC npc = registry.createNPC(EntityType.PLAYER, name);
                npc.spawn(loc);

                if (entry.getSkinOwner() != null && !entry.getSkinOwner().isEmpty()) {
                    try {
                        SkinTrait skin = npc.getOrAddTrait(SkinTrait.class);
                        skin.setSkinName(entry.getSkinOwner());
                    } catch (Throwable t) {
                        plugin.getLogger().warning("Skin do NPC " + entry.getId() + ": " + t.getMessage());
                    }
                }

                npc.setProtected(true);
                npcIdToCommand.put(npc.getId(), entry.getRightClickCommand());
                ourIdToNpc.put(entry.getId(), npc);

                String hologramId = "npc_mode_" + entry.getId();
                HologramManager.getInstance().deleteHologram(hologramId);
                Location hLoc = loc.clone().add(0, 2.5, 0);
                List<String> hLines = Arrays.asList(entry.getHologramTitle(), "&e0 jogando");
                HologramManager.getInstance().createHologram(hologramId, hLoc, hLines);
            }
            Bukkit.getPluginManager().registerEvents(new CitizensNpcIntegration(), plugin);
            startHologramUpdateTask(plugin);
            loaded = true;
            plugin.getLogger().info("NPCs (Citizens) no lobby carregados: " + ourIdToNpc.size());
        } catch (Throwable t) {
            plugin.getLogger().warning("Erro ao carregar NPCs Citizens: " + t.getMessage());
        }
    }

    /**
     * Atualiza a posição de um NPC já spawnado (após /hgadmin npc set).
     * Também move o holograma acima do NPC.
     */
    public static void updateNpcLocation(String ourId, Location loc) {
        if (loc == null || loc.getWorld() == null) return;
        NPC npc = ourIdToNpc.get(ourId);
        if (npc != null && npc.isSpawned()) {
            npc.teleport(loc, org.bukkit.event.player.PlayerTeleportEvent.TeleportCause.PLUGIN);
        }
        String hologramId = "npc_mode_" + ourId;
        HologramManager.Hologram h = HologramManager.getInstance().getHologram(hologramId);
        if (h != null) {
            h.getLocation().setWorld(loc.getWorld());
            h.getLocation().setX(loc.getX());
            h.getLocation().setY(loc.getY() + 2.5);
            h.getLocation().setZ(loc.getZ());
            HologramManager.getInstance().updateHologram(hologramId);
        }
    }

    private static void startHologramUpdateTask(Plugin plugin) {
        Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (!loaded) return;
            GameModeQueueManager q = GameModeQueueManager.getInstance();
            for (NpcEntry entry : NpcManager.getInstance().getNpcs()) {
                if (!"PLAYER".equalsIgnoreCase(entry.getEntityType())) continue;
                String hologramId = "npc_mode_" + entry.getId();
                int count = q.getPlayersInModeCount(entry.getId());
                String line2 = "&e" + count + " jogando";
                List<String> lines = Arrays.asList(entry.getHologramTitle(), line2);
                HologramManager.Hologram h = HologramManager.getInstance().getHologram(hologramId);
                if (h != null) {
                    h.setLines(lines);
                    HologramManager.getInstance().updateHologram(hologramId);
                }
            }
        }, 80L, 80L);
    }

    @EventHandler
    public void onNpcRightClick(net.citizensnpcs.api.event.NPCRightClickEvent event) {
        String command = npcIdToCommand.get(event.getNPC().getId());
        if (command != null && !command.isEmpty()) {
            Player player = event.getClicker();
            NpcManager.getInstance().runNpcCommand(player, command);
        }
    }
}
