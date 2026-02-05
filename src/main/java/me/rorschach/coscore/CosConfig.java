package me.rorschach.coscore;

import me.rorschach.coscore.classes.EmojiPacks;
import me.rorschach.coscore.classes.JoinData;
import me.rorschach.coscore.classes.KothRegion;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.permissions.Permission;
import org.bukkit.permissions.PermissionDefault;

import java.io.File;
import java.util.*;

public class CosConfig {

    private final static CosConfig instance = new CosConfig();

    private File configFile;
    private File kothFile;
    private YamlConfiguration config;
    private YamlConfiguration kothConfig;
    private List<EmojiPacks> packs;
    private LinkedHashMap<String, EmojiPacks> map;
    private final HashMap<Integer, KothRegion> timeMap = new HashMap<>();
    private final ArrayList<JoinData> joinMsg = new ArrayList<>();
    private String defaultJoinMsg;

    public void load() {
        configFile = new File(CubeOSlaviaCore.getInstance().getDataFolder(), "config.yml");
        kothFile = new File(CubeOSlaviaCore.getInstance().getDataFolder(), "koth.yml");

        if (!configFile.exists()) CubeOSlaviaCore.getInstance().saveResource("config.yml", false);
        if (!kothFile.exists()) CubeOSlaviaCore.getInstance().saveResource("koth.yml", false);

        config = new YamlConfiguration();
        config.options().parseComments(true);

        kothConfig = new YamlConfiguration();
        kothConfig.options().parseComments(true);

        try {
            config.load(configFile);
            CubeOSlaviaCore.getInstance().getLogger().info("Config loaded");
            kothConfig.load(kothFile);
            CubeOSlaviaCore.getInstance().getLogger().info("KoTH loaded");
        } catch (Exception e) {
            e.printStackTrace();
        }

        HashMap<Integer, JoinData> lj = new HashMap<>();


        ConfigurationSection jm = config.getConfigurationSection("join-message");
        if (jm != null) {
            for (String k : jm.getKeys(false)) {
                if (k.equalsIgnoreCase("default")) {
                    defaultJoinMsg = jm.getString("default.message");

                } else {
                    int p = jm.getInt(k + ".priority");
                    Permission permis = new Permission("cos.joinmsg." + k, "", PermissionDefault.FALSE);
                    lj.put(p, new JoinData(permis, jm.getString(k + ".message")));
                }
            }
        }

        Map<Integer, JoinData> tlj = new TreeMap<>(lj);

        for (int i : tlj.keySet()) {
            joinMsg.add(lj.get(i));
            CubeOSlaviaCore.getInstance().getLogger().info(Utils.parseColors(i + ": " + lj.get(i).message));
        }


        File emojiPacksFolder = new File(CubeOSlaviaCore.getInstance().getDataFolder(), "EmojiPacks");
        if (!emojiPacksFolder.exists()) {
            //noinspection ResultOfMethodCallIgnored
            emojiPacksFolder.mkdirs();
        }
        File[] emojiPackFiles = emojiPacksFolder.listFiles();
        packs = new ArrayList<>();
        map = new LinkedHashMap<>();

        assert emojiPackFiles != null;
        for (File f : emojiPackFiles) {
            String name = f.getName();
            EmojiPacks packList = new EmojiPacks(YamlConfiguration.loadConfiguration(f), name.replace(".yml", ""));

            CubeOSlaviaCore.getInstance().getLogger().info(name + " loaded");
            if (name.equals("Default.yml")) packs.addFirst(packList);
            else packs.add(packList);
            map.put(name.replace(".yml", ""), packList);

        }

        List<String> kothList = new ArrayList<>(kothConfig.getKeys(false));

        for (String i : kothList) {
            String worldName = kothConfig.getString(i + ".world");
            if (worldName != null) {

                List<Integer> coords = kothConfig.getIntegerList(i + ".region");
                KothRegion k = new KothRegion(
                        coords.get(0),
                        coords.get(1),
                        coords.get(2),
                        coords.get(3),
                        Bukkit.getServer().getWorld(worldName),
                        kothConfig.getString(i + ".display-name"),
                        kothConfig.getInt(i + ".capture-time")
                );

                for (String c : kothConfig.getStringList(i + ".rewards")) {
                    k.addCommand(c);
                }

                for (int t : kothConfig.getIntegerList(i + ".timings")) {
                    if (t == 0) timeMap.put(23, k);
                    else timeMap.put(t - 1, k);
                }
                CubeOSlaviaCore.getInstance().getLogger().info(Utils.parseColors("Koth " + i + " loaded"));

            }

        }

    }

    public List<EmojiPacks> getEmojiPacks() {
        return packs;
    }

    public List<String> getfileNames() {
        return new ArrayList<>(map.keySet());
    }

    public EmojiPacks getPackFromName(String name) {
        return map.get(name);
    }

    public static CosConfig getInstance() {
        return instance;
    }

    public void save() {
        try {
            config.save(configFile);
            kothConfig.save(kothFile);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public KothRegion getKothFromTime(int i) {
        return timeMap.get(i);
    }

    public ArrayList<JoinData> getJoinMsg() {
        return joinMsg;
    }

    public String getDefaultJoinMsg() {
        return defaultJoinMsg;
    }
}
