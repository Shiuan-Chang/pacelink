package com.pacelink.core.model;

public record ZoneResult(
        int zone,
        long durationMs
) {
    public ZoneResult {
        if (zone < 1) {
            throw new IllegalArgumentException(
                    "zone numbers start at 1"
            );
        }

        if (durationMs < 0) {
            throw new IllegalArgumentException(
                    "duration cannot be negative"
            );
        }
    }

    public long seconds() {
        return Math.round(durationMs / 1000.0);
    }
}
