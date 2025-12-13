package com.weather.report.services;

import java.time.LocalDateTime;
import java.util.Collection;

import com.weather.report.exceptions.ElementNotFoundException;
import com.weather.report.exceptions.IdAlreadyInUseException;
import com.weather.report.exceptions.InvalidInputDataException;
import com.weather.report.exceptions.UnauthorizedException;
import com.weather.report.model.entities.Network;
import com.weather.report.model.entities.Operator;
import com.weather.report.operations.NetworkOperations;
import com.weather.report.reports.NetworkReport;
import com.weather.report.repositories.NetworkRepository;

import jakarta.transaction.Transactional;

public class NetworkOperationService implements NetworkOperations {
    private final NetworkRepository networkRepository;

    public NetworkOperationService(NetworkRepository networkRepository) {
        this.networkRepository = networkRepository;
    }

    @Override
    @Transactional
    public Network createNetwork(String code, String name, String description, String username)
            throws IdAlreadyInUseException, InvalidInputDataException, UnauthorizedException {

        if (!isMaintainer(username)) {
            throw new UnauthorizedException("User not authorized");
        }

        if (code == null || !code.matches("NET_\\d{2}")) {
            throw new InvalidInputDataException("Code must match NET_##");
        }

        Network network = new Network(code, name, description);
        LocalDateTime now = LocalDateTime.now();
        network.setCreatedBy(username);
        network.setCreatedAt(now);

        return networkRepository.create(network);
    }

    private boolean isMaintainer(String username) {
        if (username == null) return false;
        return username.startsWith("MAINTAINER_");
    }

    @Override
    @Transactional
    public Network updateNetwork(String code, String name, String description, String username)
            throws InvalidInputDataException, ElementNotFoundException, UnauthorizedException {
        return null;
    }

    @Override
    public Network deleteNetwork(String code, String username)
            throws InvalidInputDataException, ElementNotFoundException, UnauthorizedException {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'deleteNetwork'");
    }

    @Override
    public Collection<Network> getNetworks(String... codes) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getNetworks'");
    }

    @Override
    public Operator createOperator(String firstName, String lastName, String email, String phoneNumber, String username)
            throws InvalidInputDataException, IdAlreadyInUseException, UnauthorizedException {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'createOperator'");
    }

    @Override
    public Network addOperatorToNetwork(String networkCode, String operatorEmail, String username)
            throws ElementNotFoundException, InvalidInputDataException, UnauthorizedException {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'addOperatorToNetwork'");
    }

    @Override
    public NetworkReport getNetworkReport(String code, String startDate, String endDate)
            throws InvalidInputDataException, ElementNotFoundException {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getNetworkReport'");
    }
}
