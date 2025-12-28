package com.weather.report.model.entities;

import com.weather.report.model.ThresholdType;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/// A _threshold_ defines an acceptable limit for the values measured by a
/// sensor.
///
/// It **always** consists of a numeric value and a
/// [ThresholdType][com.weather.report.model.ThresholdType] that the system must
/// apply to decide whether a measurement is anomalous.
@Entity
@Table(name = "thresholds")
public class Threshold {
  private Double value;
  private ThresholdType thresholdType;

  public Threshold() {
    // JPA Requirement
  }

  public Threshold(Double value, ThresholdType thresholdType) {
    this.value = value;
    this.thresholdType = thresholdType;
  }

  public double getValue() {
    return value;
  }

  public ThresholdType getType() {
    return thresholdType;
  }

}
