package com.villoni.dev.gui;

import com.villoni.dev.managers.ContentManager;
import com.villoni.dev.utils.ColorUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class PlaceholderGUI {

    private final ContentManager manager;
    public static final Component GUI_TITLE = Component.text("§8Просмотр плейсхолдеров");

    public PlaceholderGUI(ContentManager manager) {
        this.manager = manager;
    }

    public void openGUI(Player player) {
        Set<String> keys = manager.getAllPlaceholderKeys();

        int invSize = 54;
        Inventory inv = Bukkit.createInventory(null, invSize, Component.text("§8Просмотр плейсхолдеров"));
        ItemStack filler = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta fillerMeta = filler.getItemMeta();
        if (fillerMeta != null) {
            fillerMeta.displayName(Component.empty());
            filler.setItemMeta(fillerMeta);
        }

        for (int i = 0; i < invSize; i++) {
            if (i < 9 || i >= 45 || i % 9 == 0 || i % 9 == 8) {
                inv.setItem(i, filler);
            }
        }

        int slot = 10;
        for (String key : keys) {
            if (slot % 9 == 8) slot += 2;
            if (slot >= 44) break;

            ItemStack item = new ItemStack(Material.PAPER);
            ItemMeta meta = item.getItemMeta();
            if (meta != null) {
                meta.displayName(Component.text("§e%vp_" + key + "%"));

                List<Component> lore = new ArrayList<>();
                lore.add(Component.text("§7Выведет под тебя:"));

                String val = manager.getPlaceholderValue(player, key);
                lore.add(Component.text(" §7» " + (val.isEmpty() ? "§c<пусто>" : ColorUtil.colorize(val))));
                lore.add(Component.text(""));
                lore.add(Component.text("§a▶ Нажми, что-бы скопировать"));

                meta.lore(lore);
                item.setItemMeta(meta);
            }
            inv.setItem(slot, item);
            slot++;
        }

        player.openInventory(inv);
        player.playSound(player.getLocation(), Sound.BLOCK_CHEST_OPEN, 0.5f, 1.2f);
    }

    public void handleVisualClick(Player player, ItemStack item) {
        if (item == null || item.getType() != Material.PAPER || item.getItemMeta() == null) return;

        String rawName = LegacyComponentSerializer.legacySection().serialize(item.getItemMeta().displayName());
        String placeholder = rawName.replaceAll("§e", "");

        Component message = Component.text(" \n" + manager.getLang("prefix") + "§7Кликни по тексту ")
                .append(Component.text("§e§n[" + placeholder + "]")
                        .clickEvent(ClickEvent.suggestCommand(placeholder))
                        .hoverEvent(HoverEvent.showText(Component.text("§7Нажми, чтобы скопировать §a" + placeholder))))
                .append(Component.text("\n "));

        player.sendMessage(message);
        player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.4f, 1.0f);
    }
}