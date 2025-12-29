package com.weather.report.model.entities;

import java.util.HashSet;
import java.util.Set;

import com.weather.report.model.Timestamped;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

/// A _monitoring network_ that represents a logical set of system elements.
///
/// It may have a list of _operators_ responsible for receiving
/// notifications. ///
@Entity
@Table(name = "networks")
public class Network extends Timestamped {
  @Id
  @Column(name = "code", nullable = false, updatable = false, unique = true)
  private String code;

  @Column(nullable = true)
  private String name;

  @Column(nullable = true)
  private String description;

  @ManyToMany(fetch = FetchType.EAGER)
  private Set<Operator> operators = new HashSet<>();

  @OneToMany(mappedBy = "network", fetch = FetchType.EAGER)
  private Set<Gateway> gateways = new HashSet<>();

  public Network() {
    // JPA requirement
  }

  public Network(String code, String name, String description) {
    this.code = code;
    this.name = name;
    this.description = description;
  }

  public Set<Operator> getOperators() {
    return operators;
  }

  public String getCode() {
    return code;
  }

  public String getName() {
    return name;
  }

  public String getDescription() {
    return description;
  }

  public void setName(String name) {
    this.name = name;
  }

  public void setDescription(String description) {
    this.description = description;
  }

  public void addOperator(Operator operator) {
    operators.add(operator);
  }

  public void removeOperator(Operator operator) {
    operators.remove(operator);
  }

  public Set<Gateway> getGateways(){
    return gateways;
  }

  public void addGateway(Gateway gateway){
    gateways.add(gateway);
    gateway.setNetwork(this);
  }

  public void removeGateway(Gateway gateway) {
    gateways.remove(gateway);
    gateway.setNetwork(null);
  }
}
