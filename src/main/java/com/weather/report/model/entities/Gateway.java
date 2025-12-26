package com.weather.report.model.entities;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import com.weather.report.model.Timestamped;

/// A _gateway_ groups multiple devices that monitor the same physical quantity.  
/// 
/// It can be configured through parameters that provide information about its state or values needed for interpreting the measurements.
public class Gateway extends Timestamped {

  private String code;
  private String name;
  private String description;

  private Collection<Parameter> parameters = new ArrayList<>();

  public Gateway(){}

  public Gateway(String code, String name, String description){
    this.code = code;
    this.name = name;
    this.description = description;
  }

  public void setParameters(Collection <Parameter> parameters) {
    this.parameters = parameters;
  }
  public Collection<Parameter> getParameters() {
    return parameters;
  }

  public void setCode(String code){
    this.code = code;
  }
  public String getCode() {
    return code;
  }

  public void setName(String name){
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

}
