package ru.javaroot.command;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import ru.javaroot.KillEvent;
import ru.javaroot.config.ConfigStore;
import ru.javaroot.config.Text;
import ru.javaroot.event.DurationParser;
import ru.javaroot.event.KillEventMgr;
import ru.javaroot.ui.HistoryGui;

public class KillEventCmd implements CommandExecutor, TabCompleter {
    private final KillEvent plugin;
    private final ConfigStore files;
    private final Text text;
    private final KillEventMgr manager;
    private final HistoryGui historyGui;

    public KillEventCmd(KillEvent plugin, ConfigStore files, Text text, KillEventMgr manager, HistoryGui historyGui) {
        this.plugin = plugin;
        this.files = files;
        this.text = text;
        this.manager = manager;
        this.historyGui = historyGui;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            return help(sender);
        }
        String action = args[0].toLowerCase(Locale.ROOT);
        if (action.equals("help")) {
            return help(sender);
        }
        if (action.equals("events")) {
            return events(sender, args);
        }
        if (!sender.hasPermission("killevent.admin")) {
            text.send(sender, "no-permission");
            return true;
        }
        switch (action) {
            case "start":
                return start(sender, args, false);
            case "randomstart":
                return start(sender, args, true);
            case "add":
                return add(sender, args);
            case "stop":
                return stop(sender);
            case "reload":
                plugin.reloadPlugin();
                text.send(sender, "reload");
                return true;
            default:
                return help(sender);
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return filter(Arrays.asList("start", "randomstart", "add", "stop", "reload", "events", "help"), args[0]);
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("start")) {
            return filter(Bukkit.getOnlinePlayers().stream().map(Player::getName).collect(Collectors.toList()), args[1]);
        }
        if (args[0].equalsIgnoreCase("start") && args.length == 3) {
            return filter(rewardSuggestions(), args[2]);
        }
        if (args[0].equalsIgnoreCase("start") && args.length >= 4) {
            return filter(durationSuggestions(), args[args.length - 1]);
        }
        if (args[0].equalsIgnoreCase("randomstart") && args.length == 2) {
            return filter(rewardSuggestions(), args[1]);
        }
        if (args[0].equalsIgnoreCase("randomstart") && args.length >= 3) {
            return filter(durationSuggestions(), args[args.length - 1]);
        }
        if (args[0].equalsIgnoreCase("add") && args.length == 2) {
            return filter(durationSuggestions(), args[1]);
        }
        if (args[0].equalsIgnoreCase("events") && args.length == 2) {
            return filter(Arrays.asList("1", "2", "3"), args[1]);
        }
        return Collections.emptyList();
    }

    private List<String> rewardSuggestions() {
        return Arrays.asList("100", "500", "1000", "\"lp user %winner% parent add vip\"");
    }

    private List<String> durationSuggestions() {
        return Arrays.asList("5с", "10м", "1ч", "1д");
    }

    private boolean help(CommandSender sender) {
        Player player = sender instanceof Player ? (Player) sender : null;
        for (String line : text.messageList("help")) {
            sender.sendMessage(text.render(line, Collections.emptyMap(), player));
        }
        return true;
    }

    private boolean start(CommandSender sender, String[] args, boolean random) {
        int rewardStart = random ? 1 : 2;
        if ((!random && args.length < 4) || (random && args.length < 3)) {
            return help(sender);
        }
        if (manager.active()) {
            text.send(sender, "event-active");
            return true;
        }
        long duration = duration(args[args.length - 1], sender);
        if (duration < 0L) {
            return true;
        }
        String reward = joined(args, rewardStart, args.length - 1);
        if (reward.isEmpty()) {
            text.send(sender, "reward-invalid");
            return true;
        }

        Player target = random ? randomTarget() : Bukkit.getPlayerExact(args[1]);
        if (target == null) {
            text.send(sender, "target-not-found");
            return true;
        }
        if (random && target.hasPermission(files.config().getString("random.exclude-permission"))) {
            text.send(sender, "target-excluded");
            return true;
        }
        if (!manager.start(target, reward, duration)) {
            text.send(sender, "event-active");
        }
        return true;
    }

    private boolean add(CommandSender sender, String[] args) {
        if (args.length != 2) {
            return help(sender);
        }
        long duration = DurationParser.parseMillis(args[1]);
        if (duration < 0L) {
            text.send(sender, "invalid-duration");
            return true;
        }
        if (!manager.addTime(duration)) {
            text.send(sender, "event-inactive");
            return true;
        }
        return true;
    }

    private boolean stop(CommandSender sender) {
        if (!manager.stop()) {
            text.send(sender, "event-inactive");
        }
        return true;
    }

    private boolean events(CommandSender sender, String[] args) {
        if (!sender.hasPermission("killevent.events")) {
            text.send(sender, "no-permission");
            return true;
        }
        if (!(sender instanceof Player)) {
            text.send(sender, "player-only");
            return true;
        }
        int page = 1;
        if (args.length > 1) {
            try {
                page = Math.max(1, Integer.parseInt(args[1]));
            } catch (NumberFormatException exception) {
                return help(sender);
            }
        }
        historyGui.open((Player) sender, page);
        return true;
    }

    private long duration(String value, CommandSender sender) {
        long parsed = DurationParser.parseMillis(value);
        if (parsed < 0L) {
            text.send(sender, "invalid-duration");
            return -1L;
        }
        long max = DurationParser.parseMillis(files.config().getString("event.max-duration"));
        if (parsed > max) {
            text.send(sender, "duration-too-long");
            return -1L;
        }
        return parsed;
    }

    private Player randomTarget() {
        List<Player> players = new ArrayList<>();
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (!player.hasPermission(files.config().getString("random.exclude-permission"))) {
                players.add(player);
            }
        }
        return players.isEmpty() ? null : players.get(ThreadLocalRandom.current().nextInt(players.size()));
    }

    private String joined(String[] args, int from, int to) {
        String value = String.join(" ", Arrays.copyOfRange(args, from, to)).trim();
        if (value.length() >= 2 && value.startsWith("\"") && value.endsWith("\"")) {
            return value.substring(1, value.length() - 1);
        }
        return value;
    }

    private List<String> filter(List<String> values, String prefix) {
        String lower = prefix.toLowerCase(Locale.ROOT);
        return values.stream().filter(value -> value.toLowerCase(Locale.ROOT).startsWith(lower))
                .collect(Collectors.toList());
    }
}
