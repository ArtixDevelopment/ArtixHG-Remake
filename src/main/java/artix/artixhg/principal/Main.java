package artix.artixhg.principal;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import artix.artixhg.anymore.FOP;
import artix.artixhg.api.ConfigAPI;
import artix.artixhg.api.MessagesAPI;
import artix.artixhg.api.MysqlAPI;
import artix.artixhg.cmds.allatorycmds.*;
import artix.artixhg.cmds.allatorycmds.cmdMiniartix;
import artix.artixhg.cmds.kitcmds.cmdForcekit;
import artix.artixhg.cmds.kitcmds.cmdGiveitem;
import artix.artixhg.cmds.kitcmds.cmdKit;
import artix.artixhg.cmds.kitcmds.cmdKit2;
import artix.artixhg.cmds.kitcmds.cmdSKit;
import artix.artixhg.cmds.kitcmds.cmdTogglekit;
import artix.artixhg.cmds.servercmds.cmdArena;
import artix.artixhg.cmds.servercmds.cmdCleardrops;
import artix.artixhg.cmds.servercmds.cmdDano;
import artix.artixhg.cmds.servercmds.cmdDesistir;
import artix.artixhg.cmds.servercmds.cmdFake;
import artix.artixhg.cmds.servercmds.cmdFinalbattle;
import artix.artixhg.cmds.servercmds.cmdForcefeast;
import artix.artixhg.cmds.servercmds.cmdPickup;
import artix.artixhg.cmds.servercmds.cmdPvP;
import artix.artixhg.cmds.servercmds.cmdSetip;
import artix.artixhg.cmds.servercmds.cmdSpect;
import artix.artixhg.cmds.staffcmds.cmdAdmin;
import artix.artixhg.cmds.staffcmds.cmdBug;
import artix.artixhg.cmds.staffcmds.cmdBuild;
import artix.artixhg.cmds.staffcmds.cmdCoins;
import artix.artixhg.cmds.staffcmds.cmdEvento;
import artix.artixhg.cmds.staffcmds.cmdGm;
import artix.artixhg.cmds.staffcmds.cmdInvsee;
import artix.artixhg.cmds.staffcmds.cmdKitready;
import artix.artixhg.cmds.staffcmds.cmdPrision;
import artix.artixhg.cmds.staffcmds.cmdSc;
import artix.artixhg.cmds.staffcmds.cmdStart;
import artix.artixhg.cmds.staffcmds.cmdTempo;
import artix.artixhg.cmds.staffcmds.cmdTp;
import artix.artixhg.inventorys.InventoryKit;
import artix.artixhg.inventorys.InventoryKit2;
import artix.artixhg.kits.AchillesAndAnchorKit;
import artix.artixhg.kits.ArcherAndBoxerKit;
import artix.artixhg.kits.CultivatorAndCopyCatKit;
import artix.artixhg.kits.DemomanAndForgerKit;
import artix.artixhg.kits.DeshfireAndSonicKit;
import artix.artixhg.kits.FiremanAndFisherman;
import artix.artixhg.kits.FlashAndBlinkKit;
import artix.artixhg.kits.GladiatorKit;
import artix.artixhg.kits.HulkAndMonkKit;
import artix.artixhg.kits.KangarooKit;
import artix.artixhg.kits.LauncherAndGrapplerKit;
import artix.artixhg.kits.LumberjackAndEndermageKit;
import artix.artixhg.kits.MadmanAndNinjaKit;
import artix.artixhg.kits.MagmaAndMinerKit;
import artix.artixhg.kits.PhantomAndStomperKit;
import artix.artixhg.kits.PoseidonAndVikingKit;
import artix.artixhg.kits.SpecialistAndSnailKit;
import artix.artixhg.kits.SurpriseAndWormKit;
import artix.artixhg.kits.TimelordAndReaperKit;
import artix.artixhg.kits.VacuumAndTankKit;
import artix.artixhg.kits.ViperAndThorKit;
import artix.artixhg.kits.WeakhandAndAjninKit;
import artix.artixhg.listeners.BordaListeners;
import artix.artixhg.listeners.NoDropKitItems;
import artix.artixhg.listeners.SpectatorListeners;
import artix.artixhg.listeners.timelisteners.EndListeners;
import artix.artixhg.listeners.timelisteners.GameListeners;
import artix.artixhg.listeners.timelisteners.InvincibilityListeners;
import artix.artixhg.listeners.timelisteners.StartingListeners;
import artix.artixhg.manager.Manager;
import artix.artixhg.utils.SecondsEvent;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

public class Main extends JavaPlugin {
    private static Main main;
    public static String prefix;
    public static StateEnum state;
    public HashMap<Player, String> tag = new HashMap<>();
    public ArrayList<Player> Quit = new ArrayList<>();
    private FileConfiguration config;
    public MysqlAPI mysql = null;
    public boolean chat = true;
    public boolean kit = true;
    public boolean kit2 = true;
    public boolean dano = true;
    public boolean build = true;
    public boolean pickup = true;
    public boolean evento = false;
    public boolean buycraft = false;
    public boolean manutencao = false;
    private boolean duoKit;
    public int IP = 1;
    public Plugin plugin;
    public static String SITE = "";
    public static ArrayList<Player> hasScore = new ArrayList<>();

