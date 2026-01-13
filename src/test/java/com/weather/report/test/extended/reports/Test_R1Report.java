package com.weather.report.test.extended.reports;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.SortedMap;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.weather.report.exceptions.WeatherReportException;
import com.weather.report.reports.NetworkReport;
import com.weather.report.reports.Report;

public class Test_R1Report extends BaseReportTest {

  @BeforeAll
  void setupNetwork() throws WeatherReportException {
    facade.networks().createNetwork(NET_01, "Network 01", "Report network", MAINTAINER_USER_NAME);
  }

  @Test
  void checkMostActiveGatewaysWithoutDates() throws WeatherReportException {
    NetworkReport report = facade.networks().getNetworkReport(NET_01, null, null);

    assertReportBasics(report, NET_01, null, null, 1398);
    assertCodes(report.getMostActiveGateways(), GW_0101);
  }

  @Test
  void checkLeastActiveGatewaysWithoutDates() throws WeatherReportException {
    NetworkReport report = facade.networks().getNetworkReport(NET_01, null, null);

    assertReportBasics(report, NET_01, null, null, 1398);
    assertCodes(report.getLeastActiveGateways(), GW_0103);
  }

  @Test
  void checkGatewaysLoadRatioWithoutDates() throws WeatherReportException {
    NetworkReport report = facade.networks().getNetworkReport(NET_01, null, null);

    assertReportBasics(report, NET_01, null, null, 1398);

    Map<String, Double> ratios = report.getGatewaysLoadRatio();

    Assertions.assertEquals(3, ratios.size());
    Assertions.assertTrue(ratios.containsKey(GW_0101));
    Assertions.assertEquals(38.55507868383405, ratios.get(GW_0101), TOLERANCE);
    Assertions.assertTrue(ratios.containsKey(GW_0102));
    Assertions.assertEquals(34.763948497854074, ratios.get(GW_0102), TOLERANCE);
    Assertions.assertTrue(ratios.containsKey(GW_0103));
    Assertions.assertEquals(26.680972818311876, ratios.get(GW_0103), TOLERANCE);
  }

  @Test
  void checkHistogramWithoutDatesShouldReturnDailyHistogram() throws WeatherReportException {
    NetworkReport report = facade.networks().getNetworkReport(NET_01, null, null);

    assertReportBasics(report, NET_01, null, null, 1398);

    @SuppressWarnings("unchecked")
    long total = assertHistogram(report.getHistogram(),
        bucket("2025-11-16 08:00:00", "2025-11-17 00:00:00", 181),
        bucket("2025-11-17 00:00:00", "2025-11-18 00:00:00", 267),
        bucket("2025-11-18 00:00:00", "2025-11-19 00:00:00", 269),
        bucket("2025-11-19 00:00:00", "2025-11-20 00:00:00", 267),
        bucket("2025-11-20 00:00:00", "2025-11-21 00:00:00", 208),
        bucket("2025-11-21 00:00:00", "2025-11-22 00:00:00", 151),
        bucket("2025-11-22 00:00:00", "2025-11-23 00:00:00", 47),
        bucket("2025-11-23 00:00:00", "2025-11-23 05:00:00", 8));
    Assertions.assertEquals(report.getNumberOfMeasurements(), total);
  }

