package me.rorschach.coscore.commands;

import me.rorschach.coscore.CosConfig;
import me.rorschach.coscore.CubeOSlaviaCore;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class KothCommand implements CommandExecutor, TabExecutor {

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String @NotNull [] args) {

        if (args[0].equalsIgnoreCase("start")) {
            if (!sender.isOp()) return false;
            CubeOSlaviaCore.getInstance().activeKoth = CosConfig.getInstance().getKothFromTime(Integer.parseInt(args[1]));
            CubeOSlaviaCore.getInstance().activeKoth.start();

            Bukkit.getServer().broadcastMessage("Koth started");
            return true;
        }
        return false;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String @NotNull [] args) {
        return List.of();
    }
}
