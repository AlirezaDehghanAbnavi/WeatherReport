package com.weather.report.test.extended.reports;

import java.time.Duration;
import java.util.Map;
import java.util.SortedMap;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.weather.report.exceptions.WeatherReportException;
import com.weather.report.model.entities.Parameter;
import com.weather.report.reports.GatewayReport;
import com.weather.report.reports.Report;

public class Test_R2Report extends BaseReportTest {

  @BeforeAll
  void gatewaySetUp() throws WeatherReportException {
    facade.gateways().createGateway(GW_0101, "Gateway 0101", "Report gateway 1", MAINTAINER_USER_NAME);

    facade.gateways().createParameter(GW_0101, Parameter.EXPECTED_MEAN_CODE, "Expected Mean", "Expected mean value",
        EXPECTED_MEAN, MAINTAINER_USER_NAME);
    facade.gateways().createParameter(GW_0101, Parameter.EXPECTED_STD_DEV_CODE, "Expected Std Dev",
        "Expected std dev value", EXPECTED_STD_DEV, MAINTAINER_USER_NAME);
    facade.gateways().createParameter(GW_0101, Parameter.BATTERY_CHARGE_PERCENTAGE_CODE, "Battery", "Battery charge",
        BATTERY_CHARGE, MAINTAINER_USER_NAME);
  }

  @Test
  void checkMostActiveSensorsWithoutDates() throws WeatherReportException {
    GatewayReport report = facade.gateways().getGatewayReport(GW_0101, null, null);

    assertReportBasics(report, GW_0101, null, null, 539);
    assertCodes(report.getMostActiveSensors(), SENSOR_010101);
  }

  @Test
  void checkLeastActiveSensorsWithoutDates() throws WeatherReportException {
    GatewayReport report = facade.gateways().getGatewayReport(GW_0101, null, null);

    assertReportBasics(report, GW_0101, null, null, 539);
    assertCodes(report.getLeastActiveSensors(), SENSOR_010105);
  }

  @Test
  void checkSensorsLoadRatioWithoutDates() throws WeatherReportException {
    GatewayReport report = facade.gateways().getGatewayReport(GW_0101, null, null);

    assertReportBasics(report, GW_0101, null, null, 539);

    Map<String, Double> ratios = report.getSensorsLoadRatio();
    Assertions.assertEquals(5, ratios.size());
    Assertions.assertTrue(ratios.containsKey(SENSOR_010101));
    Assertions.assertEquals(30.79777365491651, ratios.get(SENSOR_010101), TOLERANCE);
    Assertions.assertTrue(ratios.containsKey(SENSOR_010102));
    Assertions.assertEquals(18.552875695732837, ratios.get(SENSOR_010102), TOLERANCE);
    Assertions.assertTrue(ratios.containsKey(SENSOR_010103));
    Assertions.assertEquals(18.552875695732837, ratios.get(SENSOR_010103), TOLERANCE);
    Assertions.assertTrue(ratios.containsKey(SENSOR_010104));
    Assertions.assertEquals(16.883116883116884, ratios.get(SENSOR_010104), TOLERANCE);
    Assertions.assertTrue(ratios.containsKey(SENSOR_010105));
    Assertions.assertEquals(15.213358070500927, ratios.get(SENSOR_010105), TOLERANCE);
  }

  @Test
  void checkOutlierSensorsWithoutDates() throws WeatherReportException {
    GatewayReport report = facade.gateways().getGatewayReport(GW_0101, null, null);

    assertReportBasics(report, GW_0101, null, null, 539);
    assertCodes(report.getOutlierSensors(), SENSOR_010104, SENSOR_010105);
  }

  @Test
  void checkBatteryChargeWithoutDates() throws WeatherReportException {
    GatewayReport report = facade.gateways().getGatewayReport(GW_0101, null, null);

    assertReportBasics(report, GW_0101, null, null, 539);
    Assertions.assertEquals(BATTERY_CHARGE, report.getBatteryChargePercentage(), TOLERANCE);
  }

