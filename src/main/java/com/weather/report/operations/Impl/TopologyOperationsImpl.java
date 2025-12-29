package com.weather.report.operations.Impl;

import java.util.Collection;

import com.weather.report.model.UserType;
import com.weather.report.exceptions.ElementNotFoundException;
import com.weather.report.exceptions.InvalidInputDataException;
import com.weather.report.exceptions.UnauthorizedException;
import com.weather.report.model.entities.Gateway;
import com.weather.report.model.entities.Network;
import com.weather.report.model.entities.Sensor;
import com.weather.report.model.entities.User;
import com.weather.report.operations.TopologyOperations;
import com.weather.report.repositories.GatewayRepository;
import com.weather.report.repositories.NetworkRepository;
import com.weather.report.repositories.UserRepository;

public class TopologyOperationsImpl implements TopologyOperations {
    private static final String NETWORK_CODE = "NET_\\d{2}";
    private static final String GATEWAY_CODE = "GW_\\d{4}";
    private final NetworkRepository networkRepository;
    private final GatewayRepository gatewayRepository;
    private final UserRepository userRepository;

    public TopologyOperationsImpl(NetworkRepository networkRepository, GatewayRepository gatewayRepository,
            UserRepository userRepository) {
        this.networkRepository = networkRepository;
        this.gatewayRepository = gatewayRepository;
        this.userRepository = userRepository;
    }

    /**
     * @return false if username is null, unknown, or not a maintainer
     */
    private boolean isMaintainer(String username) {
        User user = userRepository.read(username);
        return user != null && user.getType() == UserType.MAINTAINER;
    }

    @Override
    public Collection<Gateway> getNetworkGateways(String networkCode)
            throws InvalidInputDataException, ElementNotFoundException {

        if (networkCode == null || !networkCode.matches(NETWORK_CODE)) {
            throw new InvalidInputDataException("Code must match NET_##");
        }

        Network network = networkRepository.read(networkCode);

        if (network == null) {
            throw new ElementNotFoundException("Network not found");
        }

        return network.getGateways();
    }

    @Override
    public Network connectGateway(String networkCode, String gatewayCode, String username)
            throws ElementNotFoundException, UnauthorizedException, InvalidInputDataException {

        if (networkCode == null || !networkCode.matches(NETWORK_CODE)) {
            throw new InvalidInputDataException("Code must match NET_##");
        }

        if (gatewayCode == null || !gatewayCode.matches(GATEWAY_CODE)) {
            throw new InvalidInputDataException("Code must match GW_####");
        }

        Network network = networkRepository.read(networkCode);
        if (network == null) {
            throw new ElementNotFoundException("Network not found");
        }

        Gateway gateway = gatewayRepository.read(gatewayCode);
        if (gateway == null) {
            throw new ElementNotFoundException("Gateway not found");
        }

        if (!isMaintainer(username)) {
            throw new UnauthorizedException("User not authorized");
        }

        network.addGateway(gateway);
        gatewayRepository.update(gateway);

        return network;
    }

    @Override
    public Network disconnectGateway(String networkCode, String gatewayCode, String username)
            throws ElementNotFoundException, UnauthorizedException, InvalidInputDataException {

        if (networkCode == null || !networkCode.matches(NETWORK_CODE)) {
            throw new InvalidInputDataException("Code must match NET_##");
        }

        if (gatewayCode == null || !gatewayCode.matches(GATEWAY_CODE)) {
            throw new InvalidInputDataException("Code must match GW_####");
        }

        Network network = networkRepository.read(networkCode);
        if (network == null) {
            throw new ElementNotFoundException("Network not found");
        }

        Gateway gateway = gatewayRepository.read(gatewayCode);
        if (gateway == null) {
            throw new ElementNotFoundException("Gateway not found");
        }

        if (!isMaintainer(username)) {
            throw new UnauthorizedException("User not authorized");
        }

        network.removeGateway(gateway);
        gatewayRepository.update(gateway);

        return network;
    }

    @Override
    public Collection<Sensor> getGatewaySensors(String gatewayCode)
            throws InvalidInputDataException, ElementNotFoundException {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getGatewaySensors'");
    }

    @Override
    public Gateway connectSensor(String sensorCode, String gatewayCode, String username)
            throws ElementNotFoundException, UnauthorizedException, InvalidInputDataException {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'connectSensor'");
    }

    @Override
    public Gateway disconnectSensor(String sensorCode, String gatewayCode, String username)
            throws ElementNotFoundException, UnauthorizedException, InvalidInputDataException {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'disconnectSensor'");
    }

}
