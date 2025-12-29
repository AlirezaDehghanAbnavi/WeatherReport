package com.weather.report.operations.Impl;

import com.weather.report.exceptions.*;
import com.weather.report.model.entities.Gateway;
import com.weather.report.model.entities.Parameter;
import com.weather.report.model.entities.User;
import com.weather.report.operations.GatewayOperations;
import com.weather.report.model.UserType;
import com.weather.report.reports.GatewayReport;
import com.weather.report.reports.Impl.GatewayReportImpl;
import com.weather.report.repositories.CRUDRepository;
import com.weather.report.repositories.MeasurementRepository;
import com.weather.report.services.AlertingService;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public class GatewayOperationsImpl implements GatewayOperations{
    
    private final CRUDRepository<Gateway, String> gatewayRepository;
    private final CRUDRepository<User,String> userRepository;
    private final MeasurementRepository measurementRepository;

    public GatewayOperationsImpl(CRUDRepository<Gateway,String> gatewayRepository,
                                CRUDRepository<User,String> userRepository,
                                MeasurementRepository measurementRepository) {
                                    this.gatewayRepository = gatewayRepository;
                                    this.userRepository = userRepository;
                                    this.measurementRepository = measurementRepository;
                                }

    private void checkMaintainer(String username)
        throws InvalidInputDataException, UnauthorizedException {

    if (username == null || username.isBlank()) {
        throw new InvalidInputDataException("Username cannot be null/blank");
        }

    User user = userRepository.read(username);

    if (user == null) {
        throw new UnauthorizedException("Unknown user: " + username);
        }

    if (user.getType() != UserType.MAINTAINER) {
        throw new UnauthorizedException("User '" + username + "' is not authorized.");
        }
    }

    @Override
    public Gateway createGateway(String code, String name, String description, String username)
        throws IdAlreadyInUseException,InvalidInputDataException,UnauthorizedException {

            checkMaintainer(username);

            if (code == null || !code.matches("GW_\\d{4}")) {
                throw new InvalidInputDataException("Gateway code format is invalid:" + code);
            }

            if (gatewayRepository.read(code) != null) {
                throw new IdAlreadyInUseException("Gateway ID already exists:" + code);
            }

            Gateway gateway = new Gateway(code,name,description);

            gateway.setCreatedBy(username);
            gateway.setCreatedAt(LocalDateTime.now());

            gatewayRepository.create(gateway);

            return gateway;

        }
    
    @Override
    public Gateway updateGateway(String code, String name, String description, String username)
        throws InvalidInputDataException, ElementNotFoundException, UnauthorizedException{

            checkMaintainer(username);

            if (code == null) throw new InvalidInputDataException("Code cannot be null");

            Gateway gateway = gatewayRepository.read(code);
            if (gateway == null) throw new ElementNotFoundException("Gateway not found" +  code);

            if(name != null) gateway.setName(name);
            if(description != null) gateway.setDescription(description);

            gateway.setModifiedBy(username);
            gateway.setModifiedAt(LocalDateTime.now());
            gatewayRepository.update(gateway);

            return gateway;
        }
    
    @Override
    public Gateway deleteGateway(String code, String username)
        throws InvalidInputDataException, ElementNotFoundException, UnauthorizedException {

            checkMaintainer(username);

            if (code == null) throw new InvalidInputDataException("Code cannot be null");

            Gateway gateway = gatewayRepository.read(code);
            if (gateway == null) throw new ElementNotFoundException("Gateway not found: " + code);

            gatewayRepository.delete(code);
            AlertingService.notifyDeletion(username, code, Gateway.class);
            return gateway;
        }
    
    @Override
    public Collection<Gateway> getGateways(String... gatewayCodes){
        if (gatewayCodes == null || gatewayCodes.length ==0) {
            return gatewayRepository.read();
        }

        List<Gateway> result = new ArrayList<>();
        for(String code: gatewayCodes){
            if (code != null) {
                Gateway g = gatewayRepository.read(code);
                if (g != null){
                    result.add(g);
                }
            }
        }
        return result;
    }

    @Override
    public Parameter createParameter(String gatewayCode,String code,String name,String description,
        double value,String username)
        throws IdAlreadyInUseException, InvalidInputDataException, ElementNotFoundException, UnauthorizedException {

            checkMaintainer(username);

            if (gatewayCode == null || gatewayCode.isBlank()){
                throw new InvalidInputDataException("Gateway code null");
            }

            if (code == null || code.isBlank()){
                throw new InvalidInputDataException("Parameter code null");
            }

            Gateway gateway = gatewayRepository.read(gatewayCode);
            if (gateway == null) {
                throw new ElementNotFoundException("Gateway not found");
            }


            boolean exists = gateway.getParameters().stream().anyMatch(p -> p.getCode().equals(code));
            if (exists) {
                throw new IdAlreadyInUseException("Parameter code already exists in this gateway");
            };

            Parameter param = new Parameter(code,name,description,value);
            gateway.getParameters().add(param);

            gateway.setModifiedBy(username);
            gateway.setModifiedAt(LocalDateTime.now());
            gatewayRepository.update(gateway);
            return param;
        }
    
    @Override
    public Parameter updateParameter(String gatewayCode, String code, double value, String username)
        throws InvalidInputDataException, ElementNotFoundException, UnauthorizedException{

        checkMaintainer(username);

        if (gatewayCode == null || gatewayCode.isBlank()){
            throw new InvalidInputDataException("Gateway code null");
        }

        if (code == null || code.isBlank()){
            throw new InvalidInputDataException("Parameter code null");
        }

        Gateway gateway = gatewayRepository.read(gatewayCode);

        if (gateway == null){
            throw new ElementNotFoundException("Gateway not found");
        }

        Optional<Parameter> paramOpt = gateway.getParameters().stream().filter(p -> p.getCode().equals(code))
                                        .findFirst();
        
        if (paramOpt.isEmpty()){
            throw new ElementNotFoundException("Parameter not found: " + code);
        }

        Parameter param = paramOpt.get();
        param.setValue(value);

        gateway.setModifiedBy(username);
        gateway.setModifiedAt(LocalDateTime.now());
        gatewayRepository.update(gateway);
        return param;


    }

    @Override
    public GatewayReport getGatewayReport(String gatewayCode, String startDate, String endDate)
        throws ElementNotFoundException,InvalidInputDataException{
            
            if (gatewayCode == null) {
                throw new InvalidInputDataException("Gateway code cannot be null");
            }

            Gateway gateway = gatewayRepository.read(gatewayCode);

            if (gateway == null) {
                throw new ElementNotFoundException("Gateway not found: " + gatewayCode);
            }

            List<com.weather.report.model.entities.Measurement> measurements = 
            measurementRepository.readByGateway(gatewayCode, startDate, endDate);

            return new GatewayReportImpl(gateway, startDate, endDate, measurements);
        }


}
