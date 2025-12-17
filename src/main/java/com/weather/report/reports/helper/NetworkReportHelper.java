package com.weather.report.reports.helper;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.stream.Collectors;

import com.weather.report.model.entities.Measurement;
import com.weather.report.reports.Report.Range;

public class NetworkReportHelper {

    public static final String DATE_FORMAT = "yyyy-MM-dd HH:mm:ss";
    public static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern(DATE_FORMAT);

    public static Long numberOfMeasurements(List<Measurement> measurements) {
        return measurements.stream().count();
    }

    public static List<String> mostActiveGateways(List<Measurement> measurements) {
        Map<String, Long> countByGateways = measurements.stream()
                .collect(Collectors.groupingBy(
                        Measurement::getGatewayCode,
                        Collectors.counting()));

        Long maxCount = countByGateways.values()
                .stream()
                .max(Long::compare)
                .orElse((long) 0);

        return countByGateways.entrySet()
                .stream()
                .filter(g -> g.getValue() == maxCount)
                .map(g -> g.getKey())
                .collect(Collectors.toList());
    }

    public static List<String> leastActiveGateways(List<Measurement> measurements) {
        Map<String, Long> countByGateways = measurements.stream()
                .collect(Collectors.groupingBy(
                        Measurement::getGatewayCode,
                        Collectors.counting()));

        Long minCount = countByGateways.values()
                .stream()
                .min(Long::compare)
                .orElse((long) 0);

        return countByGateways.entrySet()
                .stream()
                .filter(g -> g.getValue() == minCount)
                .map(g -> g.getKey())
                .collect(Collectors.toList());
    }

    public static Map<String, Double> gatewaysLoadRatio(List<Measurement> measurements) {
        Long total = numberOfMeasurements(measurements);
        if (total == 0)
            return Map.of();

        return measurements.stream()
                .collect(Collectors.groupingBy(
                        Measurement::getGatewayCode,
                        Collectors.collectingAndThen(
                                Collectors.counting(),
                                count -> (double) count / total)));
    }

    public static class TimeRange implements Range<LocalDateTime> {
        private LocalDateTime start;
        private LocalDateTime end;
        private boolean last;

        public TimeRange(LocalDateTime start, LocalDateTime end, boolean last) {
            this.start = start;
            this.end = end;
            this.last = last;
        }

        @Override
        public LocalDateTime getStart() {
            return start;
        }

        @Override
        public LocalDateTime getEnd() {
            return end;
        }

        @Override
        public boolean contains(LocalDateTime value) {
            if (last) {
                return !value.isBefore(start) && !value.isAfter(end);
            } else {
                return !value.isBefore(start) && value.isBefore(end);
            }
        }
    }

    public static SortedMap<Range<LocalDateTime>, Long> histogram(List<Measurement> measurements,
            String startDateTime, String endDateTime) {

        LocalDateTime effectiveStart = startDateTime != null
                ? LocalDateTime.parse(startDateTime, FORMATTER)
                : measurements.stream()
                        .map(Measurement::getTimestamp)
                        .min(LocalDateTime::compareTo)
                        .orElse(null);

        LocalDateTime effectiveEnd = endDateTime != null
                ? LocalDateTime.parse(endDateTime, FORMATTER)
                : measurements.stream()
                        .map(Measurement::getTimestamp)
                        .max(LocalDateTime::compareTo)
                        .orElse(null);

        if (effectiveStart == null || effectiveEnd == null) {
            return new TreeMap<>();
        }

        ChronoUnit granularity = Duration.between(effectiveStart, effectiveEnd).toHours() <= 48
                ? ChronoUnit.HOURS
                : ChronoUnit.DAYS;

        SortedMap<Range<LocalDateTime>, Long> histogram = new TreeMap<>(Comparator.comparing(Range::getStart));

        List<Measurement> sorted = measurements.stream()
                .sorted(Comparator.comparing(Measurement::getTimestamp))
                .collect(Collectors.toList());

        LocalDateTime currentBucketStart = effectiveStart;
        int measurementIndex = 0;

        while (currentBucketStart.isBefore(effectiveEnd)) {
            LocalDateTime nextBucketStart = currentBucketStart.plus(1, granularity);

            boolean isLast = !nextBucketStart.isBefore(effectiveEnd);
            LocalDateTime currentBucketEnd = isLast ? effectiveEnd : nextBucketStart;

            Range<LocalDateTime> timeRange = new TimeRange(currentBucketStart, currentBucketEnd, isLast);

            long count = 0;
            while (measurementIndex < sorted.size()) {
                LocalDateTime ts = sorted.get(measurementIndex).getTimestamp();
                if (timeRange.contains(ts)) {
                    count++;
                    measurementIndex++;
                } else if (ts.isAfter(currentBucketEnd)) {
                    break;
                } else {
                    measurementIndex++;
                }
            }

            histogram.put(timeRange, count);

            if (isLast)
                break;

            currentBucketStart = nextBucketStart;
        }

        return histogram;
    }
}