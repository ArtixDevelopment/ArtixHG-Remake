package artix.artixhg.manager;

import artix.artixhg.api.ConfigAPI;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Partidas privadas: criar sala com senha opcional, convidar jogadores,
 * iniciar partida apenas com os membros da sala.
 */
public class PrivateRoomManager {
    private static final PrivateRoomManager instance = new PrivateRoomManager();

    /** Owner UUID -> room data */
    private final Map<UUID, PrivateRoom> rooms = new ConcurrentHashMap<>();
    /** Player UUID -> owner UUID (quando está em alguma sala privada) */
    private final Map<UUID, UUID> playerToRoom = new ConcurrentHashMap<>();

    public static PrivateRoomManager getInstance() {
        return instance;
    }

    private PrivateRoomManager() {
    }

    public static class PrivateRoom {
        private final UUID owner;
        private String password;
        private final Set<UUID> members = new HashSet<>();

        public PrivateRoom(UUID owner) {
            this.owner = owner;
            this.members.add(owner);
        }

        public UUID getOwner() { return owner; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public Set<UUID> getMembers() { return new HashSet<>(members); }
        public void addMember(UUID uuid) { members.add(uuid); }
        public void removeMember(UUID uuid) { members.remove(uuid); }
        public boolean hasMember(UUID uuid) { return members.contains(uuid); }
    }

    /**
     * Cria uma sala privada. O criador vira dono e único membro.
     */
    public PrivateRoom createRoom(Player owner) {
        if (owner == null) return null;
        leaveRoom(owner);
        PrivateRoom room = new PrivateRoom(owner.getUniqueId());
        rooms.put(owner.getUniqueId(), room);
        playerToRoom.put(owner.getUniqueId(), owner.getUniqueId());
        return room;
    }

    /**
     * Define senha da sala (null ou vazia = sem senha).
     */
    public boolean setPassword(Player owner, String password) {
        if (owner == null) return false;
        PrivateRoom room = rooms.get(owner.getUniqueId());
        if (room == null) return false;
        room.setPassword(password == null || password.isEmpty() ? null : password);
        return true;
    }

    /**
     * Convida um jogador para a sala (ele precisa usar /hg private join para entrar).
     */
    public boolean invite(Player owner, Player target) {
        if (owner == null || target == null) return false;
        PrivateRoom room = rooms.get(owner.getUniqueId());
        if (room == null) return false;
        room.addMember(target.getUniqueId());
        return true;
    }

    /**
     * Jogador entra na sala do dono. Se a sala tiver senha, deve coincidir.
     */
    public boolean joinRoom(Player player, String ownerName, String password) {
        if (player == null || ownerName == null) return false;
        Player owner = Bukkit.getPlayerExact(ownerName);
        if (owner == null || !owner.isOnline()) return false;
        PrivateRoom room = rooms.get(owner.getUniqueId());
        if (room == null) return false;
        if (room.getPassword() != null && !room.getPassword().equals(password)) return false;
        leaveRoom(player);
        room.addMember(player.getUniqueId());
        playerToRoom.put(player.getUniqueId(), owner.getUniqueId());
        return true;
    }

    /**
     * Sai da sala privada (se estiver em alguma).
     */
    public void leaveRoom(Player player) {
        if (player == null) return;
        UUID ownerUuid = playerToRoom.remove(player.getUniqueId());
        if (ownerUuid == null) return;
        PrivateRoom room = rooms.get(ownerUuid);
        if (room != null) {
            room.removeMember(player.getUniqueId());
            if (room.getOwner().equals(player.getUniqueId())) {
                for (UUID m : room.getMembers()) {
                    playerToRoom.remove(m);
                    Player p = Bukkit.getPlayer(m);
                    if (p != null && p.isOnline()) p.sendMessage(org.bukkit.ChatColor.RED + "A sala privada foi encerrada.");
                }
                rooms.remove(ownerUuid);
            }
        }
    }

    /**
     * Retorna a sala da qual o jogador faz parte (null se não está em nenhuma).
     */
    public PrivateRoom getPlayerRoom(Player player) {
        if (player == null) return null;
        UUID ownerUuid = playerToRoom.get(player.getUniqueId());
        return ownerUuid != null ? rooms.get(ownerUuid) : null;
    }

    /**
     * Retorna a sala do dono (null se não existe).
     */
    public PrivateRoom getRoom(Player owner) {
        if (owner == null) return null;
        return rooms.get(owner.getUniqueId());
    }

    /**
     * Retorna lista de jogadores online que são membros da sala do dono.
     */
    public List<Player> getMembersOnline(Player owner) {
        PrivateRoom room = getRoom(owner);
        if (room == null) return Collections.emptyList();
        List<Player> list = new ArrayList<>();
        for (UUID uuid : room.getMembers()) {
            Player p = Bukkit.getPlayer(uuid);
            if (p != null && p.isOnline()) list.add(p);
        }
        return list;
    }

    /**
     * Encerra a sala (dono). Todos os membros saem.
     */
    public void disbandRoom(Player owner) {
        if (owner == null) return;
        PrivateRoom room = rooms.get(owner.getUniqueId());
        if (room != null) {
            for (UUID uuid : room.getMembers()) {
                playerToRoom.remove(uuid);
            }
            rooms.remove(owner.getUniqueId());
        }
    }
}
