package com.pacelink.core.analysis;

import com.pacelink.core.model.Activity;
import com.pacelink.core.model.ActivitySummary;
import com.pacelink.core.model.TrackPoint;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ActivityAnalyzerTest {

    private static final double DEG_PER_METER =
            1 / 111_195.0;

    private static final Instant T0 =
            Instant.parse("2026-12-24T15:00:00Z");

    private final ActivityAnalyzer analyzer =
            new ActivityAnalyzer();

    private static TrackPoint point(
            long secondsFromStart,
            double metersNorth,
            Integer heartRate
    ) {
        return new TrackPoint(
                T0.plusSeconds(secondsFromStart),
                25.0 + metersNorth * DEG_PER_METER,
                121.5,
                null,
                heartRate
        );
    }
    @Test
    void shouldExcludeStopsFromMovingTime() {

        Activity activity = new Activity(List.of(
                point(0, 0, 150),
                point(25, 75, 150),
                point(50, 150, 150),
                point(70, 150, 175),
                point(95, 225, 175),
                point(120, 300, 175)
        ));

        ActivitySummary summary = analyzer.summarize(activity);

        assertEquals(120L, summary.elapsedSeconds());
        assertEquals(100L, summary.movingSeconds());
        assertEquals(300.0, summary.distanceMeters(), 0.1);
        assertEquals(333.33, summary.avgPaceSecondsPerKm(), 0.1);
        assertEquals(163, summary.avgHeartRate());
        assertEquals(175, summary.maxHeartRate());
    }

    @Test
    void shouldExcludeGpsSpikeFromDistance() {

        Activity activity = new Activity(List.of(
                point(0, 0, null),
                point(1, 3, null),
                point(2, 503, null),
                point(3, 506, null)
        ));

        List<Segment> segments = analyzer.segments(activity);

        assertEquals(3, segments.size());
        assertFalse(segments.get(1).moving());
        assertEquals(0.0, segments.get(1).distanceMeters());

        assertEquals(
                6.0,
                analyzer.summarize(activity).distanceMeters(),
                0.1
        );
    }
    @Test
    void shouldExcludeGapFromMovingTimeButKeepDistance() {

        Activity activity = new Activity(List.of(
                point(0, 0, null),
                point(60, 180, null)
        ));

        Segment segment = analyzer.segments(activity).getFirst();

        assertFalse(segment.moving());
        assertEquals(180.0, segment.distanceMeters(), 0.1);

        assertEquals(
                0L,
                analyzer.summarize(activity).movingSeconds()
        );
    }

    @Test
    void shouldReturnNullPaceForShortActivity() {

        Activity activity = new Activity(List.of(
                point(0, 0, null),
                point(5, 15, null)
        ));

        ActivitySummary summary = analyzer.summarize(activity);

        assertNull(summary.avgPaceSecondsPerKm());
    }

    @Test
    void shouldReturnNullWhenHeartRateIsMissing() {

        Activity activity = new Activity(List.of(
                point(0, 0, null),
                point(25, 75, null),
                point(50, 150, null)
        ));

        ActivitySummary summary = analyzer.summarize(activity);

        assertNull(summary.avgHeartRate());
        assertNull(summary.maxHeartRate());
    }



}