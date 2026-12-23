
package com.pacelink.core.model;

import java.time.Instant;
import java.util.Objects;

public record TrackPoint(
        Instant time,
        double latitude,
        double longitude,
        Double elevationMeters,
        Integer heartRate
) {

    public static final int MAX_PLAUSIBLE_HEART_RATE = 250;

    public TrackPoint {
        Objects.requireNonNull(time, "time");

        if (Double.isNaN(latitude) || latitude < -90 || latitude > 90) {
            throw new InvalidActivityException(
                    "latitude out of range: " + latitude
            );
        }

        if (Double.isNaN(longitude) || longitude < -180 || longitude > 180) {
            throw new InvalidActivityException(
                    "longitude out of range: " + longitude
            );
        }

        if (heartRate != null &&
                (heartRate <= 0 || heartRate > MAX_PLAUSIBLE_HEART_RATE)) {
            throw new InvalidActivityException(
                    "heart rate out of range: " + heartRate
            );
        }
    }

    public boolean hasHeartRate() {
        return heartRate != null;
    }
}
