package ru.javaroot.ui;

import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import ru.javaroot.config.ConfigStore;
import ru.javaroot.config.Text;
import ru.javaroot.storage.HistoryDb;
import ru.javaroot.storage.HistoryEntry;

public class HistoryGui implements Listener {
    private final ConfigStore files;
    private final Text text;
    private final HistoryDb history;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy HH:mm");

    public HistoryGui(ConfigStore files, Text text, HistoryDb history) {
        this.files = files;
        this.text = text;
        this.history = history;
    }

    public void open(Player player, int page) {
        text.send(player, "history-loading");
        int pageSize = Math.max(1, files.config().getInt("history.page-size"));
        history.readPageAsync(page, pageSize, entries -> show(player, page, entries),
                exception -> text.send(player, "history-error"));
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof PageHolder)) {
            return;
        }
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }
        PageHolder holder = (PageHolder) event.getInventory().getHolder();
        int page = holder.page();
        if (event.getRawSlot() == 49) {
            event.getWhoClicked().closeInventory();
        } else if (event.getRawSlot() == 45 && page > 1) {
            open((Player) event.getWhoClicked(), page - 1);
        } else if (event.getRawSlot() == 53) {
            open((Player) event.getWhoClicked(), page + 1);
        }
    }

    @SuppressWarnings("deprecation")
    private void show(Player player, int page, List<HistoryEntry> entries) {
        if (!player.isOnline()) {
            return;
        }
        if (entries.isEmpty() && page == 1) {
            text.send(player, "history-empty");
            return;
        }
        Map<String, String> titleValues = new HashMap<>();
        titleValues.put("page", String.valueOf(page));
        String title = text.message("history-title", titleValues, player);
        int size = files.config().getInt("history.gui-size");
        PageHolder holder = new PageHolder(page);
        Inventory inventory = Bukkit.createInventory(holder, size, title);
        holder.inventory(inventory);
        int slot = 10;
        for (HistoryEntry entry : entries) {
            inventory.setItem(slot++, item(entry));
        }
        inventory.setItem(45, item(Material.ARROW,
                text.message("history-previous", Collections.emptyMap(), player),
                Collections.emptyList()));
        inventory.setItem(49, item(Material.BARRIER,
                text.message("history-close", Collections.emptyMap(), player),
                Collections.emptyList()));
        inventory.setItem(53, item(Material.ARROW,
                text.message("history-next", Collections.emptyMap(), player),
                Collections.emptyList()));
        player.openInventory(inventory);
    }

    private ItemStack item(HistoryEntry entry) {
        Map<String, String> values = new HashMap<>();
        values.put("target", entry.targetName());
        values.put("winner", entry.winnerName() == null ? "-" : entry.winnerName());
        values.put("reward", entry.reward());
        values.put("status", files.displayStatus(entry.status()));
        values.put("date", dateFormat.format(new Date(entry.endedAt())));
        values.put("duration", files.formatDuration(entry.durationMillis()));
        return item(Material.PAPER, text.message("history-item", values, null),
                text.messageList("history-lore").stream()
                        .map(line -> text.render(line, values, null)).collect(Collectors.toList()));
    }

    @SuppressWarnings("deprecation")
    private ItemStack item(Material material, String name, List<String> lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        meta.setLore(lore);
        item.setItemMeta(meta);
        return item;
    }

    private static class PageHolder implements InventoryHolder {
        private final int page;
        private Inventory inventory;

        private PageHolder(int page) {
            this.page = page;
        }

        @Override
        public Inventory getInventory() {
            return inventory;
        }

        private int page() {
            return page;
        }

        private void inventory(Inventory inventory) {
            this.inventory = inventory;
        }
    }
}