  @Test
  void checkHistogramWithDatesBetween24And48HoursShouldReturnHourlyHistogram() throws WeatherReportException {
    String start = "2025-11-16 09:55:00";
    String end = "2025-11-17 19:05:00";
    NetworkReport report = facade.networks().getNetworkReport(NET_01, start, end);

    assertReportBasics(report, NET_01, start, end, 373);

    @SuppressWarnings("unchecked")
    long total = assertHistogram(report.getHistogram(),
        bucket("2025-11-16 09:55:00", "2025-11-16 10:00:00", 0),
        bucket("2025-11-16 10:00:00", "2025-11-16 11:00:00", 9),
        bucket("2025-11-16 11:00:00", "2025-11-16 12:00:00", 12),
        bucket("2025-11-16 12:00:00", "2025-11-16 13:00:00", 11),
        bucket("2025-11-16 13:00:00", "2025-11-16 14:00:00", 11),
        bucket("2025-11-16 14:00:00", "2025-11-16 15:00:00", 12),
        bucket("2025-11-16 15:00:00", "2025-11-16 16:00:00", 10),
        bucket("2025-11-16 16:00:00", "2025-11-16 17:00:00", 11),
        bucket("2025-11-16 17:00:00", "2025-11-16 18:00:00", 11),
        bucket("2025-11-16 18:00:00", "2025-11-16 19:00:00", 14),
        bucket("2025-11-16 19:00:00", "2025-11-16 20:00:00", 8),
        bucket("2025-11-16 20:00:00", "2025-11-16 21:00:00", 12),
        bucket("2025-11-16 21:00:00", "2025-11-16 22:00:00", 13),
        bucket("2025-11-16 22:00:00", "2025-11-16 23:00:00", 8),
        bucket("2025-11-16 23:00:00", "2025-11-17 00:00:00", 12),
        bucket("2025-11-17 00:00:00", "2025-11-17 01:00:00", 13),
        bucket("2025-11-17 01:00:00", "2025-11-17 02:00:00", 9),
        bucket("2025-11-17 02:00:00", "2025-11-17 03:00:00", 14),
        bucket("2025-11-17 03:00:00", "2025-11-17 04:00:00", 9),
        bucket("2025-11-17 04:00:00", "2025-11-17 05:00:00", 10),
        bucket("2025-11-17 05:00:00", "2025-11-17 06:00:00", 13),
        bucket("2025-11-17 06:00:00", "2025-11-17 07:00:00", 12),
        bucket("2025-11-17 07:00:00", "2025-11-17 08:00:00", 9),
        bucket("2025-11-17 08:00:00", "2025-11-17 09:00:00", 11),
        bucket("2025-11-17 09:00:00", "2025-11-17 10:00:00", 14),
        bucket("2025-11-17 10:00:00", "2025-11-17 11:00:00", 10),
        bucket("2025-11-17 11:00:00", "2025-11-17 12:00:00", 9),
        bucket("2025-11-17 12:00:00", "2025-11-17 13:00:00", 14),
        bucket("2025-11-17 13:00:00", "2025-11-17 14:00:00", 8),
        bucket("2025-11-17 14:00:00", "2025-11-17 15:00:00", 14),
        bucket("2025-11-17 15:00:00", "2025-11-17 16:00:00", 11),
        bucket("2025-11-17 16:00:00", "2025-11-17 17:00:00", 9),
        bucket("2025-11-17 17:00:00", "2025-11-17 18:00:00", 14),
        bucket("2025-11-17 18:00:00", "2025-11-17 19:00:00", 10),
        bucket("2025-11-17 19:00:00", "2025-11-17 19:05:00", 6));
    Assertions.assertEquals(report.getNumberOfMeasurements(), total);
  }

  @Test
  void checkMostActiveGatewaysWithDates() throws WeatherReportException {
    String start = "2025-11-16 10:00:00";
    String end = "2025-11-16 20:00:00";
    NetworkReport report = facade.networks().getNetworkReport(NET_01, start, end);

    assertReportBasics(report, NET_01, start, end, 118);
    assertCodes(report.getMostActiveGateways(), GW_0102);
  }

  @Test
  void checkLeastActiveGatewaysWithDates() throws WeatherReportException {
    String start = "2025-11-16 10:00:00";
    String end = "2025-11-16 20:00:00";
    NetworkReport report = facade.networks().getNetworkReport(NET_01, start, end);

    assertReportBasics(report, NET_01, start, end, 118);
    assertCodes(report.getLeastActiveGateways(), GW_0103);
  }

  @Test
  void checkGatewaysLoadRatioWithDates() throws WeatherReportException {
    String start = "2025-11-16 10:00:00";
    String end = "2025-11-16 20:00:00";
    NetworkReport report = facade.networks().getNetworkReport(NET_01, start, end);

    assertReportBasics(report, NET_01, start, end, 118);

    Map<String, Double> ratios = report.getGatewaysLoadRatio();
    Assertions.assertEquals(3, ratios.size());
    Assertions.assertTrue(ratios.containsKey(GW_0101));
    Assertions.assertEquals(34.74576271186441, ratios.get(GW_0101), TOLERANCE);
    Assertions.assertTrue(ratios.containsKey(GW_0102));
    Assertions.assertEquals(37.28813559322034, ratios.get(GW_0102), TOLERANCE);
    Assertions.assertTrue(ratios.containsKey(GW_0103));
    Assertions.assertEquals(27.966101694915253, ratios.get(GW_0103), TOLERANCE);
  }

