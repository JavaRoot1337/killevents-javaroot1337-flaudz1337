package ru.javaroot;

import java.sql.SQLException;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import ru.javaroot.command.KillEventCmd;
import ru.javaroot.config.ConfigStore;
import ru.javaroot.config.Text;
import ru.javaroot.event.KillEventMgr;
import ru.javaroot.hook.PlaceholderHook;
import ru.javaroot.list.EventList;
import ru.javaroot.reward.RewardService;
import ru.javaroot.reward.PlayerPointsReward;
import ru.javaroot.reward.PointsReward;
import ru.javaroot.storage.HistoryDb;
import ru.javaroot.ui.EventUi;
import ru.javaroot.ui.HistoryGui;

public class KillEvent extends JavaPlugin {
    private ConfigStore files;
    private Text text;
    private HistoryDb history;
    private KillEventMgr manager;
    private PlaceholderHook placeholderHook;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        saveResource("locale/message_ru.yml", false);
        saveResource("locale/message_en.yml", false);
        files = new ConfigStore(this);
        text = new Text(files);
        history = new HistoryDb(this);
        try {
            history.initialize();
        } catch (SQLException exception) {
            getLogger().severe("[storage] Не удалось открыть SQLite: " + exception.getMessage());
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }

        EventUi ui = new EventUi(this, files, text);
        PointsReward points = Bukkit.getPluginManager().isPluginEnabled("PlayerPoints")
                ? new PlayerPointsReward() : null;
        RewardService rewards = new RewardService(text, points);
        manager = new KillEventMgr(this, files, text, history, rewards, ui);
        HistoryGui historyGui = new HistoryGui(files, text, history);
        getServer().getPluginManager().registerEvents(new EventList(manager, files, text), this);
        getServer().getPluginManager().registerEvents(historyGui, this);

        KillEventCmd command = new KillEventCmd(this, files, text, manager, historyGui);
        if (getCommand("killevent") != null) {
            getCommand("killevent").setExecutor(command);
            getCommand("killevent").setTabCompleter(command);
        }

        if (Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            placeholderHook = new PlaceholderHook(this, manager);
            if (placeholderHook.register()) {
                text.setPlaceholderParser(placeholderHook);
            }
        }
        manager.startTicker();
    }

    @Override
    public void onDisable() {
        if (placeholderHook != null) {
            placeholderHook.close();
            placeholderHook = null;
        }
        if (manager != null) {
            manager.close();
            manager = null;
        }
        history = null;
    }

    public void reloadPlugin() {
        files.reload();
        manager.reload();
    }
}
