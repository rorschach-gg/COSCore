package me.rorschach.coscore.listeners;

import me.rorschach.coscore.Keys;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.PrepareSmithingEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.components.CustomModelDataComponent;

import java.util.List;

public class SmithingListener implements Listener {

    @EventHandler
    public static void onPrepareSmith(PrepareSmithingEvent e) {
        ItemStack sword = e.getInventory().getInputEquipment();
        ItemStack skin = e.getInventory().getInputTemplate();
        if (sword != null && sword.getType() == Material.IRON_SWORD) {
            if (skin != null && skin.getItemMeta().getPersistentDataContainer().has(Keys.STEEL_SWORD)) {

                ItemMeta swordMeta = sword.getItemMeta();
                CustomModelDataComponent model = swordMeta.getCustomModelDataComponent();
                if (model != null) {
                    model.setStrings(List.of(Keys.STEEL_SWORD.getKey()));
                }

                swordMeta.setCustomModelDataComponent(model);

                ItemStack newsword = new ItemStack(Material.IRON_SWORD);
                newsword.setItemMeta(swordMeta);

                e.setResult(newsword);
            } else {
                e.setResult(null);
            }
        }
    }
}
