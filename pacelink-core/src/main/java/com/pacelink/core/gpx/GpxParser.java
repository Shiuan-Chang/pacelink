package com.pacelink.core.gpx;

import com.pacelink.core.model.Activity;
import java.io.InputStream;
import javax.xml.stream.XMLInputFactory;
import com.pacelink.core.model.TrackPoint;
import java.time.Instant;
import javax.xml.stream.XMLStreamReader;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamConstants;
import com.pacelink.core.model.InvalidActivityException;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Comparator;

public final class GpxParser {

    private static XMLInputFactory createFactory() {
        XMLInputFactory factory = XMLInputFactory.newFactory();

        factory.setProperty(
                XMLInputFactory.SUPPORT_DTD,
                false
        );

        factory.setProperty(
                XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES,
                false
        );

        factory.setProperty(
                XMLInputFactory.IS_NAMESPACE_AWARE,
                true
        );

        return factory;
    }

    private static final class PointBuilder {

        private final double lat;
        private final double lon;

        private Double elevation;
        private Instant time;
        private Integer heartRate;

        private PointBuilder(double lat, double lon) {
            this.lat = lat;
            this.lon = lon;
        }

        private TrackPoint build() {
            return new TrackPoint(
                    time,
                    lat,
                    lon,
                    elevation,
                    heartRate
            );
        }
    }

    public ParseResult parse(InputStream in) {

        List<TrackPoint> points = new ArrayList<>();
        int skippedWithoutTime = 0;

        XMLStreamReader reader = null;

        try {
            reader = createFactory().createXMLStreamReader(in);
            PointBuilder current = null;

            while (reader.hasNext()) {
                int event = reader.next();

                if (event == XMLStreamConstants.START_ELEMENT) {

                    String name = reader.getLocalName();

                    if ("trkpt".equals(name)) {
                        current = new PointBuilder(
                                parseDouble(
                                        reader.getAttributeValue(null, "lat"),
                                        "lat"
                                ),
                                parseDouble(
                                        reader.getAttributeValue(null, "lon"),
                                        "lon"
                                )
                        );
                    } else if (current != null) {

                        switch (name) {
                            case "ele" ->
                                    current.elevation = parseDouble(
                                            reader.getElementText(), "ele"
                                    );

                            case "time" ->
                                    current.time = parseTime(
                                            reader.getElementText()
                                    );

                            case "hr" ->
                                    current.heartRate = parseInt(
                                            reader.getElementText(), "hr"
                                    );

                            default -> {
                                // Ignore other elements
                            }
                        }
                    }
                } else if (event == XMLStreamConstants.END_ELEMENT
                        && "trkpt".equals(reader.getLocalName())) {

                    if (current.time == null) {
                        skippedWithoutTime++;
                    } else {
                        points.add(current.build());
                    }

                    current = null;
                }
            }

        } catch (XMLStreamException e) {
            throw new InvalidActivityException(
                    "malformed GPX: " + e.getMessage(), e
            );
        } finally {
            closeQuietly(reader);
        }

        return new ParseResult(
                new Activity(sortAndDeduplicate(points)),
                skippedWithoutTime
        );
    }


    private static List<TrackPoint> sortAndDeduplicate(
            List<TrackPoint> points
    ) {

        List<TrackPoint> sorted = new ArrayList<>(points);

        sorted.sort(Comparator.comparing(TrackPoint::time));

        List<TrackPoint> result = new ArrayList<>(sorted.size());

        for (TrackPoint p : sorted) {

            if (result.isEmpty()
                    || p.time().isAfter(result.getLast().time())) {

                result.add(p);
            }
        }

        return result;
    }

    private static double parseDouble(String text, String field) {

        if (text == null) {
            throw new InvalidActivityException("missing " + field);
        }

        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            throw new InvalidActivityException(
                    "invalid " + field + ": " + text, e
            );
        }
    }

    private static int parseInt(String text, String field) {

        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new InvalidActivityException(
                    "invalid " + field + ": " + text, e
            );
        }
    }

    private static Instant parseTime(String text) {

        try {
            return OffsetDateTime.parse(text.trim()).toInstant();
        } catch (DateTimeParseException e) {
            throw new InvalidActivityException(
                    "invalid time: " + text, e
            );
        }
    }

    private static void closeQuietly(XMLStreamReader reader) {

        if (reader != null) {
            try {
                reader.close();
            } catch (XMLStreamException ignored) {
                // Nothing useful to do
            }
        }
    }

    public record ParseResult(
            Activity activity,
            int skippedWithoutTime
    ) {
    }
}