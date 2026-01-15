package es.miserver.lastserverandlobby.config;

import org.yaml.snakeyaml.Yaml;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class ConfigManager {

    private final Path folder;
    private final Path file;
    private Map<String, Object> root = new HashMap<>();

    public ConfigManager(Path folder) {
        this.folder = folder;
        this.file = folder.resolve("config.yml");
    }

    public void load() throws Exception {
        if (!Files.exists(folder)) Files.createDirectories(folder);

        if (!Files.exists(file)) {
            try (InputStream in = getClass().getClassLoader().getResourceAsStream("config.yml")) {
                if (in != null) Files.copy(in, file);
            }
        }

        try (InputStream in = Files.newInputStream(file)) {
            Map<String, Object> loaded = new Yaml().load(in);
            if (loaded != null) root = loaded;
        }
    }

    private Object get(String path) {
        String[] parts = path.split("\\.");
        Object current = root;

        for (String p : parts) {
            if (!(current instanceof Map)) return null;
            current = ((Map<?, ?>) current).get(p);
        }

        return current;
    }

    // Safe helper methods (prevents config crashes)
    private String getString(String path, String def) {
        Object v = get(path);
        return v == null ? def : String.valueOf(v);
    }

    private boolean getBoolean(String path, boolean def) {
        Object v = get(path);
        if (v instanceof Boolean b) return b;
        if (v != null) return Boolean.parseBoolean(String.valueOf(v));
        return def;
    }

    private long getLong(String path, long def) {
        Object v = get(path);
        if (v instanceof Number n) return n.longValue();
        return def;
    }

    private int getInt(String path, int def) {
        Object v = get(path);
        if (v instanceof Number n) return n.intValue();
        return def;
    }

    public String getLobbyServer() {
        return getString("lobby-server", "lobby");
    }

    public List<String> getBlacklist() {
        Object v = get("blacklist");
        if (v instanceof List<?> list) {
            List<String> out = new ArrayList<>();
            for (Object o : list) out.add(String.valueOf(o));
            return out;
        }
        return List.of("auth", "lobby");
    }

    @SuppressWarnings("unchecked")
    public List<String> getLobbyCommands() {
        Object v = get("lobby-commands");
        return (v instanceof List<?>) ? (List<String>) v : List.of("hub");
    }

    @SuppressWarnings("unchecked")
    public List<String> getLastServerCommands() {
        Object v = get("last-server-commands");
        return (v instanceof List<?>) ? (List<String>) v : List.of("return");
    }

    // Data settings
    public boolean saveData() {
        return getBoolean("save-data", true);
    }

    public boolean clearOnStart() {
        return getBoolean("clear-on-start", false);
    }

    public String getDataSaveMode() {
        return getString("data-save.mode", "BOTH").toUpperCase();
    }

    public long getDataSaveTimeSeconds() {
        return getLong("data-save.time-seconds", 60);
    }

    public int getDataSaveMovesThreshold() {
        return getInt("data-save.moves-threshold", 10);
    }

    public long getAutoClearMinutes() {
        return getLong("auto-clear-minutes", 0);
    }

    // Movement logs settings
    public boolean movementLogsEnabled() {
        return getBoolean("movement-logs.enabled", true);
    }

    public boolean movementLogsWriteToDisk() {
        return getBoolean("movement-logs.write-to-disk", true);
    }

    public boolean movementLogsWriteToConsole() {
        return getBoolean("movement-logs.write-to-console", true);
    }

    public String getMovementLogsMode() {
        return getString("movement-logs.mode", "BOTH").toUpperCase();
    }

    public long getMovementLogsTimeSeconds() {
        return getLong("movement-logs.time-seconds", 30);
    }

    public int getMovementLogsMovesThreshold() {
        return getInt("movement-logs.moves-threshold", 10);
    }

    // Messages
    public String getMessageLobbySent() {
        return getString("messages.lobby-sent", "§aSent to lobby.");
    }

    public String getMessageLastSent() {
        return getString("messages.last-sent", "§aConnecting to your last server...");
    }

    public String getMessageLastNotFound() {
        return getString("messages.last-not-found", "§cNo last server found.");
    }

    public String getMessageTargetOffline() {
        return getString("messages.target-offline", "§cTarget server is offline or blocked.");
    }
}
