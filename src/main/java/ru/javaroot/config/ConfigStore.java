package ru.javaroot.config;

import java.io.File;
import java.util.List;
import java.util.Locale;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import ru.javaroot.event.DurationParser;

public class ConfigStore {
    private final JavaPlugin plugin;
    private FileConfiguration config;
    private FileConfiguration messages;

    public ConfigStore(JavaPlugin plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        plugin.reloadConfig();
        config = plugin.getConfig();
        String locale = config.getString("locale");
        if (!"en".equalsIgnoreCase(locale)) {
            locale = "ru";
        }
        messages = YamlConfiguration.loadConfiguration(
                new File(plugin.getDataFolder(), "locale/message_" + locale.toLowerCase(Locale.ROOT) + ".yml"));
    }

    public FileConfiguration config() {
        return config;
    }

    public String message(String path) {
        return messages.getString(path);
    }

    public List<String> messageList(String path) {
        return messages.getStringList(path);
    }

    public String formatDuration(long millis) {
        return DurationParser.formatMillis(millis,
                config.getString("time.seconds"),
                config.getString("time.minutes"),
                config.getString("time.hours"),
                config.getString("time.days"));
    }

    public String pointsLabel() {
        return config.getString("display.points");
    }

    public String displayStatus(String status) {
        return config.getString("display.status." + status.toLowerCase(Locale.ROOT));
    }

    public String displayReason(String reason) {
        return config.getString("display.reason." + reason);
    }
}
