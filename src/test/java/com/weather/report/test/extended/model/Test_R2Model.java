package com.weather.report.test.extended.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.weather.report.model.entities.Gateway;
import com.weather.report.model.entities.Parameter;

import jakarta.persistence.OneToMany;

public class Test_R2Model extends BaseModelTest {

  @Test
  void gatewayMustBeEntity() {
    assertTrue(isEntity(Gateway.class));
  }

  @Test
  void parameterMustBeEntity() {
    assertTrue(isEntity(Parameter.class));
  }

  @Test
  void gatewayShouldHaveOneToManyRelationshipWithParameter() {
    List<Class<?>> relationships = findRelations(Gateway.class, Parameter.class);

    assertEquals(1, relationships.size(),
        "There should be one and only one relationship between Gateway and Parameter");
    assertEquals(OneToMany.class, relationships.get(0),
        "The relationship between Gateway and Parameter should be OneToMany");
  }

}
