package es.miserver.lastserverandlobby.logs;

import com.velocitypowered.api.proxy.Player;
import org.slf4j.Logger;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

public class MovementLogger {

    private final Logger logger;
    private final boolean writeToDisk;
    private final boolean writeToConsole;
    private final Path logFile;

    private final Queue<String> pending = new ConcurrentLinkedQueue<>();

    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter FILE_TS = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");

    public MovementLogger(Logger logger, Path dataDir, boolean writeToDisk, boolean writeToConsole) {
        this.logger = logger;
        this.writeToDisk = writeToDisk;
        this.writeToConsole = writeToConsole;

        Path logsFolder = dataDir.resolve("logs");
        this.logFile = logsFolder.resolve("movement-" + LocalDateTime.now().format(FILE_TS) + ".log");

        try {
            if (!Files.exists(logsFolder)) Files.createDirectories(logsFolder);
        } catch (IOException e) {
            logger.error("LastServerAndLobby: error creating logs folder", e);
        }

        pending.add("=== LastServerAndLobby movement log started ===");
        flush();
    }

    public int getPendingEvents() {
        return pending.size();
    }

    private String now() {
        return "[" + LocalDateTime.now().format(TS) + "]";
    }

    public void logJoin(Player player) {
        pending.add(now() + " JOIN | name=" + player.getUsername() + " | uuid=" + player.getUniqueId());
    }

    public void logQuit(Player player, String lastServer) {
        String from = (lastServer == null || lastServer.isBlank()) ? "-" : lastServer;
        pending.add(now() + " QUIT | name=" + player.getUsername() + " | uuid=" + player.getUniqueId()
                + " | from=" + from + " | to=DISCONNECT");
    }

    public void logSwitch(Player player, String from, String to) {
        String f = (from == null || from.isBlank() || from.equals("-")) ? "JOIN" : from;
        String t = (to == null || to.isBlank()) ? "-" : to;

        pending.add(now() + " SWITCH | name=" + player.getUsername() + " | uuid=" + player.getUniqueId()
                + " | from=" + f + " | to=" + t);
    }

    public void flush() {
        if (pending.isEmpty()) return;

        // Move everything to a local buffer
        List<String> buffer = new ArrayList<>();
        String line;
        while ((line = pending.poll()) != null) {
            buffer.add(line);
        }

        if (buffer.isEmpty()) return;

        // Write to console (optional)
        if (writeToConsole) {
            for (String s : buffer) {
                logger.info(s);
            }
        }

        // Write to disk (optional)
        if (!writeToDisk) return;

        try (BufferedWriter writer = Files.newBufferedWriter(
                logFile,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND
        )) {
            for (String s : buffer) {
                writer.write(s);
                writer.newLine();
            }
        } catch (IOException e) {
            logger.error("LastServerAndLobby: error writing movement log to disk", e);
        }
    }
}
