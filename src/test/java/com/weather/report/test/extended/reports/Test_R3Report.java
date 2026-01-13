package com.weather.report.test.extended.reports;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.weather.report.exceptions.WeatherReportException;
import com.weather.report.model.entities.Measurement;
import com.weather.report.reports.Report;
import com.weather.report.reports.SensorReport;

public class Test_R3Report extends BaseReportTest {

  @BeforeAll
  void sensorSetup() throws WeatherReportException {
    facade.sensors().createSensor(SENSOR_010101, "Sensor 010101", "Report sensor 1", MAINTAINER_USER_NAME);
  }

  @Test
  void checkMeanWithoutDates() throws WeatherReportException {
    SensorReport report = facade.sensors().getSensorReport(SENSOR_010101, null, null);

    assertReportBasics(report, SENSOR_010101, null, null, 166);
    Assertions.assertEquals(16.099337349397594, report.getMean(), TOLERANCE);
  }

  @Test
  void checkVarianceWithoutDates() throws WeatherReportException {
    SensorReport report = facade.sensors().getSensorReport(SENSOR_010101, null, null);

    assertReportBasics(report, SENSOR_010101, null, null, 166);
    Assertions.assertEquals(14.682041376414746, report.getVariance(), TOLERANCE);
  }

  @Test
  void checkStdDevWithoutDates() throws WeatherReportException {
    SensorReport report = facade.sensors().getSensorReport(SENSOR_010101, null, null);

    assertReportBasics(report, SENSOR_010101, null, null, 166);
    Assertions.assertEquals(3.831715200326708, report.getStdDev(), TOLERANCE);
  }

  @Test
  void checkMinWithoutDates() throws WeatherReportException {
    SensorReport report = facade.sensors().getSensorReport(SENSOR_010101, null, null);

    assertReportBasics(report, SENSOR_010101, null, null, 166);
    Assertions.assertEquals(10.02, report.getMinimumMeasuredValue(), TOLERANCE);
  }

  @Test
  void checkMaxWithoutDates() throws WeatherReportException {
    SensorReport report = facade.sensors().getSensorReport(SENSOR_010101, null, null);

    assertReportBasics(report, SENSOR_010101, null, null, 166);
    Assertions.assertEquals(28.63, report.getMaximumMeasuredValue(), TOLERANCE);
  }

  @Test
  void checkOutliersWithoutDates() throws WeatherReportException {
    SensorReport report = facade.sensors().getSensorReport(SENSOR_010101, null, null);

    assertReportBasics(report, SENSOR_010101, null, null, 166);

    List<Measurement> outliers = report.getOutliers();
    Assertions.assertEquals(1, outliers.size());

    Measurement outlier = outliers.get(0);
    Assertions.assertEquals(SENSOR_010101, outlier.getSensorCode());
    Assertions.assertEquals(GW_0101, outlier.getGatewayCode());
    Assertions.assertEquals(NET_01, outlier.getNetworkCode());
    Assertions.assertEquals(28.63, outlier.getValue(), TOLERANCE);
    Assertions.assertEquals(LocalDateTime.parse("2025-11-19 23:00:00", FORMATTER), outlier.getTimestamp());
  }

  @Test
  void checkHistogramWithoutDates() throws WeatherReportException {
    SensorReport report = facade.sensors().getSensorReport(SENSOR_010101, null, null);

    assertReportBasics(report, SENSOR_010101, null, null, 166);

    @SuppressWarnings("unchecked")
    long total = assertHistogram(report.getHistogram(),
        bucket(10.02, 10.616, 9),
        bucket(10.616, 11.212, 11),
        bucket(11.212, 11.808, 9),
        bucket(11.808, 12.404, 6),
        bucket(12.404, 13.0, 10),
        bucket(13.0, 13.596, 9),
        bucket(13.596, 14.192, 7),
        bucket(14.192, 14.788, 8),
        bucket(14.788, 15.384, 9),
        bucket(15.384, 15.98, 6),
        bucket(15.98, 16.576, 7),
        bucket(16.576, 17.172, 4),
        bucket(17.172, 17.768, 11),
        bucket(17.768, 18.364, 7),
        bucket(18.364, 18.96, 5),
        bucket(18.96, 19.556, 8),
        bucket(19.556, 20.152, 3),
        bucket(20.152, 20.748, 14),
        bucket(20.748, 21.344, 7),
        bucket(21.344, 21.94, 15));

    Assertions.assertEquals(report.getNumberOfMeasurements() - report.getOutliers().size(), total);
  }

