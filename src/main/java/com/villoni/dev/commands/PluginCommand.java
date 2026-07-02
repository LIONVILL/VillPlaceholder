package com.villoni.dev.commands;

import com.villoni.dev.gui.PlaceholderGUI;
import com.villoni.dev.managers.ContentManager;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public class PluginCommand implements CommandExecutor, Listener {

    private final ContentManager manager;
    private final PlaceholderGUI gui;

    public PluginCommand(ContentManager manager, PlaceholderGUI gui) {
        this.manager = manager;
        this.gui = gui;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("vp.admin")) {
                sender.sendMessage(manager.getLang("no-permission"));
                return true;
            }
            manager.loadFiles().thenRun(() -> sender.sendMessage(manager.getLang("prefix") + manager.getLang("reload-success")));
            return true;
        }

        if (sender instanceof Player player) {
            if (!player.hasPermission("vp.gui")) {
                player.sendMessage(manager.getLang("no-permission"));
                return true;
            }
            gui.openGUI(player);
        } else {
            sender.sendMessage("Эта команда доступна только игрокам (для перезагрузки введите: /vp reload)");
        }
        return true;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        String title = LegacyComponentSerializer.legacySection().serialize(event.getView().title());

        if (!title.equals("§8Просмотр плейсхолдеров")) {
            return;
        }

        event.setCancelled(true);

        if (event.getClickedInventory() == null) {
            return;
        }

        if (event.getClickedInventory().equals(event.getView().getTopInventory())) {
            ItemStack clickedItem = event.getCurrentItem();

            if (clickedItem != null && !clickedItem.getType().isAir()) {
                if (event.getWhoClicked() instanceof Player player) {
                    gui.handleVisualClick(player, clickedItem);

                    player.closeInventory();
                }
            }
        }
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        String title = LegacyComponentSerializer.legacySection().serialize(event.getView().title());

        if (title.equals("§8Просмотр плейсхолдеров")) {
            event.setCancelled(true);
        }
    }
}