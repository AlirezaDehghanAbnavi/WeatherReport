package com.weather.report.operations.Impl;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SortedMap;
import java.util.stream.Collectors;

import com.weather.report.exceptions.ElementNotFoundException;
import com.weather.report.exceptions.IdAlreadyInUseException;
import com.weather.report.exceptions.InvalidInputDataException;
import com.weather.report.exceptions.UnauthorizedException;
import com.weather.report.model.UserType;
import com.weather.report.model.entities.Measurement;
import com.weather.report.model.entities.Network;
import com.weather.report.model.entities.Operator;
import com.weather.report.model.entities.User;
import com.weather.report.operations.NetworkOperations;
import com.weather.report.reports.NetworkReport;
import com.weather.report.reports.Report.Range;
import com.weather.report.reports.Impl.NetworkReportImpl;
import com.weather.report.reports.helper.NetworkReportHelper;
import com.weather.report.repositories.MeasurementRepository;
import com.weather.report.repositories.NetworkRepository;
import com.weather.report.repositories.OperatorRepository;
import com.weather.report.repositories.UserRepository;
import com.weather.report.services.AlertingService;

public class NetworkOperationImpl implements NetworkOperations {
    private final NetworkRepository networkRepository;
    private final MeasurementRepository measurementRepository;
    private final OperatorRepository operatorRepository;
    private final UserRepository userRepository;
    private static final String NETWORK_CODE = "NET_\\d{2}";

    public NetworkOperationImpl(NetworkRepository networkRepository, OperatorRepository operatorRepository,
            MeasurementRepository measurementRepository, UserRepository userRepository) {
        this.networkRepository = networkRepository;
        this.measurementRepository = measurementRepository;
        this.operatorRepository = operatorRepository;
        this.userRepository = userRepository;
    }

    /**
     * @return false if username is null, unknown, or not a maintainer
     */
    private boolean isMaintainer(String username) {
        User user = userRepository.read(username);
        return username != null && !user.getType().equals(UserType.VIEWER);
    }

    @Override
    public Network createNetwork(String code, String name, String description, String username)
            throws IdAlreadyInUseException, InvalidInputDataException, UnauthorizedException {
        if (code == null || !code.matches(NETWORK_CODE)) {
            throw new InvalidInputDataException("Code must match NET_##");
        }

        if (networkRepository.read(code) != null) {
            throw new IdAlreadyInUseException("This network already exists");
        }

        if (!isMaintainer(username)) {
            throw new UnauthorizedException("User not authorized");
        }

        Network network = new Network(code, name, description);
        LocalDateTime now = LocalDateTime.now();
        network.setCreatedAt(now);
        network.setCreatedBy(username);
        networkRepository.create(network);

        return network;
    }

    @Override
    public Network updateNetwork(String code, String name, String description, String username)
            throws InvalidInputDataException, ElementNotFoundException, UnauthorizedException {

        if (!isMaintainer(username)) {
            throw new UnauthorizedException("User not authorized");
        }

        if (code == null || !code.matches(NETWORK_CODE)) {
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

        Network network = networkRepository.read(code);
        if (network == null) {
            throw new ElementNotFoundException("Network not found");
        }

        if (!isMaintainer(username)) {
            throw new UnauthorizedException("User not authorized");
        }

        if (code == null || !code.matches(NETWORK_CODE)) {
            throw new InvalidInputDataException("Code must match NET_##");
        }

        AlertingService.notifyDeletion(username, code, network.getClass());
        networkRepository.delete(code);
        return network;
    }

    @Override
    public Collection<Network> getNetworks(String... codes) {
        if (codes.length == 0) {
            return networkRepository.read();
        }
        Set<String> codeSet = Set.of(codes);
        return networkRepository.read()
                .stream()
                .filter(n -> codeSet.contains(n.getCode()))
                .collect(Collectors.toList());
    }

    @Override
    public Operator createOperator(String firstName, String lastName, String email, String phoneNumber, String username)
            throws InvalidInputDataException, IdAlreadyInUseException, UnauthorizedException {
        if (!isMaintainer(username)) {
            throw new UnauthorizedException("User not authorized");
        }

        if (firstName == null || lastName == null || email == null) {
            throw new InvalidInputDataException("Email, firstName or lastName are missing");
        }

        if (operatorRepository.read(email) != null) {
            throw new IdAlreadyInUseException("This operator already exists");
        }

        Operator operator = new Operator(firstName, lastName, email, phoneNumber);
        operatorRepository.create(operator);

        return operator;
    }

    @Override
    public Network addOperatorToNetwork(String networkCode, String operatorEmail, String username)
            throws ElementNotFoundException, InvalidInputDataException, UnauthorizedException {
        if (networkCode == null || operatorEmail == null || username == null) {
            throw new InvalidInputDataException("networkCode, operatorEmail or username are missing");
        }

        if (!isMaintainer(username)) {
            throw new UnauthorizedException("User not authorized");
        }

        Network network = networkRepository.read(networkCode);
        Operator operator = operatorRepository.read(operatorEmail);

        if (network == null || operator == null) {
            throw new ElementNotFoundException("Network or Operator does not exist");
        }

        network.addOperator(operator);

        return networkRepository.update(network);
    }

    @Override
    public NetworkReport getNetworkReport(String code, String startDate, String endDate)
            throws InvalidInputDataException, ElementNotFoundException {
        if (code == null) {
            throw new InvalidInputDataException("Network Code is missing");
        }

        if (networkRepository.read(code) == null) {
            throw new ElementNotFoundException("Network not found");
        }

        List<Measurement> measurements = measurementRepository.readByNetwork(code, startDate, endDate);
        Long numberOfMeasurements = NetworkReportHelper.numberOfMeasurements(measurements);
        List<String> mostActive = NetworkReportHelper.mostActiveGateways(measurements);
        List<String> leastActive = NetworkReportHelper.leastActiveGateways(measurements);
        Map<String, Double> loadRatio = NetworkReportHelper.gatewaysLoadRatio(measurements);
        SortedMap<Range<LocalDateTime>, Long> histogram = NetworkReportHelper.histogram(measurements, startDate,
                endDate);

        return new NetworkReportImpl(code, startDate, endDate,
                numberOfMeasurements,
                mostActive,
                leastActive,
                loadRatio,
                histogram);
    }
}