  @Test
  void checkMeanWithDates() throws WeatherReportException {
    String start = "2025-11-16 10:00:00";
    String end = "2025-11-16 20:00:00";
    SensorReport report = facade.sensors().getSensorReport(SENSOR_010101, start, end);

    assertReportBasics(report, SENSOR_010101, start, end, 11);
    Assertions.assertEquals(16.256363636363638, report.getMean(), TOLERANCE);
  }

  @Test
  void checkVarianceWithDates() throws WeatherReportException {
    String start = "2025-11-16 10:00:00";
    String end = "2025-11-16 20:00:00";
    SensorReport report = facade.sensors().getSensorReport(SENSOR_010101, start, end);

    assertReportBasics(report, SENSOR_010101, start, end, 11);
    Assertions.assertEquals(14.030565454545453, report.getVariance(), TOLERANCE);
  }

  @Test
  void checkStdDevWithDates() throws WeatherReportException {
    String start = "2025-11-16 10:00:00";
    String end = "2025-11-16 20:00:00";
    SensorReport report = facade.sensors().getSensorReport(SENSOR_010101, start, end);

    assertReportBasics(report, SENSOR_010101, start, end, 11);
    Assertions.assertEquals(3.7457396405176713, report.getStdDev(), TOLERANCE);
  }

  @Test
  void checkMinWithDates() throws WeatherReportException {
    String start = "2025-11-16 10:00:00";
    String end = "2025-11-16 20:00:00";
    SensorReport report = facade.sensors().getSensorReport(SENSOR_010101, start, end);

    assertReportBasics(report, SENSOR_010101, start, end, 11);
    Assertions.assertEquals(11.42, report.getMinimumMeasuredValue(), TOLERANCE);
  }

  @Test
  void checkMaxWithDates() throws WeatherReportException {
    String start = "2025-11-16 10:00:00";
    String end = "2025-11-16 20:00:00";
    SensorReport report = facade.sensors().getSensorReport(SENSOR_010101, start, end);

    assertReportBasics(report, SENSOR_010101, start, end, 11);
    Assertions.assertEquals(21.86, report.getMaximumMeasuredValue(), TOLERANCE);
  }

  @Test
  void checkOutliersWithDates() throws WeatherReportException {
    String start = "2025-11-16 10:00:00";
    String end = "2025-11-16 20:00:00";
    SensorReport report = facade.sensors().getSensorReport(SENSOR_010101, start, end);

    assertReportBasics(report, SENSOR_010101, start, end, 11);
    Assertions.assertTrue(report.getOutliers().isEmpty());
  }

  @Test
  void checkHistogramWithDates() throws WeatherReportException {
    String start = "2025-11-16 10:00:00";
    String end = "2025-11-16 20:00:00";
    SensorReport report = facade.sensors().getSensorReport(SENSOR_010101, start, end);

    assertReportBasics(report, SENSOR_010101, start, end, 11);

    @SuppressWarnings("unchecked")
    long total = assertHistogram(report.getHistogram(),
        bucket(11.42, 11.942, 1),
        bucket(11.942, 12.464, 0),
        bucket(12.464, 12.986, 1),
        bucket(12.986, 13.508, 1),
        bucket(13.508, 14.030000000000001, 2),
        bucket(14.030000000000001, 14.552, 1),
        bucket(14.552, 15.074, 0),
        bucket(15.074, 15.596, 0),
        bucket(15.596, 16.118000000000002, 0),
        bucket(16.118000000000002, 16.64, 0),
        bucket(16.64, 17.162, 0),
        bucket(17.162, 17.684, 0),
        bucket(17.684, 18.206, 2),
        bucket(18.206, 18.728, 0),
        bucket(18.728, 19.25, 0),
        bucket(19.25, 19.772, 0),
        bucket(19.772, 20.294, 0),
        bucket(20.294, 20.816000000000003, 1),
        bucket(20.816000000000003, 21.338, 1),
        bucket(21.338, 21.86, 1));

    Assertions.assertEquals(report.getNumberOfMeasurements(), total);
  }

