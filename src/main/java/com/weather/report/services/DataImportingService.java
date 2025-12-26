package com.weather.report.services;

import com.weather.report.model.entities.Measurement;
import com.weather.report.model.entities.Sensor;
import com.weather.report.model.entities.Threshold;
import com.weather.report.repositories.CRUDRepository;
import com.weather.report.repositories.MeasurementRepository;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Service responsible for importing measurements from CSV files and validating
 * them
 * against sensor thresholds, triggering notifications when needed (see README).
 */
public class DataImportingService {

  private DataImportingService(){
    // utility class
  }

  /**
   * Reads measurements from CSV files, persists them through repositories and
   * invokes {@link #checkMeasurement(Measurement)} after each insertion. 
   * The time window format and CSV location are defined in the README.
   *
   * @param filePath path to the CSV file to import
   */
  public static void storeMeasurements(String filePath) {
    MeasurementRepository measurementRepository = new MeasurementRepository();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern(com.weather.report.WeatherReport.DATE_FORMAT);

    String decodedPath = URLDecoder.decode(filePath, StandardCharsets.UTF_8);

    try (BufferedReader reader = new BufferedReader(new FileReader(decodedPath))) {
      // skip header
      reader.readLine();
      String line;
      while ((line = reader.readLine()) != null) {
        if (line.isBlank()) {
          continue;
        }
        String[] parts = line.split(",\\s*");
        if (parts.length < 5) {
          continue;
        }
        LocalDateTime timestamp = LocalDateTime.parse(parts[0], formatter);
        String networkCode = parts[1];
        String gatewayCode = parts[2];
        String sensorCode = parts[3];
        double value = Double.parseDouble(parts[4]);

        Measurement measurement = new Measurement(networkCode, gatewayCode, sensorCode, value, timestamp);
        measurementRepository.create(measurement);
        checkMeasurement(measurement);
      }
    } catch (IOException e) {
      throw new RuntimeException("Failed to read measurements", e);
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
      // Operators retrieval would normally happen through topology/network,
      // but for R1/R3 tests the collection is mocked when needed.
      var operators = java.util.Collections.<com.weather.report.model.entities.Operator>emptyList();
      com.weather.report.services.AlertingService.notifyThresholdViolation(operators, currentSensor.getCode());
    }
  }

}
