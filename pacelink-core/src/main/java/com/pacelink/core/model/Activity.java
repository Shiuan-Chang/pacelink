package com.pacelink.core.model;

import java.time.Instant;
import java.util.List;

public record Activity(List<TrackPoint> points) {

    public Activity {
        if (points == null || points.size() < 2) {
            throw new InvalidActivityException(
                    "an activity needs at least 2 timed track points"
            );
        }
        points = List.copyOf(points);

        for (int i = 1; i < points.size(); i++) {
            if (!points.get(i).time().isAfter(points.get(i - 1).time())) {
                throw new InvalidActivityException(
                        "track point times must be strictly increasing (index " + i + ")"
                );
            }
        }
    }
    public Instant startTime() {
        return points.getFirst().time();
    }
    public Instant endTime() {
        return points.getLast().time();
    }
}
