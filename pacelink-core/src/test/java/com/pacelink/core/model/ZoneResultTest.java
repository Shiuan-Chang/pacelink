
package com.pacelink.core.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ZoneResultTest {

    @Test
    void shouldCreateValidZoneResult() {
        ZoneResult result = new ZoneResult(2, 5000);

        assertEquals(2, result.zone());
        assertEquals(5000L, result.durationMs());
        assertEquals(5L, result.seconds());
    }

    @Test
    void shouldRejectInvalidZone() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new ZoneResult(0, 5000)
        );
    }

    @Test
    void shouldRejectNegativeDuration() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new ZoneResult(2, -1000)
        );
    }

    @Test
    void shouldAllowZeroDuration() {
        ZoneResult result = new ZoneResult(2, 0);

        assertEquals(0L, result.seconds());
    }

    @Test
    void shouldRoundMillisecondsToSeconds() {
        assertEquals(1L, new ZoneResult(2, 1499).seconds());
        assertEquals(2L, new ZoneResult(2, 1500).seconds());
        assertEquals(2L, new ZoneResult(2, 1501).seconds());
    }
}
