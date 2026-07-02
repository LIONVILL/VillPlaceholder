package com.villoni.dev.papi;

import com.villoni.dev.managers.ContentManager;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;

public class PlaceholderHook extends PlaceholderExpansion {

    private final ContentManager manager;

    public PlaceholderHook(ContentManager manager) {
        this.manager = manager;
    }

    @Override
    public @NotNull String getIdentifier() {
        return "vp";
    }

    @Override
    public @NotNull String getAuthor() {
        return "Villoni";
    }

    @Override
    public @NotNull String getVersion() {
        return "1.0.0";
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public String onRequest(OfflinePlayer player, @NotNull String params) {
        return manager.getPlaceholderValue(player, params);
    }
}