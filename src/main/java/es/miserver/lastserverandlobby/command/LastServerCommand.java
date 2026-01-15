package es.miserver.lastserverandlobby.command;

import com.velocitypowered.api.command.SimpleCommand;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import es.miserver.lastserverandlobby.LastServerAndLobbyPlugin;
import es.miserver.lastserverandlobby.PlayerData;
import es.miserver.lastserverandlobby.util.MessageUtil;
import net.kyori.adventure.text.Component;

public class LastServerCommand implements SimpleCommand {

    private final ProxyServer proxy;

    public LastServerCommand(ProxyServer proxy) {
        this.proxy = proxy;
    }

    @Override
    public boolean hasPermission(Invocation inv) {
        return inv.source().hasPermission("lastserverandlobby.last");
    }

    @Override
    public void execute(Invocation inv) {

        if (!(inv.source() instanceof Player)) {
            inv.source().sendMessage(Component.text("This command can only be used by players."));
            return;
        }

        Player p = (Player) inv.source();
        PlayerData d = LastServerAndLobbyPlugin.DATA.get(p.getUniqueId());

        if (d == null || d.lastServer == null || d.lastServer.isBlank()) {
            MessageUtil.send(p, LastServerAndLobbyPlugin.INSTANCE.getConfig().getMessageLastNotFound());
            return;
        }

        proxy.getServer(d.lastServer).ifPresentOrElse(
                server -> {
                    MessageUtil.send(p, LastServerAndLobbyPlugin.INSTANCE.getConfig().getMessageLastSent());

                    // Smart connection attempt
                    p.createConnectionRequest(server).connect().thenAccept(result -> {
                        if (!result.isSuccessful()) {
                            MessageUtil.send(p, LastServerAndLobbyPlugin.INSTANCE.getConfig().getMessageTargetOffline());
                        }
                    });
                },
                () -> MessageUtil.send(p, "§cServer '" + d.lastServer + "' does not exist in the proxy.")
        );
    }
}