  @Test
  void checkHistogramWithoutDates() throws WeatherReportException {
    GatewayReport report = facade.gateways().getGatewayReport(GW_0101, null, null);

    assertReportBasics(report, GW_0101, null, null, 539);

    @SuppressWarnings("unchecked")
    long total = assertHistogram(report.getHistogram(),
        bucket(Duration.ofSeconds(0), Duration.ofSeconds(180), 156),
        bucket(Duration.ofSeconds(180), Duration.ofSeconds(360), 0),
        bucket(Duration.ofSeconds(360), Duration.ofSeconds(540), 0),
        bucket(Duration.ofSeconds(540), Duration.ofSeconds(720), 100),
        bucket(Duration.ofSeconds(720), Duration.ofSeconds(900), 0),
        bucket(Duration.ofSeconds(900), Duration.ofSeconds(1080), 0),
        bucket(Duration.ofSeconds(1080), Duration.ofSeconds(1260), 132),
        bucket(Duration.ofSeconds(1260), Duration.ofSeconds(1440), 0),
        bucket(Duration.ofSeconds(1440), Duration.ofSeconds(1620), 0),
        bucket(Duration.ofSeconds(1620), Duration.ofSeconds(1800), 0),
        bucket(Duration.ofSeconds(1800), Duration.ofSeconds(1980), 60),
        bucket(Duration.ofSeconds(1980), Duration.ofSeconds(2160), 0),
        bucket(Duration.ofSeconds(2160), Duration.ofSeconds(2340), 0),
        bucket(Duration.ofSeconds(2340), Duration.ofSeconds(2520), 44),
        bucket(Duration.ofSeconds(2520), Duration.ofSeconds(2700), 0),
        bucket(Duration.ofSeconds(2700), Duration.ofSeconds(2880), 0),
        bucket(Duration.ofSeconds(2880), Duration.ofSeconds(3060), 6),
        bucket(Duration.ofSeconds(3060), Duration.ofSeconds(3240), 0),
        bucket(Duration.ofSeconds(3240), Duration.ofSeconds(3420), 0),
        bucket(Duration.ofSeconds(3420), Duration.ofSeconds(3600), 40));
    Assertions.assertEquals(report.getNumberOfMeasurements() - 1, total);
  }

  @Test
  void checkMostActiveSensorsWithDates() throws WeatherReportException {
    String start = "2025-11-16 10:00:00";
    String end = "2025-11-16 20:00:00";
    GatewayReport report = facade.gateways().getGatewayReport(GW_0101, start, end);

    assertReportBasics(report, GW_0101, start, end, 41);
    assertCodes(report.getMostActiveSensors(), SENSOR_010101);
  }

  @Test
  void checkLeastActiveSensorsWithDates() throws WeatherReportException {
    String start = "2025-11-16 10:00:00";
    String end = "2025-11-16 20:00:00";
    GatewayReport report = facade.gateways().getGatewayReport(GW_0101, start, end);

    assertReportBasics(report, GW_0101, start, end, 41);
    assertCodes(report.getLeastActiveSensors(), SENSOR_010105);
  }

  @Test
  void checkSensorsLoadRatioWithDates() throws WeatherReportException {
    String start = "2025-11-16 10:00:00";
    String end = "2025-11-16 20:00:00";
    GatewayReport report = facade.gateways().getGatewayReport(GW_0101, start, end);

    assertReportBasics(report, GW_0101, start, end, 41);

    Map<String, Double> ratios = report.getSensorsLoadRatio();
    Assertions.assertEquals(5, ratios.size());
    Assertions.assertTrue(ratios.containsKey(SENSOR_010101));
    Assertions.assertEquals(26.82926829268293, ratios.get(SENSOR_010101), TOLERANCE);
    Assertions.assertTrue(ratios.containsKey(SENSOR_010102));
    Assertions.assertEquals(21.951219512195124, ratios.get(SENSOR_010102), TOLERANCE);
    Assertions.assertTrue(ratios.containsKey(SENSOR_010103));
    Assertions.assertEquals(19.51219512195122, ratios.get(SENSOR_010103), TOLERANCE);
    Assertions.assertTrue(ratios.containsKey(SENSOR_010104));
    Assertions.assertEquals(17.073170731707318, ratios.get(SENSOR_010104), TOLERANCE);
    Assertions.assertTrue(ratios.containsKey(SENSOR_010105));
    Assertions.assertEquals(14.634146341463413, ratios.get(SENSOR_010105), TOLERANCE);
  }

  @Test
  void checkOutlierSensorsWithDates() throws WeatherReportException {
    String start = "2025-11-16 10:00:00";
    String end = "2025-11-16 20:00:00";
    GatewayReport report = facade.gateways().getGatewayReport(GW_0101, start, end);

    assertReportBasics(report, GW_0101, start, end, 41);
    assertCodes(report.getOutlierSensors(), SENSOR_010104, SENSOR_010105);
  }

