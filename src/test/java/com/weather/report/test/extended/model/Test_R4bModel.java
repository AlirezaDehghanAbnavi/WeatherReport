package com.weather.report.test.extended.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.weather.report.model.entities.Gateway;
import com.weather.report.model.entities.Sensor;

import jakarta.persistence.OneToMany;

public class Test_R4bModel extends BaseModelTest {

  @Test
  void gatewayShouldHaveOneToManyRelationshipWithSensor() {
    List<Class<?>> relationships = findRelations(Gateway.class, Sensor.class);

    assertEquals(1, relationships.size(),
        "There should be one and only one relationship between Gateway and Sensor");
    assertEquals(OneToMany.class, relationships.get(0),
        "The relationship between Gateway and Sensor should be OneToMany");
  }

}
