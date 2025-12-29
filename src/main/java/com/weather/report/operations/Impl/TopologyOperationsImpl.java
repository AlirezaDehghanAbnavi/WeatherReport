package com.weather.report.operations.Impl;

import java.util.Collection;

import com.weather.report.exceptions.ElementNotFoundException;
import com.weather.report.exceptions.InvalidInputDataException;
import com.weather.report.exceptions.UnauthorizedException;
import com.weather.report.model.entities.Gateway;
import com.weather.report.model.entities.Network;
import com.weather.report.model.entities.Sensor;
import com.weather.report.operations.TopologyOperations;
import com.weather.report.repositories.NetworkRepository;

public class TopologyOperationsImpl implements TopologyOperations {
    private static final String NETWORK_CODE = "NET_\\d{2}";
    private static final String GATEWAY_CODE = "GW_\\d{4}";
    private final NetworkRepository networkRepository;

    public TopologyOperationsImpl(NetworkRepository networkRepository) {
        this.networkRepository = networkRepository;
    }

    @Override
    public Collection<Gateway> getNetworkGateways(String networkCode)
            throws InvalidInputDataException, ElementNotFoundException {

        if (networkCode == null || !networkCode.matches(NETWORK_CODE)) {
            throw new InvalidInputDataException("Code must match NET_##");
        }

        if (networkRepository.read(networkCode) == null) {
            throw new ElementNotFoundException("Network not found");
        }

        return null;
    }

    @Override
    public Network connectGateway(String networkCode, String gatewayCode, String username)
            throws ElementNotFoundException, UnauthorizedException, InvalidInputDataException {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'connectGateway'");
    }

    @Override
    public Network disconnectGateway(String networkCode, String gatewayCode, String username)
            throws ElementNotFoundException, UnauthorizedException, InvalidInputDataException {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'disconnectGateway'");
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
