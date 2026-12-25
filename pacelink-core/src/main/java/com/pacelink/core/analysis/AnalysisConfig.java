package com.pacelink.core.analysis;

public record AnalysisConfig(
        double stopSpeedMps,
        double maxSpeedMps,
        long maxGapSeconds
) {
    public static final AnalysisConfig DEFAULT =
            new AnalysisConfig(0.5, 15.0, 30);

    public AnalysisConfig {
        if (stopSpeedMps < 0
                || maxSpeedMps <= stopSpeedMps
                || maxGapSeconds <= 0) {

            throw new IllegalArgumentException(
                    "invalid analysis thresholds"
            );
        }
    }

}