  @Test
  void checkHistogramWithDatesShouldReturnHourlyHistogram() throws WeatherReportException {
    String start = "2025-11-16 09:55:00";
    String end = "2025-11-16 20:05:00";
    NetworkReport report = facade.networks().getNetworkReport(NET_01, start, end);

    assertReportBasics(report, NET_01, start, end, 118);

    @SuppressWarnings("unchecked")
    long total = assertHistogram(report.getHistogram(),
        bucket("2025-11-16 09:55:00", "2025-11-16 10:00:00", 0),
        bucket("2025-11-16 10:00:00", "2025-11-16 11:00:00", 9),
        bucket("2025-11-16 11:00:00", "2025-11-16 12:00:00", 12),
        bucket("2025-11-16 12:00:00", "2025-11-16 13:00:00", 11),
        bucket("2025-11-16 13:00:00", "2025-11-16 14:00:00", 11),
        bucket("2025-11-16 14:00:00", "2025-11-16 15:00:00", 12),
        bucket("2025-11-16 15:00:00", "2025-11-16 16:00:00", 10),
        bucket("2025-11-16 16:00:00", "2025-11-16 17:00:00", 11),
        bucket("2025-11-16 17:00:00", "2025-11-16 18:00:00", 11),
        bucket("2025-11-16 18:00:00", "2025-11-16 19:00:00", 14),
        bucket("2025-11-16 19:00:00", "2025-11-16 20:00:00", 8),
        bucket("2025-11-16 20:00:00", "2025-11-16 20:05:00", 9));

    Assertions.assertEquals(report.getNumberOfMeasurements(), total);
  }

  @Test
  void checkMostActiveGatewaysWithEndDate() throws WeatherReportException {
    String end = "2025-11-16 20:00:00";
    NetworkReport report = facade.networks().getNetworkReport(NET_01, null, end);

    assertReportBasics(report, NET_01, null, end, 145);
    assertCodes(report.getMostActiveGateways(), GW_0102);
  }

  @Test
  void checkLeastActiveGatewaysWithEndDate() throws WeatherReportException {
    String end = "2025-11-16 20:00:00";
    NetworkReport report = facade.networks().getNetworkReport(NET_01, null, end);

    assertReportBasics(report, NET_01, null, end, 145);
    assertCodes(report.getLeastActiveGateways(), GW_0103);
  }

  @Test
  void checkGatewaysLoadRatioWithEndDate() throws WeatherReportException {
    String end = "2025-11-16 20:00:00";
    NetworkReport report = facade.networks().getNetworkReport(NET_01, null, end);
    Map<String, Double> ratios = report.getGatewaysLoadRatio();

    assertReportBasics(report, NET_01, null, end, 145);
    Assertions.assertEquals(3, ratios.size());
    Assertions.assertTrue(ratios.containsKey(GW_0101));
    Assertions.assertEquals(35.172413793103445, ratios.get(GW_0101), TOLERANCE);
    Assertions.assertTrue(ratios.containsKey(GW_0102));
    Assertions.assertEquals(37.24137931034483, ratios.get(GW_0102), TOLERANCE);
    Assertions.assertTrue(ratios.containsKey(GW_0103));
    Assertions.assertEquals(27.586206896551722, ratios.get(GW_0103), TOLERANCE);
  }

  @Test
  void checkHistogramWithEndDateOnlyShouldUseFirstMeasurementAsStart() throws WeatherReportException {
    String end = "2025-11-16 20:05:00";
    NetworkReport report = facade.networks().getNetworkReport(NET_01, null, end);

    assertReportBasics(report, NET_01, null, end, 145);

    @SuppressWarnings("unchecked")
    long total = assertHistogram(report.getHistogram(),
        bucket("2025-11-16 08:00:00", "2025-11-16 09:00:00", 14),
        bucket("2025-11-16 09:00:00", "2025-11-16 10:00:00", 13),
        bucket("2025-11-16 10:00:00", "2025-11-16 11:00:00", 9),
        bucket("2025-11-16 11:00:00", "2025-11-16 12:00:00", 12),
        bucket("2025-11-16 12:00:00", "2025-11-16 13:00:00", 11),
        bucket("2025-11-16 13:00:00", "2025-11-16 14:00:00", 11),
        bucket("2025-11-16 14:00:00", "2025-11-16 15:00:00", 12),
        bucket("2025-11-16 15:00:00", "2025-11-16 16:00:00", 10),
        bucket("2025-11-16 16:00:00", "2025-11-16 17:00:00", 11),
        bucket("2025-11-16 17:00:00", "2025-11-16 18:00:00", 11),
        bucket("2025-11-16 18:00:00", "2025-11-16 19:00:00", 14),
        bucket("2025-11-16 19:00:00", "2025-11-16 20:00:00", 8),
        bucket("2025-11-16 20:00:00", "2025-11-16 20:05:00", 9));

    Assertions.assertEquals(report.getNumberOfMeasurements(), total);
  }

  @Test
  void checkMostActiveGatewaysWithStartDate() throws WeatherReportException {
    String start = "2025-11-22 20:00:00";
    NetworkReport report = facade.networks().getNetworkReport(NET_01, start, null);

    assertReportBasics(report, NET_01, start, null, 14);
    assertCodes(report.getMostActiveGateways(), GW_0101);
  }

