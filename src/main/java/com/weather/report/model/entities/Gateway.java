package com.weather.report.model.entities;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

import com.weather.report.model.Timestamped;
import jakarta.persistence.*;

/// A _gateway_ groups multiple devices that monitor the same physical quantity.
/// 
/// It can be configured through parameters that provide information about its
/// state or values needed for interpreting the measurements.

@Entity
@Table(name = "gateways")
public class Gateway extends Timestamped {

  @Id
  @Column(nullable = false, unique = true)
  private String code;

  private String name;
  private String description;

  @ElementCollection(fetch = FetchType.EAGER)
  private Collection<Parameter> parameters = new ArrayList<>();

  @ManyToOne
  @JoinColumn(name = "network_code")
  private Network network;

  @OneToMany(mappedBy = "gateway", fetch = FetchType.EAGER)
  private Set<Sensor> sensors = new HashSet<>();

  public Gateway() {
  }

  public Gateway(String code, String name, String description) {
    this.code = code;
    this.name = name;
    this.description = description;
  }

  public void setParameters(Collection<Parameter> parameters) {
    this.parameters = parameters;
  }

  public Collection<Parameter> getParameters() {
    return parameters;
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

  public void setDescription(String description) {
    this.description = description;
  }

  public String getDescription() {
    return description;
  }

  public void setNetwork(Network network) {
    this.network = network;
  }

  public Set<Sensor> getSensors() {
    return sensors;
  }

  public void addSensor(Sensor sensor) {
    sensors.add(sensor);
    sensor.setGateway(this);
  }

  public void removeGateway(Sensor sensor) {
    sensors.remove(sensor);
    sensor.setGateway(null);
  }
}
