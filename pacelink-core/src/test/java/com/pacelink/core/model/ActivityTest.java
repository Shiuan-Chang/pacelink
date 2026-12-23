
package com.pacelink.core.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ActivityTest {

    private final TrackPoint point1 = new TrackPoint(
            Instant.parse("2026-01-01T08:00:00Z"),
            40.0, 120.0, null, null
    );

    private final TrackPoint point2 = new TrackPoint(
            Instant.parse("2026-01-01T08:00:10Z"),
            40.001, 120.001, null, null
    );

    @Test
    void shouldCreateValidActivity() {
        Activity activity = new Activity(
                List.of(point1, point2)
        );

        assertEquals(2, activity.points().size());
        assertEquals(point1.time(), activity.startTime());
        assertEquals(point2.time(), activity.endTime());
    }

    @Test
    void shouldRejectSinglePoint() {
        assertThrows(
                InvalidActivityException.class,
                () -> new Activity(List.of(point1))
        );
    }

    @Test
    void shouldRejectDuplicateTimestamps() {
        assertThrows(
                InvalidActivityException.class,
                () -> new Activity(List.of(point1, point1))
        );
    }

    @Test
    void shouldRejectOutOfOrderPoints() {
        assertThrows(
                InvalidActivityException.class,
                () -> new Activity(List.of(point2, point1))
        );
    }

    @Test
    void shouldProtectAgainstExternalModification() {
        List<TrackPoint> original = new ArrayList<>(
                List.of(point1, point2)
        );

        Activity activity = new Activity(original);

        original.clear();

        assertEquals(2, activity.points().size());
    }

    @Test
    void shouldExposeUnmodifiableList() {
        Activity activity = new Activity(
                List.of(point1, point2)
        );

        assertThrows(
                UnsupportedOperationException.class,
                () -> activity.points().clear()
        );
    }
}