    public void onLoad() {
        File worldDir = new File("world");
        if (worldDir.exists() && worldDir.isDirectory()) {
            try {
                Manager.getInstance().deleteFile(worldDir);
            } catch (Exception e) {
                getLogger().warning("Failed to delete world directory: " + e.getMessage());
            }
        }
    }

    public void onEnable() {
        main = this;
        this.plugin = this;
        
        try {
            this.saveDefaultConfig();
            this.config = this.getConfig();
            loadSettings();
            
            ConfigAPI.getInstance().setup();
            MessagesAPI.getInstance().setup();
            
            World world = Bukkit.getWorlds().isEmpty() ? null : Bukkit.getWorlds().get(0);
            if (world != null) {
                List<Entity> entities = new ArrayList<>(world.getEntities());
                for (Entity entity : entities) {
                    if (entity instanceof Item) {
                        entity.remove();
                    }
                }
            }
            
            Manager.getInstance().setupConfigs();
            Manager.getInstance().startingTime();
            registerCmds();
            registerEvents();
            Manager.getInstance().initialiseRecipes();
            Manager.getInstance().initialiseAutobroadcast();
            Bukkit.getMessenger().registerOutgoingPluginChannel(this, "BungeeCord");
            
            getLogger().info("ArtixHG has been enabled successfully!");
        } catch (Exception e) {
            getLogger().severe("Failed to enable plugin: " + e.getMessage());
            e.printStackTrace();
            Bukkit.getPluginManager().disablePlugin(this);
        }
    }

    public void onDisable() {
        try {
            List<Player> players = new ArrayList<>(Bukkit.getOnlinePlayers());
            String message = MessagesAPI.getInstance().getMessage("general.server-closing", false);
            for (Player player : players) {
                if (player != null && player.isOnline()) {
                    player.kickPlayer(message);
                }
            }
        } catch (Exception e) {
            getLogger().warning("Error during shutdown: " + e.getMessage());
        }
    }

    private void loadSettings() {
        FileConfiguration cfg = getConfig();
        prefix = cfg.getString("settings.prefix", "&bArtix&fHG");
        SITE = cfg.getString("settings.site", "");
        IP = cfg.getInt("settings.ip", 1);
        duoKit = cfg.getBoolean("settings.duo-kit", true);
        chat = cfg.getBoolean("settings.chat-enabled", true);
        kit = cfg.getBoolean("settings.kit-enabled", true);
        kit2 = cfg.getBoolean("settings.kit2-enabled", true);
        dano = cfg.getBoolean("settings.damage-enabled", true);
        build = cfg.getBoolean("settings.build-enabled", true);
        pickup = cfg.getBoolean("settings.pickup-enabled", true);
        evento = cfg.getBoolean("settings.event-enabled", false);
        buycraft = cfg.getBoolean("settings.buycraft-enabled", false);
        manutencao = cfg.getBoolean("settings.maintenance", false);
        state = StateEnum.STARTING;
    }

    public void reloadConfigs() {
        reloadConfig();
        loadSettings();
        ConfigAPI.getInstance().reloadAll();
        MessagesAPI.getInstance().reload();
    }

    public static Main getPlugin() {
        return main;
    }

    public boolean duoKit() {
        return this.duoKit;
    }

    public FileConfiguration config() {
        return this.config;
    }

    private void registerCmds() {
        registerCommand("finalbattle", new cmdFinalbattle());
        registerCommand("miniartix", new cmdMiniartix());
        registerCommand("forcefeast", new cmdForcefeast());
        registerCommand("cleardrops", new cmdCleardrops());
        registerCommand("forcekitall", new cmdForcekit());
        registerCommand("giveitemkit", new cmdGiveitem());
        registerCommand("togglekit", new cmdTogglekit());
        registerCommand("createarena", new cmdArena());
        registerCommand("forcekit", new cmdForcekit());
        registerCommand("desistir", new cmdDesistir());
        registerCommand("kitready", new cmdKitready());
        registerCommand("prision", new cmdPrision());
        registerCommand("iniciar", new cmdStart());
        registerCommand("report", new cmdReport());
        registerCommand("invsee", new cmdInvsee());
        registerCommand("pickup", new cmdPickup());
        registerCommand("reportbug", new cmdBug());
        registerCommand("evento", new cmdEvento());
        registerCommand("status", new cmdStats());
        registerCommand("build", new cmdBuild());
        registerCommand("admin", new cmdAdmin());
        registerCommand("coins", new cmdCoins());
        registerCommand("feast", new cmdFeast());
        registerCommand("specs", new cmdSpect());
        registerCommand("setip", new cmdSetip());
        registerCommand("score", new cmdScore());
        registerCommand("tempo", new cmdTempo());
        registerCommand("tfake", new cmdFake());
        registerCommand("tell", new cmdTell());
        registerCommand("fake", new cmdFake());
        registerCommand("rank", new cmdRank());
        registerCommand("dano", new cmdDano());
        registerCommand("loja", new cmdLoja());
        registerCommand("info", new cmdInfo());
        registerCommand("kit2", new cmdKit2());
        registerCommand("ping", new cmdPing());
        registerCommand("skit", new cmdSKit());
        registerCommand("tphere", new cmdTp());
        registerCommand("tpall", new cmdTp());
        registerCommand("kit", new cmdKit());
        registerCommand("pvp", new cmdPvP());
        registerCommand("fly", new cmdFly());
        registerCommand("r", new cmdTell());
        registerCommand("ir", new cmdIr());
        registerCommand("sc", new cmdSc());
        registerCommand("tp", new cmdTp());
        registerCommand("gm", new cmdGm());
    }

