package me.rorschach.coscore.listeners;

import me.rorschach.coscore.CosConfig;
import me.rorschach.coscore.Utils;
import me.rorschach.coscore.classes.EmojiPacks;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

import java.util.List;

public class ChatListener implements Listener {

    @EventHandler
    public void onChat(AsyncPlayerChatEvent e) {
        List<EmojiPacks> packs = CosConfig.getInstance().getEmojiPacks();
        String msg = e.getMessage();

        if (msg.equalsIgnoreCase("f")) {
            e.setCancelled(true);
            Bukkit.getServer().broadcastMessage(Utils.parseColors(e.getPlayer().getDisplayName() + "&7 paid respect"));
        }
        if (msg.equalsIgnoreCase("x")) {
            e.setCancelled(true);
            Bukkit.getServer().broadcastMessage(Utils.parseColors(e.getPlayer().getDisplayName() + "&7 doubts"));
        }

        for (EmojiPacks pack : packs) {
            if (pack.getPermission() != null) {
                if (!e.getPlayer().hasPermission(pack.getPermission())) continue;
            }


            for (String emoji : pack.getEmojiList()) {

                for (String text : pack.getEmojis().get(emoji)) {
                    msg = parseEmojis(msg, text, emoji);
                }
            }
        }

        e.setMessage(msg);
    }

    private String parseEmojis(String s, String t, String e) {
        String text = ":" + t + ":";
        return s.replace(text, e);
    }
}