  @Test
  void checkLeastActiveGatewaysWithStartDate() throws WeatherReportException {
    String start = "2025-11-22 20:00:00";
    NetworkReport report = facade.networks().getNetworkReport(NET_01, start, null);

    assertReportBasics(report, NET_01, start, null, 14);
    assertCodes(report.getLeastActiveGateways(), GW_0102);
  }

  @Test
  void checkGatewaysLoadRatioWithStartDate() throws WeatherReportException {
    String start = "2025-11-22 20:00:00";
    NetworkReport report = facade.networks().getNetworkReport(NET_01, start, null);
    Map<String, Double> ratios = report.getGatewaysLoadRatio();

    assertReportBasics(report, NET_01, start, null, 14);

    Assertions.assertEquals(2, ratios.size());
    Assertions.assertTrue(ratios.containsKey(GW_0101));
    Assertions.assertEquals(71.42857142857143, ratios.get(GW_0101), TOLERANCE);
    Assertions.assertTrue(ratios.containsKey(GW_0102));
    Assertions.assertEquals(28.57142857142857, ratios.get(GW_0102), TOLERANCE);
  }

  @Test
  void checkHistogramWithStartDateOnlyShouldUseLastMeasurementAsEnd() throws WeatherReportException {
    String start = "2025-11-22 19:55:00";
    NetworkReport report = facade.networks().getNetworkReport(NET_01, start, null);

    assertReportBasics(report, NET_01, start, null, 14);

    @SuppressWarnings("unchecked")
    long total = assertHistogram(report.getHistogram(),
        bucket("2025-11-22 19:55:00", "2025-11-22 20:00:00", 0),
        bucket("2025-11-22 20:00:00", "2025-11-22 21:00:00", 2),
        bucket("2025-11-22 21:00:00", "2025-11-22 22:00:00", 1),
        bucket("2025-11-22 22:00:00", "2025-11-22 23:00:00", 2),
        bucket("2025-11-22 23:00:00", "2025-11-23 00:00:00", 1),
        bucket("2025-11-23 00:00:00", "2025-11-23 01:00:00", 2),
        bucket("2025-11-23 01:00:00", "2025-11-23 02:00:00", 2),
        bucket("2025-11-23 02:00:00", "2025-11-23 03:00:00", 1),
        bucket("2025-11-23 03:00:00", "2025-11-23 04:00:00", 1),
        bucket("2025-11-23 04:00:00", "2025-11-23 05:00:00", 2));
    Assertions.assertEquals(report.getNumberOfMeasurements(), total);
  }

  private void assertReportBasics(NetworkReport report, String code, String start, String end, long expectedCount) {
    Assertions.assertNotNull(report);
    Assertions.assertEquals(code, report.getCode());
    Assertions.assertEquals(start, report.getStartDate());
    Assertions.assertEquals(end, report.getEndDate());
    Assertions.assertEquals(expectedCount, report.getNumberOfMeasurements());
  }

  private ExpectedBucket<String> bucket(String start, String end, long count) {
    return new ExpectedBucket<>(start, end, count);
  }

  private long assertHistogram(SortedMap<Report.Range<LocalDateTime>, Long> histogram,
      @SuppressWarnings("unchecked") ExpectedBucket<String>... expected) {
    Assertions.assertEquals(expected.length, histogram.size());

    int index = 0;
    long total = 0;
    Report.Range<LocalDateTime> previous = null;

    for (Map.Entry<Report.Range<LocalDateTime>, Long> entry : histogram.entrySet()) {
      ExpectedBucket<String> bucket = expected[index++];
      LocalDateTime expectedStart = LocalDateTime.parse(bucket.start, FORMATTER);
      LocalDateTime expectedEnd = LocalDateTime.parse(bucket.end, FORMATTER);

      Report.Range<LocalDateTime> range = entry.getKey();
      Assertions.assertEquals(expectedStart, range.getStart());
      Assertions.assertEquals(expectedEnd, range.getEnd());
      Assertions.assertEquals(bucket.count, entry.getValue());

      if (previous != null) {
        Assertions.assertEquals(previous.getEnd(), range.getStart(), "Buckets must be contiguous");
      }

      previous = range;

      Assertions.assertTrue(range.contains(expectedStart));
      if (index == expected.length) {
        Assertions.assertTrue(range.contains(expectedEnd));
      } else {
        Assertions.assertFalse(range.contains(expectedEnd));
      }

      total += entry.getValue();
    }

    return total;
  }
}
