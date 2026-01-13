package com.weather.report.test.extended.operations;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.weather.report.WeatherReport;
import com.weather.report.exceptions.InvalidInputDataException;
import com.weather.report.exceptions.WeatherReportException;
import com.weather.report.model.entities.Network;
import com.weather.report.model.entities.Operator;
import com.weather.report.repositories.CRUDRepository;

public class Test_R1Operations extends BaseOperationsTest {

  @ParameterizedTest
  @ValueSource(strings = { "NET01", "NET_1", "NET_001", "NET_O1", "NIT_01", "NETT_01", "NE_01", "N3T_01" })
  void createNetworkShouldFailWhenCodeFormatIsInvalid(String code) {
    Assertions.assertThrows(
        InvalidInputDataException.class,
        () -> facade.networks().createNetwork(code, networkName("1"), TEST_NETWORK_DESCRIPTION, MAINTAINER_USERNAME));
  }

  @Test
  void createNetworkShouldAllowReuseOfDeletedCode() throws WeatherReportException {
    WeatherReport reader = new WeatherReport();
    Network created = facade.networks().createNetwork(NET_01, networkName("1"), description("1"), MAINTAINER_USERNAME);
    Network loaded = getSingle(reader.networks().getNetworks(NET_01));

    Assertions.assertEquals(created.getCode(), loaded.getCode());
    Assertions.assertEquals(created.getName(), loaded.getName());
    Assertions.assertEquals(created.getDescription(), loaded.getDescription());

    facade.networks().deleteNetwork(NET_01, MAINTAINER_USERNAME);

    assertNullOrEmpty(reader.networks().getNetworks(NET_01));

    created = facade.networks().createNetwork(NET_01, networkName("1b"), description("1b"),
        MAINTAINER_USERNAME);

    loaded = getSingle(reader.networks().getNetworks(NET_01));

    Assertions.assertEquals(created.getCode(), loaded.getCode());
    Assertions.assertEquals(created.getName(), loaded.getName());
    Assertions.assertEquals(created.getDescription(), loaded.getDescription());
  }

  @Test
  void recreateNetworkShouldHaveNoOperatorsFromOldNetwork() throws WeatherReportException {
    WeatherReport reader = new WeatherReport();

    facade.networks().createOperator(OPERATOR_ALICE_FIRST, OPERATOR_ALICE_LAST, OPERATOR_ALICE_EMAIL,
        OPERATOR_ALICE_PHONE, MAINTAINER_USERNAME);
    facade.networks().createNetwork(NET_01, networkName("1"), description("1"), MAINTAINER_USERNAME);
    facade.networks().addOperatorToNetwork(NET_01, OPERATOR_ALICE_EMAIL, MAINTAINER_USERNAME);
    facade.networks().deleteNetwork(NET_01, MAINTAINER_USERNAME);

    assertNullOrEmpty(reader.networks().getNetworks(NET_01));

    facade.networks().createNetwork(NET_01, networkName("1b"), description("1b"), MAINTAINER_USERNAME);

    Network reloaded = getSingle(reader.networks().getNetworks(NET_01));

    assertNullOrEmpty(reloaded.getOperators());
  }

  @Test
  void deleteNetworkShouldNotDeleteOperators() throws WeatherReportException {
    WeatherReport reader = new WeatherReport();

    Operator createdOperator = facade.networks().createOperator(OPERATOR_ALICE_FIRST, OPERATOR_ALICE_LAST,
        OPERATOR_ALICE_EMAIL, OPERATOR_ALICE_PHONE, MAINTAINER_USERNAME);
    facade.networks().createNetwork(NET_01, networkName("1"), description("1"), MAINTAINER_USERNAME);
    facade.networks().addOperatorToNetwork(NET_01, OPERATOR_ALICE_EMAIL, MAINTAINER_USERNAME);
    facade.networks().deleteNetwork(NET_01, MAINTAINER_USERNAME);

    assertNullOrEmpty(reader.networks().getNetworks(NET_01));

    CRUDRepository<Operator, ?> operatorRepo = new CRUDRepository<>(Operator.class);
    Operator loadedOperator = getSingle(
        operatorRepo.read().stream().filter(o -> createdOperator.getEmail().equals(o.getEmail())).toList());

    Assertions.assertEquals(createdOperator.getEmail(), loadedOperator.getEmail());
    Assertions.assertEquals(createdOperator.getFirstName(), loadedOperator.getFirstName());
    Assertions.assertEquals(createdOperator.getLastName(), loadedOperator.getLastName());
  }

}
