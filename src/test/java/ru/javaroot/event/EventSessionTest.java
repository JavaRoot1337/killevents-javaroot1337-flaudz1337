package ru.javaroot.event;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.UUID;
import org.junit.jupiter.api.Test;

class EventSessionTest {
    @Test
    void pausesAndResumesWithoutLosingRemainingTime() {
        EventSession session = new EventSession(UUID.randomUUID(), "Target", "100", 1_000L, 60_000L);
        session.pause(10_000L, 60_000L);
        assertEquals(EventState.PAUSED, session.state());
        assertEquals(51_000L, session.remainingMillis(20_000L));

        session.resume(20_000L);
        assertEquals(EventState.ACTIVE, session.state());
        assertEquals(51_000L, session.remainingMillis(20_000L));
    }

    @Test
    void addedTimeExtendsTheSession() {
        EventSession session = new EventSession(UUID.randomUUID(), "Target", "100", 1_000L, 60_000L);
        session.addTime(30_000L, 10_000L);
        assertEquals(90_000L, session.totalDurationMillis());
        assertEquals(81_000L, session.remainingMillis(10_000L));
    }
}
