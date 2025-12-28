package com.weather.report.model.entities;

import com.weather.report.exceptions.InvalidInputDataException;
import com.weather.report.model.Timestamped;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/// A _sensor_ measures a physical quantity and periodically sends the
/// corresponding measurements.
///
/// A sensor may have a _threshold_ defined by the user to detect
/// anomalous behaviours.
@Entity
@Table(name = "sensors")
public class Sensor extends Timestamped {
  @Id
  @Column(name = "sensorCode", nullable = false, updatable = false, unique = true)
  private String sensorCode;

  @Column(nullable = true)
  private String name;

  @Column(nullable = true)
  private String description;

  @Column(nullable = true)
  private Threshold threshold;

  private static final String SENSOR_CODE = "S_\\d{6}";

  public Sensor() {
    // JPA requirement
  }

  public Sensor(String code, String name, String description, Threshold threshold) throws InvalidInputDataException {

    if (!code.matches(SENSOR_CODE)) {
      throw new InvalidInputDataException("Sensor code should have format S_######");
    }

    this.sensorCode = code;
    this.name = name;
    this.description = description;
    this.threshold = threshold;
  }

  public Threshold getThreshold() {
    return threshold;
  }

  public String getCode() {
    return sensorCode;
  }

  public String getName() {
    return name;
  }

  public String getDescription() {
    return description;
  }

}
