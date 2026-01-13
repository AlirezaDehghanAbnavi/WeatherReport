package com.weather.report.test.extended.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.weather.report.model.entities.Sensor;
import com.weather.report.model.entities.Threshold;

import jakarta.persistence.OneToOne;

public class Test_R3Model extends BaseModelTest {
  @Test
  void sensorMustBeEntity() {
    assertTrue(isEntity(Sensor.class));
  }

  @Test
  void thresholdMustBeEntity() {
    assertTrue(isEntity(Threshold.class));
  }

  @Test
  void sensorShouldHaveOneToOneRelationshipWithThreshold() {
    List<Class<?>> relationships = findRelations(Sensor.class, Threshold.class);

    assertEquals(1, relationships.size(),
        "There should be one and only one relationship between Sensor and Threshold");
    assertEquals(OneToOne.class, relationships.get(0),
        "The relationship between Sensor and Threshold should be OneToOne");
  }
}
