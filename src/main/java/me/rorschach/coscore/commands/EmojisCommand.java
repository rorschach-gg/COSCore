package me.rorschach.coscore.commands;

import me.rorschach.coscore.CosConfig;
import me.rorschach.coscore.Utils;
import me.rorschach.coscore.classes.EmojiPacks;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class EmojisCommand implements CommandExecutor, TabExecutor {
    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String @NotNull [] args) {
        String border = Utils.parseColors(new String(new char[60]).replace("\0", "&6&m &f"));
        if (args.length > 1) return false;
        if (args.length == 1) {

            if (!CosConfig.getInstance().getfileNames().contains(args[0])) {
                sender.sendMessage(Utils.parseColors("&cInvalid Command usage!"));
                return false;
            }

            EmojiPacks e = CosConfig.getInstance().getPackFromName(args[0]);

            List<String> emojis = new ArrayList<>(e.getEmojiList());
            TextComponent packInfo = new TextComponent(Utils.parseColors(border + "\n\n &c" + e.getPackName() + " Pack\n\n"));

            TextComponent emojiComp = new TextComponent("");
            int count = 0;

            for (String i : emojis) {

                if (count == 6) {
                    count = 1;
                    emojiComp.addExtra("\n ");
                    emojiComp.addExtra(emojiComponent(i, e.getEmojis().get(i)));
                    continue;
                }

                emojiComp.addExtra(" ");
                emojiComp.addExtra(emojiComponent(i, e.getEmojis().get(i)));
                count++;
            }

            packInfo.addExtra(emojiComp);
            packInfo.addExtra(Utils.parseColors("\n\n&8Hover to see aliases\n\n"));
            packInfo.addExtra(border);
            sender.sendMessage(packInfo);
            return true;

        }

        List<EmojiPacks> packs = CosConfig.getInstance().getEmojiPacks();
        TextComponent message = new TextComponent(Utils.parseColors("\n&c Emoji Packs\n"));
        message.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder(Utils.parseColors("&f\uD83D\uDE00\n&7:grinning:")).create()));
        sender.sendMessage(message);
        for (EmojiPacks e : packs) {
            List<String> emojis = new ArrayList<>(e.getEmojiList());
            TextComponent line = new TextComponent(Utils.parseColors("&7" + e.getPackName() + " - &f" + emojis.getFirst()));
            if (e.getPermission() == null || sender.hasPermission(e.getPermission()))
                line.addExtra(Utils.parseColors(" &8(&aAvailable&8):"));
            else line.addExtra(Utils.parseColors(" &8(&cUnavailable&8):"));

            line.addExtra(Utils.parseColors(" &7/emojis " + e.getPackName()));
            line.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/emojis " + e.getPackName()));
            line.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                    new ComponentBuilder(Utils.parseColors("&f" + emojis.get(0) + " " + emojis.get(1) + " " + emojis.get(2) + "&7...\n\nClick to view")).create()));
            sender.sendMessage(line);
        }
        sender.sendMessage(Utils.parseColors("&7"));

        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String @NotNull [] args) {
        if (args.length == 1)
            return CosConfig.getInstance().getfileNames();

        return new ArrayList<>();
    }

    public TextComponent emojiComponent(String e, List<String> t) {
        TextComponent comp = new TextComponent(e);
        StringBuilder lore = new StringBuilder();
        for (String i : t) {
            lore.append("\n:").append(i).append(":");
        }
        comp.setClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, e));
        comp.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder(Utils.parseColors("&f" + e + "&7" + lore)).create()));
        return comp;
    }
}
