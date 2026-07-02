package com.villoni.dev.managers;

import com.villoni.dev.VillPlaceholder;
import com.villoni.dev.utils.ColorUtil;
import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.*;
import java.util.concurrent.CompletableFuture;

public class ContentManager {

    private final VillPlaceholder plugin;
    private final Map<String, String> placeholders = new HashMap<>();
    private final Map<String, List<Map<String, String>>> conditionalPlaceholders = new HashMap<>();
    private final Map<String, String> mathPlaceholders = new HashMap<>();
    private final Map<String, String> lang = new HashMap<>();

    public ContentManager(VillPlaceholder plugin) {
        this.plugin = plugin;
    }

    public CompletableFuture<Void> loadFiles() {
        return CompletableFuture.runAsync(() -> {
            plugin.saveDefaultConfig();
            plugin.reloadConfig();
            FileConfiguration config = plugin.getConfig();

            placeholders.clear();
            conditionalPlaceholders.clear();
            mathPlaceholders.clear();

            if (config.isConfigurationSection("placeholders")) {
                for (String key : config.getConfigurationSection("placeholders").getKeys(false)) {
                    placeholders.put(key, config.getString("placeholders." + key));
                }
            }

            if (config.isConfigurationSection("conditional_placeholders")) {
                ConfigurationSection section = config.getConfigurationSection("conditional_placeholders");
                for (String key : section.getKeys(false)) {
                    List<Map<String, String>> conditionsList = new ArrayList<>();
                    List<?> rawList = section.getList(key);
                    if (rawList != null) {
                        for (Object obj : rawList) {
                            if (obj instanceof Map<?, ?> rawMap) {
                                Map<String, String> conditionMap = new HashMap<>();
                                conditionMap.put("condition", String.valueOf(rawMap.get("condition")));
                                conditionMap.put("value", String.valueOf(rawMap.get("value")));
                                conditionsList.add(conditionMap);
                            }
                        }
                    }
                    conditionalPlaceholders.put(key, conditionsList);
                }
            }

            if (config.isConfigurationSection("math_placeholders")) {
                for (String key : config.getConfigurationSection("math_placeholders").getKeys(false)) {
                    mathPlaceholders.put(key, config.getString("math_placeholders." + key));
                }
            }

            File langFile = new File(plugin.getDataFolder(), "lang.yml");
            if (!langFile.exists()) {
                plugin.saveResource("lang.yml", false);
            }
            FileConfiguration langConfig = YamlConfiguration.loadConfiguration(langFile);
            lang.clear();
            for (String key : langConfig.getKeys(false)) {
                String val = langConfig.getString(key);
                if (val != null) {
                    lang.put(key, val.replace("&", "§"));
                }
            }
        });
    }


    public String getPlaceholderValue(OfflinePlayer player, String key) {
        if (mathPlaceholders.containsKey(key)) {
            String expression = mathPlaceholders.get(key);
            String parsedExpression = PlaceholderAPI.setPlaceholders(player, expression);

            try {
                double result = evaluateMath(parsedExpression);
                if (result == (long) result) {
                    return String.valueOf((long) result);
                }
                return String.valueOf(result);
            } catch (Exception e) {
                return "Math Error";
            }
        }

        String rawValue = "";

        if (placeholders.containsKey(key)) {
            rawValue = placeholders.get(key);
        }
        else if (conditionalPlaceholders.containsKey(key)) {
            for (Map<String, String> node : conditionalPlaceholders.get(key)) {
                String condition = node.get("condition");
                if (condition.equalsIgnoreCase("else") || evaluateCondition(player, condition)) {
                    rawValue = node.get("value");
                    break;
                }
            }
        }

        if (rawValue == null || rawValue.isEmpty()) return "";

        rawValue = PlaceholderAPI.setPlaceholders(player, rawValue);

        return ColorUtil.colorize(rawValue);
    }


    private boolean evaluateCondition(OfflinePlayer player, String condition) {
        String parsedCondition = PlaceholderAPI.setPlaceholders(player, condition);

        try {
            if (parsedCondition.contains("&&")) {
                String[] parts = parsedCondition.split("&&");
                for (String part : parts) {
                    if (!evaluateSingleCondition(part.trim())) return false;
                }
                return true;
            }
            return evaluateSingleCondition(parsedCondition);
        } catch (Exception e) {
            return false;
        }
    }

    private boolean evaluateSingleCondition(String singleCondition) {
        String[] operators = {"<=", ">=", "==", "!=", "<", ">"};
        for (String op : operators) {
            if (singleCondition.contains(op)) {
                String[] side = singleCondition.split(op);
                double left = Double.parseDouble(side[0].trim());
                double right = Double.parseDouble(side[1].trim());

                return switch (op) {
                    case "<=" -> left <= right;
                    case ">=" -> left >= right;
                    case "==" -> left == right;
                    case "!=" -> left != right;
                    case "<" -> left < right;
                    case ">" -> left > right;
                    default -> false;
                };
            }
        }
        return false;
    }


    private double evaluateMath(String str) {
        return new Object() {
            int pos = -1, ch;

            void nextChar() {
                ch = (++pos < str.length()) ? str.charAt(pos) : -1;
            }

            boolean eat(int charToEat) {
                while (ch == ' ') nextChar();
                if (ch == charToEat) {
                    nextChar();
                    return true;
                }
                return false;
            }

            double parse() {
                nextChar();
                double x = parseExpression();
                if (pos < str.length()) throw new RuntimeException("Unexpected: " + (char)ch);
                return x;
            }

            double parseExpression() {
                double x = parseTerm();
                for (;;) {
                    if      (eat('+')) x += parseTerm();
                    else if (eat('-')) x -= parseTerm();
                    else return x;
                }
            }

            double parseTerm() {
                double x = parseFactor();
                for (;;) {
                    if      (eat('*')) x *= parseFactor();
                    else if (eat('/')) x /= parseFactor();
                    else return x;
                }
            }

            double parseFactor() {
                if (eat('+')) return parseFactor();
                if (eat('-')) return -parseFactor();

                double x;
                int startPos = this.pos;
                if (eat('(')) {
                    x = parseExpression();
                    eat(')');
                } else if ((ch >= '0' && ch <= '9') || ch == '.') {
                    while ((ch >= '0' && ch <= '9') || ch == '.') nextChar();
                    x = Double.parseDouble(str.substring(startPos, this.pos));
                } else {
                    throw new RuntimeException("Unexpected: " + (char)ch);
                }

                return x;
            }
        }.parse();
    }

    public Set<String> getAllPlaceholderKeys() {
        Set<String> allKeys = new HashSet<>(placeholders.keySet());
        allKeys.addAll(conditionalPlaceholders.keySet());
        allKeys.addAll(mathPlaceholders.keySet());
        return allKeys;
    }

    public String getLang(String key) {
        return lang.getOrDefault(key, "Missing lang key: " + key);
    }
}