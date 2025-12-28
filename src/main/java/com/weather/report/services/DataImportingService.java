package com.weather.report.services;

import com.weather.report.model.entities.Measurement;
import com.weather.report.model.entities.Sensor;
import com.weather.report.repositories.CRUDRepository;
import com.weather.report.repositories.MeasurementRepository;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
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
    if (filePath == null) return;

    
    CRUDRepository<Measurement, Long> measurementRepository = new CRUDRepository<>(Measurement.class);
    DateTimeFormatter formatter = MeasurementRepository.FORMATTER;

    try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
      String line = br.readLine();
      if (line == null) return;

      
      if (!line.toLowerCase().startsWith("date,")) {
        processCsvLine(line, formatter, measurementRepository);
      }

      while ((line = br.readLine()) != null) {
        processCsvLine(line, formatter, measurementRepository);
      }
    } catch (IOException e) {
    }
  }

  private static void processCsvLine(String line, DateTimeFormatter formatter,
      CRUDRepository<Measurement, Long> measurementRepository) {

    if (line == null || line.isBlank()) return;

    String[] parts = line.split(",");
    if (parts.length < 5) return;

    LocalDateTime ts = LocalDateTime.parse(parts[0].trim(), formatter);
    String networkCode = parts[1].trim();
    String gatewayCode = parts[2].trim();
    String sensorCode = parts[3].trim();
    double value = Double.parseDouble(parts[4].trim());

    Measurement measurement = new Measurement(networkCode, gatewayCode, sensorCode, value, ts);
    measurementRepository.create(measurement);

    
    checkMeasurement(measurement);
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
  }

}
