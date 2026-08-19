package ru.javaroot.event;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.UUID;
import org.junit.jupiter.api.Test;

class DamageTrackerTest {
    @Test
    void keepsLastDamagerAndDamageLeaderSeparately() {
        UUID first = UUID.randomUUID();
        UUID second = UUID.randomUUID();
        DamageTracker tracker = new DamageTracker();
        tracker.record(first, "First", 8.0, 100L);
        tracker.record(second, "Second", 3.0, 200L);
        tracker.record(first, "First", 2.0, 300L);

        assertEquals(first, tracker.lastDamager(500L, 500L));
        assertEquals("First", tracker.leader().playerName());
        assertNull(tracker.lastDamager(1_000L, 500L));
    }
}
