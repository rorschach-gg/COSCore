package me.rorschach.coscore;

import me.rorschach.coscore.classes.KothRegion;
import me.rorschach.coscore.classes.KothRunner;
import me.rorschach.coscore.commands.CosCommand;
import me.rorschach.coscore.commands.EmojisCommand;
import me.rorschach.coscore.commands.KothCommand;
import me.rorschach.coscore.hooks.ProtocolLibHook;
import me.rorschach.coscore.listeners.ChatListener;
import me.rorschach.coscore.listeners.JoinListener;
import me.rorschach.coscore.listeners.MoveListener;
import me.rorschach.coscore.listeners.SmithingListener;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.SmithingTransformRecipe;
import org.bukkit.plugin.java.JavaPlugin;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Objects;

public final class CubeOSlaviaCore extends JavaPlugin {

    public KothRegion activeKoth;

    public static CubeOSlaviaCore getInstance() {
        return getPlugin(CubeOSlaviaCore.class);
    }

    public final ArrayList<NamespacedKey> registeredRecipes = new ArrayList<>();

    @Override
    public void onEnable() {
        getLogger().info("Plugin has been enabled");
        getServer().getPluginManager().registerEvents(new ChatListener(), this);
        getServer().getPluginManager().registerEvents(new MoveListener(), this);
        getServer().getPluginManager().registerEvents(new JoinListener(), this);
        getServer().getPluginManager().registerEvents(new SmithingListener(), this);

        Objects.requireNonNull(getCommand("cos")).setExecutor(new CosCommand());
        Objects.requireNonNull(getCommand("emojis")).setExecutor(new EmojisCommand());
        Objects.requireNonNull(getCommand("koth")).setExecutor(new KothCommand());
        CosConfig.getInstance().load();
        registerCustomRecipe();

        if (Bukkit.getPluginManager().getPlugin("ProtocolLib") != null) {
            ProtocolLibHook.register();
        }

        new KothRunner() {
            @Override
            public void run() {

                currentHour = LocalDateTime.now().getHour();
                if (currentHour > prevHour) {

                    activeKoth = CosConfig.getInstance().getKothFromTime(currentHour);
                    activeKoth.start();


                    prevHour = currentHour;
                }
            }
        }.runTaskTimer(this, 0L, 5 * 20L);
    }

    @Override
    public void onDisable() {
        getLogger().info("Plugin has been disabled");
        if (activeKoth != null) {
            activeKoth.stop();
        }

        for (NamespacedKey n : registeredRecipes) {
            Bukkit.getServer().removeRecipe(n);
        }
        CosConfig.getInstance().save();
    }

    public void registerCustomRecipe() {

        NamespacedKey key = new NamespacedKey(this, "ApplySteelSword");

        // Dummy
        // SmithingTransformRecipe(Key, Result, Template, Base, Addition)
        SmithingTransformRecipe recipe = new SmithingTransformRecipe(
                key,
                new ItemStack(Material.IRON_SWORD), // Result
                new RecipeChoice.MaterialChoice(Material.PAPER),
                new RecipeChoice.MaterialChoice(Material.IRON_SWORD), // Base item
                RecipeChoice.empty() // Addition
        );

        registeredRecipes.add(key);

        Bukkit.getServer().addRecipe(recipe);
        getLogger().info("Recipe Added!");
    }
}
