
package com.pacelink.core.model;

import org.junit.jupiter.api.Test;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TrackPointTest {

    @Test
    void shouldCreateValidTrackPoint() {

        Instant time = Instant.parse("2026-01-01T08:00:00Z");

        TrackPoint point = new TrackPoint(
                time, 40.0, 120.0, 100.0, 145
        );

        assertEquals(time, point.time());
        assertEquals(40.0, point.latitude());
        assertEquals(120.0, point.longitude());
        assertEquals(100.0, point.elevationMeters());
        assertEquals(145, point.heartRate());
    }

    @Test
    void shouldRejectInvalidLatitude() {

        Instant time = Instant.parse("2026-01-01T08:00:00Z");

        assertThrows(
                InvalidActivityException.class,
                () -> new TrackPoint(
                        time, 100.0, 120.0, null, null
                )
        );
    }

    @Test
    void shouldRejectInvalidLongitude() {
        Instant time = Instant.parse("2026-01-01T08:00:00Z");

        assertThrows(
                InvalidActivityException.class,
                () -> new TrackPoint(
                        time, 40.0, 200.0, null, null
                )
        );
    }

    @Test
    void shouldAllowMissingOptionalData() {
        Instant time = Instant.parse("2026-01-01T08:00:00Z");

        TrackPoint point = new TrackPoint(
                time, 40.0, 120.0, null, null
        );

        assertNull(point.elevationMeters());
        assertNull(point.heartRate());
        assertFalse(point.hasHeartRate());
    }

    @Test
    void shouldRejectInvalidHeartRate() {
        Instant time = Instant.parse("2026-01-01T08:00:00Z");

        assertThrows(
                InvalidActivityException.class,
                () -> new TrackPoint(
                        time, 40.0, 120.0, null, 251
                )
        );
    }

    @Test
    void shouldRejectNullTime() {
        assertThrows(
                NullPointerException.class,
                () -> new TrackPoint(
                        null, 40.0, 120.0, null, null
                )
        );
    }

    @Test
    void shouldRejectNaNLatitude() {
        Instant time = Instant.parse("2026-01-01T08:00:00Z");

        assertThrows(
                InvalidActivityException.class,
                () -> new TrackPoint(
                        time, Double.NaN, 120.0, null, null
                )
        );
    }
    @Test
    void shouldAcceptValidBoundaryValues() {
        Instant time = Instant.parse("2026-01-01T08:00:00Z");

        TrackPoint point = new TrackPoint(
                time, 90.0, 180.0, null, 250
        );

        assertEquals(90.0, point.latitude());
        assertEquals(180.0, point.longitude());
        assertEquals(250, point.heartRate());
        assertTrue(point.hasHeartRate());
    }
}
