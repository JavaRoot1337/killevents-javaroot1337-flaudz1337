package ru.javaroot.event;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DurationParser {
    private static final Pattern FORMAT = Pattern.compile("(?i)^(\\d+)(s|m|h|d|с|м|ч|д)$");

    private DurationParser() {
    }

    public static long parseMillis(String value) {
        Matcher matcher = FORMAT.matcher(value == null ? "" : value.trim());
        if (!matcher.matches()) {
            return -1L;
        }

        long amount;
        try {
            amount = Long.parseLong(matcher.group(1));
        } catch (NumberFormatException exception) {
            return -1L;
        }

        long multiplier;
        switch (matcher.group(2).toLowerCase(Locale.ROOT)) {
            case "s":
            case "с":
                multiplier = 1_000L;
                break;
            case "m":
            case "м":
                multiplier = 60_000L;
                break;
            case "h":
            case "ч":
                multiplier = 3_600_000L;
                break;
            case "d":
            case "д":
                multiplier = 86_400_000L;
                break;
            default:
                return -1L;
        }

        if (amount <= 0L || amount > Long.MAX_VALUE / multiplier) {
            return -1L;
        }
        return amount * multiplier;
    }

    public static String formatMillis(long millis, String secondsSuffix, String minutesSuffix,
                                      String hoursSuffix, String daysSuffix) {
        long totalSeconds = Math.max(0L, millis) / 1_000L;
        long days = totalSeconds / 86_400L;
        long hours = totalSeconds / 3_600L;
        long minutes = (totalSeconds % 3_600L) / 60L;
        long seconds = totalSeconds % 60L;
        hours %= 24L;
        StringBuilder result = new StringBuilder();
        append(result, days, daysSuffix);
        append(result, hours, hoursSuffix);
        append(result, minutes, minutesSuffix);
        append(result, seconds, secondsSuffix);
        if (result.length() == 0) {
            result.append('0').append("&6").append(secondsSuffix).append("&r");
        }
        return result.toString();
    }

    private static void append(StringBuilder result, long value, String suffix) {
        if (value <= 0L) {
            return;
        }
        if (result.length() > 0) {
            result.append(' ');
        }
        result.append(value).append("&6").append(suffix).append("&r");
    }
}
