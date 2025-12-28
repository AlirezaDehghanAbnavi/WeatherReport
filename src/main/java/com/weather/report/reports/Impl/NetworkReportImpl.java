package com.weather.report.reports.Impl;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;

import com.weather.report.reports.NetworkReport;

public class NetworkReportImpl implements NetworkReport {
    private String code;
    private String startDate;
    private String endDate;
    private Long numberOfMeasurements;
    private List<String> mostActiveGateways;
    private List<String> leastActiveGateways;
    private Map<String, Double> gatewaysLoadRatio;
    private SortedMap<Range<LocalDateTime>, Long> histogram;

    public NetworkReportImpl(
            String code,
            String startDate,
            String endDate,
            long numberOfMeasurements,
            List<String> mostActiveGateways,
            List<String> leastActiveGateways,
            Map<String, Double> gatewaysLoadRatio,
            SortedMap<Range<LocalDateTime>, Long> histogram) {

        this.code = code;
        this.startDate = startDate;
        this.endDate = endDate;
        this.numberOfMeasurements = numberOfMeasurements;
        this.mostActiveGateways = mostActiveGateways;
        this.leastActiveGateways = leastActiveGateways;
        this.gatewaysLoadRatio = gatewaysLoadRatio;
        this.histogram = histogram;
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
        return numberOfMeasurements;
    }

    @Override
    public Collection<String> getMostActiveGateways() {
        return mostActiveGateways;
    }

    @Override
    public Collection<String> getLeastActiveGateways() {
        return leastActiveGateways;
    }

    @Override
    public Map<String, Double> getGatewaysLoadRatio() {
        return gatewaysLoadRatio;
    }

    @Override
    public SortedMap<Range<LocalDateTime>, Long> getHistogram() {
        return histogram;
    }

}