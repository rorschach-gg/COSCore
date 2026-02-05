package me.rorschach.coscore.commands;

import me.rorschach.coscore.CosConfig;
import me.rorschach.coscore.CubeOSlaviaCore;
import me.rorschach.coscore.Keys;
import me.rorschach.coscore.Utils;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class CosCommand implements CommandExecutor, TabExecutor {
    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String @NotNull [] args) {

        if (args.length > 1) return false;

        if (!sender.hasPermission("cos.command.cos")) {
            sender.sendMessage(Utils.parseColors("&cYou don't have permission!"));
            return true;
        }

        if (args.length == 1) {
            if (args[0].equalsIgnoreCase("reload")) {
                CosConfig.getInstance().load();
                CubeOSlaviaCore.getInstance().getLogger().info("Configs Reloaded");
                sender.sendMessage(Utils.parseColors("&7Configs Reloaded"));
                return true;

            }
            if (args[0].equalsIgnoreCase("item")) {
                if (!(sender instanceof Player)) {
                    sender.sendMessage(Utils.parseColors("&cOnly players can use this command!"));
                    return true;
                }

                Player p = (Player) sender;
                ItemStack skin = new ItemStack(Material.PAPER);
                ItemMeta skinMeta = skin.getItemMeta();
                skinMeta.setDisplayName(Utils.parseColors("&7Steel Sword Skin"));
                skinMeta.getPersistentDataContainer().set(Keys.STEEL_SWORD, PersistentDataType.BOOLEAN, true);
                skin.setItemMeta(skinMeta);

                p.getInventory().addItem(skin);

                sender.sendMessage(Utils.parseColors("&7Item recieved"));
                return true;
            }

        }


        return false;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String @NotNull [] args) {

        if (args.length == 1)
            return Arrays.asList("reload", "item");

        return new ArrayList<>();
    }
}
