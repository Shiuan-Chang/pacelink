package com.pacelink.core.analysis;

import com.pacelink.core.model.TrackPoint;

public record Segment(
        TrackPoint from,
        TrackPoint to,
        double distanceMeters,
        long durationMs,
        boolean moving
) {

    public double paceSecondsPerKm() {

        if (distanceMeters <= 0) {
            return Double.POSITIVE_INFINITY;
        }

        return (durationMs / 1000.0)
                / (distanceMeters / 1000.0);
    }

}