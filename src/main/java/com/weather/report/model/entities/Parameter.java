package com.weather.report.model.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/// A _parameter_ is a value associated with the gateway it belongs to.
/// 
/// It allows storing state or configuration information.

@Embeddable
public class Parameter {

  public static final String EXPECTED_MEAN_CODE = "EXPECTED_MEAN";
  public static final String EXPECTED_STD_DEV_CODE = "EXPECTED_STD_DEV";
  public static final String BATTERY_CHARGE_PERCENTAGE_CODE = "BATTERY_CHARGE";

  private String code;
  private String name;
  private String description;

  @Column(name = "param_value")
  private Double value;

  public Parameter(){}

  public Parameter(String code, String name, String description, Double value){
    this.code = code;
    this.name = name;
    this.description = description;
    this.value = value;
  }

  public void setCode(String code) {
    this.code = code;
  }

  public String getCode() {
    return code;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getName() {
    return name;
  }

  public void setDescription(String description){
    this.description = description;
  }

  public String getDescription() {
    return description;
  }

  public void setValue(Double value){
    this.value = value;
  }

  public Double getValue() {
    return value;
  }

}
