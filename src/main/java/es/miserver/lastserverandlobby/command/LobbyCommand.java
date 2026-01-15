package es.miserver.lastserverandlobby.command;

import com.velocitypowered.api.command.SimpleCommand;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import es.miserver.lastserverandlobby.LastServerAndLobbyPlugin;
import es.miserver.lastserverandlobby.util.MessageUtil;
import net.kyori.adventure.text.Component;

public class LobbyCommand implements SimpleCommand {

    private final ProxyServer proxy;

    public LobbyCommand(ProxyServer proxy) {
        this.proxy = proxy;
    }

    @Override
    public boolean hasPermission(Invocation inv) {
        return inv.source().hasPermission("lastserverandlobby.lobby");
    }

    @Override
    public void execute(Invocation inv) {

        if (!(inv.source() instanceof Player)) {
            inv.source().sendMessage(Component.text("This command can only be used by players."));
            return;
        }

        Player p = (Player) inv.source();
        String lobbyName = LastServerAndLobbyPlugin.INSTANCE.getConfig().getLobbyServer();

        proxy.getServer(lobbyName).ifPresentOrElse(
                server -> {
                    p.createConnectionRequest(server).fireAndForget();
                    MessageUtil.send(p, LastServerAndLobbyPlugin.INSTANCE.getConfig().getMessageLobbySent());
                },
                () -> MessageUtil.send(p, "§cLobby server '" + lobbyName + "' does not exist in Velocity.")
        );
    }
}
