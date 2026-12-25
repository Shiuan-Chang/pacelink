package com.pacelink.core.gpx;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import com.pacelink.core.model.TrackPoint;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import com.pacelink.core.model.InvalidActivityException;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;

class GpxParserTest {

    private final GpxParser parser = new GpxParser();


    private GpxParser.ParseResult parseXml(String xml) {
        return parser.parse(
                new ByteArrayInputStream(
                        xml.getBytes(StandardCharsets.UTF_8)
                )
        );
    }

    @Test
    void shouldParseValidGpx() {

        String xml = """
            <gpx xmlns="http://www.topografix.com/GPX/1/1"
                 version="1.1" creator="PaceLink">
                <trk>
                    <trkseg>
                        <trkpt lat="40.7608" lon="-111.8910">
                            <ele>1288.5</ele>
                            <time>2026-12-24T15:00:00Z</time>
                            <extensions>
                                <hr>150</hr>
                            </extensions>
                        </trkpt>
                        <trkpt lat="40.7610" lon="-111.8912">
                            <ele>1289.2</ele>
                            <time>2026-12-24T15:00:10Z</time>
                            <extensions>
                                <hr>155</hr>
                            </extensions>
                        </trkpt>
                    </trkseg>
                </trk>
            </gpx>
            """;

        GpxParser.ParseResult result = parseXml(xml);

        assertEquals(2, result.activity().points().size());
        assertEquals(0, result.skippedWithoutTime());

        TrackPoint first = result.activity().points().getFirst();

        assertEquals(40.7608, first.latitude(), 0.000001);
        assertEquals(-111.8910, first.longitude(), 0.000001);
        assertEquals(1288.5, first.elevationMeters(), 0.000001);
        assertEquals(Integer.valueOf(150), first.heartRate());
        assertEquals(
                Instant.parse("2026-12-24T15:00:00Z"),
                first.time()
        );
    }

    @Test
    void shouldParseGpxWithoutHeartRateAndElevation() {

        String xml = """
            <gpx>
                <trk>
                    <trkseg>
                        <trkpt lat="40.7608" lon="-111.8910">
                            <time>2026-12-24T15:00:00Z</time>
                        </trkpt>
                        <trkpt lat="40.7610" lon="-111.8912">
                            <time>2026-12-24T15:00:10Z</time>
                        </trkpt>
                    </trkseg>
                </trk>
            </gpx>
            """;

        GpxParser.ParseResult result = parseXml(xml);

        assertEquals(2, result.activity().points().size());
        assertEquals(0, result.skippedWithoutTime());

        TrackPoint first = result.activity().points().getFirst();

        assertNull(first.heartRate());
        assertNull(first.elevationMeters());
        assertFalse(first.hasHeartRate());
    }

    @Test
    void shouldSkipPointsWithoutTime() {

        String xml = """
            <gpx>
                <trk>
                    <trkseg>
                        <trkpt lat="40.7608" lon="-111.8910">
                            <time>2026-12-24T15:00:00Z</time>
                        </trkpt>
                        <trkpt lat="40.7609" lon="-111.8911">
                            <ele>1289.0</ele>
                        </trkpt>
                        <trkpt lat="40.7610" lon="-111.8912">
                            <time>2026-12-24T15:00:20Z</time>
                        </trkpt>
                    </trkseg>
                </trk>
            </gpx>
            """;

        GpxParser.ParseResult result = parseXml(xml);

        assertEquals(2, result.activity().points().size());
        assertEquals(1, result.skippedWithoutTime());

        assertEquals(
                Instant.parse("2026-12-24T15:00:00Z"),
                result.activity().startTime()
        );

        assertEquals(
                Instant.parse("2026-12-24T15:00:20Z"),
                result.activity().endTime()
        );
    }
    @Test
    void shouldRejectMalformedXml() {

        String xml = """
            <gpx>
                <trk>
                    <trkseg>
                </trk>
            </gpx>
            """;

        InvalidActivityException exception = assertThrows(
                InvalidActivityException.class,
                () -> parseXml(xml)
        );

        assertTrue(
                exception.getMessage().contains("malformed GPX")
        );
    }

