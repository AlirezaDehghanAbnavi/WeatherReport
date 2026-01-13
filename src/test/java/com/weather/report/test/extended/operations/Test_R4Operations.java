package com.weather.report.test.extended.operations;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import com.weather.report.WeatherReport;
import com.weather.report.exceptions.ElementNotFoundException;
import com.weather.report.exceptions.WeatherReportException;
import com.weather.report.model.entities.Gateway;
import com.weather.report.model.entities.Network;

public class Test_R4Operations extends BaseOperationsTest {

  @Test
  void connectGatewayShouldPersistRelationship() throws WeatherReportException {
    WeatherReport reader = new WeatherReport();

    facade.networks().createNetwork(NET_01, networkName("1"), TEST_NETWORK_DESCRIPTION, MAINTAINER_USERNAME);
    Gateway createdGateway = facade.gateways().createGateway(GW_0001, gatewayName("1"), description("1"),
        MAINTAINER_USERNAME);
    facade.topology().connectGateway(NET_01, GW_0001, MAINTAINER_USERNAME);

    Gateway loadedGateway = getSingle(reader.topology().getNetworkGateways(NET_01));

    Assertions.assertEquals(createdGateway.getCode(), loadedGateway.getCode());
    Assertions.assertEquals(createdGateway.getName(), loadedGateway.getName());
    Assertions.assertEquals(createdGateway.getDescription(), loadedGateway.getDescription());
  }

  @Test
  void deleteNetworkShouldNotDeleteGateways() throws WeatherReportException {
    WeatherReport reader = new WeatherReport();

    facade.networks().createNetwork(NET_01, networkName("1"), TEST_NETWORK_DESCRIPTION, MAINTAINER_USERNAME);
    Gateway createdGateway = facade.gateways().createGateway(GW_0001, gatewayName("1"), description("1"),
        MAINTAINER_USERNAME);
    facade.topology().connectGateway(NET_01, GW_0001, MAINTAINER_USERNAME);

    facade.networks().deleteNetwork(NET_01, MAINTAINER_USERNAME);

    assertNullOrEmpty(reader.networks().getNetworks(NET_01));

    Gateway loadedGateway = getSingle(reader.gateways().getGateways(GW_0001));

    Assertions.assertEquals(createdGateway.getCode(), loadedGateway.getCode());
    Assertions.assertEquals(createdGateway.getName(), loadedGateway.getName());
    Assertions.assertEquals(createdGateway.getDescription(), loadedGateway.getDescription());

    Assertions.assertThrows(
        ElementNotFoundException.class,
        () -> reader.topology().getNetworkGateways(NET_01));
  }

  @Test
  void recreateNetworkShouldHaveNoGatewaysFromOldNetwork() throws WeatherReportException {
    WeatherReport reader = new WeatherReport();

    facade.networks().createNetwork(NET_01, networkName("1"), TEST_NETWORK_DESCRIPTION, MAINTAINER_USERNAME);
    facade.gateways().createGateway(GW_0001, gatewayName("1"), description("1"), MAINTAINER_USERNAME);
    facade.topology().connectGateway(NET_01, GW_0001, MAINTAINER_USERNAME);
    facade.networks().deleteNetwork(NET_01, MAINTAINER_USERNAME);

    assertNullOrEmpty(reader.networks().getNetworks(NET_01));

    facade.networks().createNetwork(NET_01, networkName("1b"), TEST_NETWORK_DESCRIPTION, MAINTAINER_USERNAME);

    getSingle(reader.networks().getNetworks(NET_01));
    assertNullOrEmpty(reader.topology().getNetworkGateways(NET_01));
  }

  @Test
  void deleteGatewayShouldNotDeleteNetwork() throws WeatherReportException {
    WeatherReport reader = new WeatherReport();

    Network createdNetwork = facade.networks().createNetwork(NET_01, networkName("1"), description("1"),
        MAINTAINER_USERNAME);
    facade.gateways().createGateway(GW_0001, gatewayName("1"), description("1"), MAINTAINER_USERNAME);
    facade.topology().connectGateway(NET_01, GW_0001, MAINTAINER_USERNAME);

    facade.gateways().deleteGateway(GW_0001, MAINTAINER_USERNAME);

    assertNullOrEmpty(reader.gateways().getGateways(GW_0001));

    Network loadedNetwork = getSingle(reader.networks().getNetworks(NET_01));

    Assertions.assertEquals(createdNetwork.getCode(), loadedNetwork.getCode());
    Assertions.assertEquals(createdNetwork.getName(), loadedNetwork.getName());
    Assertions.assertEquals(createdNetwork.getDescription(), loadedNetwork.getDescription());

    assertNullOrEmpty(reader.topology().getNetworkGateways(NET_01));
  }

