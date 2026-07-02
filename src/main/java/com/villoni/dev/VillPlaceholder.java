package com.villoni.dev;

import com.villoni.dev.commands.PluginCommand;
import com.villoni.dev.gui.PlaceholderGUI;
import com.villoni.dev.managers.ContentManager;
import com.villoni.dev.papi.PlaceholderHook;
import org.bukkit.plugin.java.JavaPlugin;

public final class VillPlaceholder extends JavaPlugin {

    private ContentManager contentManager;
    private PlaceholderHook placeholderHook;

    @Override
    public void onEnable() {
        this.contentManager = new ContentManager(this);

        this.contentManager.loadFiles().thenRun(() -> {
            getLogger().info("Конфигурация и локализация успешно загружены!");
        });

        if (getServer().getPluginManager().getPlugin("PlaceholderAPI") != null) {
            this.placeholderHook = new PlaceholderHook(this.contentManager);
            this.placeholderHook.register();
            getLogger().info("Интеграция с PlaceholderAPI успешно зарегистрирована.");
        } else {
            getLogger().warning("PlaceholderAPI не найден! Кастомные плейсхолдеры работать не будут.");
        }

        PlaceholderGUI gui = new PlaceholderGUI(this.contentManager);

        PluginCommand pluginCommand = new PluginCommand(this.contentManager, gui);
        if (this.getCommand("vp") != null) {
            this.getCommand("vp").setExecutor(pluginCommand);
        }

        this.getServer().getPluginManager().registerEvents(pluginCommand, this);
    }



    @Override
    public void onDisable() {
        if (this.placeholderHook != null) {
            this.placeholderHook.unregister();
        }
    }

    public ContentManager getContentManager() {
        return contentManager;
    }
}