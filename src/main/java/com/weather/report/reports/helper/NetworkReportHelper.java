package com.weather.report.reports.helper;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.weather.report.model.entities.Measurement;

public class NetworkReportHelper {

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
}