  @Test
  void checkBatteryChargeWithDates() throws WeatherReportException {
    String start = "2025-11-16 10:00:00";
    String end = "2025-11-16 20:00:00";
    GatewayReport report = facade.gateways().getGatewayReport(GW_0101, start, end);

    assertReportBasics(report, GW_0101, start, end, 41);
    Assertions.assertEquals(BATTERY_CHARGE, report.getBatteryChargePercentage(), TOLERANCE);
  }

  @Test
  void checkHistogramWithDates() throws WeatherReportException {
    String start = "2025-11-16 10:00:00";
    String end = "2025-11-16 20:00:00";
    GatewayReport report = facade.gateways().getGatewayReport(GW_0101, start, end);

    assertReportBasics(report, GW_0101, start, end, 41);

    @SuppressWarnings("unchecked")
    long total = assertHistogram(report.getHistogram(),
        bucket(Duration.ofSeconds(0), Duration.ofSeconds(120), 14),
        bucket(Duration.ofSeconds(120), Duration.ofSeconds(240), 0),
        bucket(Duration.ofSeconds(240), Duration.ofSeconds(360), 0),
        bucket(Duration.ofSeconds(360), Duration.ofSeconds(480), 0),
        bucket(Duration.ofSeconds(480), Duration.ofSeconds(600), 0),
        bucket(Duration.ofSeconds(600), Duration.ofSeconds(720), 6),
        bucket(Duration.ofSeconds(720), Duration.ofSeconds(840), 0),
        bucket(Duration.ofSeconds(840), Duration.ofSeconds(960), 0),
        bucket(Duration.ofSeconds(960), Duration.ofSeconds(1080), 0),
        bucket(Duration.ofSeconds(1080), Duration.ofSeconds(1200), 0),
        bucket(Duration.ofSeconds(1200), Duration.ofSeconds(1320), 10),
        bucket(Duration.ofSeconds(1320), Duration.ofSeconds(1440), 0),
        bucket(Duration.ofSeconds(1440), Duration.ofSeconds(1560), 0),
        bucket(Duration.ofSeconds(1560), Duration.ofSeconds(1680), 0),
        bucket(Duration.ofSeconds(1680), Duration.ofSeconds(1800), 0),
        bucket(Duration.ofSeconds(1800), Duration.ofSeconds(1920), 6),
        bucket(Duration.ofSeconds(1920), Duration.ofSeconds(2040), 0),
        bucket(Duration.ofSeconds(2040), Duration.ofSeconds(2160), 0),
        bucket(Duration.ofSeconds(2160), Duration.ofSeconds(2280), 0),
        bucket(Duration.ofSeconds(2280), Duration.ofSeconds(2400), 4));
    Assertions.assertEquals(report.getNumberOfMeasurements() - 1, total);
  }

  @Test
  void checkMostActiveSensorsWithEndDate() throws WeatherReportException {
    String end = "2025-11-16 20:00:00";
    GatewayReport report = facade.gateways().getGatewayReport(GW_0101, null, end);

    assertReportBasics(report, GW_0101, null, end, 51);
    assertCodes(report.getMostActiveSensors(), SENSOR_010101);
  }

  @Test
  void checkLeastActiveSensorsWithEndDate() throws WeatherReportException {
    String end = "2025-11-16 20:00:00";
    GatewayReport report = facade.gateways().getGatewayReport(GW_0101, null, end);

    assertReportBasics(report, GW_0101, null, end, 51);
    assertCodes(report.getLeastActiveSensors(), SENSOR_010105);
  }

  @Test
  void checkSensorsLoadRatioWithEndDate() throws WeatherReportException {
    String end = "2025-11-16 20:00:00";
    GatewayReport report = facade.gateways().getGatewayReport(GW_0101, null, end);

    assertReportBasics(report, GW_0101, null, end, 51);

    Map<String, Double> ratios = report.getSensorsLoadRatio();
    Assertions.assertEquals(5, ratios.size());
    Assertions.assertTrue(ratios.containsKey(SENSOR_010101));
    Assertions.assertEquals(25.49019607843137, ratios.get(SENSOR_010101), TOLERANCE);
    Assertions.assertTrue(ratios.containsKey(SENSOR_010102));
    Assertions.assertEquals(21.568627450980394, ratios.get(SENSOR_010102), TOLERANCE);
    Assertions.assertTrue(ratios.containsKey(SENSOR_010103));
    Assertions.assertEquals(19.607843137254903, ratios.get(SENSOR_010103), TOLERANCE);
    Assertions.assertTrue(ratios.containsKey(SENSOR_010104));
    Assertions.assertEquals(17.647058823529413, ratios.get(SENSOR_010104), TOLERANCE);
    Assertions.assertTrue(ratios.containsKey(SENSOR_010105));
    Assertions.assertEquals(15.686274509803921, ratios.get(SENSOR_010105), TOLERANCE);
  }

