package me.rorschach.coscore.classes;

import me.rorschach.coscore.CubeOSlaviaCore;
import me.rorschach.coscore.Utils;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.List;

public class KothRegion {

    private final String id;
    private final int x1;
    private final int x2;
    private final int z1;
    private final int z2;
    private final World world;
    private final String displayName;
    private final int time;

    private BukkitTask expiry;
    private BukkitTask claimer;
    private BukkitTask announcer;

    private boolean active = false;

    private Player holder;
    private final List<Player> players = new ArrayList<>();
    private final List<String> commands = new ArrayList<>();


    BossBar bossbar = Bukkit.createBossBar("KoTH Capture Progress", BarColor.RED, BarStyle.SOLID);

    public KothRegion(String name, int x_1, int z_1, int x_2, int z_2, World w, String display, int capture) {
        id = name;
        x1 = Math.min(x_1, x_2);
        x2 = Math.max(x_1, x_2);
        z1 = Math.min(z_1, z_2);
        z2 = Math.max(z_1, z_2);
        world = w;
        displayName = display;
        time = capture;

    }

    public boolean isInRegion(int x, int z) {
        return ((x1 < x) && (x < x2)) && ((z1 < z) && (z < z2));
    }

    public void addCommand(String command) {
        commands.add(command);
    }

    public void start() {
        active = true;
        bossbar.setVisible(true);
        bossbar.setProgress(0.0);

        Bukkit.broadcastMessage(Utils.parseColors(displayName + " &7 has opened!"));
        expiry = new BukkitRunnable() {
            @Override
            public void run() {
                Bukkit.broadcastMessage(Utils.parseColors(displayName + " &7 has expired"));
                active = false;

            }
        }.runTaskLater(CubeOSlaviaCore.getInstance(), 50 * 60 * 20L);
        announcer = new BukkitRunnable() {
            @Override
            public void run() {
                Bukkit.broadcastMessage(Utils.parseColors(displayName + " &7 is still unclaimed!"));
            }

        }.runTaskLater(CubeOSlaviaCore.getInstance(), 25 * 60 * 20L);

    }

    public void claim(Player p) {
        holder = p;
        active = true;

        long a = System.currentTimeMillis() / 1000;
        final boolean[] m = {false, false, false};
        claimer = new BukkitRunnable() {
            @Override
            public void run() {
                long b = System.currentTimeMillis() / 1000;
                float progress = (b - a) / (float) time;
                if ((b - a) * 100 / time == 25 && !m[0]) {
                    Bukkit.getServer().broadcastMessage(Utils.parseColors(p.getDisplayName() + "&f&7 has captured &f25%&7 of " + displayName));
                    m[0] = true;
                }
                if ((b - a) * 100 / time == 50 && !m[1]) {
                    Bukkit.getServer().broadcastMessage(Utils.parseColors(p.getDisplayName() + "&f&7 has captured &f50%&7 of " + displayName));
                    m[1] = true;
                }
                if ((b - a) * 100 / time == 75 && !m[2]) {
                    Bukkit.getServer().broadcastMessage(Utils.parseColors(p.getDisplayName() + "&f&7 has captured &f75%&7 of " + displayName));
                    m[2] = true;
                }

                bossbar.setProgress(progress > 1.0 ? 1 : progress);
                bossbar.setTitle(Utils.parseColors(holder.getDisplayName() + "&f's Capture Progress: " + (b - a) * 100 / time) + "%");
                if (b - a >= time) {
                    active = false;
                    expiry.cancel();
                    announcer.cancel();
                    Bukkit.getServer().broadcastMessage(Utils.parseColors(p.getDisplayName() + " &7has captured " + displayName + "&7!"));
                    if (!commands.isEmpty()) {
                        ConsoleCommandSender console = Bukkit.getServer().getConsoleSender();
                        for (String command : commands)
                            Bukkit.dispatchCommand(console, command.replace("[player]", holder.getName()));
                    }
                    bossbar.removeAll();
                    bossbar.setVisible(false);
                    holder = null;
                    players.clear();
                    active = false;
                    this.cancel();
                }

            }
        }.runTaskTimer(CubeOSlaviaCore.getInstance(), 20L, 20L);

    }

    public void holderRemove() {
        claimer.cancel();
        bossbar.setProgress(0.0);
        if (players.isEmpty()) {
            holder = null;
        } else {
            claim(players.getFirst());
        }
    }

    public void playerEntry(Player p) {
        if (players.isEmpty() && active) claim(p);
        players.add(p);
        bossbar.addPlayer(p);
    }

    public void playerLeave(Player p) {
        players.remove(p);
        bossbar.removePlayer(p);
        if (p == holder) holderRemove();
    }

    public void stop() {
        if (active) {
            bossbar.removeAll();
            bossbar.setVisible(false);
            holder = null;
            players.clear();
            active = false;
            claimer.cancel();
            expiry.cancel();
            announcer.cancel();
        }
    }

    public boolean isActive() {
        return active;
    }

    public World getWorld() {
        return world;
    }
}
