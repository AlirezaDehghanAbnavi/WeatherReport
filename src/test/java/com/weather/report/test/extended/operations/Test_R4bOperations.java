package com.weather.report.test.extended.operations;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import com.weather.report.WeatherReport;
import com.weather.report.exceptions.ElementNotFoundException;
import com.weather.report.exceptions.WeatherReportException;
import com.weather.report.model.entities.Gateway;
import com.weather.report.model.entities.Sensor;

public class Test_R4bOperations extends BaseOperationsTest {

  @Test
  void connectSensorShouldPersistRelationship() throws WeatherReportException {
    WeatherReport reader = new WeatherReport();

    facade.gateways().createGateway(GW_0001, gatewayName("1"), description("1"), MAINTAINER_USERNAME);
    Sensor createdSensor = facade.sensors().createSensor(SENSOR_000001, sensorName("1"), description("1"),
        MAINTAINER_USERNAME);
    facade.topology().connectSensor(SENSOR_000001, GW_0001, MAINTAINER_USERNAME);

    Sensor loadedSensor = getSingle(reader.topology().getGatewaySensors(GW_0001));

    Assertions.assertEquals(createdSensor.getCode(), loadedSensor.getCode());
    Assertions.assertEquals(createdSensor.getName(), loadedSensor.getName());
    Assertions.assertEquals(createdSensor.getDescription(), loadedSensor.getDescription());
  }

  @Test
  void deleteGatewayShouldNotDeleteSensors() throws WeatherReportException {
    WeatherReport reader = new WeatherReport();

    facade.gateways().createGateway(GW_0001, gatewayName("1"), description("1"), MAINTAINER_USERNAME);
    Sensor createdSensor = facade.sensors().createSensor(SENSOR_000001, sensorName("1"), description("1"),
        MAINTAINER_USERNAME);
    facade.topology().connectSensor(SENSOR_000001, GW_0001, MAINTAINER_USERNAME);

    facade.gateways().deleteGateway(GW_0001, MAINTAINER_USERNAME);

    assertNullOrEmpty(reader.gateways().getGateways(GW_0001));

    Sensor loadedSensor = getSingle(reader.sensors().getSensors(SENSOR_000001));

    Assertions.assertEquals(createdSensor.getCode(), loadedSensor.getCode());
    Assertions.assertEquals(createdSensor.getName(), loadedSensor.getName());
    Assertions.assertEquals(createdSensor.getDescription(), loadedSensor.getDescription());

    Assertions.assertThrows(
        ElementNotFoundException.class,
        () -> reader.topology().getGatewaySensors(GW_0001));
  }

  @Test
  void recreateGatewayShouldHaveNoSensorsFromOldGateway() throws WeatherReportException {
    WeatherReport reader = new WeatherReport();

    facade.gateways().createGateway(GW_0001, gatewayName("1"), description("1"), MAINTAINER_USERNAME);
    facade.sensors().createSensor(SENSOR_000001, sensorName("1"), description("1"), MAINTAINER_USERNAME);
    facade.topology().connectSensor(SENSOR_000001, GW_0001, MAINTAINER_USERNAME);
    facade.gateways().deleteGateway(GW_0001, MAINTAINER_USERNAME);

    assertNullOrEmpty(reader.gateways().getGateways(GW_0001));

    facade.gateways().createGateway(GW_0001, gatewayName("1b"), description("1b"), MAINTAINER_USERNAME);

    getSingle(reader.sensors().getSensors(SENSOR_000001));
    getSingle(reader.gateways().getGateways(GW_0001));
    assertNullOrEmpty(reader.topology().getGatewaySensors(GW_0001));
  }

  @Test
  void deleteSensorShouldNotDeleteGateway() throws WeatherReportException {
    WeatherReport reader = new WeatherReport();

    Gateway createdGateway = facade.gateways().createGateway(GW_0001, gatewayName("1"), description("1"),
        MAINTAINER_USERNAME);
    facade.sensors().createSensor(SENSOR_000001, sensorName("1"), description("1"), MAINTAINER_USERNAME);
    facade.topology().connectSensor(SENSOR_000001, GW_0001, MAINTAINER_USERNAME);

    facade.sensors().deleteSensor(SENSOR_000001, MAINTAINER_USERNAME);

    assertNullOrEmpty(reader.sensors().getSensors(SENSOR_000001));

    Gateway loadedGateway = getSingle(reader.gateways().getGateways(GW_0001));

    Assertions.assertEquals(createdGateway.getCode(), loadedGateway.getCode());
    Assertions.assertEquals(createdGateway.getName(), loadedGateway.getName());
    Assertions.assertEquals(createdGateway.getDescription(), loadedGateway.getDescription());

    assertNullOrEmpty(reader.topology().getGatewaySensors(GW_0001));
  }

