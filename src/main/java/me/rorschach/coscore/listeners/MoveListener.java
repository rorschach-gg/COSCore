package me.rorschach.coscore.listeners;

import me.rorschach.coscore.CubeOSlaviaCore;
import me.rorschach.coscore.classes.KothRegion;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerTeleportEvent;

public class MoveListener implements Listener {

    @EventHandler
    public static void onPlayerMove(PlayerMoveEvent e) {
        int fx = e.getFrom().getBlockX();
        int tx = e.getTo().getBlockX();

        int fz = e.getFrom().getBlockZ();
        int tz = e.getTo().getBlockZ();

        if (fx != tx || fz != tz) {
            if (CubeOSlaviaCore.getInstance().activeKoth == null) return;
            KothRegion koth = CubeOSlaviaCore.getInstance().activeKoth;
            if (!e.getFrom().getWorld().equals(koth.getWorld())) return;

            if (koth.isInRegion(tx, tz)) {
                if (!koth.isInRegion(fx, fz)) {
                    koth.playerEntry(e.getPlayer());
                }
            } else {
                if (koth.isInRegion(fx, fz)) {
                    koth.playerLeave(e.getPlayer());
                }
            }


        }
    }

    @EventHandler
    public static void onTeleport(PlayerTeleportEvent e) {
        int fx = e.getFrom().getBlockX();
        int tx = e.getTo().getBlockX();

        int fz = e.getFrom().getBlockZ();
        int tz = e.getTo().getBlockZ();

        if (CubeOSlaviaCore.getInstance().activeKoth == null) return;
        KothRegion koth = CubeOSlaviaCore.getInstance().activeKoth;
        if (!e.getFrom().getWorld().equals(koth.getWorld())) return;

        if (koth.isInRegion(fx, fz)) {
            if (!koth.isInRegion(tx, tz)) {
                koth.playerLeave(e.getPlayer());
            }
        }
    }

    @EventHandler
    public static void onDeath(PlayerDeathEvent e) {
        int x = e.getPlayer().getLocation().getBlockX();
        int z = e.getPlayer().getLocation().getBlockZ();


        if (CubeOSlaviaCore.getInstance().activeKoth == null) return;
        KothRegion koth = CubeOSlaviaCore.getInstance().activeKoth;
        if (!e.getPlayer().getWorld().equals(koth.getWorld())) return;

        if (koth.isInRegion(x, z)) {
            koth.playerLeave(e.getPlayer());
        }
    }
}
