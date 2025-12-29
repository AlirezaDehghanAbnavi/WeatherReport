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
import com.weather.report.repositories.SensorRepository;

public class TopologyOperationsImpl implements TopologyOperations {
    private static final String NETWORK_CODE = "NET_\\d{2}";
    private static final String GATEWAY_CODE = "GW_\\d{4}";
    private static final String SENSOR_CODE = "^S_\\d{6}$";
    private final NetworkRepository networkRepository;
    private final GatewayRepository gatewayRepository;
    private final UserRepository userRepository;
    private final SensorRepository sensorRepository;

    public TopologyOperationsImpl(NetworkRepository networkRepository, GatewayRepository gatewayRepository,
            UserRepository userRepository, SensorRepository sensorRepository) {
        this.networkRepository = networkRepository;
        this.gatewayRepository = gatewayRepository;
        this.userRepository = userRepository;
        this.sensorRepository = sensorRepository;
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

        if (gatewayCode == null || !gatewayCode.matches(GATEWAY_CODE)) {
            throw new InvalidInputDataException("Code must match GW_####");
        }

        Gateway gateway = gatewayRepository.read(gatewayCode);

        if (gateway == null) {
            throw new ElementNotFoundException("Gateway not found");
        }

        return gateway.getSensors();
    }

    @Override
    public Gateway connectSensor(String sensorCode, String gatewayCode, String username)
            throws ElementNotFoundException, UnauthorizedException, InvalidInputDataException {

        if (sensorCode == null || !sensorCode.matches(SENSOR_CODE)) {
            throw new InvalidInputDataException("Code must match S_######");
        }

        if (gatewayCode == null || !gatewayCode.matches(GATEWAY_CODE)) {
            throw new InvalidInputDataException("Code must match GW_####");
        }

        Sensor sensor = sensorRepository.read(sensorCode);
        if (sensor == null) {
            throw new ElementNotFoundException("Sensor not found");
        }

        Gateway gateway = gatewayRepository.read(gatewayCode);
        if (gateway == null) {
            throw new ElementNotFoundException("Gateway not found");
        }

        if (!isMaintainer(username)) {
            throw new UnauthorizedException("User not authorized");
        }

        gateway.addSensor(sensor);
        sensorRepository.update(sensor);

        return gateway;
    }

    @Override
    public Gateway disconnectSensor(String sensorCode, String gatewayCode, String username)
            throws ElementNotFoundException, UnauthorizedException, InvalidInputDataException {

        if (sensorCode == null || !sensorCode.matches(SENSOR_CODE)) {
            throw new InvalidInputDataException("Code must match S_######");
        }

        if (gatewayCode == null || !gatewayCode.matches(GATEWAY_CODE)) {
            throw new InvalidInputDataException("Code must match GW_####");
        }

        Sensor sensor = sensorRepository.read(sensorCode);
        if (sensor == null) {
            throw new ElementNotFoundException("Sensor not found");
        }

        Gateway gateway = gatewayRepository.read(gatewayCode);
        if (gateway == null) {
            throw new ElementNotFoundException("Gateway not found");
        }

        if (!isMaintainer(username)) {
            throw new UnauthorizedException("User not authorized");
        }

        gateway.removeSensor(sensor);
        sensorRepository.update(sensor);

        return gateway;
    }

}
