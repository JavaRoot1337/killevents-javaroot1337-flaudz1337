package ru.javaroot.ui;

import java.util.Map;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import ru.javaroot.config.ConfigStore;
import ru.javaroot.config.Text;

public class EventUi {
    private final JavaPlugin plugin;
    private final ConfigStore files;
    private final Text text;
    private BossBar bossBar;

    public EventUi(JavaPlugin plugin, ConfigStore files, Text text) {
        this.plugin = plugin;
        this.files = files;
        this.text = text;
        this.bossBar = createBossBar();
        this.bossBar.setVisible(false);
    }

    public void show(String bossbarText, Map<String, String> values, double progress) {
        bossBar.setTitle(text.render(bossbarText, values, null));
        bossBar.setProgress(Math.max(0.0, Math.min(1.0, progress)));
        bossBar.setVisible(true);
        for (Player player : Bukkit.getOnlinePlayers()) {
            bossBar.addPlayer(player);
        }
    }

    public void refresh(String bossbarText, Map<String, String> values, double progress) {
        if (!bossBar.isVisible()) {
            show(bossbarText, values, progress);
            return;
        }
        bossBar.setTitle(text.render(bossbarText, values, null));
        bossBar.setProgress(Math.max(0.0, Math.min(1.0, progress)));
    }

    public void hide() {
        bossBar.removeAll();
        bossBar.setVisible(false);
    }

    public void reload() {
        boolean visible = bossBar.isVisible();
        bossBar.removeAll();
        bossBar = createBossBar();
        bossBar.setVisible(visible);
        if (visible) {
            for (Player player : Bukkit.getOnlinePlayers()) {
                bossBar.addPlayer(player);
            }
        }
    }

    public void join(Player player) {
        if (bossBar.isVisible()) {
            bossBar.addPlayer(player);
        }
    }

    public void quit(Player player) {
        bossBar.removePlayer(player);
    }

    public void title(String section, Map<String, String> values) {
        String title = files.config().getString("titles." + section + ".title");
        String subtitle = files.config().getString("titles." + section + ".subtitle");
        int fadeIn = files.config().getInt("titles." + section + ".fade-in");
        int stay = files.config().getInt("titles." + section + ".stay");
        int fadeOut = files.config().getInt("titles." + section + ".fade-out");
        for (Player player : Bukkit.getOnlinePlayers()) {
            player.sendTitle(text.render(title, values, player), text.render(subtitle, values, player),
                    fadeIn, stay, fadeOut);
        }
    }

    public void sound(String name) {
        String configured = files.config().getString("sounds." + name);
        if (configured == null || configured.trim().isEmpty()) {
            return;
        }
        try {
            Sound sound = Sound.valueOf(configured.toUpperCase());
            float volume = (float) files.config().getDouble("sounds.volume");
            float pitch = (float) files.config().getDouble("sounds.pitch");
            for (Player player : Bukkit.getOnlinePlayers()) {
                player.playSound(player.getLocation(), sound, volume, pitch);
            }
        } catch (IllegalArgumentException exception) {
            plugin.getLogger().warning("[ui] Неизвестный звук в config.yml: " + configured);
        }
    }

    public void close() {
        hide();
    }

    private BossBar createBossBar() {
        return Bukkit.createBossBar("", barColor(), barStyle());
    }

    private BarColor barColor() {
        try {
            return BarColor.valueOf(files.config().getString("bossbar.color").toUpperCase());
        } catch (IllegalArgumentException | NullPointerException exception) {
            return BarColor.WHITE;
        }
    }

    private BarStyle barStyle() {
        try {
            return BarStyle.valueOf(files.config().getString("bossbar.style").toUpperCase());
        } catch (IllegalArgumentException | NullPointerException exception) {
            return BarStyle.SOLID;
        }
    }
}
