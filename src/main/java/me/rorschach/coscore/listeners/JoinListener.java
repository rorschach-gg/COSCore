package me.rorschach.coscore.listeners;

import me.rorschach.coscore.CosConfig;
import me.rorschach.coscore.Utils;
import me.rorschach.coscore.classes.JoinData;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.ShadowColor;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class JoinListener implements Listener {
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onJoin(PlayerJoinEvent e) {
        for (JoinData i : CosConfig.getInstance().getJoinMsg()) {
            if (e.getPlayer().hasPermission(i.perm)) {
                net.kyori.adventure.text.TextComponent a = Component.text()
                        .content(Utils.parseColors(i.message.replace("[player]", e.getPlayer().getName())))
                        .shadowColor(ShadowColor.shadowColor(0, 0, 0, 0)).build();
                e.joinMessage(a);
                return;
            }
        }
        e.setJoinMessage(Utils.parseColors(CosConfig.getInstance().getDefaultJoinMsg().replace("[player]", e.getPlayer().getName())));
    }
}
