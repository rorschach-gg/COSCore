package me.rorschach.coscore.classes;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.permissions.Permission;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;

public class EmojiPacks {
    private String packName;
    private Permission permission;
    private LinkedHashMap<String, List<String>> emojis;

    public EmojiPacks(YamlConfiguration config) {
        if (config.getString("permission") != null) permission = new Permission(config.getString("permission"));
        ConfigurationSection section = config.getConfigurationSection("emojis");
        List<String> emojiList = new ArrayList<>(section.getKeys(false));
        emojis = new LinkedHashMap<>();
        for (String e : emojiList) {
            emojis.put(e, config.getStringList("emojis." + e));
        }

    }

    public EmojiPacks(YamlConfiguration config, String name) {
        if (config.getString("permission") != null) permission = new Permission(config.getString("permission"));
        ConfigurationSection section = config.getConfigurationSection("emojis");
        List<String> emojiList = new ArrayList<>(section.getKeys(false));
        emojis = new LinkedHashMap<>();
        for (String e : emojiList) {
            emojis.put(e, config.getStringList("emojis." + e));
        }
        packName = name;

    }

    public Permission getPermission() {
        return this.permission;
    }

    public HashMap<String, List<String>> getEmojis() {
        return this.emojis;
    }

    public List<String> getEmojiList() {
        return new ArrayList<>(this.emojis.keySet());
    }

    public String getPackName() {
        return this.packName;
    }

}
