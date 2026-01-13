package com.weather.report.test.extended.operations;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.weather.report.WeatherReport;
import com.weather.report.exceptions.InvalidInputDataException;
import com.weather.report.exceptions.WeatherReportException;
import com.weather.report.model.entities.Gateway;
import com.weather.report.model.entities.Parameter;
import com.weather.report.repositories.CRUDRepository;

public class Test_R2Operations extends BaseOperationsTest {

  @ParameterizedTest
  @ValueSource(strings = { "GW0001", "GW_1", "GW_01", "GW_00001", "GW_O001", "GW_000A", "GWA_0001", "G_0001" })
  void createGatewayShouldFailWhenCodeFormatIsInvalid(String code) {
    Assertions.assertThrows(
        InvalidInputDataException.class,
        () -> facade.gateways().createGateway(code, gatewayName("1"), description("1"), MAINTAINER_USERNAME));
  }

  @Test
  void createGatewayShouldAllowReuseOfDeletedCode() throws WeatherReportException {
    WeatherReport reader = new WeatherReport();
    Gateway created = facade.gateways().createGateway(GW_0001, gatewayName("1"), description("1"), MAINTAINER_USERNAME);
    Gateway loaded = getSingle(reader.gateways().getGateways(GW_0001));

    Assertions.assertEquals(created.getCode(), loaded.getCode());
    Assertions.assertEquals(created.getName(), loaded.getName());
    Assertions.assertEquals(created.getDescription(), loaded.getDescription());

    facade.gateways().deleteGateway(GW_0001, MAINTAINER_USERNAME);

    assertNullOrEmpty(reader.gateways().getGateways(GW_0001));

    created = facade.gateways().createGateway(GW_0001, gatewayName("1b"), description("1b"), MAINTAINER_USERNAME);
    loaded = getSingle(reader.gateways().getGateways(GW_0001));

    Assertions.assertEquals(created.getCode(), loaded.getCode());
    Assertions.assertEquals(created.getName(), loaded.getName());
    Assertions.assertEquals(created.getDescription(), loaded.getDescription());
  }

  @Test
  void deleteGatewayShouldRemoveParameters() throws WeatherReportException {
    WeatherReport reader = new WeatherReport();

    facade.gateways().createGateway(GW_0001, gatewayName("1"), description("1"), MAINTAINER_USERNAME);
    facade.gateways().createParameter(GW_0001, PARAMETER_P01, "Param 1", "Param desc", 10.0, MAINTAINER_USERNAME);

    facade.gateways().deleteGateway(GW_0001, MAINTAINER_USERNAME);

    assertNullOrEmpty(reader.gateways().getGateways(GW_0001));

    CRUDRepository<Parameter, ?> parameterRepo = new CRUDRepository<>(Parameter.class);
    assertNullOrEmpty(parameterRepo.read());
  }

  @Test
  void recreateGatewayShouldHaveNoParametersFromOldGateway() throws WeatherReportException {
    WeatherReport reader = new WeatherReport();

    facade.gateways().createGateway(GW_0001, gatewayName("1"), description("1"), MAINTAINER_USERNAME);
    facade.gateways().createParameter(GW_0001, PARAMETER_P01, "Param 1", "Param desc", 10.0, MAINTAINER_USERNAME);
    facade.gateways().deleteGateway(GW_0001, MAINTAINER_USERNAME);

    assertNullOrEmpty(reader.gateways().getGateways(GW_0001));

    facade.gateways().createGateway(GW_0001, gatewayName("1b"), description("1b"), MAINTAINER_USERNAME);

    Gateway reloaded = getSingle(reader.gateways().getGateways(GW_0001));
    assertNullOrEmpty(reloaded.getParameters());
  }

}