  @Test
  void checkOutlierSensorsWithEndDate() throws WeatherReportException {
    String end = "2025-11-16 20:00:00";
    GatewayReport report = facade.gateways().getGatewayReport(GW_0101, null, end);

    assertReportBasics(report, GW_0101, null, end, 51);
    assertCodes(report.getOutlierSensors(), SENSOR_010104, SENSOR_010105);
  }

  @Test
  void checkBatteryChargeWithEndDate() throws WeatherReportException {
    String end = "2025-11-16 20:00:00";
    GatewayReport report = facade.gateways().getGatewayReport(GW_0101, null, end);

    assertReportBasics(report, GW_0101, null, end, 51);
    Assertions.assertEquals(BATTERY_CHARGE, report.getBatteryChargePercentage(), TOLERANCE);
  }

  @Test
  void checkHistogramWithEndDate() throws WeatherReportException {
    String end = "2025-11-16 20:00:00";
    GatewayReport report = facade.gateways().getGatewayReport(GW_0101, null, end);

    assertReportBasics(report, GW_0101, null, end, 51);

    @SuppressWarnings("unchecked")
    long total = assertHistogram(report.getHistogram(),
        bucket(Duration.ofSeconds(0), Duration.ofSeconds(180), 18),
        bucket(Duration.ofSeconds(180), Duration.ofSeconds(360), 0),
        bucket(Duration.ofSeconds(360), Duration.ofSeconds(540), 0),
        bucket(Duration.ofSeconds(540), Duration.ofSeconds(720), 10),
        bucket(Duration.ofSeconds(720), Duration.ofSeconds(900), 0),
        bucket(Duration.ofSeconds(900), Duration.ofSeconds(1080), 0),
        bucket(Duration.ofSeconds(1080), Duration.ofSeconds(1260), 11),
        bucket(Duration.ofSeconds(1260), Duration.ofSeconds(1440), 0),
        bucket(Duration.ofSeconds(1440), Duration.ofSeconds(1620), 0),
        bucket(Duration.ofSeconds(1620), Duration.ofSeconds(1800), 0),
        bucket(Duration.ofSeconds(1800), Duration.ofSeconds(1980), 6),
        bucket(Duration.ofSeconds(1980), Duration.ofSeconds(2160), 0),
        bucket(Duration.ofSeconds(2160), Duration.ofSeconds(2340), 0),
        bucket(Duration.ofSeconds(2340), Duration.ofSeconds(2520), 4),
        bucket(Duration.ofSeconds(2520), Duration.ofSeconds(2700), 0),
        bucket(Duration.ofSeconds(2700), Duration.ofSeconds(2880), 0),
        bucket(Duration.ofSeconds(2880), Duration.ofSeconds(3060), 0),
        bucket(Duration.ofSeconds(3060), Duration.ofSeconds(3240), 0),
        bucket(Duration.ofSeconds(3240), Duration.ofSeconds(3420), 0),
        bucket(Duration.ofSeconds(3420), Duration.ofSeconds(3600), 1));
    Assertions.assertEquals(report.getNumberOfMeasurements() - 1, total);
  }

  @Test
  void checkMostActiveSensorsWithStartDate() throws WeatherReportException {
    String start = "2025-11-22 20:00:00";
    GatewayReport report = facade.gateways().getGatewayReport(GW_0101, start, null);

    assertReportBasics(report, GW_0101, start, null, 10);
    assertCodes(report.getMostActiveSensors(), SENSOR_010101);
  }

  @Test
  void checkSensorsLoadRatioWithStartDate() throws WeatherReportException {
    String start = "2025-11-22 20:00:00";
    GatewayReport report = facade.gateways().getGatewayReport(GW_0101, start, null);

    assertReportBasics(report, GW_0101, start, null, 10);

    Map<String, Double> ratios = report.getSensorsLoadRatio();
    Assertions.assertEquals(1, ratios.size());
    Assertions.assertTrue(ratios.containsKey(SENSOR_010101));
    Assertions.assertEquals(100.0, ratios.get(SENSOR_010101), TOLERANCE);
  }

