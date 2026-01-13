package com.weather.report.test.extended.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.weather.report.model.entities.Gateway;
import com.weather.report.model.entities.Network;

import jakarta.persistence.OneToMany;

public class Test_R4Model extends BaseModelTest {

  @Test
  void networkShouldHaveOneToManyRelationshipWithGateway() {
    List<Class<?>> relationships = findRelations(Network.class, Gateway.class);

    assertEquals(1, relationships.size(),
        "There should be one and only one relationship between Network and Gateway");
    assertEquals(OneToMany.class, relationships.get(0),
        "The relationship between Network and Gateway should be OneToMany");
  }

}
