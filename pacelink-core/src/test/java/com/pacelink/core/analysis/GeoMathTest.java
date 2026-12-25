package com.pacelink.core.analysis;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GeoMathTest {
    @Test
    void shouldReturnZeroForSameCoordinates() {

        double distance = GeoMath.haversineMeters(
                40.7608, -111.8910,
                40.7608, -111.8910
        );

        assertEquals(0.0, distance, 0.000001);
    }

    @Test
    void shouldCalculateKnownDistance() {

        double distance = GeoMath.haversineMeters(
                0.0, 0.0,
                0.001, 0.0
        );

        assertEquals(111.195, distance, 0.01);
    }
    @Test
    void shouldCalculateSameDistanceInBothDirections() {

        double forward = GeoMath.haversineMeters(
                40.7608, -111.8910,
                40.7618, -111.8900
        );

        double backward = GeoMath.haversineMeters(
                40.7618, -111.8900,
                40.7608, -111.8910
        );

        assertEquals(forward, backward, 0.000001);
    }
    @Test
    void shouldCalculateDistanceAcrossAntimeridian() {

        double distance = GeoMath.haversineMeters(
                0.0, 179.999,
                0.0, -179.999
        );

        assertEquals(222.390, distance, 0.01);
    }

}
