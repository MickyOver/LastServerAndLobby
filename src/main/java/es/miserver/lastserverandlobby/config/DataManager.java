package es.miserver.lastserverandlobby.config;

import es.miserver.lastserverandlobby.PlayerData;
import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.Yaml;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class DataManager {

    private final Path file;

    public DataManager(Path folder) {
        this.file = folder.resolve("data.yml");
    }

    @SuppressWarnings("unchecked")
    public void load(Map<UUID, PlayerData> map) throws Exception {
        if (!Files.exists(file)) return;

        Map<String, Object> root = new Yaml().load(Files.newInputStream(file));
        if (root == null || !root.containsKey("players")) return;

        Map<String, Map<String, String>> players = (Map<String, Map<String, String>>) root.get("players");

        players.forEach((uuidStr, data) -> {
            try {
                map.put(
                        UUID.fromString(uuidStr),
                        new PlayerData(data.get("name"), data.get("last-server"))
                );
            } catch (Exception ignored) {}
        });
    }

    public void save(Map<UUID, PlayerData> map) {
        Map<String, Map<String, String>> playersMap = new HashMap<>();

        map.forEach((uuid, data) -> {
            Map<String, String> entry = new HashMap<>();
            entry.put("name", data.name);
            entry.put("last-server", data.lastServer);
            playersMap.put(uuid.toString(), entry);
        });

        Map<String, Object> root = new HashMap<>();
        root.put("players", playersMap);

        DumperOptions options = new DumperOptions();
        options.setDefaultFlowStyle(DumperOptions.FlowStyle.BLOCK);
        options.setPrettyFlow(true);

        try (FileWriter writer = new FileWriter(file.toFile())) {
            new Yaml(options).dump(root, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void clear() throws Exception {
        if (Files.exists(file)) {
            Files.delete(file);
        }
    }
}
