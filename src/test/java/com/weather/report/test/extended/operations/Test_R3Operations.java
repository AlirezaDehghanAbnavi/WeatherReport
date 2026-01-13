package com.weather.report.test.extended.operations;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.weather.report.WeatherReport;
import com.weather.report.exceptions.InvalidInputDataException;
import com.weather.report.exceptions.WeatherReportException;
import com.weather.report.model.ThresholdType;
import com.weather.report.model.entities.Sensor;
import com.weather.report.model.entities.Threshold;
import com.weather.report.repositories.CRUDRepository;

public class Test_R3Operations extends BaseOperationsTest {
  @ParameterizedTest
  @ValueSource(strings = { "S000001", "S_1", "S_0001", "S_0000001", "S_O00001", "S_00000A", "SE_000001", "5_000001" })
  void createSensorShouldFailWhenCodeFormatIsInvalid(String code) {
    Assertions.assertThrows(
        InvalidInputDataException.class,
        () -> facade.sensors().createSensor(code, sensorName("1"), description("1"), MAINTAINER_USERNAME));
  }

  @Test
  void createSensorShouldAllowReuseOfDeletedCode() throws WeatherReportException {
    WeatherReport reader = new WeatherReport();
    Sensor created = facade.sensors().createSensor(SENSOR_000001, sensorName("1"), description("1"),
        MAINTAINER_USERNAME);
    Sensor loaded = getSingle(reader.sensors().getSensors(SENSOR_000001));

    Assertions.assertEquals(created.getCode(), loaded.getCode());
    Assertions.assertEquals(created.getName(), loaded.getName());
    Assertions.assertEquals(created.getDescription(), loaded.getDescription());

    facade.sensors().deleteSensor(SENSOR_000001, MAINTAINER_USERNAME);

    assertNullOrEmpty(reader.sensors().getSensors(SENSOR_000001));

    created = facade.sensors().createSensor(SENSOR_000001, sensorName("1b"), description("1b"), MAINTAINER_USERNAME);
    loaded = getSingle(reader.sensors().getSensors(SENSOR_000001));

    Assertions.assertEquals(created.getCode(), loaded.getCode());
    Assertions.assertEquals(created.getName(), loaded.getName());
    Assertions.assertEquals(created.getDescription(), loaded.getDescription());
  }

  @Test
  void deleteSensorShouldRemoveThreshold() throws WeatherReportException {
    WeatherReport reader = new WeatherReport();

    facade.sensors().createSensor(SENSOR_000001, sensorName("1"), description("1"), MAINTAINER_USERNAME);
    facade.sensors().createThreshold(SENSOR_000001, ThresholdType.GREATER_OR_EQUAL, 10.0, MAINTAINER_USERNAME);

    facade.sensors().deleteSensor(SENSOR_000001, MAINTAINER_USERNAME);

    assertNullOrEmpty(reader.sensors().getSensors(SENSOR_000001));

    CRUDRepository<Threshold, ?> thresholdRepo = new CRUDRepository<>(Threshold.class);
    assertNullOrEmpty(thresholdRepo.read());
  }

  @Test
  void recreateSensorShouldHaveNoThresholdFromOldSensor() throws WeatherReportException {
    WeatherReport reader = new WeatherReport();

    facade.sensors().createSensor(SENSOR_000001, sensorName("1"), description("1"), MAINTAINER_USERNAME);
    facade.sensors().createThreshold(SENSOR_000001, ThresholdType.GREATER_OR_EQUAL, 10.0, MAINTAINER_USERNAME);
    facade.sensors().deleteSensor(SENSOR_000001, MAINTAINER_USERNAME);

    assertNullOrEmpty(reader.sensors().getSensors(SENSOR_000001));

    facade.sensors().createSensor(SENSOR_000001, sensorName("1b"), description("1b"), MAINTAINER_USERNAME);

    Sensor reloaded = getSingle(reader.sensors().getSensors(SENSOR_000001));
    Assertions.assertNull(reloaded.getThreshold());
  }
}
