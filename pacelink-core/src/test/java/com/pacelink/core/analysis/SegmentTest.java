package com.pacelink.core.analysis;

import com.pacelink.core.model.TrackPoint;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SegmentTest {

    private final TrackPoint from = new TrackPoint(
            Instant.parse("2026-12-24T15:00:00Z"),
            40.7608, -111.8910,
            null, null
    );

    private final TrackPoint to = new TrackPoint(
            Instant.parse("2026-12-24T15:00:30Z"),
            40.7617, -111.8910,
            null, null
    );

    @Test
    void shouldCalculatePace() {

        Segment segment = new Segment(
                from, to,
                100.0, 30_000, true
        );

        assertEquals(
                300.0,
                segment.paceSecondsPerKm(),
                0.000001
        );
    }

    @Test
    void shouldPreserveSubsecondPrecision() {

        Segment segment = new Segment(
                from, to,
                5.0, 1500, true
        );

        assertEquals(
                300.0,
                segment.paceSecondsPerKm(),
                0.000001
        );
    }
    @Test
    void shouldReturnInfinityForZeroDistance() {

        Segment segment = new Segment(
                from, to,
                0.0, 30_000, false
        );

        assertEquals(
                Double.POSITIVE_INFINITY,
                segment.paceSecondsPerKm()
        );
    }

}