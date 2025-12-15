package com.weather.report.services;

import java.time.LocalDateTime;
import java.util.Collection;

import com.weather.report.exceptions.ElementNotFoundException;
import com.weather.report.exceptions.IdAlreadyInUseException;
import com.weather.report.exceptions.InvalidInputDataException;
import com.weather.report.exceptions.UnauthorizedException;
import com.weather.report.model.UserType;
import com.weather.report.model.entities.Network;
import com.weather.report.model.entities.Operator;
import com.weather.report.model.entities.User;
import com.weather.report.operations.NetworkOperations;
import com.weather.report.reports.NetworkReport;
import com.weather.report.repositories.NetworkRepository;
import com.weather.report.repositories.UserRepository;

import jakarta.transaction.Transactional;

public class NetworkOperationService implements NetworkOperations {
    private final NetworkRepository networkRepository;
    private final UserRepository userRepository;

    public NetworkOperationService(NetworkRepository networkRepository, UserRepository userRepository) {
        this.networkRepository = networkRepository;
        this.userRepository = userRepository;
    }

    private boolean isMaintainer(String username) {
        User user = userRepository.read(username);
        if (user == null || user.getType() == UserType.VIEWER) {
            return false;
        }
        return true;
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

        if (networkRepository.read(code) != null) {
            throw new IdAlreadyInUseException("This ID is already in use");
        }

        Network network = new Network(code, name, description);
        LocalDateTime now = LocalDateTime.now();
        network.setCreatedAt(now);
        network.setCreatedBy(username);
        networkRepository.create(network);

        return network;
    }

    @Override
    @Transactional
    public Network updateNetwork(String code, String name, String description, String username)
            throws InvalidInputDataException, ElementNotFoundException, UnauthorizedException {

        if (!isMaintainer(username)) {
            throw new UnauthorizedException("User not authorized");
        }

        if (code == null || !code.matches("NET_\\d{2}")) {
            throw new InvalidInputDataException("Code must match NET_##");
        }

        Network network = networkRepository.read(code);
        if (network == null) {
            throw new ElementNotFoundException("Network not found");
        }

        LocalDateTime now = LocalDateTime.now();
        network.setName(name);
        network.setDescription(description);
        network.setModifiedBy(username);
        network.setModifiedAt(now);
        networkRepository.update(network);

        return network;
    }

    @Override
    public Network deleteNetwork(String code, String username)
            throws InvalidInputDataException, ElementNotFoundException, UnauthorizedException {
        if (!isMaintainer(username)) {
            throw new UnauthorizedException("User not authorized");
        }

        if (code == null || !code.matches("NET_\\d{2}")) {
            throw new InvalidInputDataException("Code must match NET_##");
        }

        Network network = networkRepository.read(code);
        if (network == null) {
            throw new ElementNotFoundException("Network not found");
        }
        networkRepository.delete(code);
        return network;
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
