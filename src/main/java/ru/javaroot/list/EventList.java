package ru.javaroot.list;

import java.util.List;
import java.util.Locale;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import ru.javaroot.config.ConfigStore;
import ru.javaroot.config.Text;
import ru.javaroot.event.KillEventMgr;

public class EventList implements Listener {
    private final KillEventMgr manager;
    private final ConfigStore files;
    private final Text text;

    public EventList(KillEventMgr manager, ConfigStore files, Text text) {
        this.manager = manager;
        this.files = files;
        this.text = text;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDamage(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player)) {
            return;
        }
        Player damager = playerDamager(event.getDamager());
        if (damager != null) {
            manager.recordDamage((Player) event.getEntity(), damager, event.getFinalDamage());
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onDeath(PlayerDeathEvent event) {
        manager.targetDied(event.getEntity());
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        manager.playerJoin(event.getPlayer());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        manager.playerQuit(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onCommand(PlayerCommandPreprocessEvent event) {
        if (!manager.active() || !manager.session().targetId().equals(event.getPlayer().getUniqueId())
                || event.getPlayer().hasPermission("killevent.bypass")) {
            return;
        }
        String command = event.getMessage().trim();
        if (command.startsWith("/")) {
            command = command.substring(1);
        }
        String label = command.split("\\s+", 2)[0].toLowerCase(Locale.ROOT);
        List<String> blocked = files.config().getStringList("blocked-commands");
        for (String blockedCommand : blocked) {
            String normalized = blockedCommand.toLowerCase(Locale.ROOT).replaceFirst("^/", "");
            if (label.equals(normalized) || label.endsWith(":" + normalized)) {
                event.setCancelled(true);
                text.send(event.getPlayer(), "command-blocked");
                return;
            }
        }
    }

    private Player playerDamager(Entity entity) {
        if (entity instanceof Player) {
            return (Player) entity;
        }
        if (entity instanceof Projectile && ((Projectile) entity).getShooter() instanceof Player) {
            return (Player) ((Projectile) entity).getShooter();
        }
        return null;
    }
}
