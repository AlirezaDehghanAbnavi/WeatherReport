package com.weather.report.reports;

import com.weather.report.model.entities.Gateway;
import com.weather.report.model.entities.Measurement;
import com.weather.report.model.entities.Parameter;
import com.weather.report.reports.Report.Range;
import java.time.Duration;
import java.util.*;
import java.util.stream.Collector;
import java.util.stream.Collectors;

public class GatewayReportImpl implements GatewayReport{

    private final String code;
    private final String startDate;
    private final String endDate;
    private final List<Measurement> measurements;
    private final Gateway gateway;

    public GatewayReportImpl(Gateway gateway, String startDate, String endDate, List<Measurement> measurements){
        this.gateway = gateway;
        this.code = gateway.getCode();
        this.startDate = startDate;
        this.endDate = endDate;
        this.measurements = measurements;
    }

    @Override
    public String getCode() {
        return code;
    }

    @Override
    public String getStartDate() {
        return startDate;
    }

    @Override
    public String getEndDate() {
        return endDate;
    }

    @Override
    public long getNumberOfMeasurements() {
        return measurements.size();
    }

    @Override
    public Collection<String> getMostActiveSensors(){
        if (measurements.isEmpty()) return Collections.emptyList();
        Map<String,Long> counts = measurements.stream().collect(Collectors
            .groupingBy(Measurement::getSensorCode,Collectors.counting()));
        long max = Collections.max(counts.values());
        return counts.entrySet().stream().filter(e->e.getValue() == max)
            .map(Map.Entry::getKey).sorted().collect(Collectors.toList());
    }

    @Override
    public Collection<String> getLeastActiveSensors(){
        if (measurements.isEmpty()) return Collections.emptyList();
        Map<String, Long> counts = measurements.stream().collect(Collectors.
            groupingBy(Measurement::getSensorCode, Collectors.counting()));
        long min = Collections.min(counts.values());
        return counts.entrySet().stream().filter(e -> e.getValue() == min)
                .map(Map.Entry::getKey).sorted().collect(Collectors.toList());
    }

    @Override
    public Map<String,Double> getSensorsLoadRatio() {
    if (measurements.isEmpty()) return Collections.emptyMap();

    double total = measurements.size();

    return measurements.stream()
            .collect(Collectors.groupingBy(Measurement::getSensorCode, Collectors.counting()))
            .entrySet().stream()
            .collect(Collectors.toMap(
                    Map.Entry::getKey,
                    e -> (e.getValue() * 100.0) / total
            ));
    }

    @Override
    public Collection<String> getOutlierSensors(){
        if (measurements.isEmpty()) return Collections.emptyList();

        Double expectedMean = getParamValue(Parameter.EXPECTED_MEAN_CODE);
        Double expectedStdDev = getParamValue(Parameter.EXPECTED_STD_DEV_CODE);

        if (expectedMean == null || expectedStdDev == null) return Collections.emptyList();

        Map<String, List<Measurement>> bySensor = measurements.stream()
                                                .collect(Collectors.groupingBy(Measurement::getSensorCode));
        
        List<String> outliers = new ArrayList<>();
        for (Map.Entry<String, List<Measurement>> entry : bySensor.entrySet()) {
            double average = entry.getValue().stream().mapToDouble(Measurement::getValue).average().orElse(0.0);
            if (Math.abs(average - expectedMean) >= (2 * expectedStdDev)) {
                outliers.add(entry.getKey());
            }
        }
        return outliers;
    }

    private Double getParamValue(String code) {
        return gateway.getParameters().stream().filter(p->p.getCode().equals(code))
                        .findFirst().map(Parameter::getValue).orElse(null);
    } 
    
    @Override
    public double getBatteryChargePercentage() {
        Double val = getParamValue(Parameter.BATTERY_CHARGE_PERCENTAGE_CODE);
        if (val != null){
            return val;
        } else {
            return 0.0;
        }
    }

    @Override
    public SortedMap<Range<Duration>, Long> getHistogram() {
        SortedMap<Range<Duration>,Long> histogram = new TreeMap<>(
            (r1,r2) -> ((RangeImpl<Duration>) r1).compareTo((RangeImpl<Duration>) r2)
        );

        if (measurements.size() < 2){
            return histogram;
        }

        List<Measurement> sorted = new ArrayList<>(measurements);
        sorted.sort(Comparator.comparing(Measurement::getTimestamp));

        List<Duration> diffs = new ArrayList<>();
        for (int i = 0; i<sorted.size() -1; i++) {
            diffs.add(Duration.between(sorted.get(i).getTimestamp(), sorted.get(i+1).getTimestamp()));
        }

        Duration minD = Collections.min(diffs);
        Duration maxD = Collections.max(diffs);
        long rangeMillis = maxD.toMillis() - minD.toMillis();
        if (rangeMillis == 0) rangeMillis = 1;
        double step = rangeMillis/20.0;

        List<RangeImpl<Duration>> buckets = new ArrayList<>();
        long currentStartMillis = minD.toMillis();

        for (int i = 0; i < 20; i++) {
            long endMillis = (long) (minD.toMillis() + (step * (i+1)));
            if (i==19){
                endMillis = maxD.toMillis();
            }
            buckets.add(new RangeImpl<>(Duration.ofMillis(currentStartMillis), Duration.ofMillis(endMillis), i==19));
            currentStartMillis = endMillis;
        }

        for (RangeImpl<Duration> bucket : buckets) {
            histogram.put(bucket, diffs.stream().filter(bucket::contains).count());
        }
        return histogram;
    }
}
