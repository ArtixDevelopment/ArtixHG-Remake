package artix.artixhg.manager;

import artix.artixhg.api.ConfigAPI;
import artix.artixhg.api.StatsAPI;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Clãs/Guildas: criar, convidar, entrar, sair, banco compartilhado.
 */
public class ClanManager {
    private static final ClanManager instance = new ClanManager();
    public static final String PERM_CREATE = "artixhg.clan.create";
    public static final int MAX_MEMBERS = 10;
    public static final int MAX_TAG_LENGTH = 5;
    public static final int MIN_TAG_LENGTH = 2;

    private final Map<String, Clan> clansByName = new ConcurrentHashMap<>();
    private final Map<String, Clan> clansByTag = new ConcurrentHashMap<>();
    private final Map<UUID, String> pendingInvites = new ConcurrentHashMap<>();

    public static ClanManager getInstance() {
        return instance;
    }

    private ClanManager() {
    }

    private FileConfiguration getConfig() {
        FileConfiguration c = ConfigAPI.getInstance().getConfig("clans");
        if (c == null) {
            ConfigAPI.getInstance().loadConfig("clans");
            c = ConfigAPI.getInstance().getConfig("clans");
        }
        return c;
    }

    public void load() {
        clansByName.clear();
        clansByTag.clear();
        FileConfiguration config = getConfig();
        if (config == null || !config.contains("clans")) return;
        for (String key : config.getConfigurationSection("clans").getKeys(false)) {
            String path = "clans." + key;
            String tag = config.getString(path + ".tag", key).toUpperCase();
            String name = config.getString(path + ".name", key);
            UUID owner = parseUUID(config.getString(path + ".owner"));
            List<UUID> members = new ArrayList<>();
            if (config.contains(path + ".members")) {
                for (String s : config.getStringList(path + ".members")) {
                    UUID u = parseUUID(s);
                    if (u != null) members.add(u);
                }
                if (owner != null && !members.contains(owner)) members.add(0, owner);
            }
            int bank = config.getInt(path + ".bank", 0);
            Clan clan = new Clan(tag, name, owner, members, bank);
            clansByName.put(name.toLowerCase(), clan);
            clansByTag.put(tag.toUpperCase(), clan);
        }
    }

    private static UUID parseUUID(String s) {
        if (s == null || s.isEmpty()) return null;
        try {
            return UUID.fromString(s);
        } catch (Exception e) {
            return null;
        }
    }

    private void saveClan(Clan clan) {
        FileConfiguration config = getConfig();
        if (config == null) return;
        String path = "clans." + clan.getName().toLowerCase().replace(" ", "_");
        config.set(path + ".tag", clan.getTag());
        config.set(path + ".name", clan.getName());
        config.set(path + ".owner", clan.getOwner() != null ? clan.getOwner().toString() : "");
        List<String> list = new ArrayList<>();
        for (UUID u : clan.getMembers()) {
            if (u != null) list.add(u.toString());
        }
        config.set(path + ".members", list);
        config.set(path + ".bank", clan.getBank());
        ConfigAPI.getInstance().save("clans", config);
    }

    private void removeClanFromConfig(Clan clan) {
        FileConfiguration config = getConfig();
        if (config == null) return;
        config.set("clans." + clan.getName().toLowerCase().replace(" ", "_"), null);
        ConfigAPI.getInstance().save("clans", config);
    }

    public Clan getClan(Player player) {
        if (player == null) return null;
        for (Clan c : clansByName.values()) {
            if (c.getMembers().contains(player.getUniqueId())) return c;
        }
        return null;
    }

    public Clan getClanByTag(String tag) {
        return tag == null ? null : clansByTag.get(tag.toUpperCase());
    }

    public Clan getClanByName(String name) {
        return name == null ? null : clansByName.get(name.toLowerCase());
    }

    /** Cria clã. Retorna mensagem de erro ou null se sucesso. */
    public String create(Player owner, String tag, String name) {
        if (owner == null || tag == null || name == null) return "§cDados inválidos.";
        if (!owner.hasPermission(PERM_CREATE)) return "§cSem permissão para criar clã.";
        if (getClan(owner) != null) return "§cVocê já está em um clã.";
        tag = tag.toUpperCase().replace(" ", "");
        if (tag.length() < MIN_TAG_LENGTH || tag.length() > MAX_TAG_LENGTH) return "§cTag deve ter entre " + MIN_TAG_LENGTH + " e " + MAX_TAG_LENGTH + " caracteres.";
        if (getClanByTag(tag) != null) return "§cTag já em uso.";
        name = name.trim();
        if (name.length() < 2) return "§cNome do clã muito curto.";
        if (getClanByName(name) != null) return "§cNome já em uso.";
        Clan clan = new Clan(tag, name, owner.getUniqueId(), new ArrayList<>(Collections.singletonList(owner.getUniqueId())), 0);
        clansByName.put(name.toLowerCase(), clan);
        clansByTag.put(tag, clan);
        saveClan(clan);
        return null;
    }

