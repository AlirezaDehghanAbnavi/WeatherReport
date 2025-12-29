package com.weather.report.operations;

import com.weather.report.model.entities.User;
import com.weather.report.operations.Impl.GatewayOperationsImpl;
import com.weather.report.operations.Impl.NetworkOperationImpl;
import com.weather.report.operations.Impl.SensorOperationsImplementation;
import com.weather.report.repositories.CRUDRepository;
import com.weather.report.repositories.GatewayRepository;
import com.weather.report.repositories.MeasurementRepository;
import com.weather.report.repositories.NetworkRepository;
import com.weather.report.repositories.OperatorRepository;

/**
 * Central factory providing concrete implementations of the operations
 * interfaces.
 * {@link com.weather.report.WeatherReport} delegates to these methods to obtain
 * the correct instances for requirements R1-R4.
 */
public final class OperationsFactory {

  private static final GatewayRepository gatewayRepo = new GatewayRepository();
  private static final CRUDRepository<User, String> userRepo = new CRUDRepository<>(User.class);
  private static final MeasurementRepository measurementRepo = new MeasurementRepository();

  private OperationsFactory() {
    // utility class
  }

  /**
   * @return implementation of {@link NetworkOperations} configured for R1/R4
   */
  public static NetworkOperations getNetworkOperations() {
    NetworkRepository NetworkRepository = new NetworkRepository();
    OperatorRepository OperatorRepository = new OperatorRepository();
    MeasurementRepository measurementRepository = new MeasurementRepository();
    return new NetworkOperationImpl(NetworkRepository, OperatorRepository, measurementRepository);
  }

  /**
   * @return implementation of {@link GatewayOperations} configured for R2/R4
   */
  public static GatewayOperations getGatewayOperations() {
    return new GatewayOperationsImpl(gatewayRepo, userRepo, measurementRepo);
  }

  /**
   * @return implementation of {@link SensorOperations} configured for R3/R4
   */
  public static SensorOperations getSensorOperations() {
    return new SensorOperationsImplementation();
  }

  /**
   * @return implementation of {@link TopologyOperations} configured for R4
   */
  public static TopologyOperations getTopologyOperations() {
    return null;
  }

}
