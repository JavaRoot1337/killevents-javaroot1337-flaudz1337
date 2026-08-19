package ru.javaroot.event;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class DurationParserTest {
    @Test
    void parsesSupportedUnits() {
        assertEquals(30_000L, DurationParser.parseMillis("30s"));
        assertEquals(60_000L, DurationParser.parseMillis("1m"));
        assertEquals(7_200_000L, DurationParser.parseMillis("2h"));
        assertEquals(30_000L, DurationParser.parseMillis("30с"));
        assertEquals(60_000L, DurationParser.parseMillis("1м"));
    }

    @Test
    void formatsWithConfiguredSuffixes() {
        assertEquals("5&6с&r", DurationParser.formatMillis(5_000L, "с", "м", "ч", "д"));
        assertEquals("10&6м&r 5&6с&r", DurationParser.formatMillis(605_000L, "с", "м", "ч", "д"));
    }

    @Test
    void rejectsInvalidDurations() {
        assertTrue(DurationParser.parseMillis("0m") < 0L);
        assertTrue(DurationParser.parseMillis("1month") < 0L);
        assertTrue(DurationParser.parseMillis("abc") < 0L);
    }
}
