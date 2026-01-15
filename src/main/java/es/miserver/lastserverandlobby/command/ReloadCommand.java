package es.miserver.lastserverandlobby.command;

import com.velocitypowered.api.command.SimpleCommand;
import es.miserver.lastserverandlobby.LastServerAndLobbyPlugin;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

import java.util.List;

public class ReloadCommand implements SimpleCommand {

    @Override
    public boolean hasPermission(Invocation inv) {
        return inv.source().hasPermission("lastserverandlobby.admin");
    }

    @Override
    public void execute(Invocation inv) {
        String[] args = inv.arguments();

        // /lastserver OR /lastserver reload
        if (args.length == 0 || args[0].equalsIgnoreCase("reload")) {
            try {
                LastServerAndLobbyPlugin.INSTANCE.getConfig().load();
                inv.source().sendMessage(Component.text("Configuration reloaded successfully.", NamedTextColor.GREEN));
                inv.source().sendMessage(Component.text("(Note: scheduler timers require a proxy restart.)", NamedTextColor.GRAY));
            } catch (Exception ex) {
                inv.source().sendMessage(Component.text("Error reloading configuration.", NamedTextColor.RED));
                ex.printStackTrace();
            }
            return;
        }

        // /lastserver dump
        if (args[0].equalsIgnoreCase("dump")) {
            int dataSize = LastServerAndLobbyPlugin.DATA.size();
            int knownSize = LastServerAndLobbyPlugin.LAST_KNOWN_SERVER.size();

            int pendingLogs = 0;
            if (LastServerAndLobbyPlugin.INSTANCE.getMovementLogger() != null) {
                pendingLogs = LastServerAndLobbyPlugin.INSTANCE.getMovementLogger().getPendingEvents();
            }

            inv.source().sendMessage(Component.text("=== LastServerAndLobby Dump ===", NamedTextColor.GOLD));
            inv.source().sendMessage(Component.text("Saved last servers: " + dataSize, NamedTextColor.YELLOW));
            inv.source().sendMessage(Component.text("Tracked online servers: " + knownSize, NamedTextColor.YELLOW));
            inv.source().sendMessage(Component.text("Pending log lines: " + pendingLogs, NamedTextColor.YELLOW));
            return;
        }

        inv.source().sendMessage(Component.text("Usage: /lastserver <reload|dump>", NamedTextColor.RED));
    }

    @Override
    public List<String> suggest(Invocation inv) {
        return List.of("reload", "dump");
    }
}
