package com.weather.report.test.extended.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.weather.report.model.entities.Network;
import com.weather.report.model.entities.Operator;

import jakarta.persistence.ManyToMany;

public class Test_R1Model extends BaseModelTest {

  @Test
  void networkMustBeEntity() {
    assertTrue(isEntity(Network.class));
  }

  @Test
  void operatorMustBeEntity() {
    assertTrue(isEntity(Operator.class));
  }

  @Test
  void networkShouldHaveManyToManyRelationshipWithOperator() {
    List<Class<?>> relationships = findRelations(Network.class, Operator.class);

    assertEquals(1, relationships.size(), "There should be one and only one relationship between Network and Operator");
    assertEquals(ManyToMany.class, relationships.get(0),
        "The relationship between Network and Operator should be ManyToMany");
  }

}
