package com.weather.report.operations;

import com.weather.report.operations.Impl.GatewayOperationsImpl;
import com.weather.report.operations.Impl.NetworkOperationImpl;
import com.weather.report.operations.Impl.SensorOperationsImpl;
import com.weather.report.operations.Impl.TopologyOperationsImpl;
import com.weather.report.repositories.GatewayRepository;
import com.weather.report.repositories.MeasurementRepository;
import com.weather.report.repositories.NetworkRepository;
import com.weather.report.repositories.OperatorRepository;
import com.weather.report.repositories.SensorRepository;
import com.weather.report.repositories.UserRepository;

/**
 * Central factory providing concrete implementations of the operations
 * interfaces.
 * {@link com.weather.report.WeatherReport} delegates to these methods to obtain
 * the correct instances for requirements R1-R4.
 */
public final class OperationsFactory {

  private static final GatewayRepository gatewayRepository = new GatewayRepository();
  private static final UserRepository userRepository = new UserRepository();
  private static final MeasurementRepository measurementRepository = new MeasurementRepository();
  private static final NetworkRepository networkRepository = new NetworkRepository();
  private static final OperatorRepository operatorRepository = new OperatorRepository();
  private static final SensorRepository sensorRepository = new SensorRepository();

  private OperationsFactory() {
    // utility class
  }

  /**
   * @return implementation of {@link NetworkOperations} configured for R1/R4
   */
  public static NetworkOperations getNetworkOperations() {
    return new NetworkOperationImpl(networkRepository, operatorRepository, measurementRepository, userRepository);
  }

  /**
   * @return implementation of {@link GatewayOperations} configured for R2/R4
   */
  public static GatewayOperations getGatewayOperations() {
    return new GatewayOperationsImpl(gatewayRepository, userRepository, measurementRepository);
  }

  /**
   * @return implementation of {@link SensorOperations} configured for R3/R4
   */
  public static SensorOperations getSensorOperations() {
    return new SensorOperationsImpl();
  }

  /**
   * @return implementation of {@link TopologyOperations} configured for R4
   */
  public static TopologyOperations getTopologyOperations() {
    return new TopologyOperationsImpl(networkRepository, gatewayRepository, userRepository, sensorRepository);
  }

}