    private void registerCommand(String name, org.bukkit.command.CommandExecutor executor) {
        org.bukkit.command.PluginCommand command = getCommand(name);
        if (command != null) {
            command.setExecutor(executor);
        } else {
            getLogger().warning("Command '" + name + "' not found in plugin.yml!");
        }
    }

    public void registerHabilitys() {
        Bukkit.getPluginManager().registerEvents(new LumberjackAndEndermageKit(), this);
        Bukkit.getPluginManager().registerEvents(new KangarooKit(), this);
        Bukkit.getPluginManager().registerEvents(new CultivatorAndCopyCatKit(), this);
        Bukkit.getPluginManager().registerEvents(new LauncherAndGrapplerKit(), this);
        Bukkit.getPluginManager().registerEvents(new SpecialistAndSnailKit(), this);
        Bukkit.getPluginManager().registerEvents(new PoseidonAndVikingKit(), this);
        Bukkit.getPluginManager().registerEvents(new AchillesAndAnchorKit(), this);
        Bukkit.getPluginManager().registerEvents(new TimelordAndReaperKit(), this);
        Bukkit.getPluginManager().registerEvents(new PhantomAndStomperKit(), this);
        Bukkit.getPluginManager().registerEvents(new DeshfireAndSonicKit(), this);
        Bukkit.getPluginManager().registerEvents(new WeakhandAndAjninKit(), this);
        Bukkit.getPluginManager().registerEvents(new FiremanAndFisherman(), this);
        Bukkit.getPluginManager().registerEvents(new DemomanAndForgerKit(), this);
        Bukkit.getPluginManager().registerEvents(new SurpriseAndWormKit(), this);
        Bukkit.getPluginManager().registerEvents(new MadmanAndNinjaKit(), this);
        Bukkit.getPluginManager().registerEvents(new ArcherAndBoxerKit(), this);
        Bukkit.getPluginManager().registerEvents(new FlashAndBlinkKit(), this);
        Bukkit.getPluginManager().registerEvents(new VacuumAndTankKit(), this);
        Bukkit.getPluginManager().registerEvents(new MagmaAndMinerKit(), this);
        Bukkit.getPluginManager().registerEvents(new ViperAndThorKit(), this);
        Bukkit.getPluginManager().registerEvents(new HulkAndMonkKit(), this);
        Bukkit.getPluginManager().registerEvents(new GladiatorKit(), this);
        
        int interval = getConfig().getInt("performance.seconds-event-interval", 200);
        new BukkitRunnable() {
            public void run() {
                Bukkit.getPluginManager().callEvent(new SecondsEvent());
            }
        }.runTaskTimer(this, 0L, interval);
    }

    public void registerEvents() {
        Bukkit.getPluginManager().registerEvents(new InvincibilityListeners(), this);
        Bukkit.getPluginManager().registerEvents(new SpectatorListeners(), this);
        Bukkit.getPluginManager().registerEvents(new StartingListeners(), this);
        Bukkit.getPluginManager().registerEvents(new BordaListeners(), this);
        Bukkit.getPluginManager().registerEvents(new NoDropKitItems(), this);
        Bukkit.getPluginManager().registerEvents(new GameListeners(), this);
        Bukkit.getPluginManager().registerEvents(new cmdPickup(), this);
        Bukkit.getPluginManager().registerEvents(new InventoryKit2(), this);
        Bukkit.getPluginManager().registerEvents(new InventoryKit(), this);
        Bukkit.getPluginManager().registerEvents(new EndListeners(), this);
        Bukkit.getPluginManager().registerEvents(new cmdAdmin(), this);
        Bukkit.getPluginManager().registerEvents(new cmdBuild(), this);
        Bukkit.getPluginManager().registerEvents(new cmdDano(), this);
        Bukkit.getPluginManager().registerEvents(new FOP(), this);
    }
}
