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
import com.weather.report.services.ReportService;

public class NetworkReportHelper {

    private static DateTimeFormatter formatter() {
        return DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    }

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

        return measurements.stream()
                .collect(Collectors.groupingBy(
                        Measurement::getGatewayCode,
                        Collectors.collectingAndThen(
                                Collectors.counting(),
                                count -> (double) count / total)));
    }

    public static SortedMap<Range<LocalDateTime>, Long> histogram(List<Measurement> measurements,
            String startDateTime, String endDateTime) {

        LocalDateTime effectiveStart = startDateTime != null
                ? LocalDateTime.parse(startDateTime, formatter())
                : measurements.stream()
                        .map(Measurement::getTimestamp)
                        .min(LocalDateTime::compareTo)
                        .orElse(null);

        LocalDateTime effectiveEnd = endDateTime != null
                ? LocalDateTime.parse(endDateTime, formatter())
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

        LocalDateTime startingBucket = effectiveStart;

        while (!startingBucket.isAfter(effectiveEnd)) {
            LocalDateTime endingBucket = startingBucket.plus(1, granularity);

            if (!endingBucket.isAfter(startingBucket)) {
                endingBucket = startingBucket.plusSeconds(1);
            }

            boolean isLast = endingBucket.isAfter(effectiveEnd) || endingBucket.equals(effectiveEnd);

            if (isLast) {
                endingBucket = effectiveEnd;
            }

            Range<LocalDateTime> timeRange = new ReportService(startingBucket, endingBucket, isLast);

            Long countMeasurement = sorted.stream()
                    .filter(m -> timeRange.contains(m.getTimestamp()))
                    .count();

            histogram.put(timeRange, countMeasurement);

            startingBucket = endingBucket;
        }

        return histogram;
    }
}