  @Test
  void checkMeanWithEndDate() throws WeatherReportException {
    String end = "2025-11-16 20:00:00";
    SensorReport report = facade.sensors().getSensorReport(SENSOR_010101, null, end);

    assertReportBasics(report, SENSOR_010101, null, end, 13);
    Assertions.assertEquals(16.650000000000002, report.getMean(), TOLERANCE);
  }

  @Test
  void checkVarianceWithEndDate() throws WeatherReportException {
    String end = "2025-11-16 20:00:00";
    SensorReport report = facade.sensors().getSensorReport(SENSOR_010101, null, end);

    assertReportBasics(report, SENSOR_010101, null, end, 13);
    Assertions.assertEquals(13.060916666666666, report.getVariance(), TOLERANCE);
  }

  @Test
  void checkStdDevWithEndDate() throws WeatherReportException {
    String end = "2025-11-16 20:00:00";
    SensorReport report = facade.sensors().getSensorReport(SENSOR_010101, null, end);

    assertReportBasics(report, SENSOR_010101, null, end, 13);
    Assertions.assertEquals(3.613989024148616, report.getStdDev(), TOLERANCE);
  }

  @Test
  void checkMinWithEndDate() throws WeatherReportException {
    String end = "2025-11-16 20:00:00";
    SensorReport report = facade.sensors().getSensorReport(SENSOR_010101, null, end);

    assertReportBasics(report, SENSOR_010101, null, end, 13);
    Assertions.assertEquals(11.42, report.getMinimumMeasuredValue(), TOLERANCE);
  }

  @Test
  void checkMaxWithEndDate() throws WeatherReportException {
    String end = "2025-11-16 20:00:00";
    SensorReport report = facade.sensors().getSensorReport(SENSOR_010101, null, end);

    assertReportBasics(report, SENSOR_010101, null, end, 13);
    Assertions.assertEquals(21.86, report.getMaximumMeasuredValue(), TOLERANCE);
  }

  @Test
  void checkOutliersWithEndDate() throws WeatherReportException {
    String end = "2025-11-16 20:00:00";
    SensorReport report = facade.sensors().getSensorReport(SENSOR_010101, null, end);

    assertReportBasics(report, SENSOR_010101, null, end, 13);
    Assertions.assertTrue(report.getOutliers().isEmpty());
  }

  @Test
  void checkHistogramWithEndDate() throws WeatherReportException {
    String end = "2025-11-16 20:00:00";
    SensorReport report = facade.sensors().getSensorReport(SENSOR_010101, null, end);

    assertReportBasics(report, SENSOR_010101, null, end, 13);

    @SuppressWarnings("unchecked")
    long total = assertHistogram(report.getHistogram(),
        bucket(11.42, 11.942, 1),
        bucket(11.942, 12.464, 0),
        bucket(12.464, 12.986, 1),
        bucket(12.986, 13.508, 1),
        bucket(13.508, 14.030000000000001, 2),
        bucket(14.030000000000001, 14.552, 1),
        bucket(14.552, 15.074, 0),
        bucket(15.074, 15.596, 0),
        bucket(15.596, 16.118000000000002, 0),
        bucket(16.118000000000002, 16.64, 0),
        bucket(16.64, 17.162, 0),
        bucket(17.162, 17.684, 1),
        bucket(17.684, 18.206, 2),
        bucket(18.206, 18.728, 0),
        bucket(18.728, 19.25, 0),
        bucket(19.25, 19.772, 0),
        bucket(19.772, 20.294, 0),
        bucket(20.294, 20.816000000000003, 2),
        bucket(20.816000000000003, 21.338, 1),
        bucket(21.338, 21.86, 1));

    Assertions.assertEquals(report.getNumberOfMeasurements(), total);
  }

