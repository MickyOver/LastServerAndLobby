package es.miserver.lastserverandlobby.util;

import com.velocitypowered.api.proxy.Player;
import net.kyori.adventure.text.Component;

public class MessageUtil {

    public static void send(Player p, String msg) {
        if (msg == null) return;
        p.sendMessage(Component.text(msg.replace("&", "§")));
    }
}
