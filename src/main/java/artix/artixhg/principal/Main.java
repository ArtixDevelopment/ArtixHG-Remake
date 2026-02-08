package artix.artixhg.principal;

import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import artix.artixhg.api.ConfigAPI;
import artix.artixhg.api.MessagesAPI;
import artix.artixhg.api.MysqlAPI;
import artix.artixhg.cmds.allatorycmds.*;
import artix.artixhg.cmds.allatorycmds.cmdHG;
import artix.artixhg.cmds.allatorycmds.cmdHistory;
import artix.artixhg.cmds.allatorycmds.cmdMiniartix;
import artix.artixhg.cmds.allatorycmds.cmdTell;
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
import artix.artixhg.cmds.servercmds.cmdArenaConfig;
import artix.artixhg.cmds.servercmds.cmdManutence;
import artix.artixhg.cmds.servercmds.cmdSetip;
import artix.artixhg.cmds.servercmds.cmdSpect;
import artix.artixhg.cmds.staffcmds.cmdAdmin;
import artix.artixhg.cmds.staffcmds.cmdBug;
import artix.artixhg.cmds.staffcmds.cmdBuild;
import artix.artixhg.cmds.staffcmds.cmdCoins;
import artix.artixhg.cmds.staffcmds.cmdEvento;
import artix.artixhg.cmds.staffcmds.cmdInvsee;
import artix.artixhg.cmds.staffcmds.cmdKitready;
import artix.artixhg.cmds.staffcmds.cmdPrision;
import artix.artixhg.cmds.staffcmds.cmdStart;
import artix.artixhg.cmds.staffcmds.cmdHGAdmin;
import artix.artixhg.cmds.staffcmds.cmdTempo;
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
import artix.artixhg.utils.CommandArg;
import artix.artixhg.utils.SecondsEvent;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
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
        
        printStartupMessage();
        
        try {
            File configFile = new File(getDataFolder(), "config.yml");
            if (!configFile.exists()) {
                this.saveDefaultConfig();
            } else {
                this.reloadConfig();
            }
            this.config = this.getConfig();
            getLogger().info(" [DEBUG] Config carregado.");
        } catch (Exception e) {
            getLogger().warning("Failed to save default config: " + e.getMessage());
        }
        
        getLogger().info(" [INFO] Verificando integridade dos arquivos...");
        if (!validateFiles()) {
            getLogger().severe(ChatColor.RED + "================================================================" + ChatColor.RESET);
            getLogger().severe(ChatColor.RED + " ERRO CRITICO: Arquivos corrompidos ou ausentes detectados!" + ChatColor.RESET);
            getLogger().severe(ChatColor.RED + " O plugin sera desabilitado para evitar problemas." + ChatColor.RESET);
            getLogger().severe(ChatColor.RED + "================================================================" + ChatColor.RESET);
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }
        getLogger().info(ChatColor.GREEN + " [OK] Todos os arquivos verificados com sucesso!" + ChatColor.RESET);
        
        getLogger().info(" [INFO] Executando verificacoes de seguranca...");
        artix.artixhg.security.SecurityManager security = artix.artixhg.security.SecurityManager.getInstance();
        
        if (!security.performSecurityChecks()) {
            getLogger().severe(ChatColor.RED + "================================================================" + ChatColor.RESET);
            getLogger().severe(ChatColor.RED + " ERRO DE SEGURANCA: Violacao de integridade detectada!" + ChatColor.RESET);
            getLogger().severe(ChatColor.RED + " O plugin sera desabilitado por motivos de seguranca." + ChatColor.RESET);
            getLogger().severe(ChatColor.RED + "================================================================" + ChatColor.RESET);
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }
        
        getLogger().info(ChatColor.GREEN + " [OK] Todas as verificacoes de seguranca passaram!" + ChatColor.RESET);
        
        try {
            loadSettings();
            
            ConfigAPI.getInstance().setup();
            MessagesAPI.getInstance().setup();

            if (artix.artixhg.manager.LobbyManager.getInstance().isEnabled()) {
                state = StateEnum.LOBBY;
            }
            
            // Inicializa animação do título do scoreboard
            artix.artixhg.scoreboard.ScoreboardTitleAnimation.getInstance().loadFromConfig();
            
            String dbType = getConfig().getString("database.type", "flatfile").toLowerCase();
            if (dbType.equals("mongodb")) {
                String connectionString = getConfig().getString("MongoDB.connection-string", "mongodb://localhost:27017");
                String databaseName = getConfig().getString("MongoDB.database", "artixhg");
                artix.artixhg.api.MongoDBAPI.getInstance().connect(connectionString, databaseName);
            }
            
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
            artix.artixhg.manager.ArenaManager.getInstance().loadArenas();
            
            // Initialize new managers
            artix.artixhg.manager.DailyChallengeManager.getInstance().loadChallenges();
            artix.artixhg.manager.AchievementManager.getInstance().loadAchievements();
            artix.artixhg.manager.CrateManager.getInstance().loadCrates();
            artix.artixhg.manager.DailyRewardManager.getInstance().createDefaultRewards();
            artix.artixhg.manager.GameModeManager.getInstance().loadGameModes();
            artix.artixhg.manager.TemporaryEventManager.getInstance().loadScheduledEvents();
            artix.artixhg.manager.HologramManager.getInstance().initialize();
            artix.artixhg.manager.CustomArenaManager.getInstance().loadTemplates();
            artix.artixhg.manager.CustomKitManager.getInstance().loadCustomKits();
            artix.artixhg.manager.CustomMessageManager.getInstance().loadLanguages();
            artix.artixhg.integration.DiscordIntegration.getInstance().initialize();
            artix.artixhg.manager.RankLeaderboardManager.getInstance().initialize();
            artix.artixhg.manager.GlobalRankingManager.getInstance().initialize();
            artix.artixhg.manager.CosmeticManager.getInstance().load();
            artix.artixhg.manager.CosmeticManager.getInstance().startParticleTask();
            artix.artixhg.manager.ReportManager.getInstance().load();
            artix.artixhg.manager.ClanManager.getInstance().load();
            artix.artixhg.manager.TournamentManager.getInstance().load();
            artix.artixhg.manager.WeeklyRouletteManager.getInstance().load();
            artix.artixhg.manager.ActionLogManager.getInstance().setEnabled(getConfig().getBoolean("action-log.enabled", false));
            
            if (!artix.artixhg.manager.LobbyManager.getInstance().isEnabled()) {
                Manager.getInstance().startingTime();
            }
            registerCmds();
            registerEvents();
            if (artix.artixhg.manager.NpcManager.getInstance().isEnabled()) {
                artix.artixhg.integration.CitizensNpcIntegration.init(this);
            }
            if (Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) {
                try {
                    new artix.artixhg.integration.PlaceholderAPIExpansion(this).register();
                    getLogger().info("PlaceholderAPI expansion registered (%artixhg_elo%, %artixhg_kit%, etc.)");
                } catch (Throwable t) {
                    getLogger().warning("Could not register PlaceholderAPI expansion: " + t.getMessage());
                }
            }
            Manager.getInstance().initialiseRecipes();
            Manager.getInstance().initialiseAutobroadcast();
            artix.artixhg.listeners.WorldListener.startWorldTimeTask();
            if (buycraft) {
                try {
                    Plugin buycraftPlugin = Bukkit.getPluginManager().getPlugin("BuycraftX");
                    if (buycraftPlugin == null) {
                        buycraftPlugin = Bukkit.getPluginManager().getPlugin("Buycraft");
                    }
                    if (buycraftPlugin != null && buycraftPlugin.isEnabled()) {
                        getLogger().info(" [OK] Buycraft detectado! Integracao habilitada.");
                        artix.artixhg.integration.BuycraftIntegration.getInstance().initialize();
                    } else {
                        getLogger().warning(" [AVISO] Buycraft habilitado no config mas plugin nao encontrado!");
                        buycraft = false;
                    }
                } catch (Exception e) {
                    getLogger().warning("Erro ao verificar Buycraft: " + e.getMessage());
                    buycraft = false;
                }
            }
            Bukkit.getMessenger().registerOutgoingPluginChannel(this, "BungeeCord");
            
            getLogger().info("ArtixHG has been enabled successfully!");
        } catch (Exception e) {
            getLogger().severe("Failed to enable plugin: " + e.getMessage());
            getLogger().log(java.util.logging.Level.SEVERE, "Plugin enable error", e);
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
        
        if (artix.artixhg.api.MongoDBAPI.getInstance().isConnected()) {
            artix.artixhg.api.MongoDBAPI.getInstance().disconnect();
        }
        
        artix.artixhg.manager.GlobalRankingManager.getInstance().shutdown();
        artix.artixhg.manager.CosmeticManager.getInstance().stopParticleTask();
    }

    private void printStartupMessage() {
        getLogger().info(ChatColor.GRAY + "================================================================" + ChatColor.RESET);
        getLogger().info(ChatColor.AQUA + "██████╗  ██████╗ ██╗    ██╗██╗     ███████╗███████╗███████╗" + ChatColor.RESET);
        getLogger().info(ChatColor.AQUA + "██╔══██╗██╔═══██╗██║    ██║██║     ██╔════╝██╔════╝██╔════╝" + ChatColor.RESET);
        getLogger().info(ChatColor.AQUA + "██║  ██║██║   ██║██║ █╗ ██║██║     █████╗  ███████╗███████╗" + ChatColor.RESET);
        getLogger().info(ChatColor.AQUA + "██║  ██║██║   ██║██║███╗██║██║     ██╔══╝  ╚════██║╚════██║" + ChatColor.RESET);
        getLogger().info(ChatColor.AQUA + "██████╔╝╚██████╔╝╚███╔███╔╝███████╗███████╗███████║███████║" + ChatColor.RESET);
        getLogger().info(ChatColor.AQUA + "╚═════╝  ╚═════╝  ╚══╝╚══╝ ╚══════╝╚══════╝╚══════╝╚══════╝" + ChatColor.RESET);
        getLogger().info(ChatColor.GREEN + " ArtixHG o Melhor Plugin de Hunger Games do Minecraft 1.8.8+" + ChatColor.RESET);
        getLogger().info(ChatColor.GRAY + " " + ChatColor.RESET);
        getLogger().info(ChatColor.YELLOW + " Plugin desenvolvido por: Faastyzin" + ChatColor.RESET);
        getLogger().info(ChatColor.YELLOW + " Versao: " + getDescription().getVersion() + " ArtixDevelopment" + ChatColor.RESET);
        getLogger().info(ChatColor.YELLOW + " Minecraft: 1.8.8+" + ChatColor.RESET);
        getLogger().info(ChatColor.GRAY + " " + ChatColor.RESET);
        getLogger().info(ChatColor.YELLOW + " [INFO] Carregando configuracoes..." + ChatColor.RESET);
        getLogger().info(ChatColor.YELLOW + " [INFO] Inicializando sistemas..." + ChatColor.RESET);
        getLogger().info(ChatColor.GRAY + "================================================================" + ChatColor.RESET);
    }

    private boolean validateFiles() {
        boolean allValid = true;
        
        try {
            File dataFolder = getDataFolder();
            if (!dataFolder.exists()) {
                dataFolder.mkdirs();
            }
            
            File configFile = new File(dataFolder, "config.yml");
            if (!configFile.exists()) {
                getLogger().warning(ChatColor.YELLOW + " [AVISO] Arquivo config.yml nao encontrado. Será criado automaticamente." + ChatColor.RESET);
            } else {
                try {
                    FileConfiguration testConfig = org.bukkit.configuration.file.YamlConfiguration.loadConfiguration(configFile);
                    if (testConfig.get("settings") == null) {
                        getLogger().severe(ChatColor.RED + " [ERRO] Arquivo config.yml esta corrompido ou invalido!" + ChatColor.RESET);
                        getLogger().severe(ChatColor.RED + " [ERRO] A secao 'settings' nao foi encontrada no arquivo." + ChatColor.RESET);
                        allValid = false;
                    }
                } catch (Exception e) {
                    getLogger().severe(ChatColor.RED + " [ERRO] Nao foi possivel carregar o arquivo config.yml!" + ChatColor.RESET);
                    getLogger().severe(ChatColor.RED + " [ERRO] Detalhes: " + e.getMessage() + ChatColor.RESET);
                    allValid = false;
                }
            }
            
            File messagesFile = new File(dataFolder, "messages.yml");
            if (!messagesFile.exists()) {
                getLogger().warning(ChatColor.YELLOW + " [AVISO] Arquivo messages.yml nao encontrado. Será criado automaticamente." + ChatColor.RESET);
            } else {
                try {
                    FileConfiguration testMessages = org.bukkit.configuration.file.YamlConfiguration.loadConfiguration(messagesFile);
                    if (testMessages.getKeys(false).isEmpty()) {
                        getLogger().severe(ChatColor.RED + " [ERRO] Arquivo messages.yml esta vazio ou corrompido!" + ChatColor.RESET);
                        allValid = false;
                    }
                } catch (Exception e) {
                    getLogger().severe(ChatColor.RED + " [ERRO] Nao foi possivel carregar o arquivo messages.yml!" + ChatColor.RESET);
                    getLogger().severe(ChatColor.RED + " [ERRO] Detalhes: " + e.getMessage() + ChatColor.RESET);
                    allValid = false;
                }
            }
            
            File schematicsFolder = new File(dataFolder, "schematics");
            if (!schematicsFolder.exists()) {
                schematicsFolder.mkdirs();
                getLogger().warning(ChatColor.YELLOW + " [AVISO] Pasta schematics nao encontrada. Será criada automaticamente." + ChatColor.RESET);
            }
            
            String[] requiredSchematics = {
                "coliseu.schematic",
                "feast.schematic",
                "minifeast.schematic",
                "arenapequena.schematic",
                "arenamedia.schematic",
                "arenagrande.schematic",
                "arenaextrema.schematic"
            };
            
            for (String schematicName : requiredSchematics) {
                File schematicFile = new File(schematicsFolder, schematicName);
                if (!schematicFile.exists()) {
                    InputStream resource = getResource("schematics/" + schematicName);
                    if (resource != null) {
                        try {
                            java.nio.file.Files.copy(resource, schematicFile.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                            getLogger().info(ChatColor.GREEN + " [OK] Schematic " + schematicName + " copiado do JAR com sucesso." + ChatColor.RESET);
                        } catch (Exception e) {
                            getLogger().warning(ChatColor.YELLOW + " [AVISO] Nao foi possivel copiar " + schematicName + " do JAR: " + e.getMessage() + ChatColor.RESET);
                        } finally {
                            resource.close();
                        }
                    } else {
                        getLogger().warning(ChatColor.YELLOW + " [AVISO] Schematic " + schematicName + " nao encontrado no JAR." + ChatColor.RESET);
                    }
                } else if (schematicFile.length() == 0) {
                    getLogger().severe(ChatColor.RED + " [ERRO] Schematic " + schematicName + " esta vazio ou corrompido!" + ChatColor.RESET);
                    allValid = false;
                }
            }
            
        } catch (Exception e) {
            getLogger().severe(ChatColor.RED + " [ERRO] Erro critico durante a validacao dos arquivos!" + ChatColor.RESET);
            getLogger().severe(ChatColor.RED + " [ERRO] Detalhes: " + e.getMessage() + ChatColor.RESET);
            getLogger().log(java.util.logging.Level.SEVERE, ChatColor.RED + "File validation error" + ChatColor.RESET, e);
            allValid = false;
        }
        
        return allValid;
    }

    private void loadSettings() {
        FileConfiguration cfg = getConfig();
        prefix = cfg.getString("settings.prefix", "&bArtixHG");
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
        artix.artixhg.scoreboard.ScoreboardTitleAnimation.getInstance().reload();
        artix.artixhg.manager.GlobalRankingManager.getInstance().reload();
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
        CommandArg.registerCommand(this, "finalbattle", new cmdFinalbattle());
        CommandArg.registerCommand(this, "miniartix", new cmdMiniartix());
        CommandArg.registerCommand(this, "forcefeast", new cmdForcefeast());
        CommandArg.registerCommand(this, "cleardrops", new cmdCleardrops());
        CommandArg.registerCommand(this, "forcekitall", new cmdForcekit());
        CommandArg.registerCommand(this, "giveitemkit", new cmdGiveitem());
        CommandArg.registerCommand(this, "togglekit", new cmdTogglekit());
        CommandArg.registerCommand(this, "createarena", new cmdArena());
        CommandArg.registerCommand(this, "forcekit", new cmdForcekit());
        CommandArg.registerCommand(this, "desistir", new cmdDesistir());
        CommandArg.registerCommand(this, "kitready", new cmdKitready());
        CommandArg.registerCommand(this, "prision", new cmdPrision());
        CommandArg.registerCommand(this, "iniciar", new cmdStart());
        CommandArg.registerCommand(this, "invsee", new cmdInvsee());
        CommandArg.registerCommand(this, "pickup", new cmdPickup());
        CommandArg.registerCommand(this, "reportbug", new cmdBug());
        CommandArg.registerCommand(this, "evento", new cmdEvento());
        CommandArg.registerCommand(this, "status", new cmdStats());
        CommandArg.registerCommand(this, "build", new cmdBuild());
        CommandArg.registerCommand(this, "admin", new cmdAdmin());
        CommandArg.registerCommand(this, "coins", new cmdCoins());
        CommandArg.registerCommand(this, "feast", new cmdFeast());
        CommandArg.registerCommand(this, "specs", new cmdSpect());
        CommandArg.registerCommand(this, "setip", new cmdSetip());
        CommandArg.registerCommand(this, "tempo", new cmdTempo());
        CommandArg.registerCommand(this, "tfake", new cmdFake());
        CommandArg.registerCommand(this, "fake", new cmdFake());
        CommandArg.registerCommand(this, "rank", new cmdRank());
        CommandArg.registerCommand(this, "dano", new cmdDano());
        CommandArg.registerCommand(this, "loja", new cmdLoja());
        CommandArg.registerCommand(this, "info", new cmdInfo());
        CommandArg.registerCommand(this, "kit2", new cmdKit2());
        CommandArg.registerCommand(this, "skit", new cmdSKit());
        CommandArg.registerCommand(this, "kit", new cmdKit());
        CommandArg.registerCommand(this, "pvp", new cmdPvP());
        CommandArg.registerCommand(this, "manutencao", new cmdManutence());
        CommandArg.registerCommand(this, "hg", new cmdHG());
        CommandArg.registerCommand(this, "hgadmin", new cmdHGAdmin());
        CommandArg.registerCommand(this, "tell", new cmdTell());
        CommandArg.registerCommand(this, "arena", new cmdArenaConfig());
        CommandArg.registerCommand(this, "history", new cmdHistory());
        CommandArg.registerCommand(this, "historico", new cmdHistory());
        CommandArg.registerCommand(this, "astats", new artix.artixhg.cmds.allatorycmds.cmdAdvancedStats());
        CommandArg.registerCommand(this, "top", new artix.artixhg.cmds.allatorycmds.cmdTop());
        CommandArg.registerCommand(this, "bounty", new artix.artixhg.cmds.allatorycmds.cmdBounty());
        CommandArg.registerCommand(this, "recompensa", new artix.artixhg.cmds.allatorycmds.cmdBounty());
        CommandArg.registerCommand(this, "rankleaderboard", new artix.artixhg.cmds.staffcmds.cmdRankLeaderboard());
        CommandArg.registerCommand(this, "map", new artix.artixhg.cmds.staffcmds.cmdMap());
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
        Bukkit.getPluginManager().registerEvents(new artix.artixhg.listeners.ChatListener(), this);
        Bukkit.getPluginManager().registerEvents(new artix.artixhg.listeners.CommandListener(), this);
        Bukkit.getPluginManager().registerEvents(new artix.artixhg.listeners.WorldListener(), this);
        Bukkit.getPluginManager().registerEvents(new artix.artixhg.listeners.MobSpawnListener(), this);
        Bukkit.getPluginManager().registerEvents(new artix.artixhg.listeners.EventListeners(), this);
        Bukkit.getPluginManager().registerEvents(new artix.artixhg.listeners.ModeQueueListener(), this);
    }
}
