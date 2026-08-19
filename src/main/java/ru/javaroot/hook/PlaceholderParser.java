package ru.javaroot.hook;

import org.bukkit.entity.Player;

public interface PlaceholderParser {
    String parse(Player player, String value);
}
