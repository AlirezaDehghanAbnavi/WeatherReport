package com.weather.report.test.extended.reports;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.TestInstance;

import com.weather.report.WeatherReport;
import com.weather.report.exceptions.WeatherReportException;
import com.weather.report.model.UserType;
import com.weather.report.persistence.PersistenceManager;

import static com.weather.report.test.BasePersistenceTest.MAINTAINER_USERNAME;

import java.time.format.DateTimeFormatter;
import java.util.Collection;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class BaseReportTest {

  protected static final String MAINTAINER_USER_NAME = MAINTAINER_USERNAME;
  protected static final String NET_01 = "NET_01";
  protected static final String GW_0101 = "GW_0101";
  protected static final String GW_0102 = "GW_0102";
  protected static final String GW_0103 = "GW_0103";
  protected static final String SENSOR_010101 = "S_010101";
  protected static final String SENSOR_010102 = "S_010102";
  protected static final String SENSOR_010103 = "S_010103";
  protected static final String SENSOR_010104 = "S_010104";
  protected static final String SENSOR_010105 = "S_010105";
  protected static final String SENSOR_010201 = "S_010201";
  protected static final String SENSOR_010202 = "S_010202";
  protected static final String SENSOR_010203 = "S_010203";
  protected static final String SENSOR_010204 = "S_010204";
  protected static final String SENSOR_010205 = "S_010205";
  protected static final String SENSOR_010301 = "S_010301";
  protected static final String SENSOR_010302 = "S_010302";
  protected static final String SENSOR_010303 = "S_010303";
  protected static final String SENSOR_010304 = "S_010304";

  protected static final double EXPECTED_MEAN = 16.0;
  protected static final double EXPECTED_STD_DEV = 3.0;
  protected static final double BATTERY_CHARGE = 87.5;

  protected static final double TOLERANCE = 0.0001;

  protected static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern(WeatherReport.DATE_FORMAT);

  protected WeatherReport facade;

  @BeforeAll
  protected void baseSetUp() throws WeatherReportException {
    PersistenceManager.setTestMode();
    facade = new WeatherReport();

    facade.importDataFromFile(getClass().getClassLoader().getResource("csv/S_111.csv").getPath());
    facade.importDataFromFile(getClass().getClassLoader().getResource("csv/S_112.csv").getPath());
    facade.importDataFromFile(getClass().getClassLoader().getResource("csv/S_113.csv").getPath());
    facade.importDataFromFile(getClass().getClassLoader().getResource("csv/S_114.csv").getPath());
    facade.importDataFromFile(getClass().getClassLoader().getResource("csv/S_115.csv").getPath());
    facade.importDataFromFile(getClass().getClassLoader().getResource("csv/S_121.csv").getPath());
    facade.importDataFromFile(getClass().getClassLoader().getResource("csv/S_122.csv").getPath());
    facade.importDataFromFile(getClass().getClassLoader().getResource("csv/S_123.csv").getPath());
    facade.importDataFromFile(getClass().getClassLoader().getResource("csv/S_124.csv").getPath());
    facade.importDataFromFile(getClass().getClassLoader().getResource("csv/S_125.csv").getPath());
    facade.importDataFromFile(getClass().getClassLoader().getResource("csv/S_131.csv").getPath());
    facade.importDataFromFile(getClass().getClassLoader().getResource("csv/S_132.csv").getPath());
    facade.importDataFromFile(getClass().getClassLoader().getResource("csv/S_133.csv").getPath());
    facade.importDataFromFile(getClass().getClassLoader().getResource("csv/S_134.csv").getPath());

    facade.createUser(MAINTAINER_USERNAME, UserType.MAINTAINER);
  }

  @AfterAll
  void baseTearDown() {
    PersistenceManager.close();
  }

  protected void assertCodes(Collection<String> actual, String... expected) {
    Assertions.assertEquals(expected.length, actual.size());
    for (String code : expected) {
      Assertions.assertTrue(actual.contains(code), "Missing code " + code);
    }
  }

  protected static class ExpectedBucket<T> {
    protected final T start;
    protected final T end;
    protected final long count;

    protected ExpectedBucket(T start, T end, long count) {
      this.start = start;
      this.end = end;
      this.count = count;
    }
  }
}
