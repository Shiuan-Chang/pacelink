package com.pacelink.core.analysis;

import com.pacelink.core.model.Activity;
import com.pacelink.core.model.TrackPoint;

import java.util.ArrayList;
import java.util.List;
import java.time.Duration;
import com.pacelink.core.model.ActivitySummary;

public final class ActivityAnalyzer {

    static final double MIN_DISTANCE_FOR_PACE_METERS = 50.0;

    private final AnalysisConfig config;

    public ActivityAnalyzer(AnalysisConfig config) {
        this.config = config;
    }

    public ActivityAnalyzer() {
        this(AnalysisConfig.DEFAULT);
    }

    public List<Segment> segments(Activity activity) {

        List<TrackPoint> points = activity.points();

        List<Segment> segments =
                new ArrayList<>(points.size() - 1);

        long maxGapMs = config.maxGapSeconds() * 1000;

        for (int i = 1; i < points.size(); i++) {

            TrackPoint from = points.get(i - 1);
            TrackPoint to = points.get(i);
            long durationMs = Duration.between(
                    from.time(), to.time()
            ).toMillis();

            double rawDistance = GeoMath.haversineMeters(
                    from.latitude(), from.longitude(),
                    to.latitude(), to.longitude()
            );

            double speed = rawDistance / (durationMs / 1000.0);

            boolean spike = speed > config.maxSpeedMps();

            double distance = spike ? 0.0 : rawDistance;

            boolean moving = !spike
                    && durationMs <= maxGapMs
                    && speed >= config.stopSpeedMps();

            segments.add(
                    new Segment(from, to, distance, durationMs, moving)
            );

        }

        return segments;
    }

    public ActivitySummary summarize(Activity activity) {
        return summarize(activity, segments(activity));
    }

    ActivitySummary summarize(Activity activity, List<Segment> segments) {

        double distance = 0;
        long movingMs = 0;
        long hrWeightedSum = 0;
        long hrMs = 0;

        for (Segment s : segments) {

            distance += s.distanceMeters();

            if (s.moving()) {
                movingMs += s.durationMs();

                if (s.from().hasHeartRate()) {
                    hrWeightedSum +=
                            (long) s.from().heartRate() * s.durationMs();

                    hrMs += s.durationMs();
                }
            }
        }

        Integer maxHr = activity.points().stream()
                .filter(TrackPoint::hasHeartRate)
                .map(TrackPoint::heartRate)
                .max(Integer::compare)
                .orElse(null);

        long movingSeconds = Math.round(movingMs / 1000.0);

        Double pace = distance >= MIN_DISTANCE_FOR_PACE_METERS
                ? (movingMs / 1000.0) / (distance / 1000.0)
                : null;

        Integer avgHr = hrMs > 0
                ? (int) Math.round((double) hrWeightedSum / hrMs)
                : null;

        return new ActivitySummary(
                activity.startTime(),
                activity.endTime(),
                distance,
                Duration.between(
                        activity.startTime(),
                        activity.endTime()
                ).toSeconds(),
                movingSeconds,
                pace,
                avgHr,
                maxHr
        );
    }
}