package com.weather.report.model.entities;

import com.weather.report.model.ThresholdType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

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

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Enumerated
  private ThresholdType type;
  @Column(name = "threshold_value")
  private double value;

  Threshold() {
    // for JPA
  }

  public Threshold(ThresholdType type, double value) {
    this.type = type;
    this.value = value;
  }

  public double getValue() {
    return value;
  }

  public void setValue(double value) {
    this.value = value;
  }

  public ThresholdType getType() {
    return type;
  }

  public void setType(ThresholdType type) {
    this.type = type;
  }
}
