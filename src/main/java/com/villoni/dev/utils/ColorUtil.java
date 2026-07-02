package com.villoni.dev.utils;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import java.util.regex.Pattern;

public class ColorUtil {

    private static final Pattern COLOR_CLEANER = Pattern.compile("(?<!&r)&([0-9a-fA-F])");

    public static Component toComponent(String text) {
        if (text == null) return Component.empty();

        String fixedText = COLOR_CLEANER.matcher(text).replaceAll("&r&$1");

        return LegacyComponentSerializer.legacyAmpersand()
                .deserialize(fixedText)
                .decoration(TextDecoration.ITALIC, false);
    }

    public static String colorize(String text) {
        if (text == null) return "";

        String fixedText = COLOR_CLEANER.matcher(text).replaceAll("&r&$1");

        Component comp = LegacyComponentSerializer.legacyAmpersand().deserialize(fixedText);
        return LegacyComponentSerializer.legacySection().serialize(comp);
    }
}