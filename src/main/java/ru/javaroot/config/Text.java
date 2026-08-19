package ru.javaroot.config;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import ru.javaroot.hook.PlaceholderParser;

public class Text {
    private static final Pattern HEX = Pattern.compile("&(#?[0-9a-fA-F]{6})");
    private static final Map<Character, String> COLORS = createColors();
    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();
    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.legacySection();
    private final ConfigStore files;
    private PlaceholderParser placeholderParser;

    public Text(ConfigStore files) {
        this.files = files;
    }

    public void setPlaceholderParser(PlaceholderParser placeholderParser) {
        this.placeholderParser = placeholderParser;
    }

    public String message(String path, Map<String, String> values, Player player) {
        return render(files.message(path), values, player);
    }

    public String render(String value, Map<String, String> values, Player player) {
        if (value == null) {
            return "";
        }

        String result = value;
        for (Map.Entry<String, String> entry : values.entrySet()) {
            result = result.replace("%" + entry.getKey() + "%", entry.getValue());
        }
        if (placeholderParser != null && player != null) {
            result = placeholderParser.parse(player, result);
        }
        return LEGACY.serialize(MINI_MESSAGE.deserialize(toMiniMessage(result)));
    }

    public void send(CommandSender sender, String path) {
        send(sender, path, Collections.emptyMap(), sender instanceof Player ? (Player) sender : null);
    }

    public void send(CommandSender sender, String path, Map<String, String> values, Player player) {
        String message = message(path, values, player);
        if (!message.isEmpty()) {
            sender.sendMessage(message);
        }
    }

    @SuppressWarnings("deprecation")
    public void broadcast(String path, Map<String, String> values) {
        String message = message(path, values, null);
        if (!message.isEmpty()) {
            Bukkit.broadcastMessage(message);
        }
    }

    public List<String> messageList(String path) {
        return files.messageList(path);
    }

    private static String toMiniMessage(String value) {
        StringBuilder result = new StringBuilder(value.length());
        for (int index = 0; index < value.length(); index++) {
            char current = value.charAt(index);
            if ((current == '&' || current == '§') && index + 1 < value.length()) {
                if (current == '&' && index + 7 < value.length() && value.charAt(index + 1) == 'x') {
                    StringBuilder hex = new StringBuilder(6);
                    int cursor = index + 2;
                    while (cursor + 1 < value.length() && hex.length() < 6 && value.charAt(cursor) == '&') {
                        hex.append(value.charAt(cursor + 1));
                        cursor += 2;
                    }
                    if (hex.length() == 6) {
                        result.append("<#").append(hex).append('>');
                        index = cursor - 1;
                        continue;
                    }
                }
                if (current == '&' && index + 7 < value.length() && value.charAt(index + 1) == '#') {
                    Matcher matcher = HEX.matcher(value.substring(index, index + 8));
                    if (matcher.matches()) {
                        result.append("<#").append(matcher.group(1).substring(1)).append('>');
                        index += 7;
                        continue;
                    }
                }
                String tag = COLORS.get(Character.toLowerCase(value.charAt(index + 1)));
                if (tag != null) {
                    result.append(tag);
                    index++;
                    continue;
                }
            }
            result.append(current);
        }
        return result.toString();
    }

    private static Map<Character, String> createColors() {
        Map<Character, String> colors = new HashMap<>();
        colors.put('0', "<black>");
        colors.put('1', "<dark_blue>");
        colors.put('2', "<dark_green>");
        colors.put('3', "<dark_aqua>");
        colors.put('4', "<dark_red>");
        colors.put('5', "<dark_purple>");
        colors.put('6', "<gold>");
        colors.put('7', "<gray>");
        colors.put('8', "<dark_gray>");
        colors.put('9', "<blue>");
        colors.put('a', "<green>");
        colors.put('b', "<aqua>");
        colors.put('c', "<red>");
        colors.put('d', "<light_purple>");
        colors.put('e', "<yellow>");
        colors.put('f', "<white>");
        colors.put('k', "<obfuscated>");
        colors.put('l', "<bold>");
        colors.put('m', "<strikethrough>");
        colors.put('n', "<underlined>");
        colors.put('o', "<italic>");
        colors.put('r', "<reset>");
        return colors;
    }
}
