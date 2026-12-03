package dev.mrcatcraft;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class RPPlugins extends JavaPlugin implements TabCompleter {

    private static final Pattern RANGE_PATTERN = Pattern.compile("^(-?\\d+)\\s*-\\s*(-?\\d+)$");
    private static final Pattern DICE_PATTERN = Pattern.compile("^(\\d*)d(\\d+)([+-]\\d+)?$", Pattern.CASE_INSENSITIVE);
    private final Map<String, String> formats = new HashMap<>();
    private final Map<String, String> emotes = new HashMap<>();
    private String language;
    private double messageDistance;
    private boolean useDistance;
    private double trySuccessChance;

    @Override
    public void onEnable() {
        reloadPluginConfig();
        if (getCommand("rp") != null) {
            Objects.requireNonNull(getCommand("rp")).setTabCompleter(this);
        }
        if (getCommand("roll") != null) {
            Objects.requireNonNull(getCommand("roll")).setTabCompleter(this);
        }
        if (getCommand("emote") != null) {
            Objects.requireNonNull(getCommand("emote")).setTabCompleter(this);
        }
        getLogger().info("RPPlugin " + getDescription().getVersion() + " enabled!");
    }

    @Override
    public void onDisable() {
        getLogger().info("RPPlugin disabled!");
    }

    public void reloadPluginConfig() {
        saveDefaultConfig();
        reloadConfig();
        FileConfiguration config = getConfig();

        this.language = config.getString("language", "en");
        this.messageDistance = Math.max(0.0, config.getDouble("settings.message_distance", 100.0));
        this.useDistance = config.getBoolean("settings.use_distance", true);
        double chance = config.getDouble("settings.try_success_chance", 0.5);
        this.trySuccessChance = Math.max(0.0, Math.min(1.0, chance));

        formats.clear();
        ConfigurationSection formatsSection = config.getConfigurationSection("formats");
        if (formatsSection != null) {
            for (String key : formatsSection.getKeys(false)) {
                formats.put(key, formatsSection.getString(key, ""));
            }
        }

        emotes.clear();
        ConfigurationSection emotesSection = config.getConfigurationSection("emotes");
        if (emotesSection != null) {
            for (String key : emotesSection.getKeys(false)) {
                emotes.put(key.toLowerCase(Locale.ROOT), emotesSection.getString(key, key));
            }
        }
    }

    private String colorize(String text) {
        return ChatColor.translateAlternateColorCodes('&', text == null ? "" : text);
    }

    private String applyPlaceholders(String template, Map<String, String> placeholders) {
        String result = template;
        for (Map.Entry<String, String> entry : placeholders.entrySet()) {
            result = result.replace("%" + entry.getKey() + "%", entry.getValue());
        }
        return colorize(result);
    }

    private String getFormat(String key, String fallback) {
        return formats.getOrDefault(key, fallback);
    }

    private String getMessage(String key) {
        String path = "messages." + language + "." + key;
        if (getConfig().contains(path)) {
            return colorize(getConfig().getString(path));
        }
        String fallbackPath = "messages.en." + key;
        if (getConfig().contains(fallbackPath)) {
            return colorize(getConfig().getString(fallbackPath));
        }
        return colorize("&c[Missing message: " + key + "]");
    }

    private void sendMessageNearby(Player sender, String formattedMessage, double radius) {
        if (!useDistance || radius <= 0.0) {
            for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
                onlinePlayer.sendMessage(formattedMessage);
            }
            return;
        }

        Location senderLocation = sender.getLocation();
        double radiusSquared = radius * radius;
        for (Player nearbyPlayer : Bukkit.getOnlinePlayers()) {
            if (nearbyPlayer.getWorld().equals(senderLocation.getWorld()) &&
                    nearbyPlayer.getLocation().distanceSquared(senderLocation) <= radiusSquared) {
                nearbyPlayer.sendMessage(formattedMessage);
            }
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String cmdName = command.getName().toLowerCase(Locale.ROOT);

        if ("rp".equals(cmdName)) {
            handleRpCommand(sender, args);
            return true;
        }

        if (!(sender instanceof Player player)) {
            sender.sendMessage(getMessage("player_only"));
            return true;
        }

        switch (cmdName) {
            case "me":
                handleMeCommand(player, args);
                break;
            case "do":
                handleDoCommand(player, args);
                break;
            case "roll":
                handleRollCommand(player, args);
                break;
            case "try":
                handleTryCommand(player, args);
                break;
            case "whisper":
                handleWhisperCommand(player, args);
                break;
            case "yell":
                handleYellCommand(player, args);
                break;
            case "emote":
                handleEmoteCommand(player, args);
                break;
            default:
                return false;
        }

        return true;
    }

    private void handleMeCommand(Player player, String[] args) {
        if (args.length == 0) {
            player.sendMessage(getMessage("me_usage"));
            return;
        }
        String action = String.join(" ", args);
        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("player", player.getName());
        placeholders.put("action", action);

        String message = applyPlaceholders(getFormat("me", "&d* %player% %action% *"), placeholders);
        sendMessageNearby(player, message, messageDistance);
    }

    private void handleDoCommand(Player player, String[] args) {
        if (args.length == 0) {
            player.sendMessage(getMessage("do_usage"));
            return;
        }
        String action = String.join(" ", args);
        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("player", player.getName());
        placeholders.put("action", action);

        String message = applyPlaceholders(getFormat("do", "&e* %action% (%player%) *"), placeholders);
        sendMessageNearby(player, message, messageDistance);
    }

    private void handleRollCommand(Player player, String[] args) {
        if (args.length == 0) {
            player.sendMessage(getMessage("roll_usage"));
            return;
        }

        String input = String.join("", args).trim();
        ThreadLocalRandom random = ThreadLocalRandom.current();

        // 1. Dice notation: [amount]d<sides>[+/-modifier]
        Matcher diceMatcher = DICE_PATTERN.matcher(input);
        if (diceMatcher.matches()) {
            int count = diceMatcher.group(1).isEmpty() ? 1 : Integer.parseInt(diceMatcher.group(1));
            int sides = Integer.parseInt(diceMatcher.group(2));
            int modifier = diceMatcher.group(3) == null ? 0 : Integer.parseInt(diceMatcher.group(3));

            if (count <= 0 || count > 100 || sides <= 0 || sides > 10000) {
                player.sendMessage(getMessage("positive_number"));
                return;
            }

            long sum = 0;
            for (int i = 0; i < count; i++) {
                sum += random.nextInt(sides) + 1;
            }
            long total = sum + modifier;

            Map<String, String> placeholders = new HashMap<>();
            placeholders.put("player", player.getName());
            placeholders.put("roll", String.valueOf(total));
            placeholders.put("expression", input);

            String message = applyPlaceholders(
                    getFormat("roll_dice", "&a%player% rolls %roll% (%expression%)"),
                    placeholders
            );
            sendMessageNearby(player, message, messageDistance);
            return;
        }

        // 2. Range notation: min-max
        Matcher rangeMatcher = RANGE_PATTERN.matcher(input);
        if (rangeMatcher.matches()) {
            int min = Integer.parseInt(rangeMatcher.group(1));
            int max = Integer.parseInt(rangeMatcher.group(2));
            if (min > max) {
                int temp = min;
                min = max;
                max = temp;
            }
            int roll = random.nextInt(min, (int) (max + 1L)) != 0 ? (int) random.nextLong(min, (long) max + 1L) : min;

            Map<String, String> placeholders = new HashMap<>();
            placeholders.put("player", player.getName());
            placeholders.put("roll", String.valueOf(roll));
            placeholders.put("min", String.valueOf(min));
            placeholders.put("max", String.valueOf(max));

            String message = applyPlaceholders(
                    getFormat("roll_range", "&a%player% rolls %roll% (%min%-%max%)"),
                    placeholders
            );
            sendMessageNearby(player, message, messageDistance);
            return;
        }

        // 3. Simple positive integer: 1..max
        try {
            int max = Integer.parseInt(input);
            if (max <= 0) {
                player.sendMessage(getMessage("positive_number"));
                return;
            }
            int roll = random.nextInt(max) + 1;

            Map<String, String> placeholders = new HashMap<>();
            placeholders.put("player", player.getName());
            placeholders.put("roll", String.valueOf(roll));
            placeholders.put("max", String.valueOf(max));

            String message = applyPlaceholders(
                    getFormat("roll_simple", "&a%player% rolls %roll% (1-%max%)"),
                    placeholders
            );
            sendMessageNearby(player, message, messageDistance);
        } catch (NumberFormatException ex) {
            player.sendMessage(getMessage("roll_usage"));
        }
    }

    private void handleTryCommand(Player player, String[] args) {
        if (args.length == 0) {
            player.sendMessage(getMessage("try_usage"));
            return;
        }

        String action = String.join(" ", args);
        boolean success = ThreadLocalRandom.current().nextDouble() < trySuccessChance;

        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("player", player.getName());
        placeholders.put("action", action);

        String template = success
                ? getFormat("try_success", "&9%player% tries to %action% and succeeds!")
                : getFormat("try_fail", "&9%player% tries to %action% and fails.");

        String message = applyPlaceholders(template, placeholders);
        sendMessageNearby(player, message, messageDistance);
    }

    private void handleWhisperCommand(Player player, String[] args) {
        if (args.length == 0) {
            player.sendMessage(getMessage("whisper_usage"));
            return;
        }

        String text = String.join(" ", args);
        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("player", player.getName());
        placeholders.put("message", text);

        String message = applyPlaceholders(getFormat("whisper", "&7[Whisper] %player%: %message%"), placeholders);
        sendMessageNearby(player, message, messageDistance * 0.5);
    }

    private void handleYellCommand(Player player, String[] args) {
        if (args.length == 0) {
            player.sendMessage(getMessage("yell_usage"));
            return;
        }

        String text = String.join(" ", args);
        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("player", player.getName());
        placeholders.put("message", text);

        String message = applyPlaceholders(getFormat("yell", "&c[Yell] %player%: %message%"), placeholders);
        sendMessageNearby(player, message, messageDistance * 2.0);
    }

    private void handleEmoteCommand(Player player, String[] args) {
        if (args.length == 0) {
            player.sendMessage(getMessage("emote_usage"));
            return;
        }

        String key = args[0].toLowerCase(Locale.ROOT);
        if (!emotes.containsKey(key)) {
            player.sendMessage(getMessage("emote_not_found"));
            return;
        }

        String emoteText = emotes.get(key);
        String target = args.length > 1 ? String.join(" ", Arrays.copyOfRange(args, 1, args.length)) : "";

        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("player", player.getName());
        placeholders.put("emote", emoteText);
        placeholders.put("target", target);

        String rawFormat = getFormat("emote", "&6* %player% %emote% %target% *");
        String message = applyPlaceholders(rawFormat, placeholders).replaceAll("\\s{2,}", " ").trim();
        sendMessageNearby(player, message, messageDistance);
    }

    private void handleRpCommand(CommandSender sender, String[] args) {
        if (args.length > 0 && "reload".equalsIgnoreCase(args[0])) {
            if (!sender.hasPermission("rpplugin.reload")) {
                sender.sendMessage(getMessage("no_permission"));
                return;
            }
            reloadPluginConfig();
            sender.sendMessage(getMessage("reloaded"));
            return;
        }

        if (args.length > 0 && "help".equalsIgnoreCase(args[0])) {
            sender.sendMessage(getMessage("help_header"));
            sender.sendMessage(getMessage("me_description"));
            sender.sendMessage(getMessage("do_description"));
            sender.sendMessage(getMessage("roll_description"));
            sender.sendMessage(getMessage("try_description"));
            sender.sendMessage(getMessage("whisper_description"));
            sender.sendMessage(getMessage("yell_description"));
            sender.sendMessage(getMessage("emote_description"));
            if (!emotes.isEmpty()) {
                sender.sendMessage(getMessage("emotes_list").replace("%emotes%", String.join(", ", emotes.keySet())));
            }
            sender.sendMessage(getMessage("help_description"));
            if (sender.hasPermission("rpplugin.reload")) {
                sender.sendMessage(getMessage("reload_description"));
            }
            return;
        }

        sender.sendMessage(getMessage("rp_help_usage"));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        String cmdName = command.getName().toLowerCase(Locale.ROOT);

        if ("rp".equals(cmdName) && args.length == 1) {
            List<String> options = new ArrayList<>(Collections.singletonList("help"));
            if (sender.hasPermission("rpplugin.reload")) {
                options.add("reload");
            }
            return filterPrefix(options, args[0]);
        }

        if ("roll".equals(cmdName) && args.length == 1) {
            List<String> examples = Arrays.asList("20", "100", "1-10", "1d20", "2d6+2", "1d20+5");
            return filterPrefix(examples, args[0]);
        }

        if ("emote".equals(cmdName)) {
            if (args.length == 1) {
                return filterPrefix(new ArrayList<>(emotes.keySet()), args[0]);
            }
            if (args.length == 2) {
                List<String> playerNames = Bukkit.getOnlinePlayers().stream()
                        .map(Player::getName)
                        .collect(Collectors.toList());
                return filterPrefix(playerNames, args[1]);
            }
        }

        return Collections.emptyList();
    }

    private List<String> filterPrefix(List<String> candidates, String prefix) {
        String lowerPrefix = prefix.toLowerCase(Locale.ROOT);
        return candidates.stream()
                .filter(item -> item.toLowerCase(Locale.ROOT).startsWith(lowerPrefix))
                .sorted()
                .collect(Collectors.toList());
    }
}