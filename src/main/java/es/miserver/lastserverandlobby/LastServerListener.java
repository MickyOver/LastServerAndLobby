package es.miserver.lastserverandlobby;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.DisconnectEvent;
import com.velocitypowered.api.event.connection.PostLoginEvent;
import com.velocitypowered.api.event.player.ServerPostConnectEvent;

public class LastServerListener {

    @Subscribe
    public void onPostLogin(PostLoginEvent event) {
        if (LastServerAndLobbyPlugin.INSTANCE.getMovementLogger() != null) {
            LastServerAndLobbyPlugin.INSTANCE.getMovementLogger().logJoin(event.getPlayer());
        }
        LastServerAndLobbyPlugin.INSTANCE.onMovementEvent();
    }

    @Subscribe
    public void onDisconnect(DisconnectEvent event) {
        var player = event.getPlayer();

        String lastServer = LastServerAndLobbyPlugin.LAST_KNOWN_SERVER.get(player.getUniqueId());

        if (LastServerAndLobbyPlugin.INSTANCE.getMovementLogger() != null) {
            LastServerAndLobbyPlugin.INSTANCE.getMovementLogger().logQuit(player, lastServer);
        }

        LastServerAndLobbyPlugin.LAST_KNOWN_SERVER.remove(player.getUniqueId());
        LastServerAndLobbyPlugin.INSTANCE.onMovementEvent();
    }

    @Subscribe
    public void onServerPostConnect(ServerPostConnectEvent event) {
        var player = event.getPlayer();

        String to = player.getCurrentServer()
                .map(cs -> cs.getServerInfo().getName())
                .orElse(null);

        if (to == null) return;

        String from = LastServerAndLobbyPlugin.LAST_KNOWN_SERVER.getOrDefault(player.getUniqueId(), "-");

        // Always update last known server for correct from/to logging
        LastServerAndLobbyPlugin.LAST_KNOWN_SERVER.put(player.getUniqueId(), to);

        // Log movement
        if (LastServerAndLobbyPlugin.INSTANCE.getMovementLogger() != null) {
            LastServerAndLobbyPlugin.INSTANCE.getMovementLogger().logSwitch(player, from, to);
        }

        // Blacklist check (case-insensitive)
        boolean isBlacklisted = LastServerAndLobbyPlugin.INSTANCE.getConfig()
                .getBlacklist()
                .stream()
                .anyMatch(b -> b.equalsIgnoreCase(to));

        if (isBlacklisted) {
            LastServerAndLobbyPlugin.INSTANCE.onMovementEvent();
            return;
        }

        // Save last server for /last command
        LastServerAndLobbyPlugin.DATA.put(
                player.getUniqueId(),
                new PlayerData(player.getUsername(), to)
        );

        LastServerAndLobbyPlugin.INSTANCE.onMovementEvent();
    }
}
