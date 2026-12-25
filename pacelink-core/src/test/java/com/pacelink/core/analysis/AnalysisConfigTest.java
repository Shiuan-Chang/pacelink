package com.pacelink.core.analysis;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AnalysisConfigTest {
    @Test
    void shouldProvideDefaultThresholds() {

        AnalysisConfig config = AnalysisConfig.DEFAULT;

        assertEquals(0.5, config.stopSpeedMps(), 0.000001);
        assertEquals(15.0, config.maxSpeedMps(), 0.000001);
        assertEquals(30L, config.maxGapSeconds());
    }
    @Test
    void shouldAcceptValidThresholds() {

        AnalysisConfig config =
                new AnalysisConfig(0.3, 20.0, 60);

        assertEquals(0.3, config.stopSpeedMps(), 0.000001);
        assertEquals(20.0, config.maxSpeedMps(), 0.000001);
        assertEquals(60L, config.maxGapSeconds());
    }
    @Test
    void shouldRejectNegativeStopSpeed() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new AnalysisConfig(-0.5, 15.0, 30)
        );
    }
    @Test
    void shouldRejectMaxSpeedNotGreaterThanStopSpeed() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new AnalysisConfig(5.0, 2.0, 30)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new AnalysisConfig(5.0, 5.0, 30)
        );
    }
    @Test
    void shouldRejectNonPositiveGap() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new AnalysisConfig(0.5, 15.0, 0)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new AnalysisConfig(0.5, 15.0, -30)
        );
    }

}