  @Test
  void checkMeanWithStartDate() throws WeatherReportException {
    String start = "2025-11-22 20:00:00";
    SensorReport report = facade.sensors().getSensorReport(SENSOR_010101, start, null);

    assertReportBasics(report, SENSOR_010101, start, null, 10);
    Assertions.assertEquals(15.312999999999999, report.getMean(), TOLERANCE);
  }

  @Test
  void checkVarianceWithStartDate() throws WeatherReportException {
    String start = "2025-11-22 20:00:00";
    SensorReport report = facade.sensors().getSensorReport(SENSOR_010101, start, null);

    assertReportBasics(report, SENSOR_010101, start, null, 10);
    Assertions.assertEquals(13.14073444444445, report.getVariance(), TOLERANCE);
  }

  @Test
  void checkStdDevWithStartDate() throws WeatherReportException {
    String start = "2025-11-22 20:00:00";
    SensorReport report = facade.sensors().getSensorReport(SENSOR_010101, start, null);

    assertReportBasics(report, SENSOR_010101, start, null, 10);
    Assertions.assertEquals(3.6250150957540095, report.getStdDev(), TOLERANCE);
  }

  @Test
  void checkMinWithStartDate() throws WeatherReportException {
    String start = "2025-11-22 20:00:00";
    SensorReport report = facade.sensors().getSensorReport(SENSOR_010101, start, null);

    assertReportBasics(report, SENSOR_010101, start, null, 10);
    Assertions.assertEquals(11.04, report.getMinimumMeasuredValue(), TOLERANCE);
  }

  @Test
  void checkMaxWithStartDate() throws WeatherReportException {
    String start = "2025-11-22 20:00:00";
    SensorReport report = facade.sensors().getSensorReport(SENSOR_010101, start, null);

    assertReportBasics(report, SENSOR_010101, start, null, 10);
    Assertions.assertEquals(21.66, report.getMaximumMeasuredValue(), TOLERANCE);
  }

  @Test
  void checkOutliersWithStartDate() throws WeatherReportException {
    String start = "2025-11-22 20:00:00";
    SensorReport report = facade.sensors().getSensorReport(SENSOR_010101, start, null);

    assertReportBasics(report, SENSOR_010101, start, null, 10);
    Assertions.assertTrue(report.getOutliers().isEmpty());
  }

  @Test
  void checkHistogramWithStartDate() throws WeatherReportException {
    String start = "2025-11-22 20:00:00";
    SensorReport report = facade.sensors().getSensorReport(SENSOR_010101, start, null);

    assertReportBasics(report, SENSOR_010101, start, null, 10);

    @SuppressWarnings("unchecked")
    long total = assertHistogram(report.getHistogram(),
        bucket(11.04, 11.571, 1),
        bucket(11.571, 12.101999999999999, 0),
        bucket(12.101999999999999, 12.633, 2),
        bucket(12.633, 13.164, 2),
        bucket(13.164, 13.695, 0),
        bucket(13.695, 14.225999999999999, 0),
        bucket(14.225999999999999, 14.757, 0),
        bucket(14.757, 15.288, 0),
        bucket(15.288, 15.818999999999999, 1),
        bucket(15.818999999999999, 16.35, 1),
        bucket(16.35, 16.881, 0),
        bucket(16.881, 17.412, 0),
        bucket(17.412, 17.942999999999998, 1),
        bucket(17.942999999999998, 18.474, 0),
        bucket(18.474, 19.005, 0),
        bucket(19.005, 19.536, 0),
        bucket(19.536, 20.067, 0),
        bucket(20.067, 20.598, 0),
        bucket(20.598, 21.128999999999998, 1),
        bucket(21.128999999999998, 21.66, 1));

    Assertions.assertEquals(report.getNumberOfMeasurements(), total);
  }