  @Test
  void recreateGatewayShouldBeDisconnectedFromNetwork() throws WeatherReportException {
    WeatherReport reader = new WeatherReport();

    facade.networks().createNetwork(NET_01, networkName("1"), description("1"), MAINTAINER_USERNAME);
    facade.gateways().createGateway(GW_0001, gatewayName("1"), description("1"), MAINTAINER_USERNAME);
    facade.topology().connectGateway(NET_01, GW_0001, MAINTAINER_USERNAME);
    facade.gateways().deleteGateway(GW_0001, MAINTAINER_USERNAME);

    assertNullOrEmpty(reader.gateways().getGateways(GW_0001));
    assertNullOrEmpty(reader.topology().getNetworkGateways(NET_01));
    getSingle(reader.networks().getNetworks(NET_01));

    Gateway recreated = facade.gateways().createGateway(GW_0001, gatewayName("1b"), description("1b"),
        MAINTAINER_USERNAME);
    Gateway reloaded = getSingle(reader.gateways().getGateways(GW_0001));

    Assertions.assertEquals(recreated.getCode(), reloaded.getCode());
    Assertions.assertEquals(recreated.getName(), reloaded.getName());
    Assertions.assertEquals(recreated.getDescription(), reloaded.getDescription());

    assertNullOrEmpty(reader.topology().getNetworkGateways(NET_01));
  }

  @Test
  void connectGatewayToAnotherNetworkShouldMoveGatewayAssociation() throws WeatherReportException {
    WeatherReport reader = new WeatherReport();

    facade.networks().createNetwork(NET_01, networkName("1"), description("1"), MAINTAINER_USERNAME);
    facade.networks().createNetwork(NET_02, networkName("2"), description("2"), MAINTAINER_USERNAME);
    facade.gateways().createGateway(GW_0001, gatewayName("1"), description("1"), MAINTAINER_USERNAME);

    facade.topology().connectGateway(NET_01, GW_0001, MAINTAINER_USERNAME);

    Assertions.assertEquals(GW_0001, getSingle(reader.topology().getNetworkGateways(NET_01)).getCode());
    assertNullOrEmpty(reader.topology().getNetworkGateways(NET_02));

    facade.topology().connectGateway(NET_02, GW_0001, MAINTAINER_USERNAME);

    assertNullOrEmpty(reader.topology().getNetworkGateways(NET_01));

    Assertions.assertEquals(GW_0001, getSingle(reader.topology().getNetworkGateways(NET_02)).getCode());

    getSingle(reader.networks().getNetworks(NET_01));
    getSingle(reader.networks().getNetworks(NET_02));
    getSingle(reader.gateways().getGateways(GW_0001));
  }

  @Test
  void disconnectGatewayShouldRemoveAssociationWithoutDeletingEntities() throws WeatherReportException {
    WeatherReport reader = new WeatherReport();

    facade.networks().createNetwork(NET_01, networkName("1"), description("1"), MAINTAINER_USERNAME);
    facade.gateways().createGateway(GW_0001, gatewayName("1"), description("1"), MAINTAINER_USERNAME);

    facade.topology().connectGateway(NET_01, GW_0001, MAINTAINER_USERNAME);

    Gateway connected = getSingle(reader.topology().getNetworkGateways(NET_01));
    Assertions.assertEquals(GW_0001, connected.getCode());

    facade.topology().disconnectGateway(NET_01, GW_0001, MAINTAINER_USERNAME);

    assertNullOrEmpty(reader.topology().getNetworkGateways(NET_01));

    getSingle(reader.networks().getNetworks(NET_01));
    getSingle(reader.gateways().getGateways(GW_0001));
  }

}
