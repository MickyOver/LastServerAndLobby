package es.miserver.lastserverandlobby;

import com.google.inject.Inject;
import com.velocitypowered.api.command.CommandMeta;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.event.proxy.ProxyShutdownEvent;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.plugin.annotation.DataDirectory;
import com.velocitypowered.api.proxy.ProxyServer;
import es.miserver.lastserverandlobby.command.LobbyCommand;
import es.miserver.lastserverandlobby.command.LastServerCommand;
import es.miserver.lastserverandlobby.command.ReloadCommand;
import es.miserver.lastserverandlobby.config.ConfigManager;
import es.miserver.lastserverandlobby.config.DataManager;
import es.miserver.lastserverandlobby.logs.MovementLogger;
import org.slf4j.Logger;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

@Plugin(
        id = "lastserverandlobby",
        name = "LastServerAndLobby",
        version = "1.5"
)
public class LastServerAndLobbyPlugin {

    public static LastServerAndLobbyPlugin INSTANCE;

    // Stores "last server" for /last feature
    public static final Map<UUID, PlayerData> DATA = new ConcurrentHashMap<>();

    // Stores the last known server while the player is online (for from/to logging)
    public static final Map<UUID, String> LAST_KNOWN_SERVER = new ConcurrentHashMap<>();

    private final ProxyServer proxy;
    private final Logger logger;
    private final Path dataDir;

    private ConfigManager config;
    private DataManager data;
    private MovementLogger movementLogger;

    private final AtomicInteger dataMoveCounter = new AtomicInteger(0);

    @Inject
    public LastServerAndLobbyPlugin(ProxyServer proxy, Logger logger, @DataDirectory Path dataDir) {
        this.proxy = proxy;
        this.logger = logger;
        this.dataDir = dataDir;
        INSTANCE = this;
    }

    @Subscribe
    public void onInit(ProxyInitializeEvent e) throws Exception {

        // Load config
        config = new ConfigManager(dataDir);
        config.load();

        // Data manager
        data = new DataManager(dataDir);

        // Load or clear data on startup
        if (config.saveData()) {
            if (config.clearOnStart()) {
                data.clear();
                DATA.clear();
                logger.info("LastServerAndLobby: data.yml deleted (clear-on-start=true).");
            } else {
                data.load(DATA);
                logger.info("LastServerAndLobby: data loaded from data.yml.");
            }
        } else {
            logger.info("LastServerAndLobby: save-data=false, data.yml will not be used.");
        }

        // Create movement logger if enabled
        if (config.movementLogsEnabled()) {
            movementLogger = new MovementLogger(
                    logger,
                    dataDir,
                    config.movementLogsWriteToDisk(),
                    config.movementLogsWriteToConsole()
            );
        }

        // Register event listener
        proxy.getEventManager().register(this, new LastServerListener());

        // Register commands
        registerCommand("lobby", new LobbyCommand(proxy));
        for (String alias : config.getLobbyCommands()) {
            if (alias == null) continue;
            alias = alias.trim();
            if (alias.isEmpty()) continue;
            if (alias.equalsIgnoreCase("lobby")) continue;
            registerCommand(alias, new LobbyCommand(proxy));
        }

        registerCommand("last", new LastServerCommand(proxy));
        for (String alias : config.getLastServerCommands()) {
            if (alias == null) continue;
            alias = alias.trim();
            if (alias.isEmpty()) continue;
            if (alias.equalsIgnoreCase("last")) continue;
            registerCommand(alias, new LastServerCommand(proxy));
        }

        registerCommand("lastserver", new ReloadCommand());

        // Setup schedulers based on config
        setupSchedulers();

        logger.info("LastServerAndLobby v1.5 enabled.");
    }

    private void setupSchedulers() {

        // Auto-clear memory (optional)
        long clearMinutes = config.getAutoClearMinutes();
        if (clearMinutes > 0) {
            proxy.getScheduler()
                    .buildTask(this, () -> {
                        DATA.clear();
                        LAST_KNOWN_SERVER.clear();

                        try {
                            data.clear();
                        } catch (Exception ignored) {}

                        logger.info("LastServerAndLobby: auto-clear executed (auto-clear-minutes=" + clearMinutes + ").");
                    })
                    .repeat(clearMinutes, TimeUnit.MINUTES)
                    .schedule();
        }

        // Data saving by TIME mode
        if (config.saveData()) {
            String mode = config.getDataSaveMode();
            long seconds = config.getDataSaveTimeSeconds();

            if ((mode.equals("TIME") || mode.equals("BOTH")) && seconds > 0) {
                proxy.getScheduler()
                        .buildTask(this, () -> data.save(DATA))
                        .repeat(seconds, TimeUnit.SECONDS)
                        .schedule();
            }
        }

        // Movement logs flush by TIME mode
        if (movementLogger != null) {
            String mode = config.getMovementLogsMode();
            long seconds = config.getMovementLogsTimeSeconds();

            if ((mode.equals("TIME") || mode.equals("BOTH")) && seconds > 0) {
                proxy.getScheduler()
                        .buildTask(this, movementLogger::flush)
                        .repeat(seconds, TimeUnit.SECONDS)
                        .schedule();
            }
        }
    }

    public void onMovementEvent() {

        // Data saving by MOVES mode
        if (config.saveData()) {
            String mode = config.getDataSaveMode();
            if (mode.equals("MOVES") || mode.equals("BOTH")) {
                if (dataMoveCounter.incrementAndGet() >= config.getDataSaveMovesThreshold()) {
                    dataMoveCounter.set(0);
                    data.save(DATA);
                }
            }
        }

        // Movement logs flush by MOVES mode
        if (movementLogger != null) {
            String mode = config.getMovementLogsMode();
            if (mode.equals("MOVES") || mode.equals("BOTH")) {
                if (movementLogger.getPendingEvents() >= config.getMovementLogsMovesThreshold()) {
                    movementLogger.flush();
                }
            }
        }
    }

    @Subscribe
    public void onShutdown(ProxyShutdownEvent e) {
        if (config != null && config.saveData()) {
            data.save(DATA);
            logger.info("LastServerAndLobby: data saved on shutdown.");
        }

        if (movementLogger != null) {
            movementLogger.flush();
        }
    }

    private void registerCommand(String name, com.velocitypowered.api.command.Command command) {
        CommandMeta meta = proxy.getCommandManager()
                .metaBuilder(name)
                .plugin(this)
                .build();

        proxy.getCommandManager().register(meta, command);
    }

    public ConfigManager getConfig() {
        return config;
    }

    public DataManager getData() {
        return data;
    }

    public MovementLogger getMovementLogger() {
        return movementLogger;
    }
}
