package com.pacelink.core.model;

import java.time.Instant;

public record ActivitySummary(
        Instant startTime,
        Instant endTime,
        double distanceMeters,
        long elapsedSeconds,
        long movingSeconds,
        Double avgPaceSecondsPerKm,
        Integer avgHeartRate,
        Integer maxHeartRate
) {
}