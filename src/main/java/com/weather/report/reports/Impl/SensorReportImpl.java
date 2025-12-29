package com.weather.report.reports.Impl;

import java.util.List;
import java.util.SortedMap;

import com.weather.report.model.entities.Measurement;
import com.weather.report.reports.Report;
import com.weather.report.reports.SensorReport;

public class SensorReportImpl implements SensorReport {

  private final String code;
  private final String startDate;
  private final String endDate;
  private final long numberOfMeasurements;
  private final double mean;
  private final double variance;
  private final double stdDev;
  private final double minimumMeasuredValue;
  private final double maximumMeasuredValue;
  private final List<Measurement> outliers;
  private final SortedMap<Range<Double>, Long> histogram;

  public SensorReportImpl(
      String code,
      String startDate,
      String endDate,
      long numberOfMeasurements,
      double mean,
      double variance,
      double stdDev,
      double minimumMeasuredValue,
      double maximumMeasuredValue,
      List<Measurement> outliers,
      SortedMap<Range<Double>, Long> histogram) {
    this.code = code;
    this.startDate = startDate;
    this.endDate = endDate;
    this.numberOfMeasurements = numberOfMeasurements;
    this.mean = mean;
    this.variance = variance;
    this.stdDev = stdDev;
    this.minimumMeasuredValue = minimumMeasuredValue;
    this.maximumMeasuredValue = maximumMeasuredValue;
    this.outliers = outliers;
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
  public double getMean() {
    return mean;
  }

  @Override
  public double getVariance() {
    return variance;
  }

  @Override
  public double getStdDev() {
    return stdDev;
  }

  @Override
  public double getMinimumMeasuredValue() {
    return minimumMeasuredValue;
  }

  @Override
  public double getMaximumMeasuredValue() {
    return maximumMeasuredValue;
  }

  @Override
  public List<Measurement> getOutliers() {
    return outliers;
  }

  @Override
  public SortedMap<Range<Double>, Long> getHistogram() {
    return histogram;
  }

  public static class RangeDouble implements Report.Range<Double> {
    private final Double start;
    private final Double end;
    private final boolean last;

    public RangeDouble(Double start, Double end, boolean last) {
      this.start = start;
      this.end = end;
      this.last = last;
    }

    @Override
    public Double getStart() {
      return start;
    }

    @Override
    public Double getEnd() {
      return end;
    }

    @Override
    public boolean contains(Double value) {
      if (value == null) {
        return false;
      }
      boolean withinStart = value >= start;
      boolean withinEnd = last ? value <= end : value < end;
      return withinStart && withinEnd;
    }
  }
}