  @Test
  void checkOutlierSensorsWithStartDate() throws WeatherReportException {
    String start = "2025-11-22 20:00:00";
    GatewayReport report = facade.gateways().getGatewayReport(GW_0101, start, null);

    assertReportBasics(report, GW_0101, start, null, 10);
    assertCodes(report.getOutlierSensors());
  }

  @Test
  void checkBatteryChargeWithStartDate() throws WeatherReportException {
    String start = "2025-11-22 20:00:00";
    GatewayReport report = facade.gateways().getGatewayReport(GW_0101, start, null);

    assertReportBasics(report, GW_0101, start, null, 10);
    Assertions.assertEquals(BATTERY_CHARGE, report.getBatteryChargePercentage(), TOLERANCE);
  }

  @Test
  void checkHistogramWithStartDate() throws WeatherReportException {
    String start = "2025-11-22 20:00:00";
    GatewayReport report = facade.gateways().getGatewayReport(GW_0101, start, null);

    assertReportBasics(report, GW_0101, start, null, 10);

    @SuppressWarnings("unchecked")
    long total = assertHistogram(report.getHistogram(),
        bucket(Duration.ofSeconds(0), Duration.ofSeconds(180), 0),
        bucket(Duration.ofSeconds(180), Duration.ofSeconds(360), 0),
        bucket(Duration.ofSeconds(360), Duration.ofSeconds(540), 0),
        bucket(Duration.ofSeconds(540), Duration.ofSeconds(720), 0),
        bucket(Duration.ofSeconds(720), Duration.ofSeconds(900), 0),
        bucket(Duration.ofSeconds(900), Duration.ofSeconds(1080), 0),
        bucket(Duration.ofSeconds(1080), Duration.ofSeconds(1260), 0),
        bucket(Duration.ofSeconds(1260), Duration.ofSeconds(1440), 0),
        bucket(Duration.ofSeconds(1440), Duration.ofSeconds(1620), 0),
        bucket(Duration.ofSeconds(1620), Duration.ofSeconds(1800), 0),
        bucket(Duration.ofSeconds(1800), Duration.ofSeconds(1980), 0),
        bucket(Duration.ofSeconds(1980), Duration.ofSeconds(2160), 0),
        bucket(Duration.ofSeconds(2160), Duration.ofSeconds(2340), 0),
        bucket(Duration.ofSeconds(2340), Duration.ofSeconds(2520), 0),
        bucket(Duration.ofSeconds(2520), Duration.ofSeconds(2700), 0),
        bucket(Duration.ofSeconds(2700), Duration.ofSeconds(2880), 0),
        bucket(Duration.ofSeconds(2880), Duration.ofSeconds(3060), 0),
        bucket(Duration.ofSeconds(3060), Duration.ofSeconds(3240), 0),
        bucket(Duration.ofSeconds(3240), Duration.ofSeconds(3420), 0),
        bucket(Duration.ofSeconds(3420), Duration.ofSeconds(3600), 9));

    Assertions.assertEquals(report.getNumberOfMeasurements() - 1, total);
  }

  private void assertReportBasics(GatewayReport report, String code, String start, String end, long expectedCount) {
    Assertions.assertNotNull(report);
    Assertions.assertEquals(code, report.getCode());
    Assertions.assertEquals(start, report.getStartDate());
    Assertions.assertEquals(end, report.getEndDate());
    Assertions.assertEquals(expectedCount, report.getNumberOfMeasurements());
  }

  private ExpectedBucket<Duration> bucket(Duration start, Duration end, long count) {
    return new ExpectedBucket<>(start, end, count);
  }

  private long assertHistogram(SortedMap<Report.Range<Duration>, Long> histogram,
      @SuppressWarnings("unchecked") ExpectedBucket<Duration>... expected) {
    Assertions.assertEquals(expected.length, histogram.size());

    int index = 0;
    long total = 0;
    Report.Range<Duration> previous = null;

    for (Map.Entry<Report.Range<Duration>, Long> entry : histogram.entrySet()) {
      ExpectedBucket<Duration> bucket = expected[index++];
      Report.Range<Duration> range = entry.getKey();

      Assertions.assertEquals(bucket.start, range.getStart());
      Assertions.assertEquals(bucket.end, range.getEnd());
      Assertions.assertEquals(bucket.count, entry.getValue());

      if (previous != null) {
        Assertions.assertEquals(previous.getEnd(), range.getStart(), "Buckets must be contiguous");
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