    /** Convida jogador. Retorna mensagem de erro ou null. */
    public String invite(Player inviter, Player target) {
        if (inviter == null || target == null) return "§cJogador inválido.";
        Clan clan = getClan(inviter);
        if (clan == null) return "§cVocê não está em um clã.";
        if (!clan.getOwner().equals(inviter.getUniqueId())) return "§cApenas o líder pode convidar.";
        if (clan.getMembers().size() >= MAX_MEMBERS) return "§cClã cheio.";
        if (getClan(target) != null) return "§cJogador já está em um clã.";
        pendingInvites.put(target.getUniqueId(), clan.getTag());
        return null;
    }

    /** Aceita convite. Retorna mensagem de erro ou null. */
    public String accept(Player player) {
        if (player == null) return "§cInválido.";
        String tag = pendingInvites.remove(player.getUniqueId());
        if (tag == null) return "§cVocê não tem convite pendente.";
        Clan clan = getClanByTag(tag);
        if (clan == null) return "§cClã não existe mais.";
        if (clan.getMembers().size() >= MAX_MEMBERS) return "§cClã está cheio.";
        if (getClan(player) != null) return "§cVocê já está em um clã.";
        clan.addMember(player.getUniqueId());
        saveClan(clan);
        return null;
    }

    public String leave(Player player) {
        if (player == null) return "§cInválido.";
        Clan clan = getClan(player);
        if (clan == null) return "§cVocê não está em um clã.";
        if (clan.getOwner().equals(player.getUniqueId())) return "§cLíder use §e/hg clan disband §cpara dissolver o clã.";
        clan.removeMember(player.getUniqueId());
        saveClan(clan);
        return null;
    }

    public String disband(Player owner) {
        if (owner == null) return "§cInválido.";
        Clan clan = getClan(owner);
        if (clan == null) return "§cVocê não está em um clã.";
        if (!clan.getOwner().equals(owner.getUniqueId())) return "§cApenas o líder pode dissolver.";
        clansByName.remove(clan.getName().toLowerCase());
        clansByTag.remove(clan.getTag());
        removeClanFromConfig(clan);
        return null;
    }

    public int getBank(Clan clan) {
        return clan == null ? 0 : clan.getBank();
    }

    /** Deposita moedas no banco do clã. Retorna mensagem de erro ou null. */
    public String deposit(Player player, int amount) {
        if (player == null || amount <= 0) return "§cValor inválido.";
        Clan clan = getClan(player);
        if (clan == null) return "§cVocê não está em um clã.";
        int coins = StatsAPI.getInstance().getCoins(player);
        if (coins < amount) return "§cVocê não tem " + amount + " coins.";
        StatsAPI.getInstance().removeCoins(player, amount);
        clan.addBank(amount);
        saveClan(clan);
        return null;
    }

    public boolean hasPendingInvite(Player player) {
        return player != null && pendingInvites.containsKey(player.getUniqueId());
    }

    public static class Clan {
        private final String tag;
        private String name;
        private UUID owner;
        private final List<UUID> members;
        private int bank;

        public Clan(String tag, String name, UUID owner, List<UUID> members, int bank) {
            this.tag = tag;
            this.name = name;
            this.owner = owner;
            this.members = members != null ? new ArrayList<>(members) : new ArrayList<>();
            this.bank = Math.max(0, bank);
        }

        public String getTag() { return tag; }
        public String getName() { return name; }
        public UUID getOwner() { return owner; }
        public List<UUID> getMembers() { return new ArrayList<>(members); }
        public int getBank() { return bank; }

        public void addMember(UUID uuid) {
            if (uuid != null && !members.contains(uuid)) members.add(uuid);
        }

        public void removeMember(UUID uuid) {
            members.remove(uuid);
            if (owner != null && owner.equals(uuid) && !members.isEmpty()) {
                owner = members.get(0);
            }
        }

        public void addBank(int amount) {
            if (amount > 0) bank += amount;
        }
    }
}