    @Test
    void shouldRejectSinglePoint() {

        String xml = """
            <gpx>
                <trk>
                    <trkseg>
                        <trkpt lat="40.7608" lon="-111.8910">
                            <time>2026-12-24T15:00:00Z</time>
                        </trkpt>
                    </trkseg>
                </trk>
            </gpx>
            """;

        assertThrows(
                InvalidActivityException.class,
                () -> parseXml(xml)
        );
    }

    @Test
    void shouldSortAndDeduplicatePoints() {

        String xml = """
            <gpx>
                <trk>
                    <trkseg>
                        <trkpt lat="40.7620" lon="-111.8910">
                            <time>2026-12-24T15:00:20Z</time>
                        </trkpt>

                        <trkpt lat="40.7600" lon="-111.8910">
                            <time>2026-12-24T15:00:00Z</time>
                        </trkpt>

                        <trkpt lat="40.7610" lon="-111.8910">
                            <time>2026-12-24T15:00:10Z</time>
                        </trkpt>

                        <trkpt lat="40.7650" lon="-111.8910">
                            <time>2026-12-24T15:00:10Z</time>
                        </trkpt>
                    </trkseg>
                </trk>
            </gpx>
            """;

        GpxParser.ParseResult result = parseXml(xml);

        assertEquals(3, result.activity().points().size());

        assertEquals(
                Instant.parse("2026-12-24T15:00:00Z"),
                result.activity().points().get(0).time()
        );

        assertEquals(
                Instant.parse("2026-12-24T15:00:10Z"),
                result.activity().points().get(1).time()
        );

        assertEquals(
                Instant.parse("2026-12-24T15:00:20Z"),
                result.activity().points().get(2).time()
        );

        assertEquals(
                40.7610,
                result.activity().points().get(1).latitude(),
                0.000001
        );

        assertEquals(0, result.skippedWithoutTime());
    }

    @Test
    void shouldNormalizeDifferentTimeOffsets() {

        String xml = """
            <gpx>
                <trk>
                    <trkseg>
                        <trkpt lat="40.7608" lon="-111.8910">
                            <time>2026-12-24T23:00:00+08:00</time>
                        </trkpt>

                        <trkpt lat="40.7610" lon="-111.8912">
                            <time>2026-12-24T08:00:10-07:00</time>
                        </trkpt>
                    </trkseg>
                </trk>
            </gpx>
            """;

        GpxParser.ParseResult result = parseXml(xml);

        assertEquals(2, result.activity().points().size());

        assertEquals(
                Instant.parse("2026-12-24T15:00:00Z"),
                result.activity().startTime()
        );

        assertEquals(
                Instant.parse("2026-12-24T15:00:10Z"),
                result.activity().endTime()
        );
    }

    @Test
    void shouldRejectExternalEntity(@TempDir Path tempDir)
            throws IOException {

        Path testFile = tempDir.resolve("test-time.txt");

        Files.writeString(
                testFile,
                "2026-12-24T15:00:00Z"
        );

        String xml = """
            <!DOCTYPE gpx [
                <!ENTITY external SYSTEM "%s">
            ]>
            <gpx>
                <trk>
                    <trkseg>
                        <trkpt lat="40.7608" lon="-111.8910">
                            <time>&external;</time>
                        </trkpt>
                        <trkpt lat="40.7610" lon="-111.8912">
                            <time>2026-12-24T15:00:10Z</time>
                        </trkpt>
                    </trkseg>
                </trk>
            </gpx>
            """.formatted(testFile.toUri().toASCIIString());

        assertThrows(
                InvalidActivityException.class,
                () -> parseXml(xml)
        );
    }




}


