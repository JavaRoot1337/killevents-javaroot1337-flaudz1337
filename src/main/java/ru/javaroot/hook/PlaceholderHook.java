package ru.javaroot.hook;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import ru.javaroot.event.KillEventMgr;

public class PlaceholderHook implements PlaceholderParser {
    private final Expansion expansion;

    public PlaceholderHook(JavaPlugin plugin, KillEventMgr manager) {
        this.expansion = new Expansion(plugin, manager);
    }

    public boolean register() {
        return expansion.register();
    }

    public void close() {
        expansion.unregister();
    }

    @Override
    public String parse(Player player, String value) {
        return me.clip.placeholderapi.PlaceholderAPI.setPlaceholders(player, value);
    }

    private static class Expansion extends PlaceholderExpansion {
        private final JavaPlugin plugin;
        private final KillEventMgr manager;

        private Expansion(JavaPlugin plugin, KillEventMgr manager) {
            this.plugin = plugin;
            this.manager = manager;
        }

        @Override
        public String getIdentifier() {
            return "killevent";
        }

        @Override
        public String getAuthor() {
            return "JavaRoot";
        }

        @Override
        public String getVersion() {
            return plugin.getDescription().getVersion();
        }

        @Override
        public boolean persist() {
            return true;
        }

        @Override
        public String onPlaceholderRequest(Player player, String params) {
            return manager.placeholder(params, player);
        }
    }
}