  @Test
  void checkHistogramWithSingleMeasurementUsesZeroBaseline() throws WeatherReportException {
    String start = "2025-11-16 08:00:00";
    String end = "2025-11-16 08:00:00";
    SensorReport report = facade.sensors().getSensorReport(SENSOR_010101, start, end);

    assertReportBasics(report, SENSOR_010101, start, end, 1);
    Assertions.assertEquals(20.45, report.getMean(), TOLERANCE);
    Assertions.assertEquals(0.0, report.getVariance(), TOLERANCE);
    Assertions.assertEquals(0.0, report.getStdDev(), TOLERANCE);
    Assertions.assertTrue(report.getOutliers().isEmpty());

    @SuppressWarnings("unchecked")
    long total = assertHistogram(report.getHistogram(),
        bucket(0.0, 1.0225, 0),
        bucket(1.0225, 2.045, 0),
        bucket(2.045, 3.0675, 0),
        bucket(3.0675, 4.09, 0),
        bucket(4.09, 5.1125, 0),
        bucket(5.1125, 6.135, 0),
        bucket(6.135, 7.1575, 0),
        bucket(7.1575, 8.18, 0),
        bucket(8.18, 9.2025, 0),
        bucket(9.2025, 10.225, 0),
        bucket(10.225, 11.247499999999999, 0),
        bucket(11.247499999999999, 12.27, 0),
        bucket(12.27, 13.2925, 0),
        bucket(13.2925, 14.315, 0),
        bucket(14.315, 15.337499999999999, 0),
        bucket(15.337499999999999, 16.36, 0),
        bucket(16.36, 17.3825, 0),
        bucket(17.3825, 18.405, 0),
        bucket(18.405, 19.4275, 0),
        bucket(19.4275, 20.45, 1));

    Assertions.assertEquals(report.getNumberOfMeasurements(), total);
  }

  private void assertReportBasics(SensorReport report, String code, String start, String end, long expectedCount) {
    Assertions.assertNotNull(report);
    Assertions.assertEquals(code, report.getCode());
    Assertions.assertEquals(start, report.getStartDate());
    Assertions.assertEquals(end, report.getEndDate());
    Assertions.assertEquals(expectedCount, report.getNumberOfMeasurements());
  }

  private ExpectedBucket<Double> bucket(double start, double end, long count) {
    return new ExpectedBucket<>(start, end, count);
  }

  private long assertHistogram(SortedMap<Report.Range<Double>, Long> histogram,
      @SuppressWarnings("unchecked") ExpectedBucket<Double>... expected) {
    Assertions.assertEquals(expected.length, histogram.size());

    int index = 0;
    long total = 0;
    Report.Range<Double> previous = null;

    for (Map.Entry<Report.Range<Double>, Long> entry : histogram.entrySet()) {
      ExpectedBucket<Double> bucket = expected[index++];
      Report.Range<Double> range = entry.getKey();

      Assertions.assertEquals(bucket.start, range.getStart(), TOLERANCE);
      Assertions.assertEquals(bucket.end, range.getEnd(), TOLERANCE);
      Assertions.assertEquals(bucket.count, entry.getValue());

      if (previous != null) {
        Assertions.assertEquals(previous.getEnd(), range.getStart(), TOLERANCE);
      }

      previous = range;

      Assertions.assertTrue(range.contains(bucket.start));
      if (index == expected.length) {
        Assertions.assertTrue(range.contains(bucket.end));
      } else {
        Assertions.assertFalse(range.contains(bucket.end));
      }

      total += entry.getValue();
    }

    return total;
  }
}
