package me.rorschach.coscore.classes;

import org.bukkit.scheduler.BukkitRunnable;

import java.time.LocalDateTime;

public class KothRunner extends BukkitRunnable {

    public int prevHour;
    public int currentHour;

    @Override
    public void run() {

    }

    public KothRunner() {
        prevHour = LocalDateTime.now().getHour();
        currentHour = LocalDateTime.now().getHour();
    }
}