  @Test
  void recreateSensorShouldBeDisconnectedFromGateway() throws WeatherReportException {
    WeatherReport reader = new WeatherReport();

    facade.gateways().createGateway(GW_0001, gatewayName("1"), description("1"), MAINTAINER_USERNAME);
    facade.sensors().createSensor(SENSOR_000001, sensorName("1"), description("1"), MAINTAINER_USERNAME);
    facade.topology().connectSensor(SENSOR_000001, GW_0001, MAINTAINER_USERNAME);
    facade.sensors().deleteSensor(SENSOR_000001, MAINTAINER_USERNAME);

    assertNullOrEmpty(reader.sensors().getSensors(SENSOR_000001));
    assertNullOrEmpty(reader.topology().getGatewaySensors(GW_0001));
    getSingle(reader.gateways().getGateways(GW_0001));

    Sensor recreated = facade.sensors().createSensor(SENSOR_000001, sensorName("1b"), description("1b"),
        MAINTAINER_USERNAME);
    Sensor loaded = getSingle(reader.sensors().getSensors(SENSOR_000001));

    Assertions.assertEquals(recreated.getCode(), loaded.getCode());
    Assertions.assertEquals(recreated.getName(), loaded.getName());
    Assertions.assertEquals(recreated.getDescription(), loaded.getDescription());

    assertNullOrEmpty(reader.topology().getGatewaySensors(GW_0001));
  }

  @Test
  void connectSensorToAnotherGatewayShouldMoveSensorAssociation() throws WeatherReportException {
    WeatherReport reader = new WeatherReport();

    facade.gateways().createGateway(GW_0001, gatewayName("1"), description("1"), MAINTAINER_USERNAME);
    facade.gateways().createGateway(GW_0002, gatewayName("2"), description("2"), MAINTAINER_USERNAME);
    facade.sensors().createSensor(SENSOR_000001, sensorName("1"), description("1"), MAINTAINER_USERNAME);

    facade.topology().connectSensor(SENSOR_000001, GW_0001, MAINTAINER_USERNAME);

    Assertions.assertEquals(SENSOR_000001, getSingle(reader.topology().getGatewaySensors(GW_0001)).getCode());
    assertNullOrEmpty(reader.topology().getGatewaySensors(GW_0002));

    facade.topology().connectSensor(SENSOR_000001, GW_0002, MAINTAINER_USERNAME);

    assertNullOrEmpty(reader.topology().getGatewaySensors(GW_0001));

    Assertions.assertEquals(SENSOR_000001, getSingle(reader.topology().getGatewaySensors(GW_0002)).getCode());

    getSingle(reader.gateways().getGateways(GW_0001));
    getSingle(reader.gateways().getGateways(GW_0002));
    getSingle(reader.sensors().getSensors(SENSOR_000001));
  }

  @Test
  void disconnectSensorShouldRemoveAssociationWithoutDeletingEntities() throws WeatherReportException {
    WeatherReport reader = new WeatherReport();

    facade.gateways().createGateway(GW_0001, gatewayName("1"), description("1"), MAINTAINER_USERNAME);
    facade.sensors().createSensor(SENSOR_000001, sensorName("1"), description("1"), MAINTAINER_USERNAME);

    facade.topology().connectSensor(SENSOR_000001, GW_0001, MAINTAINER_USERNAME);

    Sensor connected = getSingle(reader.topology().getGatewaySensors(GW_0001));
    Assertions.assertEquals(SENSOR_000001, connected.getCode());

    facade.topology().disconnectSensor(SENSOR_000001, GW_0001, MAINTAINER_USERNAME);

    assertNullOrEmpty(reader.topology().getGatewaySensors(GW_0001));

    getSingle(reader.gateways().getGateways(GW_0001));
    getSingle(reader.sensors().getSensors(SENSOR_000001));
  }
}
