package com.weather.report.services;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Set;

import com.weather.report.model.entities.Measurement;
import com.weather.report.model.entities.Network;
import com.weather.report.model.entities.Operator;
import com.weather.report.model.entities.Sensor;
import com.weather.report.model.entities.Threshold;
import com.weather.report.repositories.CRUDRepository;
import com.weather.report.repositories.MeasurementRepository;
import com.weather.report.repositories.NetworkRepository;

/**
 * Service responsible for importing measurements from CSV files and validating
 * them
 * against sensor thresholds, triggering notifications when needed (see README).
 */
public class DataImportingService {
  private static final String COMMA_DELIMITER = ",";
  private static DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

  private DataImportingService() {
    // utility class
  }

  /**
   * Reads measurements from CSV files, persists them through repositories and
   * invokes {@link #checkMeasurement(Measurement)} after each insertion.
   * The time window format and CSV location are defined in the README.
   *
   * @param path to the CSV fil)e to import
   */
  public static void storeMeasurements(String filePath) {
    MeasurementRepository measurementRepository = new MeasurementRepository();
    try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
      br.readLine(); // skip first row
      String row;

      while ((row = br.readLine()) != null) {
        String[] columns = row.split(COMMA_DELIMITER);

        LocalDateTime timestamp = LocalDateTime.parse(columns[0].trim(), formatter);
        String networkCode = columns[1].trim();
        String gatewayCode = columns[2].trim();
        String sensorCode = columns[3].trim();
        double value = Double.parseDouble(columns[4].trim());

        Measurement measurement = new Measurement(networkCode, gatewayCode, sensorCode, value, timestamp);
        measurementRepository.create(measurement);
        checkMeasurement(measurement);
      }
    } catch (FileNotFoundException e) {
      e.printStackTrace();
    } catch (IOException e) {
      e.printStackTrace();
    }
  }

  /**
   * Validates the saved measurement against the threshold of the corresponding
   * sensor
   * and notifies operators when the value is out of bounds. To be implemented in
   * R1.
   *
   * @param measurement newly stored measurement
   */
  private static void checkMeasurement(Measurement measurement) {
    /***********************************************************************/
    /* Do not change these lines, use currentSensor to check for possible */
    /* threshold violation, tests mocks this db interaction */
    /***********************************************************************/
    CRUDRepository<Sensor, String> sensorRepository = new CRUDRepository<>(Sensor.class);
    Sensor currentSensor = sensorRepository.read().stream()
        .filter(s -> measurement.getSensorCode().equals(s.getCode()))
        .findFirst()
        .orElse(null);
    /***********************************************************************/
    if (currentSensor == null) {
      return;
    }
    Threshold threshold = currentSensor.getThreshold();
    if (threshold == null) {
      return;
    }

    boolean violation = switch (threshold.getType()) {
      case GREATER_THAN -> measurement.getValue() > threshold.getValue();
      case GREATER_OR_EQUAL -> measurement.getValue() >= threshold.getValue();
      case LESS_THAN -> measurement.getValue() < threshold.getValue();
      case LESS_OR_EQUAL -> measurement.getValue() <= threshold.getValue();
      case EQUAL -> measurement.getValue() == threshold.getValue();
      case NOT_EQUAL -> measurement.getValue() != threshold.getValue();
    };

    if (violation) {

      NetworkRepository networkRepository = new NetworkRepository();
      Network network = networkRepository.read(measurement.getNetworkCode());

      if (network != null) {
        Set<Operator> operators = network.getOperators();
        AlertingService.notifyThresholdViolation(operators, currentSensor.getCode());
      }
    }
  }
}
